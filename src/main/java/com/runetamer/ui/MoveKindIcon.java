package com.runetamer.ui;

import com.runetamer.model.MoveCategory;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * A small picture that tells whether a move is physical (a sword), magic (a spark) or a status move (arrows).
 */
final class MoveKindIcon implements Icon
{
	private static final int SIZE = 24;
	private static final Color BACKGROUND = new Color(0, 0, 0, 95);

	private final MoveCategory category;

	MoveKindIcon(MoveCategory category)
	{
		this.category = category;
	}

	@Override
	public int getIconWidth()
	{
		return SIZE;
	}

	@Override
	public int getIconHeight()
	{
		return SIZE;
	}

	@Override
	public void paintIcon(Component c, Graphics graphics, int x, int y)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.translate(x, y);
		g.setColor(BACKGROUND);
		g.fill(new Ellipse2D.Double(0, 0, SIZE, SIZE));
		if (category == MoveCategory.PHYSICAL)
		{
			paintSword(g);
		}
		else if (category == MoveCategory.MAGIC)
		{
			paintSpark(g);
		}
		else
		{
			paintArrows(g);
		}
		g.dispose();
	}

	private static void paintSword(Graphics2D g)
	{
		g.rotate(Math.toRadians(45), SIZE / 2.0, SIZE / 2.0);
		Path2D blade = new Path2D.Double();
		blade.moveTo(12, 1.5);
		blade.lineTo(14.2, 5);
		blade.lineTo(14.2, 15);
		blade.lineTo(9.8, 15);
		blade.lineTo(9.8, 5);
		blade.closePath();
		g.setColor(new Color(236, 240, 245));
		g.fill(blade);
		g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(new Color(240, 170, 85));
		g.drawLine(8, 16, 16, 16);
		g.drawLine(12, 17, 12, 20);
	}

	private static void paintSpark(Graphics2D g)
	{
		g.setColor(new Color(190, 160, 255));
		g.fill(spark(11, 13, 8.5));
		g.setColor(new Color(240, 230, 255));
		g.fill(spark(11, 13, 4.5));
		g.fill(spark(18, 6, 3.8));
	}

	private static Path2D spark(double x, double y, double size)
	{
		Path2D star = new Path2D.Double();
		star.moveTo(x, y - size);
		star.quadTo(x, y, x + size, y);
		star.quadTo(x, y, x, y + size);
		star.quadTo(x, y, x - size, y);
		star.quadTo(x, y, x, y - size);
		return star;
	}

	private static void paintArrows(Graphics2D g)
	{
		g.setColor(new Color(125, 225, 140));
		g.fillPolygon(new int[]{8, 12, 4}, new int[]{5, 11, 11}, 3);
		g.fillRect(7, 11, 3, 7);
		g.setColor(new Color(255, 135, 125));
		g.fillPolygon(new int[]{16, 20, 12}, new int[]{19, 13, 13}, 3);
		g.fillRect(15, 6, 3, 7);
	}
}
