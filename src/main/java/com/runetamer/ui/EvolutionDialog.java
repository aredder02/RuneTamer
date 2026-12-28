package com.runetamer.ui;

import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.GameSound;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.service.SpriteService;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Plays the evolution of a monster: it turns white, changes shape faster and faster, and appears in its new form.
 * A click skips to the new form, and closes the window once that is shown.
 */
class EvolutionDialog extends JDialog
{
	private static final Color BG_CENTER = new Color(72, 62, 108);
	private static final Color BG_EDGE = new Color(20, 18, 30);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color TEXT_LIGHT = new Color(240, 240, 240);
	private static final Color TEXT_MUTED = new Color(180, 180, 180);
	private static final int WIDTH = 380;
	private static final int HEIGHT = 320;
	private static final int SPRITE_SIZE = 150;
	private static final int SPRITE_CENTER_Y = 130;
	private static final int FRAME_MS = 33;

	/** When each part of the animation ends, in milliseconds. */
	private static final int WHITEN_END = 1200;
	private static final int MORPH_END = 4000;
	private static final int REVEAL_END = 4900;
	private static final int CLOSE_AT = 9000;
	private static final int MORPH_SWAPS = GameSound.EVOLUTION_NOTES.size();
	private static final int SPARKLE_SOUND_AT = 5100;
	private static final int SPARKLES = 14;

	private final SpriteService spriteService;
	private final Consumer<GameSound> soundPlayer;
	private final EvolutionEvent evolution;
	private final boolean animated;
	private final Timer timer = new Timer(FRAME_MS, e -> step());
	private long startedAt = System.nanoTime();
	private int notesPlayed;
	private boolean revealed;
	private boolean sparkled;

	private EvolutionDialog(Component parent, SpriteService spriteService, Consumer<GameSound> soundPlayer, boolean animated, EvolutionEvent evolution)
	{
		super(WindowOwner.of(parent));
		this.animated = animated;
		if (!animated)
		{
			skipTo(REVEAL_END);
		}
		this.soundPlayer = soundPlayer;
		this.spriteService = spriteService;
		this.evolution = evolution;
		setTitle("Evolution");
		setResizable(false);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JPanel canvas = new JPanel()
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				paintFrame(g2, elapsedMs());
				g2.dispose();
			}
		};
		canvas.setPreferredSize(new Dimension(WIDTH, HEIGHT));
		canvas.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				if (elapsedMs() < MORPH_END)
				{
					skipTo(MORPH_END);
				}
				else
				{
					dispose();
				}
			}
		});
		setContentPane(canvas);
		pack();
		setLocationRelativeTo(parent);
	}

	private void skipTo(int ms)
	{
		startedAt = System.nanoTime() - ms * 1_000_000L;
	}

	/**
	 * Plays the evolutions one after another, or only shows the new forms if they are not animated.
	 */
	static void play(Component parent, SpriteService spriteService, Consumer<GameSound> soundPlayer, boolean animated, List<EvolutionEvent> evolutions)
	{
		if (evolutions.isEmpty())
		{
			return;
		}
		EvolutionDialog dialog = new EvolutionDialog(parent, spriteService, soundPlayer, animated, evolutions.get(0))
		{
			private boolean closed;

			@Override
			public void dispose()
			{
				super.dispose();
				if (!closed)
				{
					closed = true;
					play(parent, spriteService, soundPlayer, animated, evolutions.subList(1, evolutions.size()));
				}
			}
		};
		dialog.setVisible(true);
		if (animated)
		{
			soundPlayer.accept(GameSound.EVOLUTION_START);
		}
		dialog.timer.start();
	}

	@Override
	public void dispose()
	{
		timer.stop();
		super.dispose();
	}

	private void step()
	{
		if (elapsedMs() >= CLOSE_AT)
		{
			dispose();
			return;
		}
		if (elapsedMs() >= MORPH_END && !revealed)
		{
			revealed = true;
			soundPlayer.accept(GameSound.EVOLUTION_END);
		}
		if (elapsedMs() >= SPARKLE_SOUND_AT && !sparkled)
		{
			sparkled = true;
			soundPlayer.accept(GameSound.EVOLUTION_SPARKLE);
		}
		playNotes();
		repaint();
	}

	/**
	 * Plays a higher note every time the monster changes its shape.
	 */
	private void playNotes()
	{
		int ms = elapsedMs();
		if (ms < WHITEN_END || ms >= MORPH_END)
		{
			return;
		}
		int swaps = (int) getSwaps((ms - WHITEN_END) / (double) (MORPH_END - WHITEN_END));
		if (swaps >= notesPlayed && notesPlayed < MORPH_SWAPS)
		{
			soundPlayer.accept(GameSound.EVOLUTION_NOTES.get(swaps));
			notesPlayed = swaps + 1;
		}
	}

	/**
	 * How often the monster has changed its shape. Each swap between the two forms is shorter than the last.
	 */
	private static double getSwaps(double progress)
	{
		return progress * progress * MORPH_SWAPS;
	}

	private int elapsedMs()
	{
		return (int) ((System.nanoTime() - startedAt) / 1_000_000L);
	}

	private void paintFrame(Graphics2D g, int ms)
	{
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setPaint(new RadialGradientPaint(WIDTH / 2f, SPRITE_CENTER_Y, WIDTH * 0.62f, new float[]{0f, 1f}, new Color[]{BG_CENTER, BG_EDGE}));
		g.fillRect(0, 0, WIDTH, HEIGHT);

		if (ms < WHITEN_END)
		{
			// The old form slowly turns white
			drawSprite(g, evolution.getFrom(), 1.0, clamp((ms - 400) / (double) (WHITEN_END - 400)));
		}
		else if (ms < MORPH_END)
		{
			double progress = (ms - WHITEN_END) / (double) (MORPH_END - WHITEN_END);
			double swaps = getSwaps(progress);
			boolean showNew = (int) swaps % 2 == 1;
			double scale = 0.75 + 0.25 * Math.abs(Math.cos(Math.PI * (swaps - (int) swaps)));
			drawGlow(g, progress);
			drawSprite(g, showNew ? evolution.getTo() : evolution.getFrom(), scale, 1.0);
		}
		else
		{
			double reveal = clamp((ms - MORPH_END) / (double) (REVEAL_END - MORPH_END));
			drawGlow(g, 1.0 - reveal * 0.6);
			drawSprite(g, evolution.getTo(), 1.0, 1.0 - reveal);
			if (animated)
			{
				drawSparkles(g, ms - MORPH_END);
			}
			g.setColor(new Color(255, 255, 255, (int) (220 * (1.0 - reveal))));
			g.fillRect(0, 0, WIDTH, HEIGHT);
		}

		if (ms < MORPH_END)
		{
			drawCentered(g, evolution.getMonsterName() + " is taking a new form!", 256, 17f, Font.BOLD, TEXT_LIGHT);
			drawCentered(g, "Click to skip", 296, 12f, Font.PLAIN, TEXT_MUTED);
		}
		else
		{
			drawCentered(g, evolution.getMonsterName() + " evolved into", 246, 16f, Font.PLAIN, TEXT_LIGHT);
			drawCentered(g, evolution.getTo().getName() + "!", 272, 21f, Font.BOLD, ACCENT_GOLD);
			drawCentered(g, "Click to close", 300, 12f, Font.PLAIN, TEXT_MUTED);
		}
	}

	private static double clamp(double value)
	{
		return Math.max(0.0, Math.min(1.0, value));
	}

	/**
	 * Draws a sprite, blended towards a white silhouette.
	 */
	private void drawSprite(Graphics2D g, MonsterSpecies species, double scale, double white)
	{
		// Asked again every frame, because the image may still be loading at first
		ImageIcon icon = spriteService.getSprite(species, SPRITE_SIZE, evolution.isShiny(), null);
		int width = icon.getIconWidth();
		int height = icon.getIconHeight();
		BufferedImage frame = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D fg = frame.createGraphics();
		fg.drawImage(icon.getImage(), 0, 0, null);
		fg.setComposite(AlphaComposite.SrcAtop.derive((float) white));
		fg.setColor(Color.WHITE);
		fg.fillRect(0, 0, width, height);
		fg.dispose();

		int w = (int) (width * scale);
		int h = (int) (height * scale);
		g.drawImage((Image) frame, (WIDTH - w) / 2, SPRITE_CENTER_Y - h / 2, w, h, null);
	}

	private static void drawGlow(Graphics2D g, double strength)
	{
		float radius = (float) (70 + 70 * strength);
		Color inner = new Color(255, 255, 255, (int) (110 * strength));
		g.setPaint(new RadialGradientPaint(WIDTH / 2f, SPRITE_CENTER_Y, radius, new float[]{0f, 1f}, new Color[]{inner, new Color(255, 255, 255, 0)}));
		g.fillOval((int) (WIDTH / 2f - radius), (int) (SPRITE_CENTER_Y - radius), (int) (radius * 2), (int) (radius * 2));
	}

	private static void drawSparkles(Graphics2D g, int ms)
	{
		double progress = clamp(ms / 1600.0);
		if (progress >= 1.0)
		{
			return;
		}
		Composite original = g.getComposite();
		g.setComposite(AlphaComposite.SrcOver.derive((float) (1.0 - progress)));
		g.setColor(ACCENT_GOLD);
		for (int i = 0; i < SPARKLES; i++)
		{
			double angle = 2 * Math.PI * i / SPARKLES;
			double distance = 50 + (i % 2 == 0 ? 130 : 95) * progress;
			int x = (int) (WIDTH / 2.0 + Math.cos(angle) * distance);
			int y = (int) (SPRITE_CENTER_Y + Math.sin(angle) * distance);
			int size = i % 2 == 0 ? 7 : 5;
			g.fillPolygon(new int[]{x, x + size / 2, x, x - size / 2}, new int[]{y - size, y, y + size, y}, 4);
		}
		g.setComposite(original);
	}

	private static void drawCentered(Graphics2D g, String text, int baseline, float size, int style, Color color)
	{
		g.setColor(color);
		g.setFont(g.getFont().deriveFont(style, size));
		int width = g.getFontMetrics().stringWidth(text);
		if (width > WIDTH - 20)
		{
			g.setFont(g.getFont().deriveFont(size * (WIDTH - 20) / width));
			width = g.getFontMetrics().stringWidth(text);
		}
		g.drawString(text, (WIDTH - width) / 2, baseline);
	}
}
