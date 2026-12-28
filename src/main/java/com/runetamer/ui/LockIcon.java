package com.runetamer.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Icon;
import lombok.RequiredArgsConstructor;

/**
 * A small padlock for items that can't be used yet.
 */
@RequiredArgsConstructor
class LockIcon implements Icon
{
	private static final Color BODY = new Color(240, 185, 60);
	private static final Color SHACKLE = new Color(215, 215, 225);
	private static final Color OUTLINE = new Color(25, 20, 10);

	private final int size;

	@Override
	public void paintIcon(Component component, Graphics graphics, int x, int y)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g.translate(x, y);
		g.scale(size / 16.0, size / 16.0);
		Arc2D shackle = new Arc2D.Double(4.5, 1.5, 7, 11, 0, 180, Arc2D.OPEN);
		g.setColor(OUTLINE);
		g.setStroke(new BasicStroke(4f));
		g.draw(shackle);
		RoundRectangle2D body = new RoundRectangle2D.Double(2, 7, 12, 8.5, 3, 3);
		g.setStroke(new BasicStroke(2f));
		g.draw(body);
		g.setColor(SHACKLE);
		g.draw(shackle);
		g.setColor(BODY);
		g.fill(body);
		g.setColor(OUTLINE);
		g.fill(new Ellipse2D.Double(6.6, 9.3, 2.8, 2.8));
		g.dispose();
	}

	@Override
	public int getIconWidth()
	{
		return size;
	}

	@Override
	public int getIconHeight()
	{
		return size;
	}
}
