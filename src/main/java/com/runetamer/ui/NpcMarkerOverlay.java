package com.runetamer.ui;

import com.runetamer.RuneTamerConfig;
import com.runetamer.data.HealerRegistry;
import com.runetamer.data.NpcTrainerRegistry;
import com.runetamer.data.ShopRegistry;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import javax.inject.Inject;
import lombok.RequiredArgsConstructor;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.util.Text;

/**
 * Shows a colored pin above the NPCs that do something in RuneTamer. The plugin tells it which NPCs there are.
 */
public class NpcMarkerOverlay extends Overlay
{
	private static final int PIN_WIDTH = 20;
	private static final int PIN_HEIGHT = 26;
	private static final int HEIGHT_OFFSET = 60;

	/** What an NPC can be. Some are more than one of these. */
	@RequiredArgsConstructor
	enum Marker
	{
		SHOP("$", new Color(250, 205, 60), RuneTamerConfig::markShopkeepers),
		HEALER("+", new Color(85, 205, 100), RuneTamerConfig::markHealers),
		TAMER("T", new Color(90, 165, 245), RuneTamerConfig::markTamers),
		ARENA_LEADER("A", new Color(245, 130, 45), RuneTamerConfig::markArenaLeaders),
		SLAYER_MASTER("S", new Color(215, 60, 65), RuneTamerConfig::markSlayerMasters),
		CHAMPION("C", new Color(180, 100, 235), RuneTamerConfig::markChampions);

		private final String letter;
		private final Color color;
		private final Predicate<RuneTamerConfig> setting;
	}

	private final GameStateManager gameState;
	private final RuneTamerConfig config;
	/** The pins of each NPC in sight, or null if it needs none. This and the pictures are only used on the client thread. */
	private final Map<NPC, BufferedImage> npcs = new HashMap<>();
	private final Map<Set<Marker>, BufferedImage> images = new HashMap<>();
	private volatile boolean outdated;

	@Inject
	private NpcMarkerOverlay(GameStateManager gameState, RuneTamerConfig config)
	{
		this.gameState = gameState;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	/**
	 * Must be called whenever a setting changes.
	 */
	public void update()
	{
		outdated = true;
	}

	/**
	 * Must be called when an NPC spawns or turns into another one.
	 */
	public void add(NPC npc)
	{
		Set<Marker> markers = npc.getName() == null ? EnumSet.noneOf(Marker.class) : getMarkers(Text.removeTags(npc.getName()));
		markers.removeIf(marker -> !marker.setting.test(config) || marker != Marker.HEALER && !config.npcTrainers());
		npcs.put(npc, markers.isEmpty() ? null : images.computeIfAbsent(markers, NpcMarkerOverlay::createImage));
	}

	public void remove(NPC npc)
	{
		npcs.remove(npc);
	}

	public void clear()
	{
		npcs.clear();
	}

	static Set<Marker> getMarkers(String npcName)
	{
		Set<Marker> markers = EnumSet.noneOf(Marker.class);
		if (ShopRegistry.matchNpc(npcName) != null)
		{
			markers.add(Marker.SHOP);
		}
		if (HealerRegistry.isHealer(npcName))
		{
			markers.add(Marker.HEALER);
		}
		TrainerData trainer = NpcTrainerRegistry.matchNpc(npcName);
		if (trainer != null)
		{
			markers.add(getMarker(trainer.getKind()));
		}
		return markers;
	}

	private static Marker getMarker(TrainerData.Kind kind)
	{
		switch (kind)
		{
			case CITY_GYM:
				return Marker.ARENA_LEADER;
			case SLAYER_GYM:
				return Marker.SLAYER_MASTER;
			case ELITE_FOUR:
				return Marker.CHAMPION;
			default:
				return Marker.TAMER;
		}
	}

	/**
	 * Draws the pins side by side.
	 */
	static BufferedImage createImage(Set<Marker> markers)
	{
		BufferedImage image = new BufferedImage(PIN_WIDTH * markers.size(), PIN_HEIGHT, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setFont(FontManager.getDefaultBoldFont().deriveFont(Font.BOLD, 13f));
		for (Marker marker : markers)
		{
			Path2D pin = new Path2D.Double();
			pin.moveTo(10, 24);
			pin.curveTo(8, 18, 2, 16, 2, 9.5);
			pin.curveTo(2, -1, 18, -1, 18, 9.5);
			pin.curveTo(18, 16, 12, 18, 10, 24);
			pin.closePath();
			g.setColor(marker.color);
			g.fill(pin);
			g.setColor(new Color(20, 16, 12));
			g.setStroke(new BasicStroke(1.6f));
			g.draw(pin);
			g.drawString(marker.letter, (PIN_WIDTH - g.getFontMetrics().stringWidth(marker.letter)) / 2f, 14.5f);
			g.translate(PIN_WIDTH, 0);
		}
		g.dispose();
		return image;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		if (outdated)
		{
			outdated = false;
			Set.copyOf(npcs.keySet()).forEach(this::add);
		}
		if (!gameState.getSave().isStarterChosen())
		{
			return null;
		}
		for (Map.Entry<NPC, BufferedImage> entry : npcs.entrySet())
		{
			BufferedImage image = entry.getValue();
			Point place = image == null ? null : entry.getKey().getCanvasImageLocation(image, entry.getKey().getLogicalHeight() + HEIGHT_OFFSET);
			if (place != null)
			{
				g.drawImage(image, place.getX(), place.getY(), null);
			}
		}
		return null;
	}
}
