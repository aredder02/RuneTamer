package com.runetamer.ui;

import com.runetamer.data.TsvResource;
import com.runetamer.model.BossFrame;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Draws the frame around a boss: an ornament in every corner and a pattern along the edges, in the boss's own colours.
 * The drawings are lists of layers separated by |. A layer starts with how to draw it (m = main colour, a = accent,
 * d = dark, s and t = lines in the main and accent colour, with their width) and has a path of M, L, Q, C and Z commands
 * as in SVG, and O for a circle (centre and radius).
 */
final class BossFramePainter
{
	/** The room a frame needs on each side of the card. */
	static final int INSET = 22;
	private static final int ORNAMENT_SIZE = 32;
	private static final int ORNAMENT_MARGIN = 3;
	private static final int EDGE_SIZE = 12;
	private static final Color DARK = new Color(16, 14, 18);
	private static final Pattern TOKENS = Pattern.compile("[MLQCZO]|-?[0-9.]+");
	private static final Map<String, String> ORNAMENTS = new HashMap<>();
	private static final Map<String, String> EDGES = new HashMap<>();

	static
	{
		for (String[] row : TsvResource.read("boss_frame_art.tsv"))
		{
			("EDGE".equals(row[0]) ? EDGES : ORNAMENTS).put(row[1], row[2]);
		}
	}

	private BossFramePainter()
	{
	}

	/**
	 * Draws a frame that fills a card of the given size.
	 */
	static BufferedImage createImage(BossFrame frame, int width, int height)
	{
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		Ui.smooth(g);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		Color main = frame.getMainColor();

		// Glow behind the boss and darkening towards the bottom
		g.setPaint(new RadialGradientPaint(width / 2f, height * 0.48f, width * 0.55f,
			new float[]{0f, 1f}, new Color[]{withAlpha(main, 120), withAlpha(main, 14)}));
		g.fillRect(0, 0, width, height);
		g.setPaint(new GradientPaint(0, height * 0.6f, withAlpha(DARK, 0), 0, height, withAlpha(DARK, 150)));
		g.fillRect(0, 0, width, height);

		paintEdges(g, frame, width, height);
		g.setColor(main);
		g.setStroke(new BasicStroke(2f));
		g.drawRect(1, 1, width - 3, height - 3);

		int far = ORNAMENT_SIZE + ORNAMENT_MARGIN;
		paintOrnament(g, frame, AffineTransform.getTranslateInstance(ORNAMENT_MARGIN, ORNAMENT_MARGIN));
		paintOrnament(g, frame, new AffineTransform(-1, 0, 0, 1, width - ORNAMENT_MARGIN, ORNAMENT_MARGIN));
		// The bottom ones are not turned upside down, as many would look wrong
		paintOrnament(g, frame, AffineTransform.getTranslateInstance(ORNAMENT_MARGIN, height - far));
		paintOrnament(g, frame, new AffineTransform(-1, 0, 0, 1, width - ORNAMENT_MARGIN, height - far));
		g.dispose();
		return image;
	}

	private static void paintOrnament(Graphics2D g, BossFrame frame, AffineTransform place)
	{
		// A dark halo sets the ornament apart from the edge pattern
		Graphics2D halo = (Graphics2D) g.create();
		halo.transform(place);
		halo.setPaint(new RadialGradientPaint(16f, 16f, 22f, new float[]{0f, 0.7f, 1f},
			new Color[]{withAlpha(DARK, 200), withAlpha(DARK, 150), withAlpha(DARK, 0)}));
		halo.fillRect(-6, -6, 44, 44);
		halo.dispose();
		paintDrawing(g, ORNAMENTS.get(frame.getOrnament()), frame, place, true);
	}

	private static void paintEdges(Graphics2D g, BossFrame frame, int width, int height)
	{
		String drawing = EDGES.get(frame.getEdge());
		Graphics2D faded = (Graphics2D) g.create();
		faded.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
		int columns = (width - 2 * ORNAMENT_SIZE) / EDGE_SIZE;
		int rows = (height - 2 * ORNAMENT_SIZE) / EDGE_SIZE;
		double left = (width - columns * EDGE_SIZE) / 2.0;
		double top = (height - rows * EDGE_SIZE) / 2.0;
		for (int i = 0; i < columns; i++)
		{
			paintDrawing(faded, drawing, frame, AffineTransform.getTranslateInstance(left + i * EDGE_SIZE, 4), false);
			paintDrawing(faded, drawing, frame, new AffineTransform(1, 0, 0, -1, left + i * EDGE_SIZE, height - 4), false);
		}
		for (int i = 0; i < rows; i++)
		{
			paintDrawing(faded, drawing, frame, new AffineTransform(0, 1, 1, 0, 4, top + i * EDGE_SIZE), false);
			paintDrawing(faded, drawing, frame, new AffineTransform(0, 1, -1, 0, width - 4, top + i * EDGE_SIZE), false);
		}
		faded.dispose();
	}

	private static void paintDrawing(Graphics2D g, String drawing, BossFrame frame, AffineTransform place, boolean outlined)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.transform(place);
		for (String layer : drawing.split("\\|"))
		{
			int colon = layer.indexOf(':');
			char kind = layer.charAt(0);
			Path2D path = parsePath(layer.substring(colon + 1));
			Color accent = outlined ? frame.getAccentColor() : frame.getTextColor();
			Color color = kind == 'd' ? DARK : kind == 'a' || kind == 't' ? accent : frame.getMainColor();
			boolean line = kind == 's' || kind == 't';
			float lineWidth = line ? Float.parseFloat(layer.substring(1, colon)) : 0f;
			if (outlined && kind != 'd')
			{
				g2.setColor(DARK);
				g2.setStroke(new BasicStroke(lineWidth + 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.draw(path);
			}
			g2.setColor(color);
			if (line)
			{
				g2.setStroke(new BasicStroke(lineWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g2.draw(path);
			}
			else
			{
				g2.fill(path);
			}
		}
		g2.dispose();
	}

	private static Path2D parsePath(String text)
	{
		Path2D path = new Path2D.Double();
		Matcher tokens = TOKENS.matcher(text);
		while (tokens.find())
		{
			switch (tokens.group().charAt(0))
			{
				case 'M':
					path.moveTo(number(tokens), number(tokens));
					break;
				case 'L':
					path.lineTo(number(tokens), number(tokens));
					break;
				case 'Q':
					path.quadTo(number(tokens), number(tokens), number(tokens), number(tokens));
					break;
				case 'C':
					path.curveTo(number(tokens), number(tokens), number(tokens), number(tokens), number(tokens), number(tokens));
					break;
				case 'O':
					double x = number(tokens);
					double y = number(tokens);
					double radius = number(tokens);
					path.append(new Ellipse2D.Double(x - radius, y - radius, 2 * radius, 2 * radius), false);
					break;
				default:
					path.closePath();
					break;
			}
		}
		return path;
	}

	private static double number(Matcher tokens)
	{
		if (!tokens.find())
		{
			throw new IllegalArgumentException("Incomplete path");
		}
		return Double.parseDouble(tokens.group());
	}

	private static Color withAlpha(Color color, int alpha)
	{
		return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
	}
}
