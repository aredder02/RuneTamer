package com.runetamer.ui;

import com.runetamer.model.BallTier;
import com.runetamer.model.MonsterInstance;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Objects;
import javax.swing.Icon;
import javax.swing.JLabel;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

/**
 * The sprite of a monster in battle. It can shrink into a ball, and fades once the monster is knocked out.
 */
class BattleSprite extends JLabel
{
	private static final float FAINTED_ALPHA = 0.35f;

	/** The monster that is shown, or null. */
	@Getter(AccessLevel.PACKAGE)
	@Setter(AccessLevel.PACKAGE)
	private MonsterInstance monster;
	private double shrink;
	private boolean fainted;
	private BallTier ball;
	private boolean radiant;
	/** The color of the line around the sprite, or null. */
	private Color outlineColor;
	private BufferedImage outline;
	private Icon outlinedIcon;

	void setOutlineColor(Color color)
	{
		if (!Objects.equals(outlineColor, color))
		{
			outlineColor = color;
			outline = null;
			repaint();
		}
	}

	/**
	 * Surrounds the monster with light and twinkling stars. They only move when the sprite is painted again.
	 */
	void setRadiant(boolean radiant)
	{
		if (this.radiant != radiant)
		{
			this.radiant = radiant;
			repaint();
		}
	}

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
			boolean shining = radiant && !fainted;
			if (shining)
			{
				Radiance.paintGlow(g, centerX, centerY, getHeight() * 0.52, Radiance.now());
			}
			if (icon != null)
			{
				// The border makes the sprite bounce
				int top = getInsets().top;
				int height = getHeight() - top - getInsets().bottom;
				int x = (getWidth() - icon.getIconWidth()) / 2;
				int y = top + (height - icon.getIconHeight()) / 2;
				if (outlineColor != null)
				{
					if (outline == null || outlinedIcon != icon)
					{
						outline = SpriteOutline.create(icon, outlineColor);
						outlinedIcon = icon;
					}
					g.drawImage(outline, x - SpriteOutline.WIDTH, y - SpriteOutline.WIDTH, null);
				}
				icon.paintIcon(this, g, x, y);
			}
			if (shining)
			{
				Radiance.paintSparkles(g, new Rectangle(6, 6, getWidth() - 12, getHeight() - 12), Radiance.now(), 8, 11);
			}
		}
		g.dispose();
	}
}
