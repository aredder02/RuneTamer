package com.runetamer.ui;

import com.runetamer.battle.BallThrow;
import com.runetamer.model.BallTier;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

/**
 * Draws a ball that is thrown at a monster: it flies, pulls the monster in, shakes, and either holds it or bursts open.
 */
public final class BallPainter implements BattleAnimation.Painter
{
	static final int RADIUS = 15;
	/** How far below the middle of its target the ball lies on the ground. */
	static final int GROUND = 34;

	private static final int FLIGHT_MS = 600;
	private static final int PULL_MS = 400;
	private static final int DROP_MS = 350;
	private static final int SHAKE_MS = 600;
	private static final int CAUGHT_MS = 950;
	private static final int BREAK_MS = 450;
	private static final int STARS = 9;
	private static final Color OUTLINE = new Color(25, 25, 28);
	private static final Color RUNE = new Color(255, 236, 170);

	private final BallThrow ballThrow;
	private final Point from;
	private final Point to;
	private final BattleSprite target;
	private final int groundedMs;
	private final int decidedMs;
	private final int totalMs;

	BallPainter(BallThrow ballThrow, Point from, Point to, BattleSprite target)
	{
		this.ballThrow = ballThrow;
		this.from = from;
		this.to = to;
		this.target = target;
		groundedMs = FLIGHT_MS + PULL_MS + DROP_MS;
		decidedMs = groundedMs + ballThrow.getShakes() * SHAKE_MS;
		totalMs = decidedMs + (ballThrow.isCaught() ? CAUGHT_MS : BREAK_MS);
	}

	/** The length of the animation at normal speed. */
	int getTotalMs()
	{
		return totalMs;
	}

	/** When the ball opens, as the time of the animation from 0 to 1. */
	double getOpenTime()
	{
		return (double) FLIGHT_MS / totalMs;
	}

	/** When a shake starts. */
	double getShakeTime(int shake)
	{
		return (double) (groundedMs + shake * SHAKE_MS) / totalMs;
	}

	/** When it turns out whether the monster stays in the ball. */
	double getDecidedTime()
	{
		return (double) decidedMs / totalMs;
	}

	@Override
	public void paint(Graphics2D g, double time)
	{
		double ms = time * totalMs;
		double groundY = to.y + GROUND;
		if (ms < FLIGHT_MS)
		{
			double t = ms / FLIGHT_MS;
			double x = from.x + (to.x - from.x) * t;
			double y = from.y + (to.y - from.y) * t - Math.sin(Math.PI * t) * 95;
			paintBall(g, ballThrow.getBall(), x, y, RADIUS, t * 720, 0);
			return;
		}
		if (ms < FLIGHT_MS + PULL_MS)
		{
			double t = (ms - FLIGHT_MS) / PULL_MS;
			glow(g, to.x, to.y, 58 * (1 - t * 0.4), 0.8 * (1 - t));
			target.setShrink(t);
			paintBall(g, ballThrow.getBall(), to.x, to.y, RADIUS, 0, Math.sin(Math.PI * t));
			return;
		}
		if (ms < decidedMs || ballThrow.isCaught())
		{
			target.setShrink(1.0);
		}
		if (ms < groundedMs)
		{
			// Falls and bounces once
			double t = (ms - FLIGHT_MS - PULL_MS) / DROP_MS;
			double height = t < 0.6 ? 1 - Math.pow(t / 0.6, 2) : 0.22 * Math.sin(Math.PI * (t - 0.6) / 0.4);
			paintBall(g, ballThrow.getBall(), to.x, groundY - height * GROUND, RADIUS, 0, 0);
			return;
		}
		if (ms < decidedMs)
		{
			double t = (ms - groundedMs) % SHAKE_MS / SHAKE_MS;
			double swing = t < 0.65 ? Math.sin(2 * Math.PI * t / 0.65) : 0;
			paintBall(g, ballThrow.getBall(), to.x + swing * 6, groundY, RADIUS, swing * 24, 0);
			return;
		}
		if (ballThrow.isCaught())
		{
			double t = (ms - decidedMs) / CAUGHT_MS;
			paintBall(g, ballThrow.getBall(), to.x, groundY, RADIUS, 0, 0);
			glow(g, to.x, groundY, 40, 0.6 * Math.max(0, 1 - t * 2));
			stars(g, to.x, groundY - 8, t);
			return;
		}
		double t = (ms - decidedMs) / BREAK_MS;
		target.setShrink(1 - Math.min(1, t * 1.4));
		glow(g, to.x, groundY - 10, 30 + 60 * t, 0.9 * (1 - t));
		shards(g, to.x, groundY, t);
	}

	private void stars(Graphics2D g, double x, double y, double t)
	{
		g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0, 1 - t)));
		g.setColor(new Color(255, 215, 90));
		for (int i = 0; i < STARS; i++)
		{
			double angle = Math.PI * (0.05 + 0.9 * i / (STARS - 1));
			double distance = 22 + 48 * Math.sqrt(t);
			star(g, x + Math.cos(angle) * distance, y - Math.sin(angle) * distance + 26 * t * t, i % 2 == 0 ? 7 : 5, t * 160 + i * 40);
		}
		g.setComposite(AlphaComposite.SrcOver);
	}

	private static void star(Graphics2D g, double x, double y, double size, double degrees)
	{
		int[] xs = new int[8];
		int[] ys = new int[8];
		for (int i = 0; i < 8; i++)
		{
			double radius = i % 2 == 0 ? size : size * 0.4;
			double angle = Math.toRadians(degrees + i * 45);
			xs[i] = (int) Math.round(x + Math.cos(angle) * radius);
			ys[i] = (int) Math.round(y + Math.sin(angle) * radius);
		}
		g.fillPolygon(xs, ys, 8);
	}

	private void shards(Graphics2D g, double x, double y, double t)
	{
		g.setComposite(AlphaComposite.SrcOver.derive((float) (1 - t)));
		for (int i = 0; i < 8; i++)
		{
			double angle = Math.toRadians(200 + i * 20);
			double distance = 12 + 62 * t;
			g.setColor(i % 2 == 0 ? getColor(ballThrow.getBall()) : RUNE);
			g.fill(new Ellipse2D.Double(x + Math.cos(angle) * distance - 4, y + Math.sin(angle) * distance + 40 * t * t - 4, 8, 8));
		}
		g.setComposite(AlphaComposite.SrcOver);
	}

	private static void glow(Graphics2D g, double x, double y, double radius, double strength)
	{
		if (strength <= 0)
		{
			return;
		}
		g.setPaint(new RadialGradientPaint((float) x, (float) y, (float) radius, new float[]{0f, 1f},
			new Color[]{new Color(255, 250, 225, (int) (255 * strength)), new Color(255, 250, 225, 0)}));
		g.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
	}

	/**
	 * Draws a ball. How far it is open runs from 0 to 1.
	 */
	public static void paintBall(Graphics2D g, BallTier tier, double x, double y, double radius, double degrees, double open)
	{
		AffineTransform original = g.getTransform();
		g.translate(x, y);
		g.rotate(Math.toRadians(degrees));
		double size = radius * 2;
		g.setStroke(new BasicStroke((float) (radius * 0.11)));
		Color metal = getColor(tier);
		g.setColor(metal.darker());
		g.fill(new Arc2D.Double(-radius, -radius, size, size, 180, 180, Arc2D.CHORD));
		AffineTransform upright = g.getTransform();
		g.rotate(-0.9 * open, -radius, 0);
		g.setColor(metal);
		g.fill(new Arc2D.Double(-radius, -radius, size, size, 0, 180, Arc2D.CHORD));
		g.setColor(new Color(255, 255, 255, 90));
		g.fill(new Ellipse2D.Double(-radius * 0.55, -radius * 0.72, radius * 0.55, radius * 0.36));
		g.setColor(OUTLINE);
		g.draw(new Arc2D.Double(-radius, -radius, size, size, 0, 180, Arc2D.OPEN));
		g.setTransform(upright);
		g.setColor(OUTLINE);
		g.draw(new Arc2D.Double(-radius, -radius, size, size, 180, 180, Arc2D.OPEN));
		if (open > 0)
		{
			g.draw(new Line2D.Double(-radius, 0, radius, 0));
		}
		g.setColor(RUNE);
		g.setStroke(new BasicStroke((float) (radius * 0.15), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(createRune(radius * 0.5));
		g.setTransform(original);
	}

	/** The sign that is carved into every RuneBall: a diamond with a line through it. */
	private static Path2D createRune(double height)
	{
		Path2D rune = new Path2D.Double();
		rune.moveTo(0, -height);
		rune.lineTo(height * 0.7, 0);
		rune.lineTo(0, height);
		rune.lineTo(-height * 0.7, 0);
		rune.closePath();
		rune.moveTo(0, -height);
		rune.lineTo(0, height);
		return rune;
	}

	private static Color getColor(BallTier tier)
	{
		switch (tier)
		{
			case BRONZE:
				return new Color(150, 96, 48);
			case IRON:
				return new Color(118, 112, 108);
			case SILVER:
				return new Color(188, 196, 205);
			case STEEL:
				return new Color(150, 150, 155);
			case GOLD:
				return new Color(222, 178, 40);
			case MITHRIL:
				return new Color(74, 80, 150);
			case ADAMANTITE:
				return new Color(70, 118, 82);
			case CUPRONICKEL:
				return new Color(176, 128, 104);
			case RUNITE:
				return new Color(70, 142, 168);
			case SLAYER:
				return new Color(120, 28, 34);
			case GILDED:
				return new Color(250, 208, 70);
			default:
				return new Color(222, 206, 160);
		}
	}
}
