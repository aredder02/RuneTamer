package com.runetamer.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * Draws what makes radiant monsters stand out: twinkling stars, a glow and a shimmering frame.
 */
final class Radiance
{
	static final Color GOLD = new Color(255, 215, 110);
	private static final Color[] COLORS = {new Color(255, 250, 225), GOLD, new Color(255, 150, 225), new Color(150, 225, 255), new Color(200, 170, 255)};
	private static final float[] FRAME_STOPS = {0f, 0.25f, 0.5f, 0.75f, 1f};
	private static final Color[] FRAME_COLORS = {GOLD, new Color(255, 135, 215), new Color(255, 250, 225), new Color(120, 205, 255), GOLD};
	private static final double FRAME_SECONDS = 3.5;

	private Radiance()
	{
	}

	/**
	 * The time for animations, in seconds.
	 */
	static double now()
	{
		return System.nanoTime() / 1_000_000_000.0;
	}

	/**
	 * Draws stars that appear, turn and vanish at changing places in an area.
	 */
	static void paintSparkles(Graphics2D graphics, Rectangle2D area, double seconds, int count, double size)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		for (int i = 0; i < count; i++)
		{
			double period = 0.9 + 0.8 * random(i, 1);
			double age = seconds / period + random(i, 2);
			long round = (long) Math.floor(age);
			double life = Math.sin(Math.PI * (age - round));
			int seed = (int) (round * 31 + i);
			double x = area.getX() + area.getWidth() * random(seed, 3);
			double y = area.getY() + area.getHeight() * random(seed, 4);
			paintStar(g, x, y, size * (0.5 + 0.5 * random(seed, 5)) * life, (age - round) * 0.8, COLORS[Math.floorMod(seed, COLORS.length)], (float) life);
		}
		g.dispose();
	}

	/**
	 * Draws a ring of stars that flies outwards, at a time from 0 to 1.
	 */
	static void paintBurst(Graphics2D g, double x, double y, double radius, double time)
	{
		double eased = 1 - Math.pow(1 - time, 3);
		float alpha = (float) Math.max(0, 1 - time * time);
		int stars = 16;
		for (int i = 0; i < stars; i++)
		{
			double angle = 2 * Math.PI * i / stars + time;
			double distance = radius * eased * (0.7 + 0.3 * random(i, 6));
			paintStar(g, x + Math.cos(angle) * distance, y + Math.sin(angle) * distance, 9 * (1 - time * 0.6), time * 3, COLORS[i % COLORS.length], alpha);
		}
	}

	private static void paintStar(Graphics2D g, double x, double y, double size, double turn, Color color, float alpha)
	{
		if (size < 0.5)
		{
			return;
		}
		Path2D star = new Path2D.Double();
		for (int i = 0; i < 8; i++)
		{
			double distance = i % 2 == 0 ? size : size * 0.24;
			double angle = Math.PI * i / 4 + turn;
			double px = x + Math.cos(angle) * distance;
			double py = y + Math.sin(angle) * distance;
			if (i == 0)
			{
				star.moveTo(px, py);
			}
			else
			{
				star.lineTo(px, py);
			}
		}
		star.closePath();
		Composite original = g.getComposite();
		float shown = alpha * (original instanceof AlphaComposite ? ((AlphaComposite) original).getAlpha() : 1f);
		g.setComposite(AlphaComposite.SrcOver.derive(Math.max(0f, Math.min(1f, shown))));
		g.setColor(color);
		g.fill(star);
		g.setComposite(original);
	}

	/**
	 * Draws a soft light that slowly pulses, to go behind a sprite.
	 */
	static void paintGlow(Graphics2D graphics, double x, double y, double radius, double seconds)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		double pulse = 0.85 + 0.15 * Math.sin(seconds * 2.4);
		float reach = (float) (radius * pulse);
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), reach, new float[]{0f, 0.55f, 1f},
			new Color[]{new Color(255, 235, 170, 150), new Color(255, 170, 225, 70), new Color(150, 200, 255, 0)}));
		g.fill(new Ellipse2D.Double(x - reach, y - reach, 2 * reach, 2 * reach));
		g.dispose();
	}

	/**
	 * Draws a frame along the edges of an area, whose colors run around it.
	 */
	static void paintFrame(Graphics2D graphics, int width, int height, int thickness, double seconds)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		float length = Math.max(60, (width + height) * 0.7f);
		float shift = (float) (seconds / FRAME_SECONDS % 1.0 * length);
		g.setPaint(new LinearGradientPaint(shift, shift, shift + length * 0.7f, shift + length * 0.7f, FRAME_STOPS, FRAME_COLORS,
			MultipleGradientPaint.CycleMethod.REPEAT));
		g.fillRect(0, 0, width, thickness);
		g.fillRect(0, height - thickness, width, thickness);
		g.fillRect(0, thickness, thickness, height - 2 * thickness);
		g.fillRect(width - thickness, thickness, thickness, height - 2 * thickness);
		g.dispose();
	}

	/**
	 * A number from 0 to 1 that is always the same for the same arguments.
	 */
	private static double random(int seed, int salt)
	{
		int hash = seed * 0x9E3779B1 + salt * 0x85EBCA6B;
		hash ^= hash >>> 15;
		hash *= 0x2C1B3C6D;
		hash ^= hash >>> 13;
		return (hash & 0xFFFFFF) / (double) 0x1000000;
	}
}
