package com.runetamer.ui;

import com.runetamer.model.StatType;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Collections;
import java.util.Map;
import javax.swing.JComponent;

/**
 * Shows which stats of a monster are raised (green, arrow up) or lowered (red, arrow down) and by how many stages.
 */
class StatStageBar extends JComponent
{
	private static final Color RAISED = new Color(52, 130, 66);
	private static final Color LOWERED = new Color(158, 52, 52);
	private static final int HEIGHT = 20;
	private static final int GAP = 4;
	private static final int PADDING = 5;
	private static final int ARROW_SIZE = 7;

	private Map<StatType, Integer> stages = Collections.emptyMap();

	StatStageBar()
	{
		setPreferredSize(new Dimension(260, HEIGHT));
		setMinimumSize(new Dimension(0, HEIGHT));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, HEIGHT));
		setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
	}

	void setStages(Map<StatType, Integer> stages)
	{
		this.stages = stages;
		StringBuilder tip = new StringBuilder();
		stages.forEach((stat, stage) -> tip.append(tip.length() == 0 ? "" : ", ")
			.append(stat.getDisplayName()).append(stage > 0 ? " +" : " ").append(stage));
		setToolTipText(tip.length() == 0 ? null : tip + ". Lasts until it leaves the battle.");
		repaint();
	}

	@Override
	protected void paintComponent(Graphics graphics)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		FontMetrics metrics = g.getFontMetrics();
		int total = -GAP;
		for (Map.Entry<StatType, Integer> entry : stages.entrySet())
		{
			total += getChipWidth(metrics, entry) + GAP;
		}
		int x = (getWidth() - total) / 2;
		for (Map.Entry<StatType, Integer> entry : stages.entrySet())
		{
			boolean raised = entry.getValue() > 0;
			int width = getChipWidth(metrics, entry);
			g.setColor(raised ? RAISED : LOWERED);
			g.fillRoundRect(x, 1, width, HEIGHT - 2, 8, 8);
			g.setColor(Color.WHITE);
			int left = x + PADDING;
			int top = raised ? 6 : 13;
			int base = raised ? 13 : 6;
			g.fillPolygon(new int[]{left, left + ARROW_SIZE, left + ARROW_SIZE / 2 + 1}, new int[]{base, base, top}, 3);
			g.drawString(getText(entry), left + ARROW_SIZE + 3, (HEIGHT + metrics.getAscent() - metrics.getDescent()) / 2);
			x += width + GAP;
		}
		g.dispose();
	}

	private static int getChipWidth(FontMetrics metrics, Map.Entry<StatType, Integer> entry)
	{
		return metrics.stringWidth(getText(entry)) + ARROW_SIZE + 3 + 2 * PADDING;
	}

	private static String getText(Map.Entry<StatType, Integer> entry)
	{
		return entry.getKey().getShortName() + " " + Math.abs(entry.getValue());
	}
}
