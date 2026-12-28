package com.runetamer.ui;

import com.runetamer.battle.BattleAction;
import com.runetamer.RuneTamerConfig;
import com.runetamer.battle.BattleEngine;
import com.runetamer.battle.BallThrow;
import com.runetamer.data.BossFrameRegistry;
import com.runetamer.data.DeathSounds;
import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveEffects;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.BossFrame;
import com.runetamer.model.FallenMonster;
import com.runetamer.model.FieldEffect;
import com.runetamer.model.GameSound;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.Loot;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatusCondition;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;

public class BattleWindow extends JDialog
{
	private static final Color BG_DARK = new Color(28, 28, 30);
	private static final Color BG_CARD = new Color(42, 42, 46);
	private static final Color BG_FLASH = new Color(135, 42, 42);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color TEXT_LIGHT = new Color(240, 240, 240);
	private static final Color TEXT_MUTED = new Color(180, 180, 180);

	private static final double[] SPEED_OPTIONS = {1.0, 1.75, 2.5, 4.0};
	private static final int BASE_TURN_DELAY_MS = 750;
	private static final int WINDOW_WIDTH = 660;
	private static final int MIN_WINDOW_HEIGHT = 625;
	private static final int SPRITE_SIZE = 96;
	/** How long the animation of a move takes, compared to the delay between two turns. */
	private static final double ANIMATION_LENGTH = 1.1;
	/** How much longer the animation takes for every hit after the first. */
	private static final double EXTRA_HIT_LENGTH = 0.3;
	/** The same for a move that is not animated. */
	private static final double PLAIN_LENGTH = 0.4;
	/** How long it takes to see whether a catch worked if the orb is not animated. */
	private static final int PLAIN_THROW_MS = 500;
	/** How long a monster that was knocked out stays in view before the battle goes on. */
	private static final int FAINT_MS = 750;
	private static final int DEATH_SOUND_DELAY_MS = 200;
	/** How long the XP bar is in view before the monster evolves. */
	private static final int EVOLUTION_DELAY_MS = 1500;
	private static final int INTRO_MS = 1900;
	private static final int RADIANT_INTRO_MS = 2600;
	private static final int BURST_MS = 1000;
	private static final int BURST_RADIUS = 95;
	private static final Color FALLEN_COLOR = new Color(150, 150, 160);
	private static final Color FALLEN_TEXT = new Color(225, 225, 232);
	/** Leaves room for the frame that bosses have, so that both cards line up. */
	private static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
		BorderFactory.createLineBorder(new Color(75, 75, 80)),
		BorderFactory.createEmptyBorder(BossFramePainter.INSET, BossFramePainter.INSET, BossFramePainter.INSET, BossFramePainter.INSET));
	/** As wide as the other one, so that nothing moves. */
	private static final Border ELITE_CARD_BORDER = BorderFactory.createCompoundBorder(
		BorderFactory.createLineBorder(AlertStyle.ELITE.getColor(), 3),
		BorderFactory.createEmptyBorder(BossFramePainter.INSET - 2, BossFramePainter.INSET - 2, BossFramePainter.INSET - 2, BossFramePainter.INSET - 2));

	private final GameStateManager gameState;
	private final SpriteService spriteService;
	private final ItemImages itemImages;
	private final RuneTamerConfig config;
	private final GameAudio audio;
	private final Consumer<MonsterInstance> storedListener;
	private final BiConsumer<MonsterInstance, List<Loot>> eliteLootListener;
	private final Consumer<String> musicPlayer;
	private final BattleAnimation animation = new BattleAnimation();
	private BattleEngine engine;
	private Point dragOffset;
	private boolean turnInProgress;
	/** The monsters that were last shown alive, or null. */
	private MonsterInstance livingPlayer;
	private MonsterInstance livingEnemy;
	private Timer pendingTurnTimer;
	private Timer bounceTimer;
	private double bouncePhase;

	private final JLabel titleLabel = new JLabel("RuneTamer Battle");
	private final JButton speedBtn = new JButton("1x");
	private final JButton soundBtn = new JButton();

	private final ArenaCard playerCard = new ArenaCard();
	private final JLabel playerTagLabel = new JLabel("YOUR UNIT", SwingConstants.CENTER);
	private final StatStageBar playerStatBar = new StatStageBar();
	private final BattleSprite playerSpriteLabel = new BattleSprite();
	private final JLabel playerNameLabel = new JLabel("", SwingConstants.CENTER);
	private final TraitLabels playerTraits = new TraitLabels();
	private final HealthBar playerHpBar = new HealthBar(this::areBarsAnimated);
	private final ExperienceBar playerXpBar = new ExperienceBar(() -> play(GameSound.LEVEL_UP), this::areBarsAnimated);

	private BossFrame bossFrame;
	private BufferedImage bossFrameImage;
	private final ArenaCard enemyCard = new ArenaCard()
	{
		@Override
		protected void paintComponent(Graphics g)
		{
			super.paintComponent(g);
			if (bossFrame != null)
			{
				if (bossFrameImage == null || bossFrameImage.getWidth() != getWidth() || bossFrameImage.getHeight() != getHeight())
				{
					bossFrameImage = BossFramePainter.createImage(bossFrame, getWidth(), getHeight());
				}
				g.drawImage(bossFrameImage, 0, 0, null);
			}
		}
	};
	private final JLabel enemyTagLabel = new JLabel("ENEMY", SwingConstants.CENTER);
	private final StatStageBar enemyStatBar = new StatStageBar();
	private final BattleSprite enemySpriteLabel = new BattleSprite();
	private final JLabel enemyNameLabel = new JLabel("", SwingConstants.CENTER);
	private final TraitLabels enemyTraits = new TraitLabels();
	private final HealthBar enemyHpBar = new HealthBar(this::areBarsAnimated);

	private final BattleLogPane logPane = new BattleLogPane();
	private final JPanel movesGrid = new JPanel(new GridLayout(2, 2, 10, 10));
	private final JButton catchBtn = new JButton("Catch");
	private final JButton itemBtn = new JButton("Items");
	private final JButton switchBtn = new JButton("Switch");
	private final JButton fleeBtn = new JButton("Flee / Close");

	/**
	 * The types of a monster, and below them its ability and nature, which explain themselves in a tooltip.
	 */
	private static class TraitLabels extends JPanel
	{
		private final JLabel types = trait();
		private final JLabel ability = trait();
		private final JLabel nature = trait();

		private TraitLabels()
		{
			setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
			setOpaque(false);
			types.setAlignmentX(Component.CENTER_ALIGNMENT);
			add(types);
			JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 1));
			row.setOpaque(false);
			row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
			row.add(ability);
			JLabel dot = trait();
			dot.setText("\u2022");
			row.add(dot);
			row.add(nature);
			add(row);
		}

		private static JLabel trait()
		{
			JLabel label = new JLabel("", SwingConstants.CENTER);
			label.setForeground(TEXT_MUTED);
			label.setFont(label.getFont().deriveFont(Font.PLAIN, 12f));
			return label;
		}

		private void show(MonsterInstance mon, MonsterSpecies species)
		{
			setVisible(mon != null);
			if (mon == null)
			{
				return;
			}
			types.setText("<html>" + RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType()) + "</html>");
			ability.setText(mon.getAbility().getDisplayName());
			ability.setToolTipText("Ability - " + mon.getAbility().getDisplayName() + ": " + mon.getAbility().getDescription());
			nature.setText(mon.getNature().getDisplayName());
			nature.setToolTipText("Temperament - " + mon.getNature().getDisplayName() + ": " + mon.getNature().getSummary());
		}
	}

	/**
	 * The window stays above its owner, but not above other programs. The last listeners are told about caught monsters
	 * that went to the storage, what wild elites dropped, and which species needs its music, or null if there is no battle.
	 */
	public BattleWindow(
		Window owner,
		GameStateManager gameState,
		SpriteService spriteService,
		ItemImages itemImages,
		RuneTamerConfig config,
		GameAudio audio,
		Consumer<MonsterInstance> storedListener,
		BiConsumer<MonsterInstance, List<Loot>> eliteLootListener,
		Consumer<String> musicPlayer)
	{
		super(owner, "RuneTamer Battle");
		this.gameState = gameState;
		this.spriteService = spriteService;
		this.itemImages = itemImages;
		this.config = config;
		this.audio = audio;
		this.storedListener = storedListener;
		this.eliteLootListener = eliteLootListener;
		this.musicPlayer = musicPlayer;
		setUndecorated(true);
		// Only the button at the bottom closes it, so that nobody gets out of a battle without fleeing
		setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
		setSize(WINDOW_WIDTH, MIN_WINDOW_HEIGHT);
		setLocationRelativeTo(owner);

		JPanel root = new JPanel(new BorderLayout(10, 10));
		root.setBackground(BG_DARK);
		root.setBorder(BorderFactory.createLineBorder(ACCENT_GOLD, 2));

		root.add(buildHeader(), BorderLayout.NORTH);
		root.add(buildCenter(), BorderLayout.CENTER);
		root.add(buildControls(), BorderLayout.SOUTH);

		setContentPane(root);
		setGlassPane(animation);
		bounceTimer = new Timer(50, e -> stepBounce());
	}

	private JPanel buildHeader()
	{
		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(new Color(20, 20, 22));
		header.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 8));

		titleLabel.setForeground(ACCENT_GOLD);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 15f));
		header.add(titleLabel, BorderLayout.WEST);

		JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		rightControls.setOpaque(false);

		updateSoundButtonLabel();
		soundBtn.setFocusable(false);
		soundBtn.setBackground(new Color(55, 70, 95));
		soundBtn.setForeground(Color.WHITE);
		soundBtn.setFont(soundBtn.getFont().deriveFont(Font.BOLD, 12f));
		soundBtn.setToolTipText("Toggle the sounds of battles");
		soundBtn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
		soundBtn.addActionListener(e ->
		{
			gameState.getSave().setBattleSoundMuted(!gameState.getSave().isBattleSoundMuted());
			gameState.save();
			updateSoundButtonLabel();
			updateMusic();
		});
		rightControls.add(soundBtn);

		updateSpeedButtonLabel();
		speedBtn.setFocusable(false);
		speedBtn.setBackground(new Color(55, 70, 95));
		speedBtn.setForeground(Color.WHITE);
		speedBtn.setFont(speedBtn.getFont().deriveFont(Font.BOLD, 12f));
		speedBtn.setToolTipText("Toggle battle speed (1x / 1.75x / 2.5x / 4x)");
		speedBtn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
		speedBtn.addActionListener(e -> cycleSpeed());
		rightControls.add(speedBtn);

		header.add(rightControls, BorderLayout.EAST);

		// Draggable header
		header.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mousePressed(MouseEvent e)
			{
				dragOffset = e.getPoint();
			}
		});
		header.addMouseMotionListener(new MouseMotionAdapter()
		{
			@Override
			public void mouseDragged(MouseEvent e)
			{
				if (dragOffset != null)
				{
					Point p = getLocation();
					setLocation(p.x + e.getX() - dragOffset.x, p.y + e.getY() - dragOffset.y);
				}
			}
		});

		return header;
	}

	private void cycleSpeed()
	{
		double current = gameState.getSave().getBattleSpeed();
		int nextIdx = 0;
		for (int i = 0; i < SPEED_OPTIONS.length; i++)
		{
			if (Math.abs(SPEED_OPTIONS[i] - current) < 0.01)
			{
				nextIdx = (i + 1) % SPEED_OPTIONS.length;
				break;
			}
		}
		gameState.getSave().setBattleSpeed(SPEED_OPTIONS[nextIdx]);
		gameState.save();
		updateSpeedButtonLabel();
	}

	private void updateSoundButtonLabel()
	{
		soundBtn.setText(gameState.getSave().isBattleSoundMuted() ? "Sound: Off" : "Sound: On");
	}

	private void updateMusic()
	{
		boolean playing = engine != null && engine.getOutcome() == BattleEngine.Outcome.ONGOING && !gameState.getSave().isBattleSoundMuted();
		musicPlayer.accept(playing ? engine.getEnemyMon().getSpeciesId() : null);
	}

	private void updateSpeedButtonLabel()
	{
		double speed = gameState.getSave().getBattleSpeed();
		String text = (speed == Math.floor(speed)) ? ((int) speed + "x") : (speed + "x");
		speedBtn.setText(text);
	}

	private double getSpeed()
	{
		return gameState.getSave().getBattleSpeed();
	}

	private void play(GameSound sound)
	{
		if (!gameState.getSave().isBattleSoundMuted())
		{
			audio.play(sound);
		}
	}

	private boolean areBarsAnimated()
	{
		return config.barAnimations();
	}

	private int getTurnDelayMs()
	{
		double speed = getSpeed();
		return Math.max(80, (int) Math.round(BASE_TURN_DELAY_MS / speed));
	}

	private void stepBounce()
	{
		if (config.spriteAnimations())
		{
			bouncePhase += 0.22 * Math.min(2.0, Math.sqrt(getSpeed()));
		}
		else if (bouncePhase == 0)
		{
			return;
		}
		else
		{
			bouncePhase = 0;
		}
		int enemyOffset = (int) Math.round((Math.sin(bouncePhase) + 1.0) * 3.0); // 0..6 px
		int playerOffset = (int) Math.round((Math.sin(bouncePhase + Math.PI) + 1.0) * 3.0);
		enemySpriteLabel.setBorder(BorderFactory.createEmptyBorder(enemyOffset, 0, 6 - enemyOffset, 0));
		playerSpriteLabel.setBorder(BorderFactory.createEmptyBorder(playerOffset, 0, 6 - playerOffset, 0));
		if (playerCard.isRadiant())
		{
			playerCard.repaint();
		}
		if (enemyCard.isRadiant() || engine != null && engine.isWildRadiant())
		{
			enemyCard.repaint();
		}
	}

	@Override
	public void setVisible(boolean visible)
	{
		if (visible)
		{
			if (bounceTimer != null && !bounceTimer.isRunning())
			{
				bounceTimer.start();
			}
		}
		else
		{
			if (bounceTimer != null)
			{
				bounceTimer.stop();
			}
			stopAnimations();
			musicPlayer.accept(null);
			gameState.setInBattle(false);
			if (turnInProgress)
			{
				turnInProgress = false;
				saveProgress();
			}
			announceStored();
			showEvolutions();
			if (gameState.getSave().getWaitingMonster() != null)
			{
				SwingUtilities.invokeLater(() -> ReleaseDialog.placeWaitingMonster(getOwner(), gameState));
			}
		}
		super.setVisible(visible);
	}

	@Override
	public void dispose()
	{
		if (bounceTimer != null)
		{
			bounceTimer.stop();
		}
		stopAnimations();
		musicPlayer.accept(null);
		gameState.setInBattle(false);
		super.dispose();
	}

	private void stopAnimations()
	{
		cancelPendingTimer();
		animation.stop();
		playerHpBar.stop();
		enemyHpBar.stop();
		playerXpBar.stop();
	}

	private void cancelPendingTimer()
	{
		if (pendingTurnTimer != null)
		{
			pendingTurnTimer.stop();
			pendingTurnTimer = null;
		}
	}

	private JPanel buildCenter()
	{
		JPanel center = new JPanel(new BorderLayout(0, 10));
		center.setBackground(BG_DARK);
		center.setBorder(BorderFactory.createEmptyBorder(4, 14, 0, 14));

		// Side-by-side arena: Player LEFT, Enemy RIGHT
		JPanel arena = new JPanel(new GridLayout(1, 2, 16, 0));
		arena.setBackground(BG_DARK);
		setupArenaUnit(playerCard, playerTagLabel, playerHpBar, playerXpBar, playerSpriteLabel, playerNameLabel, playerTraits, playerStatBar);
		setupArenaUnit(enemyCard, enemyTagLabel, enemyHpBar, null, enemySpriteLabel, enemyNameLabel, enemyTraits, enemyStatBar);
		arena.add(playerCard);
		arena.add(enemyCard);
		center.add(arena, BorderLayout.CENTER);

		// Battle Log
		JScrollPane logScroll = new JScrollPane(logPane);
		logScroll.setPreferredSize(new Dimension(620, 105));
		logScroll.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));
		center.add(logScroll, BorderLayout.SOUTH);

		return center;
	}

	private void setupArenaUnit(
		JPanel card,
		JLabel sideTag,
		JProgressBar hpBar,
		JProgressBar xpBar,
		JLabel spriteLabel,
		JLabel nameLabel,
		TraitLabels traits,
		StatStageBar statBar)
	{
		card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
		card.setBackground(BG_CARD);
		card.setBorder(CARD_BORDER);

		sideTag.setForeground(ACCENT_GOLD);
		sideTag.setFont(sideTag.getFont().deriveFont(Font.BOLD, 10f));
		sideTag.setAlignmentX(Component.CENTER_ALIGNMENT);
		card.add(sideTag);
		card.add(Box.createVerticalStrut(4));

		// HP Bar ABOVE sprite
		hpBar.setStringPainted(true);
		hpBar.setPreferredSize(new Dimension(260, 20));
		hpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
		hpBar.setBorderPainted(false);
		hpBar.setFont(hpBar.getFont().deriveFont(Font.BOLD, 11f));
		hpBar.setAlignmentX(Component.CENTER_ALIGNMENT);
		card.add(hpBar);

		// XP Bar ABOVE sprite (player unit only)
		if (xpBar != null)
		{
			xpBar.setStringPainted(true);
			xpBar.setPreferredSize(new Dimension(260, 15));
			xpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 15));
			xpBar.setBorderPainted(false);
			xpBar.setBackground(new Color(28, 36, 50));
			xpBar.setFont(xpBar.getFont().deriveFont(Font.BOLD, 10f));
			xpBar.setAlignmentX(Component.CENTER_ALIGNMENT);
			card.add(Box.createVerticalStrut(3));
			card.add(xpBar);
		}
		else
		{
			card.add(Box.createVerticalStrut(18));
		}

		// Large bouncing sprite in the middle
		spriteLabel.setPreferredSize(new Dimension(SPRITE_SIZE + 2 * SpriteOutline.WIDTH, SPRITE_SIZE + 10));
		spriteLabel.setMinimumSize(new Dimension(SPRITE_SIZE + 2 * SpriteOutline.WIDTH, SPRITE_SIZE + 10));
		spriteLabel.setMaximumSize(new Dimension(SPRITE_SIZE + 2 * SpriteOutline.WIDTH, SPRITE_SIZE + 10));
		spriteLabel.setHorizontalAlignment(SwingConstants.CENTER);
		spriteLabel.setVerticalAlignment(SwingConstants.CENTER);
		spriteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		card.add(Box.createVerticalStrut(4));
		card.add(spriteLabel);
		card.add(Box.createVerticalStrut(4));

		// Name & Meta below sprite
		nameLabel.setForeground(TEXT_LIGHT);
		nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 14f));
		nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		card.add(nameLabel);

		traits.setAlignmentX(Component.CENTER_ALIGNMENT);
		card.add(Box.createVerticalStrut(2));
		card.add(traits);
		card.add(Box.createVerticalStrut(3));
		statBar.setAlignmentX(Component.CENTER_ALIGNMENT);
		card.add(statBar);
	}

	private JPanel buildControls()
	{
		JPanel bottom = new JPanel();
		bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
		bottom.setBackground(BG_DARK);
		bottom.setBorder(BorderFactory.createEmptyBorder(6, 36, 14, 36));

		movesGrid.setBackground(BG_DARK);
		movesGrid.setMaximumSize(new Dimension(560, 120));
		movesGrid.setPreferredSize(new Dimension(560, 114));
		movesGrid.setAlignmentX(Component.CENTER_ALIGNMENT);
		bottom.add(movesGrid);

		bottom.add(Box.createVerticalStrut(10));

		JPanel actions = new JPanel(new GridLayout(1, 4, 10, 0));
		actions.setBackground(BG_DARK);
		actions.setMaximumSize(new Dimension(560, 42));
		actions.setPreferredSize(new Dimension(560, 40));
		actions.setAlignmentX(Component.CENTER_ALIGNMENT);

		styleActionBtn(catchBtn, new Color(50, 120, 68));
		styleActionBtn(itemBtn, new Color(58, 95, 150));
		styleActionBtn(switchBtn, new Color(125, 90, 45));
		styleActionBtn(fleeBtn, new Color(120, 48, 48));

		catchBtn.addActionListener(e -> showBallMenu());
		itemBtn.addActionListener(e -> showItemMenu());
		switchBtn.addActionListener(e -> showSwitchMenu());
		fleeBtn.addActionListener(e ->
		{
			if (turnInProgress)
			{
				return;
			}
			if (engine == null || engine.getOutcome() != BattleEngine.Outcome.ONGOING)
			{
				setVisible(false);
				return;
			}
			boolean followUp = engine.executeFlee();
			if (engine.getOutcome() == BattleEngine.Outcome.FLED)
			{
				play(GameSound.FLEE);
			}
			runTurnWithDelay(followUp);
		});

		actions.add(catchBtn);
		actions.add(itemBtn);
		actions.add(switchBtn);
		actions.add(fleeBtn);
		bottom.add(actions);
		return bottom;
	}

	private void styleActionBtn(JButton btn, Color bg)
	{
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setFocusable(false);
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 13f));
	}

	public void openBattle(BattleEngine newEngine)
	{
		stopAnimations();
		announceStored();
		showEvolutions();
		turnInProgress = false;
		this.engine = newEngine;
		updateSpeedButtonLabel();
		updateSoundButtonLabel();
		refreshUi();
		// How much room the texts need depends on the font
		setSize(WINDOW_WIDTH, Math.max(getHeight(), getPreferredSize().height));
		setVisible(true);
		toFront();
		playIntro();
	}

	/**
	 * Announces a radiant or elite monster with a ribbon, as the window can hide the banner over the game.
	 */
	private void playIntro()
	{
		boolean elite = engine.isWildElite();
		if (engine.isWildRadiant() && config.radiantAlert())
		{
			AlertStyle style = AlertStyle.RADIANT;
			animation.play(new BattleAnimation.Clip(RADIANT_INTRO_MS, (g, time) ->
			{
				paintRibbon(g, time, elite ? "RADIANT ELITE!" : "RADIANT ENCOUNTER!", style.getColor(), style.getBrightColor());
				int centerY = getSpriteCenter(enemySpriteLabel).y;
				Radiance.paintSparkles(g, new Rectangle(0, centerY - 60, animation.getWidth(), 120), Radiance.now(), 34, 16);
			}));
		}
		else if (elite && config.eliteAlert())
		{
			animation.play(new BattleAnimation.Clip(INTRO_MS,
				(g, time) -> paintRibbon(g, time, "ELITE ENCOUNTER!", AlertStyle.ELITE.getColor(), AlertStyle.ELITE.getBrightColor())));
		}
	}

	/**
	 * Lets stars fly away from a radiant monster that was just sent out.
	 */
	private void playBurst(BattleSprite sprite)
	{
		if (config.spriteAnimations())
		{
			animation.play(new BattleAnimation.Clip(BURST_MS, (g, time) ->
			{
				Point center = getSpriteCenter(sprite);
				Radiance.paintBurst(g, center.x, center.y, BURST_RADIUS, time);
			}));
		}
	}

	private void announceFallen()
	{
		List<FallenMonster> fallen = engine.takeFallen();
		if (fallen.isEmpty() || !config.fallenAlert())
		{
			return;
		}
		String text = fallen.get(fallen.size() - 1).getName().toUpperCase(Locale.ROOT) + " HAS FALLEN";
		play(GameSound.FALLEN_ALERT);
		animation.play(new BattleAnimation.Clip(INTRO_MS, (g, time) -> paintRibbon(g, time, text, FALLEN_COLOR, FALLEN_TEXT)));
	}

	private void paintRibbon(Graphics2D g, double time, String text, Color color, Color textColor)
	{
		double visible = Math.max(0, Math.min(1.0, Math.min(time, 1.0 - time) * 6));
		int height = (int) (64 * visible);
		int centerY = getSpriteCenter(enemySpriteLabel).y;
		g.setComposite(AlphaComposite.SrcOver.derive((float) visible));
		g.setColor(new Color(color.getRed() / 6, color.getGreen() / 6, color.getBlue() / 6, 235));
		g.fillRect(0, centerY - height / 2, animation.getWidth(), height);
		g.setColor(color);
		g.fillRect(0, centerY - height / 2, animation.getWidth(), 3);
		g.fillRect(0, centerY + height / 2 - 3, animation.getWidth(), 3);
		g.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 30f));
		int x = (animation.getWidth() - g.getFontMetrics().stringWidth(text)) / 2;
		g.setColor(textColor);
		g.drawString(text, x, centerY + 11);
	}

	/**
	 * Shows the action that the engine just executed, and then the follow-up action if there is one.
	 */
	private void runTurnWithDelay(boolean hasFollowUp)
	{
		turnInProgress = true;
		cancelPendingTimer();
		Point player = getSpriteCenter(playerSpriteLabel);
		Point enemy = getSpriteCenter(enemySpriteLabel);
		BattleAction action = engine.getLastAction();
		BallThrow ballThrow = engine.getLastThrow();
		if (ballThrow != null)
		{
			setButtonsEnabled(false);
			throwBall(ballThrow, player, enemy, () -> finishAction(hasFollowUp));
		}
		else if (action != null)
		{
			setButtonsEnabled(false);
			attack(action, action.isByPlayer() ? player : enemy, action.isByPlayer() ? enemy : player, () -> showFainted(hasFollowUp));
		}
		else
		{
			finishAction(hasFollowUp);
		}
	}

	private void attack(BattleAction action, Point from, Point to, Runnable onEnd)
	{
		Move move = action.getMove();
		// A move that hits more than once is shown that many times, each time faster
		int hits = action.getHits();
		double duration = getTurnDelayMs() * (1.0 + (hits - 1) * EXTRA_HIT_LENGTH);
		BattleAnimation.Clip clip = config.moveAnimations()
			? new BattleAnimation.Clip(duration * ANIMATION_LENGTH, (g, time) ->
			{
				int hit = Math.min(hits - 1, (int) (time * hits));
				AttackPainter.paint(g, move, action.isCharging(), from, to, time * hits - hit);
			})
			: new BattleAnimation.Clip(duration * PLAIN_LENGTH, null);
		play(action.isCharging() ? GameSound.RAISE_STATS : MoveEffects.getStartSound(move));
		for (int i = 0; i < hits; i++)
		{
			if (i > 0)
			{
				clip.at((double) i / hits, () -> play(MoveEffects.getStartSound(move)));
			}
			if (action.isHit())
			{
				clip.at((i + AttackPainter.IMPACT) / hits, () -> play(MoveEffects.getHitSound(move, action.getEffectiveness())));
			}
		}
		animation.play(clip.at(1.0, onEnd));
	}

	private void throwBall(BallThrow ballThrow, Point from, Point to, Runnable onEnd)
	{
		play(GameSound.THROW_BALL);
		GameSound result = ballThrow.isCaught() ? GameSound.CAUGHT : GameSound.BROKE_FREE;
		if (!config.orbAnimations())
		{
			animation.play(new BattleAnimation.Clip(PLAIN_THROW_MS / getSpeed(), null).at(1.0, () -> play(result)).at(1.0, onEnd));
			return;
		}
		BallPainter painter = new BallPainter(ballThrow, from, to, enemySpriteLabel);
		BattleAnimation.Clip clip = new BattleAnimation.Clip(painter.getTotalMs() / getSpeed(), painter)
			.at(painter.getOpenTime(), () -> play(GameSound.BALL_CLOSE))
			.at(painter.getDecidedTime(), () -> play(result));
		for (int i = 0; i < ballThrow.getShakes(); i++)
		{
			clip.at(painter.getShakeTime(i), () -> play(GameSound.BALL_SHAKE));
		}
		animation.play(clip.at(1.0, onEnd));
	}

	/**
	 * Lets the monsters that were just knocked out fade before the battle goes on.
	 */
	private void showFainted(boolean hasFollowUp)
	{
		boolean playerFainted = livingPlayer != null && livingPlayer.isFainted();
		boolean enemyFainted = livingEnemy != null && livingEnemy.isFainted();
		if (!playerFainted && !enemyFainted)
		{
			finishAction(hasFollowUp);
			return;
		}
		if (playerFainted)
		{
			faint(livingPlayer, playerHpBar, playerSpriteLabel);
		}
		if (enemyFainted)
		{
			faint(livingEnemy, enemyHpBar, enemySpriteLabel);
		}
		animation.later(FAINT_MS / getSpeed(), () -> finishAction(hasFollowUp));
	}

	private void faint(MonsterInstance mon, HealthBar hpBar, BattleSprite sprite)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		hpBar.show(mon, 0, mon.getMaxHp(species), getSpeed());
		sprite.setFainted(true);
		animation.later(DEATH_SOUND_DELAY_MS / getSpeed(), () -> play(DeathSounds.get(species)));
	}

	private Point getSpriteCenter(JLabel spriteLabel)
	{
		return SwingUtilities.convertPoint(spriteLabel, spriteLabel.getWidth() / 2, spriteLabel.getHeight() / 2, animation);
	}

	private void setButtonsEnabled(boolean enabled)
	{
		for (Component button : movesGrid.getComponents())
		{
			button.setEnabled(enabled);
		}
		catchBtn.setEnabled(enabled);
		itemBtn.setEnabled(enabled);
		switchBtn.setEnabled(enabled);
		fleeBtn.setEnabled(enabled);
	}

	private void finishAction(boolean hasFollowUp)
	{
		turnInProgress = hasFollowUp;
		refreshUi();
		saveProgress();
		showLoot();
		announceStored();
		announceFallen();
		animation.later(EVOLUTION_DELAY_MS / Math.sqrt(getSpeed()), this::showEvolutions);
		if (hasFollowUp)
		{
			pendingTurnTimer = new Timer(getTurnDelayMs(), e ->
			{
				pendingTurnTimer = null;
				engine.executePendingAction();
				runTurnWithDelay(false);
			});
			pendingTurnTimer.setRepeats(false);
			pendingTurnTimer.start();
		}
	}

	private void announceStored()
	{
		MonsterInstance stored = engine == null ? null : engine.takeStored();
		if (stored != null)
		{
			storedListener.accept(stored);
		}
	}

	private void showLoot()
	{
		List<Loot> loot = engine.takeLoot();
		if (!loot.isEmpty())
		{
			if (engine.isWildElite())
			{
				eliteLootListener.accept(engine.getEnemyMon(), loot);
			}
			play(GameSound.LOOT);
			if (!config.lootAnimations())
			{
				return;
			}
			LootPainter painter = new LootPainter(loot, itemImages, getSpriteCenter(enemySpriteLabel), animation.getWidth());
			animation.play(new BattleAnimation.Clip(LootPainter.TOTAL_MS / Math.sqrt(getSpeed()), painter));
		}
	}

	private void showEvolutions()
	{
		if (engine != null)
		{
			EvolutionDialog.play(this, spriteService, audio, config.evolutionAnimations(), engine.takeEvolutions());
		}
	}

	private void saveProgress()
	{
		gameState.save();
		gameState.notifyListeners();
	}

	private void refreshUi()
	{
		if (engine == null)
		{
			return;
		}
		MonsterInstance enemy = engine.getEnemyMon();
		MonsterSpecies enemySpecies = engine.getEnemySpecies();
		MonsterInstance player = engine.getPlayerMon();
		MonsterSpecies playerSpecies = engine.getPlayerSpecies();

		if (engine.isTrainerBattle() && engine.getTrainer() != null)
		{
			titleLabel.setText(engine.getTrainer().getTitle() + " — " + engine.getTrainer().getName());
		}
		else
		{
			titleLabel.setText((engine.isWildRadiant() ? "Radiant " : "") + (engine.isWildElite() ? "Elite Encounter" : engine.isWildRadiant() ? "Encounter" : "Wild Encounter"));
		}

		updateUnit(player, playerSpecies, playerSpriteLabel, playerNameLabel, playerTraits, playerHpBar, playerXpBar);
		updateUnit(enemy, enemySpecies, enemySpriteLabel, enemyNameLabel, enemyTraits, enemyHpBar, null);
		BallThrow ballThrow = engine.getLastThrow();
		enemySpriteLabel.setBall(engine.getOutcome() == BattleEngine.Outcome.CAPTURED && ballThrow != null ? ballThrow.getBall() : null);
		livingPlayer = player == null || player.isFainted() ? null : player;
		livingEnemy = enemy == null || enemy.isFainted() ? null : enemy;
		showTags(playerTagLabel, "YOUR UNIT", player);
		playerStatBar.setStages(player == null ? Collections.emptyMap() : engine.getStatStages(player));
		enemyStatBar.setStages(enemy == null ? Collections.emptyMap() : engine.getStatStages(enemy));
		updateBossFrame(enemySpecies, enemy != null && enemy.isElite());
		playerCard.setRadiant(player != null && player.isShiny());
		// The red border of elites comes first, but they still shine
		enemyCard.setRadiant(enemy != null && enemy.isShiny() && !enemy.isElite());
		showTags(enemyTagLabel, enemyTagLabel.getText(), enemy);

		if (engine.isEnemyHitFlash())
		{
			flashCard(enemyCard);
		}
		if (engine.isPlayerHitFlash())
		{
			flashCard(playerCard);
		}

		logPane.showEntries(engine.getLogEntries());

		boolean ongoing = engine.getOutcome() == BattleEngine.Outcome.ONGOING;
		boolean canAct = ongoing && !turnInProgress;
		gameState.setInBattle(ongoing);
		updateMusic();

		movesGrid.removeAll();
		if (player != null)
		{
			List<MoveSlot> slots = player.getMoves();
			MoveSlot charging = engine.getChargingMove(player);
			boolean exhausted = engine.isExhausted(player);
			if (exhausted)
			{
				// Its only choice, whichever slot is passed to the engine
				slots = Collections.singletonList(new MoveSlot(MoveRegistry.LAST_EFFORT.getId(), 0));
			}
			for (int i = 0; i < 4; i++)
			{
				if (i < slots.size())
				{
					MoveSlot slot = slots.get(i);
					Move move = MoveRegistry.get(slot.getMoveId());
					final int idx = i;
					JButton btn = new JButton("<html><center><font size='4'><b>" + move.getName() + "</b></font>"
						+ (exhausted ? "" : " &bull; RP " + slot.getCurrentPp() + "/" + slot.getMaxPp()) + "<br>"
						+ (move.getCategory() == MoveCategory.STATUS
							? ""
							: move.getType().getDisplayName() + " &bull; " + move.getCategory().getDisplayName() + " &bull; ")
						+ shorten(move.describePower()) + "</center></html>");
					btn.setIcon(new MoveKindIcon(move.getCategory()));
					btn.setIconTextGap(8);
					btn.setToolTipText(describeMove(move));
					btn.setHorizontalAlignment(SwingConstants.CENTER);
					btn.setBackground(move.getType().getColor().darker());
					btn.setBorder(BorderFactory.createLineBorder(move.getType().getColor(), 2));
					btn.setForeground(Color.WHITE);
					btn.setFocusable(false);
					btn.setEnabled(canAct && (exhausted || (charging == null ? slot.getCurrentPp() > 0 && !engine.isLockedOut(player, slot) : charging == slot)));
					btn.addActionListener(e ->
					{
						boolean followUp = engine.beginMoveTurn(idx);
						runTurnWithDelay(followUp);
					});
					movesGrid.add(btn);
				}
				else
				{
					JButton empty = new JButton("—");
					empty.setEnabled(false);
					empty.setBackground(new Color(45, 45, 45));
					movesGrid.add(empty);
				}
			}
		}
		movesGrid.revalidate();
		movesGrid.repaint();

		boolean isElite = enemy != null && enemy.isElite();
		catchBtn.setEnabled(canAct && !engine.isTrainerBattle() && !isElite);
		if (engine.isTrainerBattle())
		{
			catchBtn.setToolTipText("Tamer/Arena monsters cannot be caught.");
		}
		else if (isElite)
		{
			catchBtn.setToolTipText("Elite monsters cannot be caught!");
		}
		else
		{
			catchBtn.setToolTipText("Throw a RuneOrb to capture this monster.");
		}
		itemBtn.setEnabled(canAct);
		switchBtn.setEnabled(canAct);
		fleeBtn.setEnabled(!turnInProgress);
		fleeBtn.setText(ongoing ? (engine.isTrainerBattle() ? "No Flee" : "Flee (" + engine.getFleeChance() + "%)") : "Close");
		fleeBtn.setToolTipText(!ongoing ? null : engine.isTrainerBattle()
			? "You can't flee from another tamer."
			: "Always works if your monster is at least as fast. Failing costs your turn.");
	}

	/**
	 * Shows what is on the side of a monster above its card.
	 */
	private void showTags(JLabel label, String title, MonsterInstance mon)
	{
		StringJoiner tags = new StringJoiner(" \u2022 ");
		StringJoiner tip = new StringJoiner("<br>", "<html>", "</html>");
		MoveSlot charging = mon == null ? null : engine.getChargingMove(mon);
		Map<FieldEffect, Integer> effects = mon == null ? Collections.emptyMap() : engine.getFieldEffects(mon);
		// There is only room for a few
		if (effects.size() + (charging == null ? 0 : 1) < 2)
		{
			tags.add(title);
		}
		if (charging != null)
		{
			tags.add("Charging");
			tip.add("Charging: uses " + MoveRegistry.get(charging.getMoveId()).getName() + " next and takes 25% less damage until then");
		}
		effects.forEach((effect, turns) ->
		{
			tags.add(effect.getDisplayName() + (turns > 0 ? " " + turns : ""));
			tip.add(effect.getDisplayName() + ": " + effect.getDescription() + (turns > 0 ? " (" + turns + " left)" : ""));
		});
		label.setText(tags.toString());
		label.setToolTipText(charging == null && effects.isEmpty() ? null : tip.toString());
	}

	private void updateBossFrame(MonsterSpecies species, boolean elite)
	{
		BossFrame frame = species == null ? null : BossFrameRegistry.get(species.getId());
		if (frame != bossFrame)
		{
			bossFrame = frame;
			bossFrameImage = null;
			enemyCard.repaint();
		}
		String title = frame == null ? "ENEMY" : frame.getTitle().toUpperCase(Locale.ROOT);
		enemyTagLabel.setText(elite ? "ELITE " + title : title);
		enemyTagLabel.setForeground(elite ? AlertStyle.ELITE.getColor() : frame == null ? ACCENT_GOLD : frame.getTextColor());
		enemyCard.setBorder(elite ? ELITE_CARD_BORDER : CARD_BORDER);
		enemySpriteLabel.setOutlineColor(elite ? AlertStyle.ELITE.getColor() : null);
	}

	private void updateUnit(MonsterInstance mon, MonsterSpecies species, BattleSprite spriteLabel, JLabel nameLabel, TraitLabels traits, HealthBar hpBar, ExperienceBar xpBar)
	{
		traits.show(species == null ? null : mon, species);
		if (mon == null || species == null)
		{
			spriteLabel.setIcon(null);
			nameLabel.setText("—");
			hpBar.show(null, 0, 1, getSpeed());
			return;
		}
		if (mon.isShiny() && !mon.isFainted() && spriteLabel.getMonster() != mon)
		{
			playBurst(spriteLabel);
		}
		spriteLabel.setMonster(mon);
		spriteLabel.setRadiant(mon.isShiny());
		spriteLabel.setIcon(spriteService.getSprite(species, SPRITE_SIZE, mon.isShiny(), icon ->
		{
			// Another monster may be out by the time the picture is loaded
			if (spriteLabel.getMonster() == mon && mon.getSpeciesId().equals(species.getId()))
			{
				spriteLabel.setIcon(icon);
			}
		}));

		int maxHp = mon.getMaxHp(species);
		int curHp = Math.min(maxHp, mon.getCurrentHp());
		String status = mon.getStatus() == StatusCondition.NONE ? ""
			: " " + ColoredText.color(mon.getStatus().getColor(), "[" + mon.getStatus().getShortCode() + "]");
		nameLabel.setText("<html>" + mon.getDisplayName(species) + "&nbsp; Lv." + mon.getLevel() + status + "</html>");

		spriteLabel.setFainted(mon.isFainted());
		hpBar.show(mon, curHp, maxHp, getSpeed());
		if (xpBar != null)
		{
			xpBar.show(mon, getSpeed());
		}
	}

	/**
	 * Shortens the names of stats, so that what a move does fits on its button.
	 */
	private static String shorten(String effects)
	{
		return effects.replace("Magic ", "M.").replace("Attack", "Atk").replace("Defence", "Def").replace(", foe -", ", -");
	}

	private static String describeMove(Move move)
	{
		String effects = move.describeEffects();
		return move.getType().getDisplayName() + ", " + move.getCategory().getDisplayName() + ", " + move.getAccuracy() + "% accuracy. "
			+ move.getDescription() + (effects.isEmpty() ? "" : " (" + effects + ")");
	}

	private void flashCard(JPanel card)
	{
		if (!config.spriteAnimations())
		{
			return;
		}
		card.setBackground(BG_FLASH);
		Timer timer = new Timer(180, e -> card.setBackground(BG_CARD));
		timer.setRepeats(false);
		timer.start();
	}

	private void showBallMenu()
	{
		if (engine == null || turnInProgress)
		{
			return;
		}
		JPopupMenu menu = new JPopupMenu();
		PlayerSave save = gameState.getSave();
		MonsterSpecies enemy = engine.getEnemySpecies();
		for (BallTier tier : BallTier.values())
		{
			int count = save.getBallCount(tier);
			double bonus = tier.getEffectiveMultiplier(enemy.getCatchRate(), SpeciesRegistry.isSlayerMonster(enemy.getId()));
			JMenuItem item = new JMenuItem(tier.getDisplayName() + " (" + count + ") — " + (tier.isGuaranteedCatch() ? tier.getEffectText() : Math.round(bonus * 100) / 100.0 + "x"));
			boolean unlocked = ItemLocks.isUnlocked(save, tier);
			item.setEnabled(count > 0 && unlocked);
			if (!unlocked)
			{
				showLock(item, ItemLocks.describeLock(tier.getRequiredBadges()));
			}
			item.addActionListener(e ->
			{
				boolean followUp = engine.executeThrowBall(tier);
				runTurnWithDelay(followUp);
			});
			menu.add(item);
		}
		menu.show(catchBtn, 0, -menu.getPreferredSize().height);
	}

	private static void showLock(JMenuItem item, String reason)
	{
		LockIcon icon = new LockIcon(14);
		item.setIcon(icon);
		item.setDisabledIcon(icon);
		item.setText(item.getText() + " (" + reason + ")");
	}

	private void showItemMenu()
	{
		if (engine == null || turnInProgress)
		{
			return;
		}
		JPopupMenu menu = new JPopupMenu();
		PlayerSave save = gameState.getSave();
		boolean any = false;
		for (ItemDefinition def : ItemRegistry.all())
		{
			if (def.getCategory() != ItemDefinition.Category.CONSUMABLE || def.getXpPercent() > 0)
			{
				continue;
			}
			int count = save.getItemCount(def.getId());
			if (count <= 0)
			{
				continue;
			}
			any = true;
			JMenuItem item = new JMenuItem(def.getName() + " (" + count + ") — " + def.getDescription());
			item.setEnabled(engine.canUseItem(def));
			if (!ItemLocks.isUnlocked(save, def))
			{
				showLock(item, ItemLocks.describeLock(def));
			}
			item.addActionListener(e ->
			{
				boolean followUp = engine.executeUseItem(def.getId());
				runTurnWithDelay(followUp);
			});
			menu.add(item);
		}
		if (!any)
		{
			JMenuItem none = new JMenuItem("No consumables owned");
			none.setEnabled(false);
			menu.add(none);
		}
		menu.show(itemBtn, 0, -menu.getPreferredSize().height);
	}

	private void showSwitchMenu()
	{
		if (engine == null || turnInProgress)
		{
			return;
		}
		JPopupMenu menu = new JPopupMenu();
		List<MonsterInstance> party = gameState.getSave().getParty();
		for (int i = 0; i < party.size(); i++)
		{
			MonsterInstance m = party.get(i);
			MonsterSpecies s = SpeciesRegistry.get(m.getSpeciesId());
			final int idx = i;
			JMenuItem item = new JMenuItem(ColoredText.monster(m, s));
			item.setEnabled(m != engine.getPlayerMon() && !m.isFainted());
			item.addActionListener(e ->
			{
				boolean followUp = engine.executeSwitchMonster(idx);
				runTurnWithDelay(followUp);
			});
			menu.add(item);
		}
		menu.show(switchBtn, 0, -menu.getPreferredSize().height);
	}
}
