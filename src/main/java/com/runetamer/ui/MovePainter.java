package com.runetamer.ui;

import com.runetamer.model.Move;
import java.awt.*;
import java.awt.geom.*;

/**
 * What the animations of moves have in common: where they take place, how far they have come, and the shapes they are made of.
 * Time runs from 0 to 1, and a move reaches its target at {@link #IMPACT}.
 */
abstract class MovePainter
{
	static final double IMPACT = 0.55;
	private static final double GOLDEN_ANGLE = 2.39996;

	/** The picture that the move is drawn on, and a turned view of it while something turned is drawn. */
	final Graphics2D canvas;
	Graphics2D g;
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
	/** Both of these together. */
	final double elapsed;
	/** The colour of the type of the move, and a lighter and a darker one. */
	final Color color;
	final Color light;
	final Color dark;

	MovePainter(Graphics2D g, Move move, Point2D from, Point2D to, double time)
	{
		this.canvas = g;
		this.g = g;
		this.fromX = from.getX();
		this.fromY = from.getY();
		this.toX = to.getX();
		this.toY = to.getY();
		this.side = toX >= fromX ? 1 : -1;
		this.flight = Math.min(1.0, time / IMPACT);
		this.burst = Math.max(0.0, (time - IMPACT) / (1.0 - IMPACT));
		this.elapsed = flight + burst;
		this.color = move.getType().getColor();
		this.light = mix(color, Color.WHITE, 0.55);
		this.dark = mix(color, Color.BLACK, 0.5);
	}

	/** A whip that lashes out from the attacker. */
	void whip()
	{
		double reach = clamp(flight * 1.3 - 0.3) * (1 - burst * 0.6);
		double endX = lerp(fromX, toX + 20 * side, reach);
		double bend = Math.sin(flight * Math.PI) * 95 + 18;
		alpha(1 - burst * burst);
		Path2D whip = path("C", fromX, fromY + 20, lerp(fromX, endX, 0.35), fromY - bend, lerp(fromX, endX, 0.7), toY - bend, endX, toY);
		draw(dark, 9, whip);
		draw(color, 5, whip);
	}

	/** Jaws that snap shut on the target. */
	void jaws()
	{
		double gap = burst > 0 ? 0 : 72 * (1 - clamp(flight * 1.6 - 0.6));
		alpha(Math.min(clamp(flight * 3), 1 - burst));
		for (int direction = -1; direction <= 1; direction += 2)
		{
			double y = toY + direction * (gap + 2);
			fill(dark, new Arc2D.Double(toX - 62, y - 44 + direction * 22, 124, 88, direction < 0 ? 0 : 180, 180, Arc2D.CHORD));
			for (int i = 0; i < 6; i++)
			{
				double length = i == 1 || i == 4 ? 36 : 22;
				spike(toX - 50 + i * 20, y + direction * 22, direction < 0 ? 90 : -90, length, 8, new Color(250, 240, 230));
			}
		}
	}

	void skull(double x, double y, double size, Color bone, Color eyes, double opacity)
	{
		fill(bone, opacity, circle(x, y - 6 * size, 22 * size, 20 * size));
		g.fill(rect(x - 12 * size, y + 6 * size, 24 * size, 15 * size));
		for (int i = -1; i <= 1; i++)
		{
			draw(new Color(30, 10, 45), 2, line(x + i * 7 * size, y + 12 * size, x + i * 7 * size, y + 21 * size));
		}
		for (int i = -9; i <= 9; i += 18)
		{
			fill(new Color(30, 10, 45), circle(x + i * size, y - 5 * size, 6 * size, 6 * size));
			fill(eyes, circle(x + i * size, y - 5 * size, 2.4 * size, 2.4 * size));
		}
	}

	/** Rocks that are thrown up around the target and fall down again. */
	void rubble(int count, double radius, double size)
	{
		for (int i = 0; i < count && burst > 0; i++)
		{
			double angle = 200.0 + 140 * i / (count - 1);
			double distance = radius * burst * (0.7 + 0.5 * noise(i));
			alpha(1 - burst);
			rock(toX + cos(angle) * distance, toY + 40 + sin(angle) * distance + 80 * burst * burst, size * (0.5 + noise(i + 3)), burst * 400 + angle);
		}
	}

	void arrow(double x, double y, int direction, Color color)
	{
		Path2D arrow = path("LLLLLLZ", x, y + 12 * direction, x - 8, y, x - 3, y, x - 3, y - 10 * direction, x + 3, y - 10 * direction,
			x + 3, y, x + 8, y);
		fill(color, arrow);
		draw(new Color(20, 20, 25, 160), 1, arrow);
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
		Path2D cut = path("QQ", x1, y1, middleX + normalX * 2, middleY + normalY * 2, endX, endY, middleX, middleY, x1, y1);
		fill(color, opacity, cut);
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
		fill(color, opacity, polygon(points));
	}

	/** The shape between points, given as pairs of x and y. */
	static Path2D polygon(double... points)
	{
		Path2D polygon = path("", points[0], points[1]);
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
			g.draw(line(toX + cos(angle) * outer * 0.6, toY + sin(angle) * outer * 0.6,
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
			draw(color, 5 - i, 1 - burst, circle(x, y, size, size));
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
		fill(new Color(95, 170, 240), opacity * 0.6, circle(x, y, radius, radius));
		draw(new Color(205, 235, 255), 1.6, opacity, circle(x, y, radius, radius));
		g.fill(circle(x - radius * 0.35, y - radius * 0.35, radius * 0.22, radius * 0.22));
	}

	void drop(double x, double y, double size, Color color, double opacity)
	{
		if (opacity <= 0)
		{
			return;
		}
		Path2D drop = path("CC", x, y - size * 1.5, x + size * 1.3, y, x + size * 0.8, y + size, x, y + size,
			x - size * 0.8, y + size, x - size * 1.3, y, x, y - size * 1.5);
		fill(color, opacity, drop);
		fill(mix(color, Color.WHITE, 0.6), circle(x - size * 0.25, y + size * 0.15, size * 0.2, size * 0.3));
	}

	void flame(double x, double y, double size, double opacity)
	{
		drop(x, y, size, new Color(240, 90, 25), opacity);
		drop(x, y + size * 0.3, size * 0.55, new Color(255, 215, 95), opacity);
	}

	void leaf(double x, double y, double angle, double opacity, Color color)
	{
		Path2D leaf = path("QQ", -11, 0, 0, -9, 11, 0, 0, 9, -11, 0);
		place(leaf, x, y, angle, opacity, color);
	}

	void feather(double x, double y, double angle, double opacity)
	{
		Path2D feather = path("QQ", -14, 0, 2, -8, 14, 0, 2, 5, -14, 0);
		place(feather, x, y, angle, opacity, new Color(240, 248, 252));
	}

	void rock(double x, double y, double size, double angle)
	{
		Path2D rock = new Path2D.Double();
		for (int i = 0; i < 8; i++)
		{
			double radius = size * (0.82 + 0.25 * noise(i + 50));
			extend(rock, cos(i * 45) * radius, sin(i * 45) * radius);
		}
		rock.closePath();
		AffineTransform at = AffineTransform.getTranslateInstance(x, y);
		at.rotate(Math.toRadians(angle));
		fill(new Color(130, 105, 78), at.createTransformedShape(rock));
		at.scale(0.55, 0.55);
		at.translate(-size * 0.3, -size * 0.3);
		fill(new Color(172, 145, 112), at.createTransformedShape(rock));
	}

	void fist(double x, double y, double scale, Color color, Color outline)
	{
		Path2D fist = new Path2D.Double();
		fist.append(round(-24, -20, 40, 42, 16), false);
		for (int i = 0; i < 4; i++)
		{
			fist.append(round(6, -22 + i * 11, 20, 10, 9), false);
		}
		fist.setWindingRule(Path2D.WIND_NON_ZERO);
		AffineTransform at = AffineTransform.getTranslateInstance(x, y);
		at.scale(scale * side, scale);
		fill(color, at.createTransformedShape(fist));
		g.setColor(outline);
		stroke(1.6);
		for (int i = 0; i < 4; i++)
		{
			g.draw(at.createTransformedShape(round(6, -22 + i * 11, 20, 10, 9)));
		}
	}

	void place(Shape shape, double x, double y, double angle, double opacity, Color color)
	{
		AffineTransform at = AffineTransform.getTranslateInstance(x, y);
		at.rotate(Math.toRadians(angle));
		fill(color, opacity, at.createTransformedShape(shape));
	}

	/** A triangle that points in the direction of the angle. */
	void spike(double x, double y, double angle, double length, double halfWidth, Color color)
	{
		Path2D spike = path("LLZ", x + cos(angle) * length, y + sin(angle) * length,
			x + cos(angle + 90) * halfWidth, y + sin(angle + 90) * halfWidth, x + cos(angle - 90) * halfWidth, y + sin(angle - 90) * halfWidth);
		fill(color, spike);
	}

	Path2D bolt(int seed, double reach, double endOffset)
	{
		Path2D bolt = path("", fromX + 20 * side, fromY);
		int parts = 10;
		for (int i = 1; i <= parts * reach; i++)
		{
			double t = (double) i / parts;
			double jitter = i == parts ? 0 : (noise(seed + i) - 0.5) * 56;
			bolt.lineTo(wayX(t), lerp(fromY, toY + endOffset, t) + jitter);
		}
		return bolt;
	}

	/** Draws around a point that is turned towards the target, until {@link #g} is the canvas again. */
	void at(double x, double y, double angle, double opacity)
	{
		g = (Graphics2D) canvas.create();
		g.translate(x, y);
		g.scale(side, 1);
		g.rotate(Math.toRadians(angle));
		alpha(opacity);
	}

	void fill(Color color, Shape shape)
	{
		g.setColor(color);
		g.fill(shape);
	}

	void fill(Color color, double opacity, Shape shape)
	{
		alpha(opacity);
		fill(color, shape);
	}

	void draw(Color color, Shape shape)
	{
		g.setColor(color);
		g.draw(shape);
	}

	void draw(Color color, double width, Shape shape)
	{
		stroke(width);
		draw(color, shape);
	}

	void draw(Color color, double width, double opacity, Shape shape)
	{
		alpha(opacity);
		draw(color, width, shape);
	}

	/** The path along points, given as pairs of x and y: L is a line, Q a bend with one control point, C one with two, Z the way back. */
	static Path2D path(String steps, double... p)
	{
		Path2D path = new Path2D.Double();
		path.moveTo(p[0], p[1]);
		int i = 2;
		for (char step : steps.toCharArray())
		{
			switch (step)
			{
				case 'L':
					path.lineTo(p[i++], p[i++]);
					break;
				case 'Q':
					path.quadTo(p[i++], p[i++], p[i++], p[i++]);
					break;
				case 'C':
					path.curveTo(p[i++], p[i++], p[i++], p[i++], p[i++], p[i++]);
					break;
				default:
					path.closePath();
					break;
			}
		}
		return path;
	}

	/** Adds a point to a path, or starts it there. */
	static void extend(Path2D path, double x, double y)
	{
		if (path.getCurrentPoint() == null)
		{
			path.moveTo(x, y);
		}
		else
		{
			path.lineTo(x, y);
		}
	}

	static Shape line(double x1, double y1, double x2, double y2)
	{
		return new Line2D.Double(x1, y1, x2, y2);
	}

	static Shape rect(double x, double y, double width, double height)
	{
		return new Rectangle2D.Double(x, y, width, height);
	}

	static Shape round(double x, double y, double width, double height, double arc)
	{
		return new RoundRectangle2D.Double(x, y, width, height, arc, arc);
	}

	static Shape arc(double x, double y, double width, double height, double start, double extent)
	{
		return new Arc2D.Double(x, y, width, height, start, extent, Arc2D.OPEN);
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

	/** The place on the way from the attacker to the target. */
	double wayX(double progress)
	{
		return lerp(fromX, toX, progress);
	}

	double wayY(double progress)
	{
		return lerp(fromY, toY, progress);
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
