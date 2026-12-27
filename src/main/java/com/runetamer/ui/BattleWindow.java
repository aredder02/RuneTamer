package com.runetamer.ui;

import com.runetamer.battle.BattleEngine;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatusCondition;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;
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
import javax.swing.Timer;

public class BattleWindow extends JFrame
{
	private static final Color BG_DARK = new Color(30, 30, 30);
	private static final Color BG_CARD = new Color(44, 44, 44);
	private static final Color BG_FLASH = new Color(135, 42, 42);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color XP_BLUE = new Color(75, 155, 235);
	private static final Color TEXT_LIGHT = new Color(235, 235, 235);
	private static final Color TEXT_MUTED = new Color(175, 175, 175);

	private static final double[] SPEED_OPTIONS = {1.0, 1.75, 2.5, 4.0};
	private static final int BASE_TURN_DELAY_MS = 750;

	private final GameStateManager gameState;
	private final SpriteService spriteService;
	private BattleEngine engine;
	private Point dragOffset;
	private boolean turnInProgress;
	private Timer pendingTurnTimer;
	private Timer bounceTimer;
	private double bouncePhase;

	private final JLabel titleLabel = new JLabel("RuneTamer Battle");
	private final JButton speedBtn = new JButton("1x");

	private final JPanel enemyCard = new JPanel();
	private final JLabel enemySpriteLabel = new JLabel();
	private final JLabel enemyNameLabel = new JLabel();
	private final JLabel enemyMetaLabel = new JLabel();
	private final JProgressBar enemyHpBar = new JProgressBar();

	private final JPanel playerCard = new JPanel();
	private final JLabel playerSpriteLabel = new JLabel();
	private final JLabel playerNameLabel = new JLabel();
	private final JLabel playerMetaLabel = new JLabel();
	private final JProgressBar playerHpBar = new JProgressBar();
	private final JProgressBar playerXpBar = new JProgressBar();

	private final JTextArea logArea = new JTextArea(6, 36);
	private final JPanel movesGrid = new JPanel(new GridLayout(2, 2, 6, 6));
	private final JButton catchBtn = new JButton("Catch");
	private final JButton itemBtn = new JButton("Items");
	private final JButton switchBtn = new JButton("Switch");
	private final JButton fleeBtn = new JButton("Flee / Close");

	public BattleWindow(GameStateManager gameState, SpriteService spriteService)
	{
		super("RuneTamer Battle");
		this.gameState = gameState;
		this.spriteService = spriteService;
		setUndecorated(true);
		setAlwaysOnTop(true);
		setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
		setSize(435, 505);
		setLocationRelativeTo(null);

		JPanel root = new JPanel(new BorderLayout(8, 8));
		root.setBackground(BG_DARK);
		root.setBorder(BorderFactory.createLineBorder(ACCENT_GOLD, 2));

		root.add(buildHeader(), BorderLayout.NORTH);
		root.add(buildCenter(), BorderLayout.CENTER);
		root.add(buildControls(), BorderLayout.SOUTH);

		setContentPane(root);

		bounceTimer = new Timer(50, e -> stepBounce());
	}

	private JPanel buildHeader()
	{
		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(new Color(22, 22, 22));
		header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 6));

		titleLabel.setForeground(ACCENT_GOLD);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 13f));
		header.add(titleLabel, BorderLayout.WEST);

		JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
		rightControls.setOpaque(false);

		updateSpeedButtonLabel();
		speedBtn.setFocusable(false);
		speedBtn.setBackground(new Color(55, 70, 95));
		speedBtn.setForeground(Color.WHITE);
		speedBtn.setFont(speedBtn.getFont().deriveFont(Font.BOLD, 10f));
		speedBtn.setToolTipText("Toggle battle speed (1x / 1.75x / 2.5x / 4x)");
		speedBtn.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
		speedBtn.addActionListener(e -> cycleSpeed());
		rightControls.add(speedBtn);

		JButton closeBtn = new JButton("X");
		closeBtn.setFocusable(false);
		closeBtn.setBackground(new Color(70, 35, 35));
		closeBtn.setForeground(Color.WHITE);
		closeBtn.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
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
		int enemyOffset = (int) Math.round((Math.sin(bouncePhase) + 1.0) * 2.5); // 0..5 px
		int playerOffset = (int) Math.round((Math.sin(bouncePhase + Math.PI) + 1.0) * 2.5);
		enemySpriteLabel.setBorder(BorderFactory.createEmptyBorder(enemyOffset, 0, 5 - enemyOffset, 0));
		playerSpriteLabel.setBorder(BorderFactory.createEmptyBorder(playerOffset, 0, 5 - playerOffset, 0));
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
			turnInProgress = false;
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
		JPanel center = new JPanel();
		center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
		center.setBackground(BG_DARK);
		center.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

		setupCard(enemyCard, enemySpriteLabel, enemyNameLabel, enemyMetaLabel, enemyHpBar, null);
		setupCard(playerCard, playerSpriteLabel, playerNameLabel, playerMetaLabel, playerHpBar, playerXpBar);

		logArea.setEditable(false);
		logArea.setLineWrap(true);
		logArea.setWrapStyleWord(true);
		logArea.setBackground(new Color(20, 20, 20));
		logArea.setForeground(TEXT_LIGHT);
		logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
		JScrollPane logScroll = new JScrollPane(logArea);
		logScroll.setPreferredSize(new Dimension(395, 122));
		logScroll.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));

		center.add(enemyCard);
		center.add(Box.createVerticalStrut(8));
		center.add(playerCard);
		center.add(Box.createVerticalStrut(8));
		center.add(logScroll);
		return center;
	}

	private void setupCard(JPanel card, JLabel spriteLabel, JLabel nameLabel, JLabel metaLabel, JProgressBar hpBar, JProgressBar xpBar)
	{
		card.setLayout(new BorderLayout(8, 0));
		card.setBackground(BG_CARD);
		card.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(70, 70, 70)),
			BorderFactory.createEmptyBorder(6, 8, 6, 10)
		));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, xpBar != null ? 100 : 84));

		spriteLabel.setPreferredSize(new Dimension(56, 62));
		spriteLabel.setHorizontalAlignment(SwingConstants.CENTER);
		spriteLabel.setVerticalAlignment(SwingConstants.CENTER);
		card.add(spriteLabel, BorderLayout.WEST);

		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);

		nameLabel.setForeground(TEXT_LIGHT);
		nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 13f));
		metaLabel.setForeground(TEXT_MUTED);
		metaLabel.setFont(metaLabel.getFont().deriveFont(Font.PLAIN, 11f));

		hpBar.setStringPainted(true);
		hpBar.setPreferredSize(new Dimension(280, 18));
		hpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
		hpBar.setBorderPainted(false);

		info.add(nameLabel);
		info.add(Box.createVerticalStrut(2));
		info.add(metaLabel);
		info.add(Box.createVerticalStrut(4));
		info.add(hpBar);

		if (xpBar != null)
		{
			xpBar.setStringPainted(true);
			xpBar.setPreferredSize(new Dimension(280, 14));
			xpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
			xpBar.setBorderPainted(false);
			xpBar.setForeground(XP_BLUE);
			xpBar.setBackground(new Color(30, 38, 52));
			xpBar.setFont(xpBar.getFont().deriveFont(Font.BOLD, 9f));
			info.add(Box.createVerticalStrut(3));
			info.add(xpBar);
		}

		card.add(info, BorderLayout.CENTER);
	}

	private JPanel buildControls()
	{
		JPanel bottom = new JPanel(new BorderLayout(6, 6));
		bottom.setBackground(BG_DARK);
		bottom.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));

		movesGrid.setBackground(BG_DARK);
		bottom.add(movesGrid, BorderLayout.CENTER);

		JPanel actions = new JPanel(new GridLayout(1, 4, 6, 6));
		actions.setBackground(BG_DARK);
		styleActionBtn(catchBtn, new Color(55, 115, 70));
		styleActionBtn(itemBtn, new Color(65, 95, 145));
		styleActionBtn(switchBtn, new Color(115, 85, 50));
		styleActionBtn(fleeBtn, new Color(110, 50, 50));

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
			finishAndRefresh();
		});

		actions.add(catchBtn);
		actions.add(itemBtn);
		actions.add(switchBtn);
		actions.add(fleeBtn);
		bottom.add(actions, BorderLayout.SOUTH);
		return bottom;
	}

	private void styleActionBtn(JButton btn, Color bg)
	{
		btn.setBackground(bg);
		btn.setForeground(Color.WHITE);
		btn.setFocusable(false);
		btn.setFont(btn.getFont().deriveFont(Font.BOLD, 11f));
	}

	public void openBattle(BattleEngine newEngine)
	{
		cancelPendingTimer();
		turnInProgress = false;
		this.engine = newEngine;
		updateSpeedButtonLabel();
		refreshUi();
		setVisible(true);
		toFront();
	}

	private void runTurnWithDelay(boolean hasFollowUp)
	{
		if (hasFollowUp)
		{
			turnInProgress = true;
			finishAndRefresh();
			cancelPendingTimer();
			pendingTurnTimer = new Timer(getTurnDelayMs(), e ->
			{
				pendingTurnTimer = null;
				if (engine != null)
				{
					engine.executePendingAction();
				}
				turnInProgress = false;
				finishAndRefresh();
			});
			pendingTurnTimer.setRepeats(false);
			pendingTurnTimer.start();
		}
		else
		{
			turnInProgress = false;
			finishAndRefresh();
		}
	}

	private void finishAndRefresh()
	{
		gameState.save();
		gameState.notifyListeners();
		refreshUi();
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

		updateCard(enemy, enemySpecies, enemySpriteLabel, enemyNameLabel, enemyMetaLabel, enemyHpBar, null);
		updateCard(player, playerSpecies, playerSpriteLabel, playerNameLabel, playerMetaLabel, playerHpBar, playerXpBar);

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
					JButton btn = new JButton("<html><center><b>" + move.getName() + "</b><br><small>"
						+ move.getType().getDisplayName() + " | Pwr " + move.getPower()
						+ " | PP " + slot.getCurrentPp() + "/" + slot.getMaxPp() + "</small></center></html>");
					btn.setHorizontalAlignment(SwingConstants.CENTER);
					btn.setBackground(move.getType().getColor().darker());
					btn.setBorder(BorderFactory.createLineBorder(move.getType().getColor(), 1));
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

	private void updateCard(MonsterInstance mon, MonsterSpecies species, JLabel spriteLabel, JLabel nameLabel, JLabel metaLabel, JProgressBar hpBar, JProgressBar xpBar)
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
		spriteLabel.setIcon(spriteService.getSprite(species, 56, spriteLabel::setIcon));

		int maxHp = mon.getMaxHp(species);
		int curHp = Math.min(maxHp, mon.getCurrentHp());
		String status = mon.getStatus() == StatusCondition.NONE ? "" : " [" + mon.getStatus().getShortCode() + "]";
		nameLabel.setText(mon.getDisplayName(species) + "  Lv." + mon.getLevel() + status);

		String coloredTypes = RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType());
		metaLabel.setText("<html>" + coloredTypes + " &bull; " + mon.getAbility().getDisplayName() + " &bull; " + mon.getNature().getDisplayName() + "</html>");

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
			if (mon.getLevel() >= 99)
			{
				xpBar.setString("MAX LEVEL");
			}
			else
			{
				xpBar.setString("XP " + xpInto + " / " + xpNeeded);
			}
		}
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
		for (BallTier tier : BallTier.values())
		{
			int count = save.getBallCount(tier);
			JMenuItem item = new JMenuItem(tier.getDisplayName() + " (" + count + ") — " + tier.getBonusMultiplier() + "x");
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
