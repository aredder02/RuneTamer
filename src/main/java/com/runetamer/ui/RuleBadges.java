package com.runetamer.ui;

import com.runetamer.model.ChallengeRule;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Collection;
import java.util.stream.Collectors;
import javax.swing.JComponent;

/**
 * The badges of the rules that a save has, in as many rows as they need.
 */
class RuleBadges extends JComponent
{
	private static final int GAP = 4;

	private final Collection<ChallengeRule> rules;
	private final int width;

	RuleBadges(Collection<ChallengeRule> rules, int width, Font font)
	{
		this.rules = rules;
		this.width = width;
		setFont(font);
		setAlignmentX(LEFT_ALIGNMENT);
		setToolTipText("<html><body style='width:260px'>" + rules.stream()
			.map(rule -> "<b>" + rule.getDisplayName() + ":</b> " + rule.getDescription()).collect(Collectors.joining("<br>")) + "</body></html>");
	}

	@Override
	public Dimension getPreferredSize()
	{
		return new Dimension(width, layOut(null, getFontMetrics(getFont()), rules, 0, 0, width));
	}

	@Override
	public Dimension getMaximumSize()
	{
		return getPreferredSize();
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		paint((Graphics2D) g, getFont(), rules, 0, 0, width);
	}

	/**
	 * Draws the badges and returns how high they are together.
	 */
	static int paint(Graphics2D graphics, Font font, Collection<ChallengeRule> rules, int x, int y, int maxWidth)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setFont(font);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int height = layOut(g, g.getFontMetrics(), rules, x, y, maxWidth);
		g.dispose();
		return height;
	}

	private static int layOut(Graphics2D g, FontMetrics metrics, Collection<ChallengeRule> rules, int left, int top, int maxWidth)
	{
		int height = metrics.getHeight() + 4;
		int x = 0;
		int y = 0;
		for (ChallengeRule rule : rules)
		{
			int width = metrics.stringWidth(rule.getDisplayName()) + 12;
			if (x > 0 && x + width > maxWidth)
			{
				x = 0;
				y += height + GAP;
			}
			if (g != null)
			{
				Color color = rule.getColor();
				g.setColor(new Color(color.getRed() / 3, color.getGreen() / 3, color.getBlue() / 3));
				g.fillRoundRect(left + x, top + y, width - 1, height - 1, 8, 8);
				g.setColor(color);
				g.drawRoundRect(left + x, top + y, width - 1, height - 1, 8, 8);
				g.setColor(Color.WHITE);
				g.drawString(rule.getDisplayName(), left + x + 6, top + y + 2 + metrics.getAscent());
			}
			x += width + GAP;
		}
		return rules.isEmpty() ? 0 : y + height;
	}
}
