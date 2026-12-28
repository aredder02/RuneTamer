package com.runetamer.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;

/**
 * Draws a line around the shape of a sprite.
 */
final class SpriteOutline
{
	/** How far the outline reaches beyond the sprite, on every side of the image. */
	static final int WIDTH = 2;
	private static final int SOLID_ALPHA = 100;

	private SpriteOutline()
	{
	}

	/**
	 * An image of only the outline, which goes behind the sprite and is larger than it by WIDTH on every side.
	 */
	static BufferedImage create(Icon sprite, Color color)
	{
		int width = sprite.getIconWidth() + 2 * WIDTH;
		int height = sprite.getIconHeight() + 2 * WIDTH;
		BufferedImage shape = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = shape.createGraphics();
		sprite.paintIcon(null, g, WIDTH, WIDTH);
		g.dispose();

		BufferedImage outline = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < height; y++)
		{
			for (int x = 0; x < width; x++)
			{
				if (isNearShape(shape, x, y))
				{
					outline.setRGB(x, y, color.getRGB());
				}
			}
		}
		return outline;
	}

	private static boolean isNearShape(BufferedImage shape, int x, int y)
	{
		for (int dy = -WIDTH; dy <= WIDTH; dy++)
		{
			for (int dx = -WIDTH; dx <= WIDTH; dx++)
			{
				int px = x + dx;
				int py = y + dy;
				if (dx * dx + dy * dy <= WIDTH * WIDTH + 1 && px >= 0 && py >= 0 && px < shape.getWidth() && py < shape.getHeight()
					&& shape.getRGB(px, py) >>> 24 > SOLID_ALPHA)
				{
					return true;
				}
			}
		}
		return false;
	}
}
