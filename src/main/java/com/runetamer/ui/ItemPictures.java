package com.runetamer.ui;

import com.runetamer.data.ItemIcons;
import com.runetamer.model.BallTier;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * The pictures of orbs and items. They keep their size while they load, and repaint the component that asked for them.
 */
final class ItemPictures
{
	private static final int ORB_SIZE = 28;
	private static final Map<BallTier, Icon> ORBS = new EnumMap<>(BallTier.class);

	static
	{
		for (BallTier orb : BallTier.values())
		{
			ORBS.put(orb, new OrbIcon(orb));
		}
	}

	private static final class OrbIcon implements Icon
	{
		private final BallTier orb;

		private OrbIcon(BallTier orb)
		{
			this.orb = orb;
		}

		@Override
		public void paintIcon(Component component, Graphics graphics, int x, int y)
		{
			Graphics2D g = (Graphics2D) graphics.create();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
			BallPainter.paintBall(g, orb, x + ORB_SIZE / 2.0, y + ORB_SIZE / 2.0, ORB_SIZE / 2.0 - 2, 0, 0);
			g.dispose();
		}

		@Override
		public int getIconWidth()
		{
			return ORB_SIZE;
		}

		@Override
		public int getIconHeight()
		{
			return ORB_SIZE;
		}
	}

	private final IntFunction<AsyncBufferedImage> loader;
	private final Map<Integer, Icon> icons = new HashMap<>();

	/**
	 * The loader may be null, and there are no pictures of items then.
	 */
	ItemPictures(IntFunction<AsyncBufferedImage> loader)
	{
		this.loader = loader;
	}

	static Icon ofOrb(BallTier orb)
	{
		return ORBS.get(orb);
	}

	/**
	 * The picture of a RuneTamer item, or null if it has none.
	 */
	Icon ofItem(String itemId, Component user)
	{
		int osrsItemId = ItemIcons.getItemId(itemId);
		return osrsItemId < 0 ? null : ofOsrsItem(osrsItemId, user);
	}

	Icon ofOsrsItem(int osrsItemId, Component user)
	{
		if (loader == null)
		{
			return null;
		}
		Icon icon = icons.get(osrsItemId);
		if (icon == null)
		{
			AsyncBufferedImage image = loader.apply(osrsItemId);
			image.onLoaded(user::repaint);
			icon = new ImageIcon(image);
			icons.put(osrsItemId, icon);
		}
		return icon;
	}
}
