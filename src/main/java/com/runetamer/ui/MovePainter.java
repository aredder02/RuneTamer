package com.runetamer.ui;

import com.runetamer.model.Move;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;

/**
 * What the animations of moves have in common: where they take place, how far they have come, and the shapes they are made of.
 * Time runs from 0 to 1, and a move reaches its target at {@link #IMPACT}.
 */
abstract class MovePainter
{
	static final double IMPACT = 0.55;
	private static final double GOLDEN_ANGLE = 2.39996;

	final Graphics2D g;
	final double fromX;
	final double fromY;
	final double toX;
	final double toY;
	/** 1 if the target is to the right of the attacker, otherwise -1. */
	final int side;
	/** How far the move has come on its way to the target, from 0 to 1. */
	final double flight;
	/** How far the effect on the target has come, from 0 to 1. */
	final double burst;
	/** The colour of the type of the move, and a lighter and a darker one. */
	final Color color;
	final Color light;
	final Color dark;

	MovePainter(Graphics2D g, Move move, Point2D from, Point2D to, double time)
	{
		this.g = g;
		this.fromX = from.getX();
		this.fromY = from.getY();
		this.toX = to.getX();
		this.toY = to.getY();
		this.side = toX >= fromX ? 1 : -1;
		this.flight = Math.min(1.0, time / IMPACT);
		this.burst = Math.max(0.0, (time - IMPACT) / (1.0 - IMPACT));
		this.color = move.getType().getColor();
		this.light = mix(color, Color.WHITE, 0.55);
		this.dark = mix(color, Color.BLACK, 0.5);
	}

	/** A whip that lashes out from the attacker, with thorns if they have a colour. */
	void whip(Color outer, Color inner, Color thorns)
	{
		double reach = clamp(flight * 1.3 - 0.3) * (1 - burst * 0.6);
		double endX = lerp(fromX, toX + 20 * side, reach);
		double bend = Math.sin(flight * Math.PI) * 95 + 18;
		alpha(1 - burst * burst);
		Path2D whip = new Path2D.Double();
		whip.moveTo(fromX, fromY + 20);
		whip.curveTo(lerp(fromX, endX, 0.35), fromY - bend, lerp(fromX, endX, 0.7), toY - bend, endX, toY);
		stroke(9);
		g.setColor(outer);
		g.draw(whip);
		stroke(5);
		g.setColor(inner);
		g.draw(whip);
		for (int i = 1; i < 8 && thorns != null; i++)
		{
			double t = i / 8.0;
			double x = bezier(fromX, lerp(fromX, endX, 0.35), lerp(fromX, endX, 0.7), endX, t);
			double y = bezier(fromY + 20, fromY - bend, toY - bend, toY, t);
			spike(x, y, i % 2 == 0 ? -70 : 80, 12, 4, thorns);
		}
	}

	/** Jaws that snap shut on the target. */
	void jaws(Color gums)
	{
		double gap = burst > 0 ? 0 : 72 * (1 - clamp(flight * 1.6 - 0.6));
		alpha(Math.min(clamp(flight * 3), 1 - burst));
		for (int direction = -1; direction <= 1; direction += 2)
		{
			double y = toY + direction * (gap + 2);
			g.setColor(gums);
			g.fill(new Arc2D.Double(toX - 62, y - 44 + direction * 22, 124, 88, direction < 0 ? 0 : 180, 180, Arc2D.CHORD));
			for (int i = 0; i < 6; i++)
			{
				double length = i == 1 || i == 4 ? 36 : 22;
				spike(toX - 50 + i * 20, y + direction * 22, direction < 0 ? 90 : -90, length, 8, new Color(250, 240, 230));
			}
		}
	}

	void arrow(double x, double y, int direction, Color color)
	{
		Path2D arrow = new Path2D.Double();
		arrow.moveTo(x, y + 12 * direction);
		arrow.lineTo(x - 8, y);
		arrow.lineTo(x - 3, y);
		arrow.lineTo(x - 3, y - 10 * direction);
		arrow.lineTo(x + 3, y - 10 * direction);
		arrow.lineTo(x + 3, y);
		arrow.lineTo(x + 8, y);
		arrow.closePath();
		g.setColor(color);
		g.fill(arrow);
		g.setColor(new Color(20, 20, 25, 160));
		stroke(1);
		g.draw(arrow);
	}

	/** A cut from one point to another, thickest in its middle. */
	void slash(double x1, double y1, double x2, double y2, double progress, double width, Color color, double opacity)
	{
		if (progress <= 0)
		{
			return;
		}
		double endX = lerp(x1, x2, progress);
		double endY = lerp(y1, y2, progress);
		double length = Math.max(1, Math.hypot(x2 - x1, y2 - y1));
		double normalX = -(y2 - y1) / length * width;
		double normalY = (x2 - x1) / length * width;
		double middleX = (x1 + endX) / 2;
		double middleY = (y1 + endY) / 2;
		Path2D cut = new Path2D.Double();
		cut.moveTo(x1, y1);
		cut.quadTo(middleX + normalX * 2, middleY + normalY * 2, endX, endY);
		cut.quadTo(middleX, middleY, x1, y1);
		alpha(opacity);
		g.setColor(color);
		g.fill(cut);
	}

	/** A burst with eight points, every other one shorter. */
	void star(double x, double y, double radius, Color color, double opacity)
	{
		double[] points = new double[32];
		for (int i = 0; i < 16; i++)
		{
			double size = i % 2 == 1 ? radius * 0.42 : i % 4 == 0 ? radius : radius * 0.72;
			points[2 * i] = x + cos(i * 22.5 - 90) * size;
			points[2 * i + 1] = y + sin(i * 22.5 - 90) * size;
		}
		alpha(opacity);
		g.setColor(color);
		g.fill(polygon(points));
	}

	/** The shape between points, given as pairs of x and y. */
	static Path2D polygon(double... points)
	{
		Path2D polygon = new Path2D.Double();
		polygon.moveTo(points[0], points[1]);
		for (int i = 2; i < points.length; i += 2)
		{
			polygon.lineTo(points[i], points[i + 1]);
		}
		polygon.closePath();
		return polygon;
	}

	void sparks(Color color, int count, double radius)
	{
		if (burst <= 0)
		{
			return;
		}
		alpha(1 - burst);
		g.setColor(color);
		stroke(3);
		for (int i = 0; i < count; i++)
		{
			double angle = 360.0 * i / count + noise(i) * 25;
			double outer = radius * Math.sqrt(burst) * (0.75 + 0.4 * noise(i + 7));
			g.draw(new Line2D.Double(toX + cos(angle) * outer * 0.6, toY + sin(angle) * outer * 0.6,
				toX + cos(angle) * outer, toY + sin(angle) * outer));
		}
	}

	/** Drops that are thrown up and fall down again. */
	void splash(Color color, int count, double radius)
	{
		for (int i = 0; i < count && burst > 0; i++)
		{
			double angle = 190 + 160.0 * i / (count - 1);
			double distance = radius * burst * (0.7 + 0.5 * noise(i));
			drop(toX + cos(angle) * distance, toY + 14 + sin(angle) * distance + 70 * burst * burst, 5 + 5 * noise(i + 4), color, 1 - burst);
		}
	}

	void dust(Color color)
	{
		for (int i = 0; i < 8 && burst > 0; i++)
		{
			glow(toX + (i - 3.5) * 22 * (0.4 + burst), toY + 48 - 14 * burst * noise(i), 14 + 18 * burst, color, 0.55 * (1 - burst));
		}
	}

	void rings(double x, double y, Color color, int count, double radius)
	{
		for (int i = 0; i < count && burst > 0; i++)
		{
			double size = radius * clamp(burst * 1.3 - i * 0.18);
			alpha(1 - burst);
			g.setColor(color);
			stroke(5 - i);
			g.draw(circle(x, y, size, size));
		}
	}

	void glow(double x, double y, double radius, Color color, double opacity)
	{
		if (radius < 1 || opacity <= 0)
		{
			return;
		}
		alpha(opacity);
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) radius, new float[]{0f, 0.45f, 1f}, new Color[]{
			mix(color, Color.WHITE, 0.55), color, new Color(color.getRed(), color.getGreen(), color.getBlue(), 0)}));
		g.fill(circle(x, y, radius, radius));
	}

	void bubble(double x, double y, double radius, double opacity)
	{
		alpha(opacity * 0.6);
		g.setColor(new Color(95, 170, 240));
		g.fill(circle(x, y, radius, radius));
		alpha(opacity);
		stroke(1.6);
		g.setColor(new Color(205, 235, 255));
		g.draw(circle(x, y, radius, radius));
		g.fill(circle(x - radius * 0.35, y - radius * 0.35, radius * 0.22, radius * 0.22));
	}

	void drop(double x, double y, double size, Color color, double opacity)
	{
		if (opacity <= 0)
		{
			return;
		}
		Path2D drop = new Path2D.Double();
		drop.moveTo(x, y - size * 1.5);
		drop.curveTo(x + size * 1.3, y, x + size * 0.8, y + size, x, y + size);
		drop.curveTo(x - size * 0.8, y + size, x - size * 1.3, y, x, y - size * 1.5);
		alpha(opacity);
		g.setColor(color);
		g.fill(drop);
		g.setColor(mix(color, Color.WHITE, 0.6));
		g.fill(circle(x - size * 0.25, y + size * 0.15, size * 0.2, size * 0.3));
	}

	void flame(double x, double y, double size, double opacity)
	{
		drop(x, y, size, new Color(240, 90, 25), opacity);
		drop(x, y + size * 0.3, size * 0.55, new Color(255, 215, 95), opacity);
	}

	void leaf(double x, double y, double angle, double opacity, Color color)
	{
		Path2D leaf = new Path2D.Double();
		leaf.moveTo(-11, 0);
		leaf.quadTo(0, -9, 11, 0);
		leaf.quadTo(0, 9, -11, 0);
		place(leaf, x, y, angle, opacity, color);
	}

	void feather(double x, double y, double angle, double opacity)
	{
		Path2D feather = new Path2D.Double();
		feather.moveTo(-14, 0);
		feather.quadTo(2, -8, 14, 0);
		feather.quadTo(2, 5, -14, 0);
		place(feather, x, y, angle, opacity, new Color(240, 248, 252));
	}

	void rock(double x, double y, double size, double angle)
	{
		Path2D rock = new Path2D.Double();
		for (int i = 0; i < 8; i++)
		{
			double radius = size * (0.82 + 0.25 * noise(i + 50));
			if (i == 0)
			{
				rock.moveTo(cos(0) * radius, 0);
			}
			else
			{
				rock.lineTo(cos(i * 45) * radius, sin(i * 45) * radius);
			}
		}
		rock.closePath();
		AffineTransform at = AffineTransform.getTranslateInstance(x, y);
		at.rotate(Math.toRadians(angle));
		g.setColor(new Color(130, 105, 78));
		g.fill(at.createTransformedShape(rock));
		at.scale(0.55, 0.55);
		at.translate(-size * 0.3, -size * 0.3);
		g.setColor(new Color(172, 145, 112));
		g.fill(at.createTransformedShape(rock));
	}

	void fist(double x, double y, double scale, Color color, Color outline)
	{
		Path2D fist = new Path2D.Double();
		fist.append(new RoundRectangle2D.Double(-24, -20, 40, 42, 16, 16), false);
		for (int i = 0; i < 4; i++)
		{
			fist.append(new RoundRectangle2D.Double(6, -22 + i * 11, 20, 10, 9, 9), false);
		}
		fist.setWindingRule(Path2D.WIND_NON_ZERO);
		AffineTransform at = AffineTransform.getTranslateInstance(x, y);
		at.scale(scale * side, scale);
		g.setColor(color);
		g.fill(at.createTransformedShape(fist));
		g.setColor(outline);
		stroke(1.6);
		for (int i = 0; i < 4; i++)
		{
			g.draw(at.createTransformedShape(new RoundRectangle2D.Double(6, -22 + i * 11, 20, 10, 9, 9)));
		}
	}

	void place(Shape shape, double x, double y, double angle, double opacity, Color color)
	{
		AffineTransform at = AffineTransform.getTranslateInstance(x, y);
		at.rotate(Math.toRadians(angle));
		alpha(opacity);
		g.setColor(color);
		g.fill(at.createTransformedShape(shape));
	}

	/** A triangle that points in the direction of the angle. */
	void spike(double x, double y, double angle, double length, double halfWidth, Color color)
	{
		Path2D spike = new Path2D.Double();
		spike.moveTo(x + cos(angle) * length, y + sin(angle) * length);
		spike.lineTo(x + cos(angle + 90) * halfWidth, y + sin(angle + 90) * halfWidth);
		spike.lineTo(x + cos(angle - 90) * halfWidth, y + sin(angle - 90) * halfWidth);
		spike.closePath();
		g.setColor(color);
		g.fill(spike);
	}

	Path2D bolt(int seed, double reach, double endOffset)
	{
		Path2D bolt = new Path2D.Double();
		bolt.moveTo(fromX + 20 * side, fromY);
		int parts = 10;
		for (int i = 1; i <= parts * reach; i++)
		{
			double t = (double) i / parts;
			double jitter = i == parts ? 0 : (noise(seed + i) - 0.5) * 56;
			bolt.lineTo(lerp(fromX, toX, t), lerp(fromY, toY + endOffset, t) + jitter);
		}
		return bolt;
	}

	void alpha(double opacity)
	{
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) clamp(opacity)));
	}

	void stroke(double width)
	{
		g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
	}

	static Ellipse2D circle(double x, double y, double radiusX, double radiusY)
	{
		return new Ellipse2D.Double(x - radiusX, y - radiusY, 2 * radiusX, 2 * radiusY);
	}

	static Color mix(Color a, Color b, double share)
	{
		return new Color((int) lerp(a.getRed(), b.getRed(), share), (int) lerp(a.getGreen(), b.getGreen(), share), (int) lerp(a.getBlue(), b.getBlue(), share));
	}

	static double bezier(double a, double b, double c, double d, double t)
	{
		double u = 1 - t;
		return u * u * u * a + 3 * u * u * t * b + 3 * u * t * t * c + t * t * t * d;
	}

	static double lerp(double a, double b, double t)
	{
		return a + (b - a) * t;
	}

	static double clamp(double value)
	{
		return Math.max(0.0, Math.min(1.0, value));
	}

	static double cos(double degrees)
	{
		return Math.cos(Math.toRadians(degrees));
	}

	static double sin(double degrees)
	{
		return Math.sin(Math.toRadians(degrees));
	}

	/** A number from 0 to 1 that looks random but is the same in every frame. */
	static double noise(int seed)
	{
		double value = Math.sin(seed * GOLDEN_ANGLE * 5.3 + 1.7) * 4375.85;
		return value - Math.floor(value);
	}
}
