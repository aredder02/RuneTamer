package com.runetamer.ui;

import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.FallenMonster;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.service.SpriteService;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import net.runelite.client.util.ImageUtil;

/**
 * A graveyard with a stone for every monster that was lost to permadeath.
 */
class MemorialDialog extends JDialog
{
	private static final int COLUMNS = 4;
	private static final int SPRITE_SIZE = 64;
	private static final Color NIGHT = new Color(16, 18, 30);
	private static final Color GROUND = new Color(24, 34, 30);
	private static final Color GOLD = new Color(235, 185, 65);
	private static final DateTimeFormatter DATE = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM);

	MemorialDialog(Component parent, SpriteService spriteService, String saveName, List<FallenMonster> fallen)
	{
		super(WindowOwner.of(parent), "Memorial - " + saveName);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JLabel title = new JLabel(fallen.isEmpty() ? "Nobody has fallen yet." : "In memory of " + fallen.size() + (fallen.size() == 1 ? " fallen friend" : " fallen friends"),
			SwingConstants.CENTER);
		title.setForeground(GOLD);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
		title.setBorder(BorderFactory.createEmptyBorder(12, 0, 10, 0));

		JPanel graves = new JPanel(new GridLayout(0, COLUMNS, 6, 6))
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				Graphics2D g2 = (Graphics2D) g;
				g2.setPaint(new GradientPaint(0, 0, NIGHT, 0, getHeight(), GROUND));
				g2.fillRect(0, 0, getWidth(), getHeight());
			}
		};
		graves.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		// The latest loss comes first
		for (int i = fallen.size() - 1; i >= 0; i--)
		{
			graves.add(new Grave(spriteService, fallen.get(i)));
		}

		JPanel top = new JPanel(new BorderLayout());
		top.setBackground(GROUND);
		top.add(graves, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(top, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getViewport().setBackground(GROUND);
		scroll.getVerticalScrollBar().setUnitIncrement(24);
		scroll.setPreferredSize(new Dimension(COLUMNS * (Grave.WIDTH + 6) + 32, 2 * Grave.HEIGHT + 60));

		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(NIGHT);
		root.add(title, BorderLayout.NORTH);
		root.add(scroll, BorderLayout.CENTER);
		setContentPane(root);
		pack();
		setLocationRelativeTo(parent);
	}

	/**
	 * One gravestone.
	 */
	private static class Grave extends JComponent
	{
		private static final int WIDTH = 168;
		private static final int HEIGHT = 216;
		private static final Color STONE_LIGHT = new Color(118, 122, 130);
		private static final Color STONE_DARK = new Color(70, 73, 82);
		private static final Color ENGRAVED = new Color(28, 29, 34);
		private static final Color LETTERS = new Color(232, 232, 236);
		private static final Color GRASS = new Color(50, 82, 48);

		private final FallenMonster fallen;
		private BufferedImage portrait;

		private Grave(SpriteService spriteService, FallenMonster fallen)
		{
			this.fallen = fallen;
			setPreferredSize(new Dimension(WIDTH, HEIGHT));
			setToolTipText(fallen.getName() + " Lv." + fallen.getLevel() + ", knocked out by " + describeKiller());
			MonsterSpecies species = SpeciesRegistry.get(fallen.getSpeciesId());
			if (species != null)
			{
				setPortrait(spriteService.getSprite(species, SPRITE_SIZE, fallen.isShiny(), this::setPortrait));
			}
		}

		private String describeKiller()
		{
			return (fallen.getTrainer() == null ? "a wild " : fallen.getTrainer() + "'s ") + fallen.getKiller();
		}

		private void setPortrait(Icon icon)
		{
			BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = image.createGraphics();
			icon.paintIcon(null, g, 0, 0);
			g.dispose();
			portrait = fallen.isShiny() ? image : ImageUtil.grayscaleImage(image);
			repaint();
		}

		@Override
		protected void paintComponent(Graphics graphics)
		{
			Graphics2D g = (Graphics2D) graphics.create();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			int left = (getWidth() - WIDTH) / 2 + 8;
			int right = left + WIDTH - 16;
			int bottom = HEIGHT - 12;
			Path2D stone = new Path2D.Double();
			stone.moveTo(left, bottom);
			stone.lineTo(left, 60);
			stone.curveTo(left, 0, right, 0, right, 60);
			stone.lineTo(right, bottom);
			stone.closePath();
			g.setPaint(new GradientPaint(left, 0, STONE_LIGHT, right, bottom, STONE_DARK));
			g.fill(stone);
			g.setColor(fallen.isShiny() ? Radiance.GOLD : ENGRAVED);
			g.draw(stone);

			int center = getWidth() / 2;
			if (portrait != null)
			{
				g.setComposite(AlphaComposite.SrcOver.derive(0.85f));
				g.drawImage(portrait, center - portrait.getWidth() / 2, 58 - portrait.getHeight() / 2, null);
				g.setComposite(AlphaComposite.SrcOver);
			}
			Font base = getFont() == null ? g.getFont() : getFont();
			drawCentered(g, base.deriveFont(Font.BOLD, 15f), fallen.getName(), center, 108);
			drawCentered(g, base.deriveFont(Font.PLAIN, 13f), "Lv. " + fallen.getLevel() + (fallen.isShiny() ? ", radiant" : ""), center, 126);
			drawCentered(g, base.deriveFont(Font.ITALIC, 12f), fallen.getTrainer() == null ? "Slain by a wild" : "Slain by " + fallen.getTrainer() + "'s", center, 146);
			drawCentered(g, base.deriveFont(Font.BOLD, 12f), fallen.getKiller(), center, 162);
			drawCentered(g, base.deriveFont(Font.PLAIN, 11f), fallen.getCrests() + (fallen.getCrests() == 1 ? " crest" : " crests")
				+ ", " + DATE.format(Instant.ofEpochMilli(fallen.getTime()).atZone(ZoneId.systemDefault())), center, 182);

			g.setColor(GRASS);
			for (int x = left - 6; x < right + 4; x += 5)
			{
				g.fillPolygon(new int[]{x, x + 3, x + 7}, new int[]{bottom + 6, bottom - 6 - x * 7 % 6, bottom + 6}, 3);
			}
			g.dispose();
		}

		private static void drawCentered(Graphics2D g, Font font, String text, int center, int y)
		{
			g.setFont(font);
			FontMetrics metrics = g.getFontMetrics();
			String shown = text;
			while (metrics.stringWidth(shown) > WIDTH - 24 && shown.length() > 4)
			{
				shown = shown.substring(0, shown.length() - 4).trim() + "...";
			}
			int x = center - metrics.stringWidth(shown) / 2;
			g.setColor(new Color(0, 0, 0, 130));
			g.drawString(shown, x + 1, y + 1);
			g.setColor(LETTERS);
			g.drawString(shown, x, y);
		}
	}
}
