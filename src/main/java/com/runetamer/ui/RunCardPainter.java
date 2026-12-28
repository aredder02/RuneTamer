package com.runetamer.ui;

import com.runetamer.battle.Leveling;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.ChallengePreset;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.TrainerData;
import com.runetamer.service.SpriteService;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Icon;

/**
 * Draws a picture that sums up a save, to share with others.
 */
class RunCardPainter
{
	static final int WIDTH = 920;
	static final int HEIGHT = 540;
	private static final int PARTY_SIZE = 6;
	private static final int SPRITE_SIZE = 84;
	private static final int SLOT_WIDTH = 158;
	private static final int SLOT_HEIGHT = 158;
	private static final int TEAM_X = 30;
	private static final int TEAM_Y = 152;
	private static final int STATS_X = 540;
	private static final int STATS_WIDTH = WIDTH - STATS_X - 30;
	private static final Color BG_TOP = new Color(44, 38, 30);
	private static final Color BG_BOTTOM = new Color(20, 20, 24);
	private static final Color SLOT = new Color(255, 255, 255, 14);
	private static final Color SLOT_BORDER = new Color(255, 255, 255, 40);
	private static final Color GOLD = new Color(235, 185, 65);
	private static final Color LIGHT = new Color(240, 238, 232);
	private static final Color MUTED = new Color(170, 165, 155);
	private static final Color RED = new Color(225, 60, 60);

	private final PlayerSave save;
	private final String name;
	private final Font font;
	private final Map<MonsterInstance, Icon> sprites = new HashMap<>();

	/**
	 * Runs the listener whenever a picture has been loaded, so that the card can be drawn again.
	 */
	RunCardPainter(PlayerSave save, String name, Font font, SpriteService spriteService, Runnable listener)
	{
		this.save = save;
		this.name = name;
		this.font = font;
		for (MonsterInstance mon : save.getParty())
		{
			MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
			if (species != null)
			{
				sprites.put(mon, spriteService.getSprite(species, SPRITE_SIZE, mon.isShiny(), icon ->
				{
					sprites.put(mon, icon);
					listener.run();
				}));
			}
		}
	}

	BufferedImage createImage()
	{
		BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = image.createGraphics();
		paint(g);
		g.dispose();
		return image;
	}

	void paint(Graphics2D graphics)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setPaint(new GradientPaint(0, 0, BG_TOP, 0, HEIGHT, BG_BOTTOM));
		g.fillRect(0, 0, WIDTH, HEIGHT);
		g.setColor(GOLD);
		g.setStroke(new BasicStroke(3f));
		g.drawRect(8, 8, WIDTH - 17, HEIGHT - 17);

		text(g, name, Font.BOLD, 34f, LIGHT, TEAM_X, 60, WIDTH - 250);
		String challenge = ChallengePreset.describe(save.getRules());
		text(g, challenge.equals(name) ? "" : save.getRules().isEmpty() ? "No challenge rules" : challenge, Font.PLAIN, 17f, GOLD, TEAM_X, 86, 460);
		RuleBadges.paint(g, font.deriveFont(Font.BOLD, 14f), save.getRules(), TEAM_X, 102, WIDTH - 2 * TEAM_X);
		rightText(g, "RUNETAMER", Font.BOLD, 20f, GOLD, 52);
		rightText(g, LocalDate.now().format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)), Font.PLAIN, 14f, MUTED, 74);

		for (int i = 0; i < PARTY_SIZE; i++)
		{
			paintMember(g, i < save.getParty().size() ? save.getParty().get(i) : null,
				TEAM_X + i % 3 * (SLOT_WIDTH + 8), TEAM_Y + i / 3 * (SLOT_HEIGHT + 8));
		}
		paintStats(g);
		if (save.isRunOver())
		{
			paintStamp(g);
		}
		g.dispose();
	}

	private void paintMember(Graphics2D graphics, MonsterInstance mon, int x, int y)
	{
		Graphics2D g = (Graphics2D) graphics.create(x, y, SLOT_WIDTH, SLOT_HEIGHT);
		g.setColor(SLOT);
		g.fillRect(0, 0, SLOT_WIDTH, SLOT_HEIGHT);
		if (mon == null)
		{
			g.setColor(SLOT_BORDER);
			g.setStroke(new BasicStroke(1f));
			g.drawRect(0, 0, SLOT_WIDTH - 1, SLOT_HEIGHT - 1);
			g.dispose();
			return;
		}
		if (mon.isShiny())
		{
			Radiance.paintGlow(g, SLOT_WIDTH / 2.0, 58, 62, 0);
		}
		Icon sprite = sprites.get(mon);
		if (sprite != null)
		{
			sprite.paintIcon(null, g, (SLOT_WIDTH - sprite.getIconWidth()) / 2, 58 - sprite.getIconHeight() / 2);
		}
		if (mon.isShiny())
		{
			Radiance.paintFrame(g, SLOT_WIDTH, SLOT_HEIGHT, 3, 0);
			Radiance.paintSparkles(g, new Rectangle2D.Double(22, 10, SLOT_WIDTH - 44, 96), 0.4, 9, 10);
		}
		else
		{
			g.setColor(SLOT_BORDER);
			g.setStroke(new BasicStroke(1f));
			g.drawRect(0, 0, SLOT_WIDTH - 1, SLOT_HEIGHT - 1);
		}
		centeredText(g, mon.getDisplayName(SpeciesRegistry.get(mon.getSpeciesId())), Font.BOLD, 15f, LIGHT, 126);
		centeredText(g, "Lv. " + mon.getLevel(), Font.PLAIN, 14f, MUTED, 146);
		g.dispose();
	}

	private void paintStats(Graphics2D g)
	{
		int crests = save.getBadges().size();
		int allCrests = GymRegistry.getBadgeCount();
		text(g, "Crests", Font.BOLD, 17f, GOLD, STATS_X, 170, 200);
		rightText(g, crests + " / " + allCrests, Font.BOLD, 17f, LIGHT, 170);
		int step = STATS_WIDTH / 9;
		for (int i = 0; i < allCrests; i++)
		{
			paintCrest(g, STATS_X + step * (i % 9) + step / 2.0, 196 + i / 9 * 34, i < crests);
		}

		int caught = save.getRuneDexCaught().size();
		int all = SpeciesRegistry.all().size();
		text(g, "Runepedia", Font.BOLD, 17f, GOLD, STATS_X, 272, 200);
		rightText(g, caught + " / " + all, Font.BOLD, 17f, LIGHT, 272);
		g.setColor(new Color(255, 255, 255, 28));
		g.fillRoundRect(STATS_X, 282, STATS_WIDTH, 16, 8, 8);
		if (caught > 0)
		{
			g.setPaint(new GradientPaint(STATS_X, 0, new Color(90, 190, 110), STATS_X + STATS_WIDTH, 0, new Color(235, 200, 80)));
			g.fillRoundRect(STATS_X, 282, Math.max(8, STATS_WIDTH * caught / all), 16, 8, 8);
		}

		int highest = save.getParty().stream().mapToInt(MonsterInstance::getLevel).max().orElse(0);
		String[][] stats = {
			{"Highest level", highest + (save.hasRule(ChallengeRule.LEVEL_CAP) ? " (cap " + Leveling.getCap(save) + ")" : "")},
			{"Radiants", String.valueOf(save.getRuneDexShiny().size())},
			{"Deaths", save.hasRule(ChallengeRule.PERMADEATH) || !save.getFallen().isEmpty() ? String.valueOf(save.getFallen().size()) : "-"},
			{"Battles won", String.valueOf(save.getTotalBattlesWon())},
			{"Monsters caught", String.valueOf(save.getTotalCaptures())},
			{"OSRS kills", String.valueOf(save.getTotalKills())}
		};
		List<TrainerData> champions = GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR);
		text(g, "Champions", Font.BOLD, 17f, GOLD, STATS_X, 326, 200);
		rightText(g, champions.stream().filter(save::hasBeaten).count() + " / " + champions.size(), Font.BOLD, 17f, LIGHT, 326);
		List<TrainerData> revealed = GymRegistry.getRevealed(TrainerData.Kind.ELITE_FOUR, save);
		int width = STATS_WIDTH / champions.size();
		for (int i = 0; i < champions.size(); i++)
		{
			boolean beaten = save.hasBeaten(champions.get(i));
			double x = STATS_X + width * (i + 0.5);
			paintCrown(g, x, 346, beaten);
			String[] words = champions.get(i).getName().split(" ");
			String label = revealed.contains(champions.get(i)) ? words[0].equals("Archmage") ? words[1] : words[0] : "???";
			g.setFont(font.deriveFont(beaten ? Font.BOLD : Font.PLAIN, 13f));
			g.setColor(beaten ? LIGHT : MUTED);
			g.drawString(label, (float) x - g.getFontMetrics().stringWidth(label) / 2f, 376);
		}

		for (int i = 0; i < stats.length; i++)
		{
			int y = 404 + i * 23;
			text(g, stats[i][0], Font.PLAIN, 17f, MUTED, STATS_X, y, 200);
			rightText(g, stats[i][1], Font.BOLD, 17f, "Deaths".equals(stats[i][0]) && !save.getFallen().isEmpty() ? RED : LIGHT, y);
		}
	}

	private static void paintCrown(Graphics2D g, double x, double y, boolean earned)
	{
		Path2D crown = new Path2D.Double();
		crown.moveTo(x - 14, y + 11);
		crown.lineTo(x - 17, y - 8);
		crown.lineTo(x - 7, y);
		crown.lineTo(x, y - 12);
		crown.lineTo(x + 7, y);
		crown.lineTo(x + 17, y - 8);
		crown.lineTo(x + 14, y + 11);
		crown.closePath();
		paintMedal(g, crown, x, y, earned);
	}

	private static void paintCrest(Graphics2D g, double x, double y, boolean earned)
	{
		Path2D shield = new Path2D.Double();
		shield.moveTo(x - 11, y - 12);
		shield.lineTo(x + 11, y - 12);
		shield.lineTo(x + 11, y);
		shield.quadTo(x + 9, y + 9, x, y + 14);
		shield.quadTo(x - 9, y + 9, x - 11, y);
		shield.closePath();
		paintMedal(g, shield, x, y, earned);
	}

	private static void paintMedal(Graphics2D g, Shape shape, double x, double y, boolean earned)
	{
		g.setStroke(new BasicStroke(2f));
		if (earned)
		{
			g.setPaint(new GradientPaint((float) x - 11, (float) y - 12, new Color(255, 230, 140), (float) x + 11, (float) y + 14, new Color(190, 125, 25)));
			g.fill(shape);
		}
		g.setColor(earned ? new Color(110, 70, 15) : new Color(255, 255, 255, 50));
		g.draw(shape);
	}

	private void paintStamp(Graphics2D graphics)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		g.rotate(Math.toRadians(-14), TEAM_X + 245, TEAM_Y + 160);
		g.setFont(font.deriveFont(Font.BOLD, 62f));
		FontMetrics metrics = g.getFontMetrics();
		int width = metrics.stringWidth("RUN OVER");
		int x = TEAM_X + 245 - width / 2;
		int y = TEAM_Y + 182;
		g.setColor(RED);
		g.setStroke(new BasicStroke(5f));
		g.drawRoundRect(x - 18, y - 60, width + 36, 78, 12, 12);
		g.drawString("RUN OVER", x, y);
		g.dispose();
	}

	private void text(Graphics2D g, String text, int style, float size, Color color, int x, int y, int maxWidth)
	{
		float shown = size;
		g.setFont(font.deriveFont(style, shown));
		while (g.getFontMetrics().stringWidth(text) > maxWidth && shown > 9)
		{
			g.setFont(font.deriveFont(style, --shown));
		}
		g.setColor(color);
		g.drawString(text, x, y);
	}

	private void rightText(Graphics2D g, String text, int style, float size, Color color, int y)
	{
		g.setFont(font.deriveFont(style, size));
		g.setColor(color);
		g.drawString(text, STATS_X + STATS_WIDTH - g.getFontMetrics().stringWidth(text), y);
	}

	private void centeredText(Graphics2D g, String text, int style, float size, Color color, int y)
	{
		float shown = size;
		g.setFont(font.deriveFont(style, shown));
		while (g.getFontMetrics().stringWidth(text) > SLOT_WIDTH - 12 && shown > 9)
		{
			g.setFont(font.deriveFont(style, --shown));
		}
		g.setColor(color);
		g.drawString(text, (SLOT_WIDTH - g.getFontMetrics().stringWidth(text)) / 2, y);
	}
}
