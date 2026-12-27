package com.runetamer.ui;

import com.runetamer.model.BossFrame;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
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
		// Corner ornaments, 32 by 32, drawn for the top left corner
		ORNAMENTS.put("VINE", "s3:M3 31 C3 14 14 3 31 3|m:M8 18 Q0 14 3 5 Q12 8 8 18Z|m:M18 8 Q14 0 5 3 Q8 12 18 8Z|m:M5 30 Q12 28 12 20 Q4 20 5 30Z|m:M30 5 Q28 12 20 12 Q20 4 30 5Z|a:O9 9 4");
		ORNAMENTS.put("EYE", "m:M1 16 Q16 0 31 16 Q16 32 1 16Z|a:O16 16 8|d:M16 9 Q20 16 16 23 Q12 16 16 9Z");
		ORNAMENTS.put("TENTACLE", "s6:M5 29 C4 10 12 5 20 7 C29 10 27 19 20 17|a:O5 24 1.6|a:O6 16 1.6|a:O11 9 1.6|a:O19 7 1.6|a:O25 12 1.6");
		ORNAMENTS.put("FANG", "m:M2 4 L14 4 Q12 20 6 30 Q2 18 2 4Z|m:M16 4 L26 4 Q25 14 20 20 Q16 12 16 4Z|a:M1 1 L30 1 L28 5 L1 5Z");
		ORNAMENTS.put("SKULL", "m:M4 14 C4 -1 28 -1 28 14 C28 20 25 21 24 23 L24 30 L8 30 L8 23 C7 21 4 20 4 14Z|d:O11 14 3.6|d:O21 14 3.6|a:O11 14 1.6|a:O21 14 1.6|d:M16 18 L14 22 L18 22Z|d:M12 25 L13 25 L13 30 L12 30Z|d:M16 25 L17 25 L17 30 L16 30Z|d:M20 25 L21 25 L21 30 L20 30Z");
		ORNAMENTS.put("FLAME", "m:M16 0 C20 10 29 12 27 22 C26 29 20 32 16 32 C10 32 4 28 5 20 C6 14 12 14 11 6 C14 8 16 5 16 0Z|a:M16 13 C18 19 23 20 22 25 C21 30 11 30 10 25 C10 21 15 20 16 13Z");
		ORNAMENTS.put("CLAW", "m:M3 3 Q18 6 29 29 Q11 20 3 3Z|m:M13 2 Q26 5 31 18 Q19 13 13 2Z|m:M2 13 Q5 26 18 31 Q13 19 2 13Z|a:O5 5 4");
		ORNAMENTS.put("WEB", "s1.6:M1 1 L31 6 M1 1 L25 25 M1 1 L6 31|s1.2:M12 3 Q10 8 10 10 Q8 10 3 12 M21 4 Q17 13 17 17 Q13 17 4 21 M30 6 Q23 19 24 24 Q19 23 6 30|a:O17 17 4|a:O13 13 2.4");
		ORNAMENTS.put("SUN", "m:M16 0 L19 8 L27 5 L24 13 L32 16 L24 19 L27 27 L19 24 L16 32 L13 24 L5 27 L8 19 L0 16 L8 13 L5 5 L13 8Z|a:O16 16 6");
		ORNAMENTS.put("HORN", "m:M3 31 C-1 14 10 2 31 1 C19 8 15 16 17 29Z|a:M3 31 L17 29 L16 23 L2 25Z|a:M4 20 L15 18 L16 14 L5 16Z");
		ORNAMENTS.put("HAMMER", "a:M13 15 L17 11 L31 27 L27 31Z|m:M1 13 L13 1 L23 11 L11 23Z|d:M5 13 L13 5 L14 6 L6 14Z");
		ORNAMENTS.put("SHIELD", "m:M3 2 L29 2 L29 14 C29 23 22 28 16 31 C10 28 3 23 3 14Z|a:M14 5 L18 5 L18 26 L16 27 L14 26Z|a:M6 11 L26 11 L26 15 L6 15Z");
		ORNAMENTS.put("CRYSTAL", "m:M11 1 L18 9 L16 30 L6 30 L3 9Z|a:M11 1 L11 30 L6 30 L3 9Z|m:M20 13 L26 8 L30 15 L27 30 L18 30Z|a:M26 8 L25 30 L18 30 L20 13Z");
		ORNAMENTS.put("STINGER", "s5:M4 30 C3 13 10 5 19 7|m:O5 25 4.4|m:O6 16 4.4|m:O13 8 4.4|a:M18 1 L32 15 L17 13Z");
		ORNAMENTS.put("ROCK", "m:M2 20 L8 6 L20 2 L30 12 L28 26 L14 31 L4 28Z|a:M8 6 L20 2 L17 13 L9 15Z|d:M17 13 L19 22 L14 31 L13 30 L17 22 L9 15Z");
		ORNAMENTS.put("RUNE", "m:M6 2 L26 2 L30 8 L28 30 L5 30 L2 10Z|t2.4:M11 7 L11 25 M11 7 L21 12 L11 16 L21 25");
		ORNAMENTS.put("ARROW", "t2.4:M27 27 L7 7|m:M1 1 L15 5 L5 15Z|m:M23 19 L31 24 L31 31 L24 31 L19 23Z");
		ORNAMENTS.put("AXE", "t3.4:M28 30 L10 7|m:M2 14 Q1 1 16 1 Q20 5 21 10 Q13 10 12 19 Q6 18 2 14Z");
		ORNAMENTS.put("SPEAR", "t2.6:M30 30 L10 10|m:M1 1 L17 7 L13 10 L15 15 L10 13 L7 17Z");
		ORNAMENTS.put("FLAIL", "t3:M30 31 L21 12|t1.6:M21 12 Q17 4 12 10|m:M9 1 L12 7 L18 6 L16 13 L21 17 L15 19 L14 26 L9 21 L3 25 L4 18 L-1 14 L5 12 L3 5 L8 7Z|a:O9 14 3.4");
		ORNAMENTS.put("CLUB", "m:M2 7 Q5 -1 13 4 L30 25 Q32 32 25 31 L6 15 Q1 13 2 7Z|a:O7 8 2|a:O13 9 2|a:O12 15 2|a:O19 17 2");
		ORNAMENTS.put("CROWN", "m:M3 28 L1 8 L9 16 L16 3 L23 16 L31 8 L29 28Z|a:O16 4 3|a:O2.5 8 2.6|a:O29.5 8 2.6|a:M4 22 L28 22 L28 25 L4 25Z");
		ORNAMENTS.put("BOOK", "m:M1 6 Q9 1 16 6 Q23 1 31 6 L31 27 Q23 23 16 28 Q9 23 1 27Z|t1.6:M16 7 L16 28 M5 11 L12 12 M5 16 L12 17 M20 12 L27 11 M20 17 L27 16");
		ORNAMENTS.put("EGG", "m:M16 1 C24 1 29 14 29 20 C29 27 22 32 16 32 C10 32 3 27 3 20 C3 14 8 1 16 1Z|a:O11 12 2.8|a:O20 17 3.4|a:O12 24 2.4");
		ORNAMENTS.put("WING", "m:M31 2 C14 -1 3 8 1 31 C7 26 10 26 12 29 C13 23 16 22 20 24 C19 18 22 16 26 17 C25 11 29 8 31 2Z|t1.6:M29 4 C16 5 9 13 5 26 M27 8 C20 10 15 14 13 24");
		ORNAMENTS.put("BEAK", "m:M1 4 C18 -1 31 10 31 25 C22 18 14 18 3 20Z|a:M3 22 C12 20 20 21 24 26 C16 31 7 29 3 22Z|d:O11 11 2.4");
		ORNAMENTS.put("HALO", "t2.6:M3 8 C3 1 29 1 29 8 C29 15 3 15 3 8Z|m:M16 13 L18.5 20 L26 22.5 L18.5 25 L16 32 L13.5 25 L6 22.5 L13.5 20Z");
		ORNAMENTS.put("MOON", "m:M22 1 C7 2 2 14 5 21 C9 31 22 33 30 25 C18 26 13 18 14 12 C15 7 18 4 22 1Z|a:M24 6 L25.5 10 L30 11.5 L25.5 13 L24 17 L22.5 13 L18 11.5 L22.5 10Z");
		ORNAMENTS.put("SCARAB", "s2:M7 14 L0 9 M6 21 L0 22 M25 14 L32 9 M26 21 L32 22|m:M16 8 C27 8 28 18 26 24 C24 31 8 31 6 24 C4 18 5 8 16 8Z|a:O16 6 4.6|d:M15.4 11 L16.6 11 L16.6 29 L15.4 29Z");
		ORNAMENTS.put("FIST", "m:M4 9 L26 7 L30 15 L27 27 L8 28 L3 19Z|d:M9.4 9 L10.8 9 L10.8 17 L9.4 17Z|d:M14.9 9 L16.3 9 L16.3 17 L14.9 17Z|d:M20.4 8 L21.8 8 L21.8 17 L20.4 17Z|a:M7 27 L28 26 L28 31 L7 32Z");
		ORNAMENTS.put("SPIKE", "m:M1 1 L31 5 L13 13Z|m:M1 1 L5 31 L13 13Z|a:M1 1 L24 24 L12 15Z|a:M1 1 L24 24 L15 12Z");
		ORNAMENTS.put("FEATHER", "m:M31 1 C14 1 3 12 4 27 L8 24 L11 27 C23 25 30 14 31 1Z|t1.6:M29 3 L2 30");
		ORNAMENTS.put("FLOWER", "m:O16 6 6|m:O26 13 6|m:O22 25 6|m:O10 25 6|m:O6 13 6|a:O16 16 6|d:O16 16 2");
		ORNAMENTS.put("FLY", "a:M14 14 C4 2 -1 8 1 16 C3 22 10 19 14 16Z|a:M18 14 C28 2 33 8 31 16 C29 22 22 19 18 16Z|m:M16 7 C22 8 21 30 16 30 C11 30 10 8 16 7Z|d:O13 8 2.2|d:O19 8 2.2");
		ORNAMENTS.put("BLOOD", "m:M16 0 C20 11 28 16 27 23 C26 29 20 32 16 32 C12 32 6 29 5 23 C4 16 12 11 16 0Z|a:M10 19 C9 26 14 29 17 29 C12 31 6 26 10 19Z");

		// Edge patterns, 12 by 12, with the outside of the card at the top
		EDGES.put("LEAVES", "m:M1 6 Q6 0 11 6 Q6 12 1 6Z|t0.8:M2 6 L10 6");
		EDGES.put("SMOKE", "m:O4 7 3|m:O8.5 5 3.4|a:O8 5.4 1.4");
		EDGES.put("BUBBLES", "t1.2:O4.5 6.5 3|t1:O10 3 1.6");
		EDGES.put("SCALES", "m:M0 1 L12 1 Q11 10 6 10 Q1 10 0 1Z|t0.8:M0 1 Q1 10 6 10 Q11 10 12 1");
		EDGES.put("EMBERS", "a:M6 1 L8 6 L6 11 L4 6Z|m:O11 3 1.2|m:O1 9 1");
		EDGES.put("CRYSTALS", "m:M1 1 L7 1 L4 11Z|a:M7 1 L11 1 L9 7Z");
		EDGES.put("DRIPS", "m:M0 0 L12 0 L12 2 Q9 2 8 5 L7 10 Q6 12 5 10 L4 5 Q3 2 0 2Z");
		EDGES.put("RUNES", "t1.2:M3 2 L3 10 M3 2 L8 4 L3 6 L8 10");
		EDGES.put("SNOW", "t1.1:M6 1 L6 11 M1.7 3.5 L10.3 8.5 M10.3 3.5 L1.7 8.5");
		EDGES.put("HONEYCOMB", "s1.2:M3 1 L9 1 L12 6 L9 11 L3 11 L0 6Z|a:O6 6 1.6");
		EDGES.put("DUST", "m:O3 8 1.6|a:O7 4 1.1|m:O10 9 1.1");
		EDGES.put("COBWEB", "s1:M0 0 Q6 7 12 0 M0 0 Q6 14 12 0 M6 0 L6 9");
		EDGES.put("COINS", "a:O6 6 4.4|d:O6 6 3|a:O6 6 2.2");
		EDGES.put("CRACKS", "s1.4:M0 3 L4 6 L6 2 L9 7 L12 3 M6 2 L7 11");
		EDGES.put("STARS", "a:M6 1 L7.2 4.8 L11 6 L7.2 7.2 L6 11 L4.8 7.2 L1 6 L4.8 4.8Z");
		EDGES.put("LIGHTNING", "t1.6:M0 6 L4 2 L5 9 L9 2 L12 6");
		EDGES.put("FEATHERS", "m:M1 10 Q3 2 11 1 Q9 9 1 10Z|t0.8:M1 10 L9 3");
		EDGES.put("WAVES", "s2:M0 5 Q3 -1 6 5 Q9 11 12 5|t1:M0 9 Q3 3 6 9 Q9 15 12 9");
		EDGES.put("CHAINS", "s1.8:M1 6 C1 2 8 2 8 6 C8 10 1 10 1 6Z|s1.8:M8 6 L13 6");
		EDGES.put("BONES", "m:M3 4.6 L9 4.6 L9 7.4 L3 7.4Z|m:O2.6 4.2 1.7|m:O2.6 7.8 1.7|m:O9.4 4.2 1.7|m:O9.4 7.8 1.7");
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
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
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
