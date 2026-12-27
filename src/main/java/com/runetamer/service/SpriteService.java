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
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@Slf4j
@Singleton
public class SpriteService
{
	private static final String USER_AGENT = "RuneTamer-RuneLite-Plugin/1.0";
	private static final String WIKI_API = "https://oldschool.runescape.wiki/api.php?action=query&prop=pageimages&pithumbsize=96&format=json&redirects=1&titles=";

	private final OkHttpClient httpClient;
	private final Gson gson;
	private final RuneTamerConfig config;

	private final Map<String, ImageIcon> cache = new ConcurrentHashMap<>();
	private final Map<String, BufferedImage> rawCache = new ConcurrentHashMap<>();
	private final Set<String> inFlight = ConcurrentHashMap.newKeySet();
	private final Set<String> failed = ConcurrentHashMap.newKeySet();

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

		if (config.loadWikiSprites() && !failed.contains(species.getId()) && inFlight.add(species.getId()))
		{
			fetchFromWiki(species, size, shiny, onLoaded);
		}

		return buildFallbackBadge(species, size, shiny);
	}

	private String cacheKey(String speciesId, int size, boolean shiny)
	{
		return speciesId + "_" + size + (shiny ? "_shiny" : "");
	}

	private void fetchFromWiki(MonsterSpecies species, int size, boolean shiny, Consumer<ImageIcon> onLoaded)
	{
		String encodedTitle;
		try
		{
			encodedTitle = URLEncoder.encode(SpeciesRegistry.getWikiTitle(species), StandardCharsets.UTF_8.name());
		}
		catch (Exception e)
		{
			inFlight.remove(species.getId());
			failed.add(species.getId());
			return;
		}

		Request request = new Request.Builder()
			.url(WIKI_API + encodedTitle)
			.header("User-Agent", USER_AGENT)
			.build();

		httpClient.newCall(request).enqueue(new Callback()
		{
			@Override
			public void onFailure(Call call, IOException e)
			{
				log.debug("Failed to query OSRS Wiki for {}: {}", species.getName(), e.getMessage());
				inFlight.remove(species.getId());
				failed.add(species.getId());
			}

			@Override
			public void onResponse(Call call, Response response) throws IOException
			{
				try (Response r = response)
				{
					if (!r.isSuccessful() || r.body() == null)
					{
						failed.add(species.getId());
						inFlight.remove(species.getId());
						return;
					}
					String body = r.body().string();
					String thumbUrl = extractThumbUrl(body);
					if (thumbUrl == null)
					{
						failed.add(species.getId());
						inFlight.remove(species.getId());
						return;
					}
					downloadImage(species, thumbUrl, size, shiny, onLoaded);
				}
				catch (Exception e)
				{
					log.debug("Failed to parse Wiki sprite JSON for {}: {}", species.getName(), e.getMessage());
					failed.add(species.getId());
					inFlight.remove(species.getId());
				}
			}
		});
	}

	private String extractThumbUrl(String json)
	{
		JsonObject root = gson.fromJson(json, JsonObject.class);
		if (root == null || !root.has("query"))
		{
			return null;
		}
		JsonObject query = root.getAsJsonObject("query");
		if (!query.has("pages"))
		{
			return null;
		}
		JsonObject pages = query.getAsJsonObject("pages");
		for (Map.Entry<String, JsonElement> entry : pages.entrySet())
		{
			JsonObject page = entry.getValue().getAsJsonObject();
			if (page.has("thumbnail"))
			{
				JsonObject thumb = page.getAsJsonObject("thumbnail");
				if (thumb.has("source"))
				{
					return thumb.get("source").getAsString();
				}
			}
		}
		return null;
	}

	private void downloadImage(MonsterSpecies species, String url, int size, boolean shiny, Consumer<ImageIcon> onLoaded)
	{
		Request imgReq = new Request.Builder()
			.url(url)
			.header("User-Agent", USER_AGENT)
			.build();

		httpClient.newCall(imgReq).enqueue(new Callback()
		{
			@Override
			public void onFailure(Call call, IOException e)
			{
				log.debug("Failed to download Wiki image for {}: {}", species.getName(), e.getMessage());
				failed.add(species.getId());
				inFlight.remove(species.getId());
			}

			@Override
			public void onResponse(Call call, Response response) throws IOException
			{
				try (Response r = response)
				{
					if (!r.isSuccessful() || r.body() == null)
					{
						failed.add(species.getId());
						return;
					}
					try (InputStream is = r.body().byteStream())
					{
						BufferedImage raw = ImageIO.read(is);
						if (raw == null)
						{
							failed.add(species.getId());
							return;
						}
						rawCache.put(species.getId(), raw);
						ImageIcon icon = buildIcon(species, raw, size, shiny);
						cache.put(cacheKey(species.getId(), size, shiny), icon);
						if (onLoaded != null)
						{
							SwingUtilities.invokeLater(() -> onLoaded.accept(icon));
						}
					}
				}
				catch (Exception e)
				{
					log.debug("Failed to decode Wiki image for {}: {}", species.getName(), e.getMessage());
					failed.add(species.getId());
				}
				finally
				{
					inFlight.remove(species.getId());
				}
			}
		});
	}

	private ImageIcon buildIcon(MonsterSpecies species, BufferedImage raw, int maxSize, boolean shiny)
	{
		BufferedImage src = shiny ? ShinyRecolor.recolor(raw, ShinyRegistry.getColor(species.getId())) : raw;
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

	public void clearCache()
	{
		cache.clear();
		rawCache.clear();
		failed.clear();
		inFlight.clear();
	}
}
