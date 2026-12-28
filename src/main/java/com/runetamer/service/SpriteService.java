package com.runetamer.service;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.runetamer.RuneTamerConfig;
import com.runetamer.data.ShinyRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterSpecies;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

@Slf4j
@Singleton
public class SpriteService
{
	private static final String USER_AGENT = "RuneTamer-RuneLite-Plugin/1.0";
	private static final HttpUrl WIKI_API = HttpUrl.get(
		"https://oldschool.runescape.wiki/api.php?action=query&prop=pageimages&pithumbsize=96&pilimit=50&format=json&redirects=1");
	/** How many pages the wiki allows in one request. */
	private static final int LOOKUP_SIZE = 50;
	private static final long RETRY_MILLIS = 30_000;
	/** Sets the names of NPCs apart from the ids of species. */
	private static final String NPC_PREFIX = "npc:";

	private final OkHttpClient httpClient;
	private final Gson gson;
	private final RuneTamerConfig config;

	private final Map<String, ImageIcon> cache = new ConcurrentHashMap<>();
	private final Map<String, BufferedImage> rawCache = new ConcurrentHashMap<>();

	/** Guards everything below, which are all by the id of a species or the name of an NPC. */
	private final Object lock = new Object();
	/** Where the pictures are. An empty text means that the wiki has none. */
	private final Map<String, String> pictureUrls = new HashMap<>();
	/** The species whose pictures are being loaded, with those to tell about it. */
	private final Map<String, List<Runnable>> waiting = new HashMap<>();
	/** When to try again to load a picture, for those that failed. */
	private final Map<String, Long> retryTimes = new HashMap<>();
	private final Set<String> lookupQueue = new LinkedHashSet<>();
	private final Set<String> lookingUp = new HashSet<>();

	@Inject
	public SpriteService(OkHttpClient httpClient, Gson gson, RuneTamerConfig config)
	{
		this.httpClient = httpClient;
		this.gson = gson;
		this.config = config;
	}

	public ImageIcon getSprite(MonsterSpecies species, int size, Consumer<ImageIcon> onLoaded)
	{
		return getSprite(species, size, false, onLoaded);
	}

	public ImageIcon getSprite(MonsterSpecies species, int size, boolean shiny, Consumer<ImageIcon> onLoaded)
	{
		if (species == null)
		{
			return null;
		}
		String key = cacheKey(species.getId(), size, shiny);
		ImageIcon cached = cache.get(key);
		if (cached != null)
		{
			return cached;
		}

		BufferedImage raw = rawCache.get(species.getId());
		if (raw != null)
		{
			ImageIcon icon = buildIcon(species, raw, size, shiny);
			cache.put(key, icon);
			return icon;
		}

		request(species.getId(), onLoaded == null ? null : () -> onLoaded.accept(getSprite(species, size, shiny, null)));

		return buildFallbackBadge(species, size, shiny);
	}

	/**
	 * The picture of an NPC, or null while it is not there. The listener is called on the Swing thread once it is.
	 */
	public ImageIcon getNpcPicture(String npcName, int size, Consumer<ImageIcon> onLoaded)
	{
		String id = NPC_PREFIX + npcName;
		BufferedImage raw = rawCache.get(id);
		if (raw == null)
		{
			request(id, () -> onLoaded.accept(getNpcPicture(npcName, size, onLoaded)));
			return null;
		}
		return cache.computeIfAbsent(cacheKey(id, size, false), key -> scale(raw, size));
	}

	/**
	 * The wiki page with the picture. For NPCs this is the picture itself, as their pages can show another one during holidays.
	 */
	private static String getWikiTitle(String id)
	{
		return id.startsWith(NPC_PREFIX) ? "File:" + id.substring(NPC_PREFIX.length()) + ".png" : SpeciesRegistry.getWikiTitle(SpeciesRegistry.get(id));
	}

	private String cacheKey(String speciesId, int size, boolean shiny)
	{
		return speciesId + "_" + size + (shiny ? "_shiny" : "");
	}

	/**
	 * Starts to load the pictures of species that will be shown soon.
	 */
	public void preload(Collection<MonsterSpecies> species)
	{
		species.forEach(s -> request(s.getId(), null));
	}

	/**
	 * Loads a picture unless it is there or on its way. The listener may be null, and is called on the Swing thread.
	 */
	private void request(String id, Runnable onLoaded)
	{
		if (!config.loadWikiSprites())
		{
			return;
		}
		String url;
		synchronized (lock)
		{
			if (rawCache.containsKey(id))
			{
				// It arrived just now
				if (onLoaded != null)
				{
					SwingUtilities.invokeLater(onLoaded);
				}
				return;
			}
			url = pictureUrls.get(id);
			if ("".equals(url) || System.currentTimeMillis() < retryTimes.getOrDefault(id, 0L))
			{
				return;
			}
			boolean loading = waiting.containsKey(id);
			List<Runnable> listeners = waiting.computeIfAbsent(id, k -> new ArrayList<>());
			if (onLoaded != null)
			{
				listeners.add(onLoaded);
			}
			if (loading)
			{
				return;
			}
			if (url == null)
			{
				if (!lookingUp.contains(id))
				{
					if (lookupQueue.isEmpty())
					{
						// Later, so that everything a window asks for at once goes into one request
						SwingUtilities.invokeLater(this::lookUpQueued);
					}
					lookupQueue.add(id);
				}
				return;
			}
		}
		downloadImage(id, url);
	}

	/**
	 * Asks the wiki where the pictures of all queued species are, and of others in the same requests while there is room.
	 */
	private void lookUpQueued()
	{
		List<List<String>> batches = new ArrayList<>();
		synchronized (lock)
		{
			List<String> ids = new ArrayList<>(lookupQueue);
			lookupQueue.clear();
			for (MonsterSpecies species : SpeciesRegistry.all())
			{
				if (ids.size() % LOOKUP_SIZE == 0)
				{
					break;
				}
				String id = species.getId();
				if (!pictureUrls.containsKey(id) && !lookingUp.contains(id) && !ids.contains(id))
				{
					ids.add(id);
				}
			}
			lookingUp.addAll(ids);
			for (int i = 0; i < ids.size(); i += LOOKUP_SIZE)
			{
				batches.add(ids.subList(i, Math.min(ids.size(), i + LOOKUP_SIZE)));
			}
		}
		batches.forEach(this::lookUp);
	}

	private void lookUp(List<String> ids)
	{
		HttpUrl url = WIKI_API.newBuilder()
			.addQueryParameter("titles", ids.stream()
				.map(SpriteService::getWikiTitle)
				.distinct()
				.collect(Collectors.joining("|")))
			.build();
		fetch(url, body ->
		{
			Map<String, String> found = findPictures(ids, gson.fromJson(body.charStream(), JsonObject.class));
			List<String> wanted;
			synchronized (lock)
			{
				pictureUrls.putAll(found);
				lookingUp.removeAll(ids);
				wanted = ids.stream().filter(waiting::containsKey).collect(Collectors.toList());
				// The wiki has no picture of these
				wanted.stream().filter(id -> found.get(id).isEmpty()).forEach(waiting::remove);
			}
			wanted.stream().filter(id -> !found.get(id).isEmpty()).forEach(id -> downloadImage(id, found.get(id)));
		}, () ->
		{
			synchronized (lock)
			{
				lookingUp.removeAll(ids);
				ids.stream().filter(waiting::containsKey).forEach(this::giveUpForNow);
			}
		});
	}

	/**
	 * Reads where the pictures of the given species are from an answer of the wiki. The text is empty for those without one.
	 */
	private static Map<String, String> findPictures(List<String> ids, JsonObject answer)
	{
		JsonObject query = answer.getAsJsonObject("query");
		// The wiki answers with the final title of each page, and lists how it got there
		Map<String, String> normalized = readTitleChanges(query, "normalized");
		Map<String, String> redirects = readTitleChanges(query, "redirects");
		Map<String, String> urls = new HashMap<>();
		for (Map.Entry<String, JsonElement> entry : query.getAsJsonObject("pages").entrySet())
		{
			JsonObject page = entry.getValue().getAsJsonObject();
			if (page.has("title") && page.has("thumbnail"))
			{
				urls.put(page.get("title").getAsString(), page.getAsJsonObject("thumbnail").get("source").getAsString());
			}
		}

		Map<String, String> found = new HashMap<>();
		for (String id : ids)
		{
			String title = getWikiTitle(id);
			title = normalized.getOrDefault(title, title);
			title = redirects.getOrDefault(title, title);
			found.put(id, urls.getOrDefault(title, ""));
		}
		return found;
	}

	private static Map<String, String> readTitleChanges(JsonObject query, String name)
	{
		Map<String, String> changes = new HashMap<>();
		if (query.has(name))
		{
			for (JsonElement element : query.getAsJsonArray(name))
			{
				JsonObject change = element.getAsJsonObject();
				changes.put(change.get("from").getAsString(), change.get("to").getAsString());
			}
		}
		return changes;
	}

	private void downloadImage(String id, String url)
	{
		fetch(HttpUrl.get(url), body ->
		{
			BufferedImage raw = ImageIO.read(body.byteStream());
			if (raw == null)
			{
				throw new IOException("Not a picture");
			}
			List<Runnable> listeners;
			synchronized (lock)
			{
				rawCache.put(id, raw);
				retryTimes.remove(id);
				listeners = waiting.remove(id);
			}
			if (listeners != null)
			{
				SwingUtilities.invokeLater(() -> listeners.forEach(Runnable::run));
			}
		}, () ->
		{
			synchronized (lock)
			{
				giveUpForNow(id);
			}
		});
	}

	/**
	 * Must be called with the lock.
	 */
	private void giveUpForNow(String id)
	{
		waiting.remove(id);
		retryTimes.put(id, System.currentTimeMillis() + RETRY_MILLIS);
	}

	/**
	 * Requests something from the wiki. Runs one of the two on an OkHttp thread.
	 */
	private void fetch(HttpUrl url, BodyReader onSuccess, Runnable onFailure)
	{
		Request request = new Request.Builder()
			.url(url)
			.header("User-Agent", USER_AGENT)
			.build();
		httpClient.newCall(request).enqueue(new Callback()
		{
			@Override
			public void onFailure(Call call, IOException e)
			{
				log.debug("Failed to load {}: {}", url, e.getMessage());
				onFailure.run();
			}

			@Override
			public void onResponse(Call call, Response response)
			{
				try (ResponseBody body = response.body())
				{
					if (!response.isSuccessful() || body == null)
					{
						throw new IOException("Status " + response.code());
					}
					onSuccess.read(body);
				}
				catch (IOException | RuntimeException e)
				{
					log.debug("Failed to read {}: {}", url, e.getMessage());
					onFailure.run();
				}
			}
		});
	}

	private ImageIcon buildIcon(MonsterSpecies species, BufferedImage raw, int maxSize, boolean shiny)
	{
		return scale(shiny ? ShinyRecolor.recolor(raw, ShinyRegistry.getColor(species.getId())) : raw, maxSize);
	}

	private static ImageIcon scale(BufferedImage src, int maxSize)
	{
		int w = src.getWidth();
		int h = src.getHeight();
		double scale = Math.min((double) maxSize / w, (double) maxSize / h);
		int nw = Math.max(1, (int) Math.round(w * scale));
		int nh = Math.max(1, (int) Math.round(h * scale));
		Image scaled = src.getScaledInstance(nw, nh, Image.SCALE_SMOOTH);
		return new ImageIcon(scaled);
	}

	private ImageIcon buildFallbackBadge(MonsterSpecies species, int size, boolean shiny)
	{
		BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		Color base = species.getPrimaryType().getColor();
		Color c1 = shiny ? ShinyRegistry.getColor(species.getId()) : base;
		g.setColor(c1.darker());
		g.fillOval(2, 2, size - 4, size - 4);
		g.setColor(c1);
		g.drawOval(2, 2, size - 4, size - 4);
		g.setColor(shiny ? Color.YELLOW : Color.WHITE);
		g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(10, size / 3)));
		String initials = species.getName().substring(0, Math.min(2, species.getName().length())).toUpperCase();
		int sw = g.getFontMetrics().stringWidth(initials);
		int sh = g.getFontMetrics().getAscent();
		g.drawString(initials, (size - sw) / 2, (size + sh) / 2 - 2);
		g.dispose();
		return new ImageIcon(img);
	}

	private interface BodyReader
	{
		void read(ResponseBody body) throws IOException;
	}
}
