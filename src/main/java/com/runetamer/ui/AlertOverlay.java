package com.runetamer.ui;

import com.runetamer.model.BallTier;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.service.SpriteService;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * A banner over the game that announces something about a monster or an orb for a few seconds.
 */
public class AlertOverlay extends Overlay
{
	private static final int SHOW_MS = 6500;
	private static final int FADE_MS = 400;
	private static final int SPRITE_SIZE = 48;
	private static final int HEIGHT = 64;
	private static final int PADDING = 10;
	private static final Color BACKGROUND = new Color(24, 20, 16, 225);

	private final SpriteService spriteService;
	private volatile AlertStyle style = AlertStyle.BOSS_TOKEN;
	private volatile String title;
	private volatile String text;
	private volatile Icon sprite;
	private volatile long shownAt;
	/** Tells the alerts apart, as a picture may only arrive when the next one is already on screen. */
	private volatile Object current;

	@Inject
	private AlertOverlay(SpriteService spriteService)
	{
		this.spriteService = spriteService;
		setPosition(OverlayPosition.TOP_CENTER);
	}

	public void show(AlertStyle newStyle, MonsterSpecies species, boolean radiant, String newTitle, String newText)
	{
		Object alert = start(newStyle, null, newTitle, newText);
		SwingUtilities.invokeLater(() ->
			setSprite(alert, spriteService.getSprite(species, SPRITE_SIZE, radiant, icon -> setSprite(alert, icon))));
	}

	public void show(AlertStyle newStyle, BallTier orb, String newTitle, String newText)
	{
		BufferedImage picture = new BufferedImage(SPRITE_SIZE, SPRITE_SIZE, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = picture.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		BallPainter.paintBall(g, orb, SPRITE_SIZE / 2.0, SPRITE_SIZE / 2.0, SPRITE_SIZE / 2.0 - 2, 0, 0);
		g.dispose();
		start(newStyle, new ImageIcon(picture), newTitle, newText);
	}

	private Object start(AlertStyle newStyle, Icon picture, String newTitle, String newText)
	{
		Object alert = new Object();
		current = alert;
		sprite = picture;
		shownAt = System.currentTimeMillis();
		style = newStyle;
		text = newText;
		title = newTitle;
		return alert;
	}

	private void setSprite(Object alert, Icon icon)
	{
		if (current == alert)
		{
			sprite = icon;
		}
	}

	public void hide()
	{
		current = null;
		title = null;
		sprite = null;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		String title = this.title;
		String text = this.text;
		if (title == null || text == null)
		{
			return null;
		}
		long age = System.currentTimeMillis() - shownAt;
		if (age >= SHOW_MS)
		{
			hide();
			return null;
		}

		Font titleFont = FontManager.getRunescapeBoldFont();
		Font textFont = FontManager.getRunescapeFont();
		FontMetrics titleMetrics = g.getFontMetrics(titleFont);
		FontMetrics textMetrics = g.getFontMetrics(textFont);
		int textX = PADDING * 2 + SPRITE_SIZE;
		int width = textX + Math.max(titleMetrics.stringWidth(title), textMetrics.stringWidth(text)) + PADDING;

		Composite original = g.getComposite();
		double visible = Math.min(1.0, Math.min(age, SHOW_MS - age) / (double) FADE_MS);
		g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0.0, visible)));
		g.setColor(BACKGROUND);
		g.fillRoundRect(0, 0, width, HEIGHT, 10, 10);
		boolean bright = age / 350 % 2 == 0 && age < SHOW_MS / 2;
		Color color = bright ? style.getBrightColor() : style.getColor();
		g.setColor(color);
		g.setStroke(new BasicStroke(2f));
		g.drawRoundRect(1, 1, width - 3, HEIGHT - 3, 10, 10);
		Icon icon = sprite;
		if (icon != null)
		{
			icon.paintIcon(null, g, PADDING + (SPRITE_SIZE - icon.getIconWidth()) / 2, (HEIGHT - icon.getIconHeight()) / 2);
		}
		drawText(g, titleFont, title, textX, 27, color);
		drawText(g, textFont, text, textX, 47, Color.WHITE);
		g.setComposite(original);
		return new Dimension(width, HEIGHT);
	}

	private static void drawText(Graphics2D g, Font font, String text, int x, int y, Color color)
	{
		g.setFont(font);
		g.setColor(Color.BLACK);
		g.drawString(text, x + 1, y + 1);
		g.setColor(color);
		g.drawString(text, x, y);
	}
}
