package com.runetamer.ui;

import com.runetamer.battle.BattleAction;
import com.runetamer.battle.BattleEngine;
import com.runetamer.data.BossFrameRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.BossFrame;
import com.runetamer.model.GameSound;
import com.runetamer.model.ItemDefinition;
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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.Border;

public class BattleWindow extends JFrame
{
	private static final Color BG_DARK = new Color(28, 28, 30);
	private static final Color BG_CARD = new Color(42, 42, 46);
	private static final Color BG_FLASH = new Color(135, 42, 42);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color XP_BLUE = new Color(75, 155, 235);
	private static final Color TEXT_LIGHT = new Color(240, 240, 240);
	private static final Color TEXT_MUTED = new Color(180, 180, 180);

	private static final double[] SPEED_OPTIONS = {1.0, 1.75, 2.5, 4.0};
	private static final int BASE_TURN_DELAY_MS = 750;
	private static final int SPRITE_SIZE = 96;
	/** How long the animation of a move takes, compared to the delay between two turns. */
	private static final double ANIMATION_LENGTH = 1.1;
	/** Leaves room for the frame that bosses have, so that both cards line up. */
	private static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
		BorderFactory.createLineBorder(new Color(75, 75, 80)),
		BorderFactory.createEmptyBorder(BossFramePainter.INSET, BossFramePainter.INSET, BossFramePainter.INSET, BossFramePainter.INSET));

	private final GameStateManager gameState;
	private final SpriteService spriteService;
	private final Consumer<GameSound> soundPlayer;
	private final AttackAnimation animation = new AttackAnimation();
	private BattleEngine engine;
	private Point dragOffset;
	private boolean turnInProgress;
	private Timer pendingTurnTimer;
	private Timer bounceTimer;
	private double bouncePhase;

	private final JLabel titleLabel = new JLabel("RuneTamer Battle");
	private final JButton speedBtn = new JButton("1x");
	private final JButton soundBtn = new JButton();

	private final JPanel playerCard = new JPanel();
	private final JLabel playerTagLabel = new JLabel("YOUR UNIT", SwingConstants.CENTER);
	private final StatStageBar playerStatBar = new StatStageBar();
	private final JLabel playerSpriteLabel = new JLabel();
	private final JLabel playerNameLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel playerMetaLabel = new JLabel("", SwingConstants.CENTER);
	private final JProgressBar playerHpBar = new JProgressBar();
	private final JProgressBar playerXpBar = new JProgressBar();

	private BossFrame bossFrame;
	private BufferedImage bossFrameImage;
	private final JPanel enemyCard = new JPanel()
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
	private final JLabel enemySpriteLabel = new JLabel();
	private final JLabel enemyNameLabel = new JLabel("", SwingConstants.CENTER);
	private final JLabel enemyMetaLabel = new JLabel("", SwingConstants.CENTER);
	private final JProgressBar enemyHpBar = new JProgressBar();

	private final JTextArea logArea = new JTextArea(5, 50);
	private final JPanel movesGrid = new JPanel(new GridLayout(2, 2, 10, 10));
	private final JButton catchBtn = new JButton("Catch");
	private final JButton itemBtn = new JButton("Items");
	private final JButton switchBtn = new JButton("Switch");
	private final JButton fleeBtn = new JButton("Flee / Close");

	public BattleWindow(GameStateManager gameState, SpriteService spriteService, Consumer<GameSound> soundPlayer)
	{
		super("RuneTamer Battle");
		this.gameState = gameState;
		this.spriteService = spriteService;
		this.soundPlayer = soundPlayer;
		setUndecorated(true);
		setAlwaysOnTop(true);
		setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
		setSize(660, 625);
		setLocationRelativeTo(null);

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
		soundBtn.setToolTipText("Toggle the battle hit sound");
		soundBtn.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
		soundBtn.addActionListener(e ->
		{
			gameState.getSave().setBattleSoundMuted(!gameState.getSave().isBattleSoundMuted());
			gameState.save();
			updateSoundButtonLabel();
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

		JButton closeBtn = new JButton("X");
		closeBtn.setFocusable(false);
		closeBtn.setBackground(new Color(80, 35, 35));
		closeBtn.setForeground(Color.WHITE);
		closeBtn.setFont(closeBtn.getFont().deriveFont(Font.BOLD, 12f));
		closeBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
		closeBtn.addActionListener(e -> setVisible(false));
		rightControls.add(closeBtn);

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

	private void updateSpeedButtonLabel()
	{
		double speed = gameState.getSave().getBattleSpeed();
		String text = (speed == Math.floor(speed)) ? ((int) speed + "x") : (speed + "x");
		speedBtn.setText(text);
	}

	private int getTurnDelayMs()
	{
		double speed = gameState.getSave().getBattleSpeed();
		return Math.max(80, (int) Math.round(BASE_TURN_DELAY_MS / speed));
	}

	private void stepBounce()
	{
		double speed = gameState.getSave().getBattleSpeed();
		bouncePhase += 0.22 * Math.min(2.0, Math.sqrt(speed));
		int enemyOffset = (int) Math.round((Math.sin(bouncePhase) + 1.0) * 3.0); // 0..6 px
		int playerOffset = (int) Math.round((Math.sin(bouncePhase + Math.PI) + 1.0) * 3.0);
		enemySpriteLabel.setBorder(BorderFactory.createEmptyBorder(enemyOffset, 0, 6 - enemyOffset, 0));
		playerSpriteLabel.setBorder(BorderFactory.createEmptyBorder(playerOffset, 0, 6 - playerOffset, 0));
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
			cancelPendingTimer();
			animation.stop();
			if (turnInProgress)
			{
				turnInProgress = false;
				saveProgress();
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
		cancelPendingTimer();
		animation.stop();
		super.dispose();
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
		setupArenaUnit(playerCard, playerTagLabel, playerHpBar, playerXpBar, playerSpriteLabel, playerNameLabel, playerMetaLabel, playerStatBar);
		setupArenaUnit(enemyCard, enemyTagLabel, enemyHpBar, null, enemySpriteLabel, enemyNameLabel, enemyMetaLabel, enemyStatBar);
		arena.add(playerCard);
		arena.add(enemyCard);
		center.add(arena, BorderLayout.CENTER);

		// Battle Log
		logArea.setEditable(false);
		logArea.setLineWrap(true);
		logArea.setWrapStyleWord(true);
		logArea.setBackground(new Color(18, 18, 20));
		logArea.setForeground(TEXT_LIGHT);
		logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		JScrollPane logScroll = new JScrollPane(logArea);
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
		JLabel metaLabel,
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
			xpBar.setForeground(XP_BLUE);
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
		spriteLabel.setPreferredSize(new Dimension(SPRITE_SIZE, SPRITE_SIZE + 10));
		spriteLabel.setMinimumSize(new Dimension(SPRITE_SIZE, SPRITE_SIZE + 10));
		spriteLabel.setMaximumSize(new Dimension(SPRITE_SIZE, SPRITE_SIZE + 10));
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

		metaLabel.setForeground(TEXT_MUTED);
		metaLabel.setFont(metaLabel.getFont().deriveFont(Font.PLAIN, 12f));
		metaLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
		card.add(Box.createVerticalStrut(2));
		card.add(metaLabel);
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
			engine.executeFlee();
			saveProgress();
			refreshUi();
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
		cancelPendingTimer();
		animation.stop();
		turnInProgress = false;
		this.engine = newEngine;
		updateSpeedButtonLabel();
		updateSoundButtonLabel();
		refreshUi();
		setVisible(true);
		toFront();
	}

	/**
	 * Shows the action that the engine just executed, and then the follow-up action if there is one.
	 */
	private void runTurnWithDelay(boolean hasFollowUp)
	{
		turnInProgress = true;
		cancelPendingTimer();
		BattleAction action = engine.getLastAction();
		if (action == null)
		{
			finishAction(hasFollowUp);
			return;
		}
		setButtonsEnabled(false);
		Point player = getSpriteCenter(playerSpriteLabel);
		Point enemy = getSpriteCenter(enemySpriteLabel);
		animation.play(action.getMove(), action.isByPlayer() ? player : enemy, action.isByPlayer() ? enemy : player,
			getTurnDelayMs() * ANIMATION_LENGTH, () -> finishAction(hasFollowUp));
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
		BattleAction action = engine.getLastAction();
		if (action != null && action.isHit() && !gameState.getSave().isBattleSoundMuted())
		{
			soundPlayer.accept(GameSound.forHit(action.getEffectiveness()));
		}
		refreshUi();
		saveProgress();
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

	private void saveProgress()
	{
		gameState.save();
		gameState.notifyListeners();
		EvolutionDialog.play(this, spriteService, soundPlayer, engine.takeEvolutions());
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
			titleLabel.setText("Wild Encounter");
		}

		updateUnit(player, playerSpecies, playerSpriteLabel, playerNameLabel, playerMetaLabel, playerHpBar, playerXpBar);
		updateUnit(enemy, enemySpecies, enemySpriteLabel, enemyNameLabel, enemyMetaLabel, enemyHpBar, null);
		playerStatBar.setStages(player == null ? Collections.emptyMap() : engine.getStatStages(player));
		enemyStatBar.setStages(enemy == null ? Collections.emptyMap() : engine.getStatStages(enemy));
		updateBossFrame(enemySpecies);

		if (engine.isEnemyHitFlash())
		{
			flashCard(enemyCard);
		}
		if (engine.isPlayerHitFlash())
		{
			flashCard(playerCard);
		}

		StringBuilder sb = new StringBuilder();
		List<String> logLines = engine.getLog();
		for (String line : logLines)
		{
			sb.append(line).append("\n");
		}
		logArea.setText(sb.toString());
		logArea.setCaretPosition(logArea.getDocument().getLength());

		boolean ongoing = engine.getOutcome() == BattleEngine.Outcome.ONGOING;
		boolean canAct = ongoing && !turnInProgress;

		movesGrid.removeAll();
		if (player != null)
		{
			List<MoveSlot> slots = player.getMoves();
			for (int i = 0; i < 4; i++)
			{
				if (i < slots.size())
				{
					MoveSlot slot = slots.get(i);
					Move move = MoveRegistry.get(slot.getMoveId());
					final int idx = i;
					JButton btn = new JButton("<html><center><font size='4'><b>" + move.getName() + "</b></font><br>"
						+ (move.getCategory() == MoveCategory.STATUS ? "" : move.getType().getDisplayName() + " &bull; ")
						+ move.describePower() + " &bull; PP " + slot.getCurrentPp() + "/" + slot.getMaxPp() + "</center></html>");
					btn.setToolTipText(describeMove(move));
					btn.setHorizontalAlignment(SwingConstants.CENTER);
					btn.setBackground(move.getType().getColor().darker());
					btn.setBorder(BorderFactory.createLineBorder(move.getType().getColor(), 2));
					btn.setForeground(Color.WHITE);
					btn.setFocusable(false);
					btn.setEnabled(canAct && slot.getCurrentPp() > 0);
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
			catchBtn.setToolTipText("Trainer/Gym monsters cannot be caught.");
		}
		else if (isElite)
		{
			catchBtn.setToolTipText("Elite monsters cannot be caught!");
		}
		else
		{
			catchBtn.setToolTipText("Throw a RuneBall to capture this monster.");
		}
		itemBtn.setEnabled(canAct);
		switchBtn.setEnabled(canAct);
		fleeBtn.setEnabled(!turnInProgress);
		fleeBtn.setText(ongoing ? (engine.isTrainerBattle() ? "No Flee" : "Flee") : "Close");
	}

	private void updateBossFrame(MonsterSpecies species)
	{
		BossFrame frame = species == null ? null : BossFrameRegistry.get(species.getId());
		if (frame != bossFrame)
		{
			bossFrame = frame;
			bossFrameImage = null;
			enemyCard.repaint();
		}
		enemyTagLabel.setText(frame == null ? "ENEMY" : frame.getTitle().toUpperCase(Locale.ROOT));
		enemyTagLabel.setForeground(frame == null ? ACCENT_GOLD : frame.getTextColor());
	}

	private void updateUnit(MonsterInstance mon, MonsterSpecies species, JLabel spriteLabel, JLabel nameLabel, JLabel metaLabel, JProgressBar hpBar, JProgressBar xpBar)
	{
		if (mon == null || species == null)
		{
			spriteLabel.setIcon(null);
			nameLabel.setText("—");
			metaLabel.setText("");
			hpBar.setValue(0);
			if (xpBar != null)
			{
				xpBar.setValue(0);
			}
			return;
		}
		spriteLabel.setIcon(spriteService.getSprite(species, SPRITE_SIZE, mon.isShiny(), spriteLabel::setIcon));

		int maxHp = mon.getMaxHp(species);
		int curHp = Math.min(maxHp, mon.getCurrentHp());
		String status = mon.getStatus() == StatusCondition.NONE ? "" : " [" + mon.getStatus().getShortCode() + "]";
		nameLabel.setText(mon.getDisplayName(species) + "  Lv." + mon.getLevel() + status);

		String coloredTypes = RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType());
		metaLabel.setToolTipText(mon.getAbility().getDisplayName() + ": " + mon.getAbility().getDescription());
		metaLabel.setText("<html><center>" + coloredTypes + "<br>" + mon.getAbility().getDisplayName() + " &bull; " + mon.getNature().getDisplayName() + "</center></html>");

		hpBar.setMaximum(maxHp);
		hpBar.setValue(curHp);
		hpBar.setString(curHp + " / " + maxHp + " HP");
		double pct = maxHp == 0 ? 0 : (double) curHp / maxHp;
		if (pct > 0.5)
		{
			hpBar.setForeground(new Color(70, 185, 85));
		}
		else if (pct > 0.25)
		{
			hpBar.setForeground(new Color(225, 185, 55));
		}
		else
		{
			hpBar.setForeground(new Color(210, 65, 65));
		}

		if (xpBar != null)
		{
			int xpNeeded = mon.getXpNeededForCurrentLevel();
			int xpInto = mon.getXpIntoCurrentLevel();
			xpBar.setMaximum(xpNeeded);
			xpBar.setValue(Math.min(xpNeeded, xpInto));
			xpBar.setString(mon.getLevel() >= MonsterInstance.MAX_LEVEL ? "MAX LEVEL" : ("XP " + xpInto + " / " + xpNeeded));
		}
	}

	private static String describeMove(Move move)
	{
		String effects = move.describeEffects();
		return move.getType().getDisplayName() + ", " + move.getCategory().getDisplayName() + ", " + move.getAccuracy() + "% accuracy. "
			+ move.getDescription() + (effects.isEmpty() ? "" : " (" + effects + ")");
	}

	private void flashCard(JPanel card)
	{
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
			item.setEnabled(count > 0);
			item.addActionListener(e ->
			{
				boolean followUp = engine.executeThrowBall(tier);
				runTurnWithDelay(followUp);
			});
			menu.add(item);
		}
		menu.show(catchBtn, 0, -menu.getPreferredSize().height);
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
			if (def.getCategory() != ItemDefinition.Category.CONSUMABLE)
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
			JMenuItem item = new JMenuItem(m.getDisplayName(s) + " Lv." + m.getLevel() + " (" + m.getCurrentHp() + "/" + m.getMaxHp(s) + " HP)");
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
