package com.runetamer.service;

import java.awt.Color;
import java.awt.image.BufferedImage;

/**
 * Repaints the main colour of a sprite, keeping its shading and every other colour (eyes, weapons, armour) as is.
 */
final class ShinyRecolor
{
	private static final int HUE_BINS = 24;
	private static final float BIN_DEGREES = 360f / HUE_BINS;
	/** Pixels below this saturation count as grey. */
	private static final float GREY_SATURATION = 0.2f;
	/** Sprites with a smaller share of coloured pixels are repainted by their grey parts. */
	private static final double MIN_COLORED_SHARE = 0.35;
	/** Hues up to this far from the main one are fully repainted, and then fade out. */
	private static final float FULL_HUE_RANGE = 35f;
	private static final float HUE_FADE = 20f;

	private final BufferedImage src;
	private boolean grey;
	private float mainHue;
	private float mainSaturation;
	private float mainBrightness;

	private ShinyRecolor(BufferedImage src)
	{
		this.src = src;
		analyze();
	}

	static BufferedImage recolor(BufferedImage src, Color target)
	{
		return new ShinyRecolor(src).paint(target);
	}

	private void analyze()
	{
		double[] bins = new double[HUE_BINS];
		int pixels = 0;
		int colored = 0;
		float[] hsb = new float[3];
		for (int y = 0; y < src.getHeight(); y++)
		{
			for (int x = 0; x < src.getWidth(); x++)
			{
				if (!read(x, y, hsb))
				{
					continue;
				}
				pixels++;
				if (hsb[1] >= GREY_SATURATION)
				{
					colored++;
					bins[(int) (hsb[0] * HUE_BINS) % HUE_BINS] += hsb[1] * (0.3 + hsb[2]);
				}
			}
		}
		grey = colored < pixels * MIN_COLORED_SHARE;

		int best = 0;
		double bestWeight = -1;
		for (int i = 0; i < HUE_BINS; i++)
		{
			double weight = bins[Math.floorMod(i - 1, HUE_BINS)] + 2 * bins[i] + bins[(i + 1) % HUE_BINS];
			if (weight > bestWeight)
			{
				bestWeight = weight;
				best = i;
			}
		}
		mainHue = (best + 0.5f) * BIN_DEGREES;

		double saturation = 0;
		double brightness = 0;
		double total = 0;
		for (int y = 0; y < src.getHeight(); y++)
		{
			for (int x = 0; x < src.getWidth(); x++)
			{
				if (read(x, y, hsb))
				{
					double share = getShare(hsb);
					saturation += share * hsb[1];
					brightness += share * hsb[2];
					total += share;
				}
			}
		}
		mainSaturation = total == 0 ? 1f : (float) (saturation / total);
		mainBrightness = total == 0 ? 1f : (float) (brightness / total);
	}

	/**
	 * Reads a pixel as hue, saturation and brightness. Returns false if it is fully transparent.
	 */
	private boolean read(int x, int y, float[] hsb)
	{
		int argb = src.getRGB(x, y);
		Color.RGBtoHSB((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, hsb);
		return (argb >>> 24) != 0;
	}

	/**
	 * How much of a pixel belongs to the main colour, from 0 to 1.
	 */
	private float getShare(float[] hsb)
	{
		if (grey)
		{
			return clamp(1f - (hsb[1] - GREY_SATURATION) / 0.15f, 0f, 1f);
		}
		float distance = Math.abs(hsb[0] * 360f - mainHue);
		distance = Math.min(distance, 360f - distance);
		return clamp((hsb[1] - 0.08f) / 0.12f, 0f, 1f) * clamp(1f - (distance - FULL_HUE_RANGE) / HUE_FADE, 0f, 1f);
	}

	private BufferedImage paint(Color target)
	{
		float[] to = Color.RGBtoHSB(target.getRed(), target.getGreen(), target.getBlue(), null);
		float brightnessScale = clamp(to[2] / Math.max(0.05f, mainBrightness), 0.5f, 1.7f);
		BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
		float[] hsb = new float[3];
		for (int y = 0; y < src.getHeight(); y++)
		{
			for (int x = 0; x < src.getWidth(); x++)
			{
				if (!read(x, y, hsb))
				{
					continue;
				}
				int argb = src.getRGB(x, y);
				float saturation = to[1] * (grey ? 1f : clamp(hsb[1] / Math.max(0.05f, mainSaturation), 0.6f, 1.25f));
				int painted = Color.HSBtoRGB(to[0], Math.min(1f, saturation), Math.min(1f, hsb[2] * brightnessScale));
				out.setRGB(x, y, (argb & 0xFF000000) | blend(argb, painted, getShare(hsb)));
			}
		}
		return out;
	}

	private static int blend(int from, int to, float share)
	{
		int result = 0;
		for (int shift = 0; shift <= 16; shift += 8)
		{
			int a = (from >> shift) & 0xFF;
			int b = (to >> shift) & 0xFF;
			result |= Math.round(a + (b - a) * share) << shift;
		}
		return result;
	}

	private static float clamp(float value, float min, float max)
	{
		return Math.max(min, Math.min(max, value));
	}
}
