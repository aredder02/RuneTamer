package com.runetamer.ui;

import com.runetamer.model.BallTier;
import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;
import javax.swing.JLabel;

/**
 * The sprite of a monster in battle. It can shrink into a ball, and fades once the monster is knocked out.
 */
class BattleSprite extends JLabel
{
	private static final float FAINTED_ALPHA = 0.35f;

	private double shrink;
	private boolean fainted;
	private BallTier ball;

	/**
	 * How far the monster has been pulled into a ball, from 0 to 1.
	 */
	void setShrink(double shrink)
	{
		if (this.shrink != shrink)
		{
			this.shrink = shrink;
			repaint();
		}
	}

	void setFainted(boolean fainted)
	{
		if (this.fainted != fainted)
		{
			this.fainted = fainted;
			repaint();
		}
	}

	/**
	 * Shows the ball that the monster was caught with instead of the monster, or the monster if it is null.
	 */
	void setBall(BallTier ball)
	{
		this.ball = ball;
		setShrink(ball == null ? 0.0 : 1.0);
		repaint();
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		double centerX = getWidth() / 2.0;
		double centerY = getHeight() / 2.0;
		if (ball != null)
		{
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			BallPainter.paintBall(g, ball, centerX, centerY + BallPainter.GROUND, BallPainter.RADIUS, 0, 0);
		}
		else if (shrink < 1.0)
		{
			if (fainted)
			{
				g.setComposite(AlphaComposite.SrcOver.derive(FAINTED_ALPHA));
			}
			if (shrink > 0)
			{
				g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				g.translate(centerX, centerY);
				g.scale(1 - shrink, 1 - shrink);
				g.translate(-centerX, -centerY);
			}
			Icon icon = getIcon();
			if (icon != null)
			{
				// The border makes the sprite bounce
				int top = getInsets().top;
				int height = getHeight() - top - getInsets().bottom;
				icon.paintIcon(this, g, (getWidth() - icon.getIconWidth()) / 2, top + (height - icon.getIconHeight()) / 2);
			}
		}
		g.dispose();
	}
}
