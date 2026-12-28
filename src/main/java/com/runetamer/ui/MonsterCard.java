package com.runetamer.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.util.function.BooleanSupplier;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * A panel about a monster. That of a radiant one has a shimmering frame, and stars over the picture of the monster.
 */
class MonsterCard extends JPanel
{
	private static final int FRAME_MS = 60;
	private static final int FRAME_WIDTH = 2;

	private final BooleanSupplier animated;
	private final Timer timer = new Timer(FRAME_MS, e -> step());
	/** Where the picture is, or null if the monster is not radiant. */
	private Rectangle sparkles;
	private double time;

	/**
	 * The frame and the stars stand still whenever they should not be animated.
	 */
	MonsterCard(LayoutManager layout, BooleanSupplier animated)
	{
		super(layout);
		this.animated = animated;
	}

	/**
	 * Lets the card shine, with stars in the given area.
	 */
	void setRadiant(Rectangle pictureArea)
	{
		sparkles = pictureArea;
		time = Radiance.now();
		if (isDisplayable())
		{
			timer.start();
		}
	}

	private void step()
	{
		if (isShowing() && animated.getAsBoolean())
		{
			time = Radiance.now();
			repaint();
		}
	}

	@Override
	public void addNotify()
	{
		super.addNotify();
		if (sparkles != null)
		{
			timer.start();
		}
	}

	@Override
	public void removeNotify()
	{
		timer.stop();
		super.removeNotify();
	}

	@Override
	protected void paintChildren(Graphics g)
	{
		super.paintChildren(g);
		if (sparkles != null)
		{
			Radiance.paintFrame((Graphics2D) g, getWidth(), getHeight(), FRAME_WIDTH, time);
			Radiance.paintSparkles((Graphics2D) g, sparkles, time, 6, Math.max(5, sparkles.width / 7.0));
		}
	}
}
