package com.runetamer.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

/**
 * The card of a monster in battle. That of a radiant one has a shimmering frame, which moves when the card is painted again.
 */
class ArenaCard extends JPanel
{
	private static final int FRAME_WIDTH = 3;

	private boolean radiant;

	void setRadiant(boolean radiant)
	{
		if (this.radiant != radiant)
		{
			this.radiant = radiant;
			repaint();
		}
	}

	boolean isRadiant()
	{
		return radiant;
	}

	@Override
	protected void paintBorder(Graphics g)
	{
		super.paintBorder(g);
		if (radiant)
		{
			Radiance.paintFrame((Graphics2D) g, getWidth(), getHeight(), FRAME_WIDTH, Radiance.now());
		}
	}
}
