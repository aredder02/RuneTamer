package com.runetamer.ui;

import com.runetamer.data.ItemIcons;
import com.runetamer.model.Loot;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Draws the drops of a monster: they pop out of it, bounce, and lie in a row with their names until they fade.
 */
final class LootPainter implements BattleAnimation.Painter
{
	/** The length of the animation at normal speed. */
	static final int TOTAL_MS = 2600;

	private static final int FLIGHT_MS = 480;
	private static final int BOUNCE_MS = 200;
	private static final int DELAY_MS = 120;
	private static final int FADE_MS = 450;
	private static final int ICON_WIDTH = 36;
	private static final int ICON_HEIGHT = 32;
	private static final int MIN_SLOT_WIDTH = 64;
	private static final int EDGE = 8;
	private static final Font FONT = new Font(Font.SANS_SERIF, Font.BOLD, 11);
	private static final Color LABEL_BACKGROUND = new Color(15, 15, 18, 205);
	private static final Color GOLD = new Color(235, 185, 65);

	private final List<Loot> loot;
	private final List<BufferedImage> images = new ArrayList<>();
	private final Point from;
	private final int width;

	/**
	 * The drops come from the given point and stay within the given width.
	 */
	LootPainter(List<Loot> loot, ItemImages itemImages, Point from, int width)
	{
		this.loot = loot;
		this.from = from;
		this.width = width;
		for (Loot drop : loot)
		{
			int itemId = ItemIcons.getItemId(drop.getItemId());
			images.add(itemId < 0 ? null : itemImages.get(itemId, drop.getAmount()));
		}
	}

	@Override
	public void paint(Graphics2D g, double time)
	{
		double ms = time * TOTAL_MS;
		g.setFont(FONT);
		FontMetrics metrics = g.getFontMetrics();
		int[] slots = new int[loot.size()];
		int total = 0;
		for (int i = 0; i < slots.length; i++)
		{
			slots[i] = Math.max(MIN_SLOT_WIDTH, metrics.stringWidth(loot.get(i).getName()) + 18);
			total += slots[i];
		}
		double x = Math.max(EDGE, Math.min(width - EDGE - total, from.x - total / 2.0));
		double fade = Math.max(0, Math.min(1, (TOTAL_MS - ms) / FADE_MS));
		for (int i = 0; i < slots.length; i++)
		{
			double slotX = x + slots[i] / 2.0;
			x += slots[i];
			double age = ms - i * DELAY_MS;
			if (age >= 0)
			{
				paintDrop(g, metrics, i, slotX, age, fade);
			}
		}
	}

	private void paintDrop(Graphics2D g, FontMetrics metrics, int index, double slotX, double age, double fade)
	{
		double groundY = from.y + 26;
		double flight = Math.min(1, age / FLIGHT_MS);
		double x = from.x + (slotX - from.x) * flight;
		double y = from.y + (groundY - from.y) * flight - Math.sin(Math.PI * flight) * 74;
		double landed = age - FLIGHT_MS;
		if (landed > 0 && landed < BOUNCE_MS)
		{
			y -= Math.sin(Math.PI * landed / BOUNCE_MS) * 10;
		}

		g.setComposite(AlphaComposite.SrcOver.derive((float) fade));
		BufferedImage image = images.get(index);
		if (image != null)
		{
			g.drawImage(image, (int) (x - ICON_WIDTH / 2.0), (int) (y - ICON_HEIGHT / 2.0), null);
		}
		else
		{
			g.setColor(GOLD);
			g.fillOval((int) x - 8, (int) y - 8, 16, 16);
		}
		if (landed > 0)
		{
			Loot drop = loot.get(index);
			int textWidth = metrics.stringWidth(drop.getName());
			g.setComposite(AlphaComposite.SrcOver.derive((float) (fade * Math.min(1, landed / BOUNCE_MS))));
			g.setColor(LABEL_BACKGROUND);
			g.fillRoundRect((int) slotX - textWidth / 2 - 6, (int) groundY + 19, textWidth + 12, 17, 8, 8);
			g.setColor(Loot.COINS.equals(drop.getItemId()) ? GOLD : Color.WHITE);
			g.drawString(drop.getName(), (int) slotX - textWidth / 2, (int) groundY + 19 + metrics.getAscent() + 1);
		}
	}
}
