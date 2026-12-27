package com.runetamer.ui;

import com.runetamer.battle.BattleEngine;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.ItemRegistry.CraftingRecipe;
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
import com.runetamer.model.StatType;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

public class RuneTamerPanel extends PluginPanel
{
	private static final Color ACCENT = new Color(235, 185, 65);
	private static final Color CARD_BG = new Color(45, 45, 45);
	private static final Color TEXT_LIGHT = new Color(230, 230, 230);
	private static final Color TEXT_MUTED = new Color(165, 165, 165);

	private final GameStateManager gameState;
	private final BattleWindow battleWindow;
	private final SpriteService spriteService;
	private final Supplier<Integer> shinyOddsSupplier;
	private final Supplier<Integer> eliteOddsSupplier;

	private final JLabel coinLabel = new JLabel();
	private final JTabbedPane tabs = new JTabbedPane();
	private final JPanel partyPanel = createScrollContent();
	private final JPanel encountersPanel = createScrollContent();
	private final JPanel dexPanel = createScrollContent();
	private final JPanel craftPanel = createScrollContent();
	private final JPanel challengePanel = createScrollContent();

	private final Runnable stateListener = () -> SwingUtilities.invokeLater(this::refreshAll);

	public RuneTamerPanel(
		GameStateManager gameState,
		BattleWindow battleWindow,
		SpriteService spriteService,
		Supplier<Integer> shinyOddsSupplier,
		Supplier<Integer> eliteOddsSupplier)
	{
		super(false);
		this.gameState = gameState;
		this.battleWindow = battleWindow;
		this.spriteService = spriteService;
		this.shinyOddsSupplier = shinyOddsSupplier;
		this.eliteOddsSupplier = eliteOddsSupplier;

		setLayout(new BorderLayout(0, 6));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		JLabel title = new JLabel("RuneTamer");
		title.setForeground(ACCENT);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
		coinLabel.setForeground(TEXT_LIGHT);
		coinLabel.setFont(coinLabel.getFont().deriveFont(Font.BOLD, 11f));
		header.add(title, BorderLayout.WEST);
		header.add(coinLabel, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);

		tabs.setFont(tabs.getFont().deriveFont(Font.PLAIN, 10f));
		tabs.addTab("Party", wrapScroll(partyPanel));
		tabs.addTab("Battle", wrapScroll(encountersPanel));
		tabs.addTab("Dex", wrapScroll(dexPanel));
		tabs.addTab("Craft", wrapScroll(craftPanel));
		tabs.addTab("More", wrapScroll(challengePanel));
		add(tabs, BorderLayout.CENTER);

		gameState.addListener(stateListener);
		refreshAll();
	}

	public void dispose()
	{
		gameState.removeListener(stateListener);
	}

	private JPanel createScrollContent()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(ColorScheme.DARK_GRAY_COLOR);
		p.setBorder(BorderFactory.createEmptyBorder(4, 2, 8, 2));
		return p;
	}

	private JScrollPane wrapScroll(JPanel panel)
	{
		JScrollPane sp = new JScrollPane(panel);
		sp.setBorder(BorderFactory.createEmptyBorder());
		sp.getVerticalScrollBar().setUnitIncrement(16);
		sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		return sp;
	}

	public void refreshAll()
	{
		PlayerSave save = gameState.getSave();
		coinLabel.setText(save.getCoins() + " gp  |  " + save.getBadges().size() + "/4 Badges");
		rebuildPartyTab(save);
		rebuildEncountersTab(save);
		rebuildDexTab(save);
		rebuildCraftTab(save);
		rebuildChallengeTab(save);
	}

	private void rebuildPartyTab(PlayerSave save)
	{
		partyPanel.removeAll();
		if (!save.isStarterChosen())
		{
			partyPanel.add(sectionLabel("Choose Your Lv.5 Starter"));
			partyPanel.add(Box.createVerticalStrut(4));
			for (MonsterSpecies starter : SpeciesRegistry.getStarters())
			{
				JPanel card = cardPanel();
				card.add(boldLabel(starter.getName()));
				card.add(mutedLabel(RuneType.formatColoredTypes(starter.getPrimaryType(), starter.getSecondaryType())));
				card.add(mutedLabel(starter.getDescription()));
				JButton pick = smallButton("Pick " + starter.getName());
				pick.addActionListener(e -> gameState.chooseStarter(starter.getId()));
				card.add(Box.createVerticalStrut(4));
				card.add(pick);
				partyPanel.add(card);
				partyPanel.add(Box.createVerticalStrut(6));
			}
			partyPanel.revalidate();
			partyPanel.repaint();
			return;
		}

		JButton healBtn = smallButton("Heal Party (Free)");
		healBtn.setBackground(new Color(45, 110, 65));
		healBtn.setForeground(Color.WHITE);
		healBtn.addActionListener(e -> gameState.healAllParty());
		partyPanel.add(healBtn);
		partyPanel.add(Box.createVerticalStrut(6));

		List<MonsterInstance> party = save.getParty();
		for (int i = 0; i < party.size(); i++)
		{
			MonsterInstance mon = party.get(i);
			MonsterSpecies sp = SpeciesRegistry.get(mon.getSpeciesId());
			if (sp == null)
			{
				continue;
			}
			final int idx = i;
			JPanel card = cardPanel();
			String leadTag = (i == 0) ? " [LEAD]" : "";
			JLabel headerRow = boldLabel(mon.getDisplayName(sp) + " Lv." + mon.getLevel() + leadTag);
			headerRow.setIcon(spriteService.getSprite(sp, 32, headerRow::setIcon));
			headerRow.setIconTextGap(6);
			card.add(headerRow);
			String coloredTypes = RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType());
			card.add(mutedLabel(coloredTypes + " &bull; HP " + mon.getCurrentHp() + "/" + mon.getMaxHp(sp)));

			// XP Progress Bar
			JProgressBar xpBar = new JProgressBar();
			int xpNeeded = mon.getXpNeededForCurrentLevel();
			int xpInto = mon.getXpIntoCurrentLevel();
			xpBar.setMaximum(xpNeeded);
			xpBar.setValue(Math.min(xpNeeded, xpInto));
			xpBar.setStringPainted(true);
			xpBar.setString(mon.getLevel() >= 99 ? "MAX LEVEL" : ("XP " + xpInto + " / " + xpNeeded));
			xpBar.setForeground(new Color(75, 155, 235));
			xpBar.setBackground(new Color(30, 38, 52));
			xpBar.setBorderPainted(false);
			xpBar.setFont(xpBar.getFont().deriveFont(Font.BOLD, 9f));
			xpBar.setPreferredSize(new Dimension(180, 13));
			xpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 13));
			xpBar.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(Box.createVerticalStrut(2));
			card.add(xpBar);
			card.add(Box.createVerticalStrut(2));
			card.add(mutedLabel("Nature: " + mon.getNature().getDisplayName() + " (" + mon.getNature().getSummary() + ")"));
			card.add(mutedLabel("Ability: " + mon.getAbility().getDisplayName()));
			card.add(mutedLabel(
				"ATK " + mon.getStat(sp, StatType.ATK)
					+ " | DEF " + mon.getStat(sp, StatType.DEF)
					+ " | MAG " + mon.getStat(sp, StatType.MAG_ATK)
					+ " | MDEF " + mon.getStat(sp, StatType.MAG_DEF)
					+ " | SPD " + mon.getStat(sp, StatType.SPEED)
			));

			if (mon.getHeldItemId() != null)
			{
				ItemDefinition held = ItemRegistry.get(mon.getHeldItemId());
				if (held != null)
				{
					card.add(mutedLabel("Held: " + held.getName()));
				}
			}

			StringBuilder movesStr = new StringBuilder("Moves: ");
			for (int m = 0; m < mon.getMoves().size(); m++)
			{
				MoveSlot slot = mon.getMoves().get(m);
				Move mv = MoveRegistry.get(slot.getMoveId());
				if (m > 0)
				{
					movesStr.append(", ");
				}
				movesStr.append(mv.getName()).append(" (").append(slot.getCurrentPp()).append(")");
			}
			card.add(mutedLabel(movesStr.toString()));

			JPanel btnRow = new JPanel(new GridLayout(1, 2, 4, 0));
			btnRow.setBackground(CARD_BG);
			btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
			if (i > 0)
			{
				JButton leadBtn = smallButton("Set Lead");
				leadBtn.addActionListener(e -> gameState.moveToLead(idx));
				btnRow.add(leadBtn);
			}
			if (sp.getHiddenEvolutionId() != null && save.getItemCount("gilded_shard") > 0)
			{
				JButton evoBtn = smallButton("Hidden Evolve");
				evoBtn.addActionListener(e -> gameState.triggerHiddenEvolution(idx));
				btnRow.add(evoBtn);
			}
			if (btnRow.getComponentCount() > 0)
			{
				card.add(Box.createVerticalStrut(4));
				card.add(btnRow);
			}

			partyPanel.add(card);
			partyPanel.add(Box.createVerticalStrut(6));
		}

		partyPanel.add(mutedLabel("Storage Box: " + save.getStorage().size() + " monsters"));
		partyPanel.revalidate();
		partyPanel.repaint();
	}

	private void rebuildEncountersTab(PlayerSave save)
	{
		encountersPanel.removeAll();
		if (!save.isStarterChosen())
		{
			encountersPanel.add(mutedLabel("Pick a starter in the Party tab first."));
			encountersPanel.revalidate();
			encountersPanel.repaint();
			return;
		}

		// Roaming / Mythic
		if (save.getRoamingSpeciesId() != null)
		{
			MonsterSpecies roamer = SpeciesRegistry.get(save.getRoamingSpeciesId());
			if (roamer != null)
			{
				JPanel card = cardPanel();
				card.add(boldLabel("Roaming: " + roamer.getName() + "!"));
				card.add(mutedLabel(RuneType.formatColoredTypes(roamer.getPrimaryType(), roamer.getSecondaryType()) + " &bull; Rare encounter across Gielinor"));
				JButton fight = smallButton("Fight Roamer");
				fight.addActionListener(e -> launch(gameState.startRoamingEncounter(shinyOddsSupplier.get(), eliteOddsSupplier.get())));
				card.add(fight);
				encountersPanel.add(card);
				encountersPanel.add(Box.createVerticalStrut(6));
			}
		}

		int lures = save.getItemCount("mythic_lure");
		if (lures > 0)
		{
			JPanel card = cardPanel();
			card.add(boldLabel("Mythic Lure (" + lures + ")"));
			card.add(mutedLabel("Summons Zulrah, Vorkath, or TzTok-Jad."));
			JButton useLure = smallButton("Activate Mythic Lure");
			useLure.addActionListener(e -> launch(gameState.startMythicLureEncounter(shinyOddsSupplier.get())));
			card.add(useLure);
			encountersPanel.add(card);
			encountersPanel.add(Box.createVerticalStrut(6));
		}

		// Banked Encounters
		encountersPanel.add(sectionLabel("Banked Encounters (from OSRS kills)"));
		if (save.getBankedEncounters().isEmpty())
		{
			encountersPanel.add(mutedLabel("Defeat OSRS NPCs (Goblins, Cows, Giants, Dragons...) to bank tokens!"));
		}
		else
		{
			for (Map.Entry<String, Integer> entry : save.getBankedEncounters().entrySet())
			{
				MonsterSpecies sp = SpeciesRegistry.get(entry.getKey());
				if (sp == null)
				{
					continue;
				}
				JPanel card = cardPanel();
				card.add(boldLabel(sp.getName() + "  x" + entry.getValue()));
				card.add(mutedLabel(RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType())));
				JButton fight = smallButton("Fight");
				fight.addActionListener(e -> launch(gameState.startBankedEncounter(sp.getId(), shinyOddsSupplier.get(), eliteOddsSupplier.get())));
				card.add(fight);
				encountersPanel.add(card);
				encountersPanel.add(Box.createVerticalStrut(4));
			}
		}

		encountersPanel.add(Box.createVerticalStrut(6));
		JButton practice = smallButton("Practice Battle (Random Goblin)");
		practice.addActionListener(e -> launch(gameState.startPracticeEncounter("goblin", shinyOddsSupplier.get(), eliteOddsSupplier.get())));
		encountersPanel.add(practice);

		// Gyms
		encountersPanel.add(Box.createVerticalStrut(10));
		encountersPanel.add(sectionLabel("Gyms"));
		for (TrainerData gym : GymRegistry.getGyms())
		{
			JPanel card = cardPanel();
			boolean beaten = save.getBadges().contains(gym.getBadgeName());
			boolean unlocked = save.getBadges().size() >= gym.getRequiredBadges();
			card.add(boldLabel(gym.getTitle() + (beaten ? " ✓" : "")));
			card.add(mutedLabel(gym.getName() + " • Reward: " + gym.getBadgeName() + " & " + gym.getCoinReward() + " gp"));
			JButton btn = smallButton(unlocked ? (beaten ? "Rematch" : "Challenge") : "Requires " + gym.getRequiredBadges() + " Badges");
			btn.setEnabled(unlocked);
			btn.addActionListener(e -> launch(gameState.startTrainerBattle(gym.getId())));
			card.add(btn);
			encountersPanel.add(card);
			encountersPanel.add(Box.createVerticalStrut(4));
		}

		// Elite Four
		encountersPanel.add(Box.createVerticalStrut(10));
		encountersPanel.add(sectionLabel("Elite Four Gauntlet"));
		for (TrainerData e4 : GymRegistry.getEliteFour())
		{
			JPanel card = cardPanel();
			boolean beaten = save.getEliteFourDefeated().contains(e4.getId());
			boolean unlocked = save.getBadges().size() >= e4.getRequiredBadges();
			card.add(boldLabel(e4.getTitle() + (beaten ? " ✓" : "")));
			card.add(mutedLabel(e4.getName() + " • Reward: " + e4.getCoinReward() + " gp"));
			JButton btn = smallButton(unlocked ? (beaten ? "Rematch" : "Challenge") : "Requires 4 Badges");
			btn.setEnabled(unlocked);
			btn.addActionListener(e -> launch(gameState.startTrainerBattle(e4.getId())));
			card.add(btn);
			encountersPanel.add(card);
			encountersPanel.add(Box.createVerticalStrut(4));
		}

		encountersPanel.revalidate();
		encountersPanel.repaint();
	}

	private void rebuildDexTab(PlayerSave save)
	{
		dexPanel.removeAll();
		List<MonsterSpecies> all = SpeciesRegistry.all();
		dexPanel.add(sectionLabel("RuneDex: " + save.getRuneDexCaught().size() + "/" + all.size() + " Caught"));
		dexPanel.add(mutedLabel("Seen: " + save.getRuneDexSeen().size() + "  •  Shinies: " + save.getRuneDexShiny().size()));
		dexPanel.add(Box.createVerticalStrut(6));

		for (MonsterSpecies sp : all)
		{
			boolean seen = save.getRuneDexSeen().contains(sp.getId());
			boolean caught = save.getRuneDexCaught().contains(sp.getId());
			boolean shiny = save.getRuneDexShiny().contains(sp.getId());
			String prefix = String.format("#%02d ", sp.getDexNumber());
			String mark = (caught ? " [C]" : (seen ? " [S]" : "")) + (shiny ? " ★" : "");

			JPanel card = cardPanel();
			JLabel dexLabel = boldLabel(prefix + (seen || caught ? sp.getName() : "???") + mark);
			if (seen || caught)
			{
				dexLabel.setIcon(spriteService.getSprite(sp, 28, dexLabel::setIcon));
				dexLabel.setIconTextGap(6);
			}
			card.add(dexLabel);
			if (seen || caught)
			{
				card.add(mutedLabel(RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType()) + " &bull; Catch Rate: " + sp.getCatchRate()));
			}
			dexPanel.add(card);
			dexPanel.add(Box.createVerticalStrut(3));
		}

		dexPanel.revalidate();
		dexPanel.repaint();
	}

	private void rebuildCraftTab(PlayerSave save)
	{
		craftPanel.removeAll();

		// Balls owned
		craftPanel.add(sectionLabel("RuneBalls Owned"));
		for (BallTier tier : BallTier.values())
		{
			craftPanel.add(mutedLabel(tier.getDisplayName() + ": " + save.getBallCount(tier) + " (" + tier.getBonusMultiplier() + "x)"));
		}

		craftPanel.add(Box.createVerticalStrut(8));
		craftPanel.add(sectionLabel("Craft / Buy RuneBalls"));
		for (CraftingRecipe recipe : ItemRegistry.getRecipes())
		{
			JPanel card = cardPanel();
			boolean hasMats = gameState.hasOsrsCraftingMaterials(recipe);
			card.add(boldLabel(recipe.getResultBall().getDisplayName()));
			card.add(mutedLabel(recipe.getLabel() + (hasMats ? " [In Inv!]" : "")));
			JButton buy = smallButton("Craft (" + recipe.getCoinCostFallback() + " gp)");
			buy.setEnabled(save.getCoins() >= recipe.getCoinCostFallback());
			buy.addActionListener(e -> gameState.craftBallWithCoins(recipe));
			card.add(buy);
			craftPanel.add(card);
			craftPanel.add(Box.createVerticalStrut(4));
		}

		int shards = save.getItemCount("gilded_shard");
		if (shards > 0)
		{
			JButton redeem = smallButton("Redeem Gilded Shard → Elite Jar (" + shards + ")");
			redeem.addActionListener(e -> gameState.redeemGildedShardForJar());
			craftPanel.add(redeem);
			craftPanel.add(Box.createVerticalStrut(6));
		}

		craftPanel.add(Box.createVerticalStrut(8));
		craftPanel.add(sectionLabel("Shop & Items"));
		for (ItemDefinition def : ItemRegistry.getShopItems())
		{
			JPanel card = cardPanel();
			int owned = save.getItemCount(def.getId());
			card.add(boldLabel(def.getName() + "  (Owned: " + owned + ")"));
			card.add(mutedLabel(def.getDescription()));

			JPanel row = new JPanel(new GridLayout(1, 2, 4, 0));
			row.setBackground(CARD_BG);
			row.setAlignmentX(Component.LEFT_ALIGNMENT);

			JButton buy = smallButton("Buy " + def.getShopPrice() + " gp");
			buy.setEnabled(save.getCoins() >= def.getShopPrice());
			buy.addActionListener(e -> gameState.buyShopItem(def.getId()));
			row.add(buy);

			if (owned > 0 && !save.getParty().isEmpty())
			{
				if (def.getCategory() == ItemDefinition.Category.HELD_ITEM)
				{
					JButton eq = smallButton("Equip Lead");
					eq.addActionListener(e -> gameState.equipHeldItem(0, def.getId()));
					row.add(eq);
				}
				else if (def.getCategory() == ItemDefinition.Category.TEACHABLE_SCROLL)
				{
					JButton teach = smallButton("Teach Lead");
					teach.addActionListener(e -> gameState.teachScrollMove(0, def.getId()));
					row.add(teach);
				}
			}

			card.add(row);
			craftPanel.add(card);
			craftPanel.add(Box.createVerticalStrut(4));
		}

		craftPanel.revalidate();
		craftPanel.repaint();
	}

	private void rebuildChallengeTab(PlayerSave save)
	{
		challengePanel.removeAll();
		challengePanel.add(sectionLabel("Challenge Mode Locks"));

		JCheckBox nuzlocke = new JCheckBox("Nuzlocke (Fainted cannot heal)", save.isChallengeModeNuzlocke());
		styleCheckbox(nuzlocke);
		nuzlocke.addActionListener(e ->
		{
			save.setChallengeModeNuzlocke(nuzlocke.isSelected());
			gameState.save();
		});

		JCheckBox hardcore = new JCheckBox("Hardcore Ruleset", save.isChallengeModeHardcore());
		styleCheckbox(hardcore);
		hardcore.addActionListener(e ->
		{
			save.setChallengeModeHardcore(hardcore.isSelected());
			gameState.save();
		});

		JCheckBox levelCap = new JCheckBox("Gym Level Cap (Current: " + save.getCurrentLevelCap() + ")", save.isChallengeModeLevelCap());
		styleCheckbox(levelCap);
		levelCap.addActionListener(e ->
		{
			save.setChallengeModeLevelCap(levelCap.isSelected());
			gameState.save();
		});

		challengePanel.add(nuzlocke);
		challengePanel.add(hardcore);
		challengePanel.add(levelCap);

		challengePanel.add(Box.createVerticalStrut(12));
		challengePanel.add(sectionLabel("Trainer Stats"));
		challengePanel.add(mutedLabel("OSRS Kills Tracked: " + save.getTotalKills()));
		challengePanel.add(mutedLabel("Monsters Caught: " + save.getTotalCaptures()));
		challengePanel.add(mutedLabel("Battles Won: " + save.getTotalBattlesWon()));
		challengePanel.add(mutedLabel("Gym Badges: " + save.getBadges().size() + "/4"));
		challengePanel.add(mutedLabel("Elite Four Defeated: " + save.getEliteFourDefeated().size() + "/4"));

		challengePanel.add(Box.createVerticalStrut(16));
		JButton reset = smallButton("Reset Save Data");
		reset.setBackground(new Color(120, 45, 45));
		reset.setForeground(Color.WHITE);
		reset.addActionListener(e ->
		{
			int confirm = JOptionPane.showConfirmDialog(this, "Reset all RuneTamer progress?", "Confirm Reset", JOptionPane.YES_NO_OPTION);
			if (confirm == JOptionPane.YES_OPTION)
			{
				gameState.resetSave();
			}
		});
		challengePanel.add(reset);

		challengePanel.revalidate();
		challengePanel.repaint();
	}

	private void launch(BattleEngine engine)
	{
		if (engine != null)
		{
			battleWindow.openBattle(engine);
		}
	}

	private JPanel cardPanel()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(CARD_BG);
		p.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(65, 65, 65)),
			BorderFactory.createEmptyBorder(6, 8, 6, 8)
		));
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));
		return p;
	}

	private JLabel sectionLabel(String text)
	{
		JLabel l = new JLabel(text);
		l.setForeground(ACCENT);
		l.setFont(l.getFont().deriveFont(Font.BOLD, 12f));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private JLabel boldLabel(String text)
	{
		JLabel l = new JLabel(text);
		l.setForeground(TEXT_LIGHT);
		l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private JLabel mutedLabel(String text)
	{
		JLabel l = new JLabel("<html>" + text + "</html>");
		l.setForeground(TEXT_MUTED);
		l.setFont(l.getFont().deriveFont(Font.PLAIN, 10f));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private JButton smallButton(String text)
	{
		JButton b = new JButton(text);
		b.setFocusable(false);
		b.setFont(b.getFont().deriveFont(Font.BOLD, 10f));
		b.setAlignmentX(Component.LEFT_ALIGNMENT);
		return b;
	}

	private void styleCheckbox(JCheckBox cb)
	{
		cb.setBackground(ColorScheme.DARK_GRAY_COLOR);
		cb.setForeground(TEXT_LIGHT);
		cb.setFont(cb.getFont().deriveFont(Font.PLAIN, 11f));
		cb.setAlignmentX(Component.LEFT_ALIGNMENT);
	}
}
