package com.runetamer.ui;

import com.runetamer.battle.BattleEngine;
import com.runetamer.battle.ItemUse;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.GameSound;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatusCondition;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.IconTextField;

public class RuneTamerPanel extends PluginPanel
{
	private static final Color ACCENT = new Color(235, 185, 65);
	private static final Color CARD_BG = new Color(45, 45, 48);
	private static final Color CARD_HOVER = new Color(56, 56, 62);
	private static final Color TEXT_LIGHT = new Color(238, 238, 238);
	private static final Color TEXT_MUTED = new Color(180, 180, 180);
	private static final Color XP_BLUE = new Color(75, 155, 235);
	private static final int TEXT_WIDTH = 145;
	private static final int DEX_PAGE_SIZE = 40;

	/**
	 * Forces BoxLayout contents to fit the sidebar viewport width so bars & buttons never clip horizontally.
	 */
	private static class ScrollablePanel extends JPanel implements Scrollable
	{
		@Override
		public Dimension getPreferredScrollableViewportSize()
		{
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 16;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction)
		{
			return 64;
		}

		@Override
		public boolean getScrollableTracksViewportWidth()
		{
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight()
		{
			return false;
		}
	}

	private enum BagPage
	{
		BALLS("Balls", "No RuneBalls. Mine or smelt ores, or buy some from a shop."),
		FOOD("Food", "No food or potions. Cook or brew some in OSRS, or buy them from a shop."),
		HELD("Held", "No held items. Shops sell some, and wild elites drop the best ones."),
		SCROLLS("Scrolls", "No scrolls. Magic and weapon shops sell them."),
		OTHER("Other", "Special drops from bosses and elites go here.");

		private final String title;
		private final String emptyText;

		BagPage(String title, String emptyText)
		{
			this.title = title;
			this.emptyText = emptyText;
		}
	}

	private enum DexSort
	{
		NUMBER("Number"),
		RECENT("Recently caught"),
		TYPE("Type");

		private final String label;

		DexSort(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	private final GameStateManager gameState;
	private final Consumer<BattleEngine> battleOpener;
	private final SpriteService spriteService;
	private final Supplier<Integer> shinyOddsSupplier;
	private final Supplier<Integer> eliteOddsSupplier;
	private final BooleanSupplier healAnywhere;
	private final Consumer<GameSound> soundPlayer;

	private final JLabel coinLabel = new JLabel();
	private final JTabbedPane tabs = new JTabbedPane();
	private final JPanel partyPanel = createScrollContent();
	private final JPanel encountersPanel = createScrollContent();
	private final Map<BagPage, JPanel> bagPages = new EnumMap<>(BagPage.class);
	private final JPanel dexPanel = createScrollContent();
	private final JPanel challengePanel = createScrollContent();
	private final JLabel dexCountLabel = sectionLabel("");
	private final JLabel dexStatsLabel = mutedLabel("");
	private final JComboBox<DexSort> dexSortBox = new JComboBox<>(DexSort.values());
	private final IconTextField dexSearch = new IconTextField();
	private final JButton dexPrevButton = smallButton("<");
	private final JButton dexNextButton = smallButton(">");
	private final JLabel dexPageLabel = new JLabel("", SwingConstants.CENTER);
	private JScrollPane dexScroll;
	private int dexPage;
	private GuideTopic openTopic;
	private volatile StorageWindow storageWindow;
	/** Shiny-caught species the player switched back to the normal sprite. */
	private final Set<String> dexNormalSprites = new HashSet<>();

	private final Runnable stateListener = () -> SwingUtilities.invokeLater(this::refreshAll);

	public RuneTamerPanel(
		GameStateManager gameState,
		Consumer<BattleEngine> battleOpener,
		SpriteService spriteService,
		Supplier<Integer> shinyOddsSupplier,
		Supplier<Integer> eliteOddsSupplier,
		BooleanSupplier healAnywhere,
		Consumer<GameSound> soundPlayer)
	{
		super(false);
		this.gameState = gameState;
		this.battleOpener = battleOpener;
		this.spriteService = spriteService;
		this.shinyOddsSupplier = shinyOddsSupplier;
		this.eliteOddsSupplier = eliteOddsSupplier;
		this.healAnywhere = healAnywhere;
		this.soundPlayer = soundPlayer;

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

		tabs.setFont(FontManager.getRunescapeSmallFont());
		tabs.putClientProperty("JTabbedPane.tabInsets", new Insets(4, 6, 4, 6));
		tabs.addTab("Party", wrapScroll(partyPanel));
		tabs.addTab("Battle", wrapScroll(encountersPanel));
		tabs.addTab("Bag", buildBagTab());
		tabs.addTab("Runepedia", buildDexTab());
		tabs.addTab("More", wrapScroll(challengePanel));
		add(tabs, BorderLayout.CENTER);

		tabs.addChangeListener(e -> refreshAll());
		gameState.addListener(stateListener);
		refreshAll();
	}

	public void dispose()
	{
		gameState.removeListener(stateListener);
		SwingUtilities.invokeLater(() ->
		{
			if (storageWindow != null)
			{
				storageWindow.dispose();
				storageWindow = null;
			}
		});
	}

	/**
	 * Shows the storage box, reusing the window if it is already open. Must be called on the Swing thread.
	 */
	public void openStorage()
	{
		if (storageWindow == null || !storageWindow.isDisplayable())
		{
			storageWindow = new StorageWindow(this, gameState, spriteService);
		}
		storageWindow.setVisible(true);
		storageWindow.toFront();
	}

	/**
	 * Whether the storage box is on screen. May be called from any thread.
	 */
	public boolean isStorageOpen()
	{
		StorageWindow window = storageWindow;
		return window != null && window.isDisplayable();
	}

	/**
	 * Must be called on the Swing thread.
	 */
	public void closeStorage()
	{
		if (storageWindow != null)
		{
			storageWindow.dispose();
		}
	}

	private JPanel createScrollContent()
	{
		ScrollablePanel p = new ScrollablePanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(ColorScheme.DARK_GRAY_COLOR);
		p.setBorder(BorderFactory.createEmptyBorder(4, 2, 10, 2));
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
		coinLabel.setText(save.getCoins() + " gp | " + save.getBadges().size() + "/" + GymRegistry.getBadgeCount());
		// Only the visible tab is rebuilt, the others refresh once they are selected
		switch (tabs.getSelectedIndex())
		{
			case 0:
				rebuildPartyTab(save);
				break;
			case 1:
				rebuildEncountersTab(save);
				break;
			case 2:
				rebuildBagTab(save);
				break;
			case 3:
				rebuildDexTab(save);
				break;
			default:
				rebuildChallengeTab(save);
				break;
		}
	}

	private void rebuildPartyTab(PlayerSave save)
	{
		partyPanel.removeAll();
		if (!save.isStarterChosen())
		{
			partyPanel.add(sectionLabel("Choose Your Lv.5 Starter"));
			partyPanel.add(Box.createVerticalStrut(6));
			for (MonsterSpecies starter : SpeciesRegistry.getStarters())
			{
				JPanel card = cardPanel();
				JLabel headerRow = boldLabel(starter.getName());
				headerRow.setIcon(spriteService.getSprite(starter, 38, false, headerRow::setIcon));
				headerRow.setIconTextGap(6);
				card.add(headerRow);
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

		JPanel topBtns = new JPanel(new GridLayout(1, 2, 4, 0));
		topBtns.setBackground(ColorScheme.DARK_GRAY_COLOR);
		topBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
		topBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		boolean canHeal = healAnywhere.getAsBoolean();
		int healCost = gameState.getHealCost();
		String healPrice = healCost > 0 ? healCost + " gp" : save.getHealCharges() + " free";
		JButton healBtn = smallButton(canHeal ? "Heal (" + healPrice + ")" : "Healer Only");
		healBtn.setEnabled(canHeal && gameState.needsHealing() && save.getCoins() >= healCost);
		healBtn.setToolTipText(canHeal
			? "Fully heal your party."
			: "Right-click an altar, priest or other healer in-game to heal your party.");
		healBtn.setBackground(canHeal ? new Color(45, 115, 65) : null);
		healBtn.setForeground(Color.WHITE);
		healBtn.addActionListener(e -> gameState.healParty());

		boolean atBank = gameState.isAtBank();
		JButton storageBtn = smallButton(atBank ? "Storage (" + save.getStorage().size() + ")" : "Bank Only");
		storageBtn.setEnabled(atBank);
		storageBtn.setToolTipText(atBank
			? "Open your Storage Box to deposit or withdraw monsters."
			: "Open any OSRS bank, or right-click one, to access your Storage Box.");
		storageBtn.addActionListener(e -> openStorage());

		topBtns.add(healBtn);
		topBtns.add(storageBtn);
		partyPanel.add(topBtns);
		partyPanel.add(Box.createVerticalStrut(4));
		partyPanel.add(mutedLabel(canHeal
			? "Click a monster to inspect it. Drag a held item onto another monster to hand it over."
			: "Click a monster to inspect it. Drag a held item onto another monster to hand it over. Heal at altars, priests and nurses."));
		partyPanel.add(Box.createVerticalStrut(3));
		partyPanel.add(mutedLabel("Free heals: " + save.getHealCharges() + "/" + PlayerSave.MAX_HEAL_CHARGES
			+ (save.getHealCharges() < PlayerSave.MAX_HEAL_CHARGES ? " &bull; next in " + save.getKillsUntilHealCharge() + " kills" : "")
			+ (healCost > 0 ? "<br>Healing now costs " + healCost + " gp" : "")));
		partyPanel.add(Box.createVerticalStrut(5));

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
			card.setToolTipText("Click to inspect " + mon.getDisplayName(sp));
			makeClickable(card, () -> new MonsterInspectDialog(this, gameState, spriteService, soundPlayer, idx).setVisible(true));

			String leadTag = i == 0 ? " <font color='#ebb941'>(Lead)</font>" : "";
			JLabel headerRow = boldLabel("<html>" + mon.getDisplayName(sp) + " Lv." + mon.getLevel() + leadTag + "</html>");
			headerRow.setIcon(spriteService.getSprite(sp, 32, mon.isShiny(), headerRow::setIcon));
			headerRow.setIconTextGap(6);
			card.add(headerRow);

			String coloredTypes = RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType());
			card.add(mutedLabel(coloredTypes + " &bull; " + mon.getNature().getDisplayName()
				+ "<br>Ability: " + mon.getAbility().getDisplayName()
				+ (mon.getStatus() == StatusCondition.NONE || mon.isFainted() ? ""
				: "<br><font color='#cd96ff'>" + mon.getStatus().getDisplayName() + "</font>")));

			// HP Bar (preferredSize width = 0 so it never forces horizontal overflow!)
			int maxHp = mon.getMaxHp(sp);
			int curHp = Math.min(maxHp, mon.getCurrentHp());
			JProgressBar hpBar = new JProgressBar(0, maxHp);
			hpBar.setValue(curHp);
			hpBar.setStringPainted(true);
			hpBar.setString("HP " + curHp + "/" + maxHp);
			double pct = maxHp == 0 ? 0 : (double) curHp / maxHp;
			hpBar.setForeground(pct > 0.5 ? new Color(70, 185, 85) : (pct > 0.25 ? new Color(225, 185, 55) : new Color(210, 65, 65)));
			hpBar.setBackground(new Color(32, 32, 34));
			hpBar.setBorderPainted(false);
			hpBar.setFont(hpBar.getFont().deriveFont(Font.BOLD, 10f));
			hpBar.setPreferredSize(new Dimension(0, 15));
			hpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 15));
			hpBar.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(Box.createVerticalStrut(3));
			card.add(hpBar);

			// XP Bar
			JProgressBar xpBar = new JProgressBar();
			int xpNeeded = mon.getXpNeededForCurrentLevel();
			int xpInto = mon.getXpIntoCurrentLevel();
			xpBar.setMaximum(xpNeeded);
			xpBar.setValue(Math.min(xpNeeded, xpInto));
			xpBar.setStringPainted(true);
			xpBar.setString(mon.getLevel() >= MonsterInstance.MAX_LEVEL ? "MAX" : ("XP " + xpInto + "/" + xpNeeded));
			xpBar.setForeground(XP_BLUE);
			xpBar.setBackground(new Color(30, 38, 52));
			xpBar.setBorderPainted(false);
			xpBar.setFont(xpBar.getFont().deriveFont(Font.BOLD, 9f));
			xpBar.setPreferredSize(new Dimension(0, 13));
			xpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 13));
			xpBar.setAlignmentX(Component.LEFT_ALIGNMENT);
			card.add(Box.createVerticalStrut(2));
			card.add(xpBar);
			card.add(Box.createVerticalStrut(4));
			card.add(new HeldItemSlot(gameState, mon));

			partyPanel.add(card);
			partyPanel.add(Box.createVerticalStrut(5));
		}

		partyPanel.add(mutedLabel("Storage: " + save.getStorage().size() + " (open any bank)"));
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

		if (save.getRoamingSpeciesId() != null)
		{
			MonsterSpecies roamer = SpeciesRegistry.get(save.getRoamingSpeciesId());
			if (roamer != null)
			{
				JPanel card = cardPanel();
				JLabel title = boldLabel("Roaming: " + roamer.getName() + "!");
				title.setIcon(spriteService.getSprite(roamer, 34, false, title::setIcon));
				title.setIconTextGap(6);
				card.add(title);
				card.add(mutedLabel(RuneType.formatColoredTypes(roamer.getPrimaryType(), roamer.getSecondaryType())));
				JButton fight = smallButton("Fight Roamer");
				fight.addActionListener(e -> launch(gameState.startRoamingEncounter(shinyOddsSupplier.get(), eliteOddsSupplier.get())));
				card.add(Box.createVerticalStrut(3));
				card.add(fight);
				encountersPanel.add(card);
				encountersPanel.add(Box.createVerticalStrut(6));
			}
		}

		encountersPanel.add(sectionLabel("Banked Encounters"));
		encountersPanel.add(Box.createVerticalStrut(3));
		if (save.getBankedEncounters().isEmpty())
		{
			encountersPanel.add(mutedLabel("Defeat OSRS NPCs to bank tokens!"));
		}
		else
		{
			List<MonsterSpecies> banked = new ArrayList<>();
			for (String speciesId : save.getBankedEncounters().keySet())
			{
				MonsterSpecies sp = SpeciesRegistry.get(speciesId);
				if (sp != null)
				{
					banked.add(sp);
				}
			}
			banked.sort(Comparator.comparing(MonsterSpecies::getName));
			for (MonsterSpecies sp : banked)
			{
				JPanel card = cardPanel();
				card.add(boldLabel(sp.getName() + " x" + save.getBankedEncounters().get(sp.getId())));
				JLabel sprite = new JLabel();
				sprite.setIcon(spriteService.getSprite(sp, 36, false, sprite::setIcon));
				sprite.setAlignmentX(Component.LEFT_ALIGNMENT);
				card.add(sprite);
				card.add(mutedLabel(RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType())));
				JButton fight = smallButton("Fight");
				fight.addActionListener(e -> launch(gameState.startBankedEncounter(sp.getId(), shinyOddsSupplier.get(), eliteOddsSupplier.get())));
				card.add(Box.createVerticalStrut(3));
				card.add(fight);
				encountersPanel.add(card);
				encountersPanel.add(Box.createVerticalStrut(5));
			}
		}

		encountersPanel.add(Box.createVerticalStrut(10));
		encountersPanel.add(sectionLabel("Badges: " + save.getBadges().size() + "/" + GymRegistry.getBadgeCount()));
		encountersPanel.add(mutedLabel("Right-click a leader in-game to challenge them." + describeRest(GymRegistry.getByKind(TrainerData.Kind.CITY_GYM).get(0))));
		addTrainerSection("City Gyms", TrainerData.Kind.CITY_GYM);
		addTrainerSection("Slayer Masters (" + save.getSlayerPoints() + " points)", TrainerData.Kind.SLAYER_GYM);
		addTrainerSection("Grandmasters & Champion", TrainerData.Kind.ELITE_FOUR);

		encountersPanel.revalidate();
		encountersPanel.repaint();
	}

	private String describeRest(TrainerData leader)
	{
		int minutes = gameState.getCooldown(leader);
		return minutes == 0 ? "" : " They rest for " + minutes + " min after losing to you.";
	}

	private void addTrainerSection(String title, TrainerData.Kind kind)
	{
		encountersPanel.add(Box.createVerticalStrut(8));
		encountersPanel.add(sectionLabel(title));
		if (kind == TrainerData.Kind.SLAYER_GYM)
		{
			encountersPanel.add(mutedLabel("They give XP and points, but no coins, and never rest. Right-click one and choose RuneTamer Rewards to spend points."));
		}
		encountersPanel.add(Box.createVerticalStrut(3));
		for (TrainerData trainer : GymRegistry.getByKind(kind))
		{
			boolean beaten = gameState.getSave().hasBeaten(trainer);
			List<TrainerData.TeamEntry> team = trainer.getTeam();
			String levels = "Lv. " + team.get(0).getLevel() + "-" + trainer.getHighestLevel();
			String requirement = trainer.getRequirementText();
			TrainerData first = gameState.getEliteFourToBeatFirst(trainer);
			ItemDefinition reward = trainer.getFirstWinItemId() == null ? null : ItemRegistry.get(trainer.getFirstWinItemId());
			int minutes = gameState.getMinutesUntilReady(trainer);

			JPanel card = cardPanel();
			card.add(boldLabel(String.join(" / ", trainer.getNpcNames()) + (beaten ? " ✓" : "")));
			card.add(mutedLabel(trainer.getTitle() + " &bull; " + levels
				+ (requirement.isEmpty() ? "" : "<br>Requires " + requirement)
				+ (first == null ? "" : "<br>Beat " + first.getName() + " first")
				+ (trainer.getSlayerPoints() == 0 ? "" : "<br>" + trainer.getSlayerPoints() * (beaten ? 1 : BattleEngine.FIRST_WIN_POINT_FACTOR) + " points")
				+ (reward == null || beaten ? "" : "<br>First win: " + reward.getName())
				+ (minutes == 0 ? "" : "<br>Rests for " + minutes + " min")));
			encountersPanel.add(card);
			encountersPanel.add(Box.createVerticalStrut(3));
		}
	}

	private void rebuildBagTab(PlayerSave save)
	{
		for (JPanel page : bagPages.values())
		{
			page.removeAll();
		}

		JPanel balls = bagPages.get(BagPage.BALLS);
		for (BallTier tier : BallTier.values())
		{
			int count = save.getBallCount(tier);
			if (count > 0)
			{
				addBagCard(balls, tier.getDisplayName() + " x" + count, "Catch bonus: " + tier.getEffectText(), null);
			}
		}

		fillBagPage(save, BagPage.FOOD, ItemDefinition.Category.CONSUMABLE, "Use...", this::openUseMenu);
		fillBagPage(save, BagPage.HELD, ItemDefinition.Category.HELD_ITEM, "Equip...", (button, item) -> openEquipDialog(item));
		fillBagPage(save, BagPage.SCROLLS, ItemDefinition.Category.TEACHABLE_SCROLL, "Teach...", (button, item) -> openTeachScrollDialog(item));
		fillBagPage(save, BagPage.OTHER, ItemDefinition.Category.ELITE_DROP, null, null);

		for (Map.Entry<BagPage, JPanel> entry : bagPages.entrySet())
		{
			if (entry.getValue().getComponentCount() == 0)
			{
				entry.getValue().add(mutedLabel(entry.getKey().emptyText));
			}
		}

		for (JPanel page : bagPages.values())
		{
			page.revalidate();
			page.repaint();
		}
	}

	private JTabbedPane buildBagTab()
	{
		JTabbedPane pane = new JTabbedPane();
		pane.setFont(FontManager.getRunescapeSmallFont());
		pane.putClientProperty("JTabbedPane.tabInsets", new Insets(3, 5, 3, 5));
		for (BagPage page : BagPage.values())
		{
			JPanel content = createScrollContent();
			bagPages.put(page, content);
			pane.addTab(page.title, wrapScroll(content));
		}
		return pane;
	}

	private void fillBagPage(PlayerSave save, BagPage page, ItemDefinition.Category category, String actionText, BiConsumer<JButton, ItemDefinition> action)
	{
		for (ItemDefinition def : ItemRegistry.getByCategory(category))
		{
			int count = save.getItemCount(def.getId());
			if (count <= 0)
			{
				continue;
			}
			JButton button = null;
			if (action != null)
			{
				JButton pressed = smallButton(actionText);
				pressed.setEnabled(!save.getParty().isEmpty());
				pressed.addActionListener(e -> action.accept(pressed, def));
				button = pressed;
			}
			addBagCard(bagPages.get(page), def.getName() + " x" + count, def.getDescription(), button);
		}
	}

	private void addBagCard(JPanel page, String title, String description, JButton button)
	{
		JPanel card = cardPanel();
		card.add(boldLabel(title));
		card.add(mutedLabel(description));
		if (button != null)
		{
			card.add(Box.createVerticalStrut(3));
			card.add(button);
		}
		page.add(card);
		page.add(Box.createVerticalStrut(4));
	}

	/**
	 * Lets the player pick who gets food or a potion.
	 */
	private void openUseMenu(JButton button, ItemDefinition item)
	{
		JPopupMenu menu = new JPopupMenu();
		if (gameState.isInBattle())
		{
			addDisabledItem(menu, "Finish your battle first, or use it there");
		}
		else
		{
			for (MonsterInstance mon : gameState.getSave().getParty())
			{
				MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
				if (species == null)
				{
					continue;
				}
				JMenuItem entry = new JMenuItem(mon.getDisplayName(species) + " Lv." + mon.getLevel() + " (" + mon.getCurrentHp() + "/"
					+ mon.getMaxHp(species) + " HP" + (mon.isFainted() ? ", knocked out"
					: mon.getStatus() == StatusCondition.NONE ? "" : ", " + mon.getStatus().getDisplayName().toLowerCase(Locale.ROOT)) + ")");
				entry.setEnabled(ItemUse.hasEffect(item, mon, species));
				entry.addActionListener(e -> gameState.useItem(mon, item));
				menu.add(entry);
			}
		}
		menu.show(button, 0, button.getHeight());
	}

	private static void addDisabledItem(JPopupMenu menu, String text)
	{
		JMenuItem item = new JMenuItem(text);
		item.setEnabled(false);
		menu.add(item);
	}

	private void openTeachScrollDialog(ItemDefinition scroll)
	{
		List<MonsterInstance> party = gameState.getSave().getParty();
		if (party.isEmpty())
		{
			return;
		}
		String[] names = new String[party.size()];
		for (int i = 0; i < party.size(); i++)
		{
			MonsterInstance m = party.get(i);
			MonsterSpecies sp = SpeciesRegistry.get(m.getSpeciesId());
			names[i] = m.getDisplayName(sp) + " (Lv." + m.getLevel() + ", " + m.getMoves().size() + "/4 moves)";
		}
		Object selected = JOptionPane.showInputDialog(
			this,
			"Choose a monster to teach " + scroll.getName() + ":",
			"Teach Move",
			JOptionPane.PLAIN_MESSAGE,
			null,
			names,
			names[0]
		);
		if (selected == null)
		{
			return;
		}
		int partyIdx = -1;
		for (int i = 0; i < names.length; i++)
		{
			if (names[i].equals(selected))
			{
				partyIdx = i;
				break;
			}
		}
		if (partyIdx < 0)
		{
			return;
		}

		MonsterInstance target = party.get(partyIdx);
		for (MoveSlot slot : target.getMoves())
		{
			if (slot.getMoveId().equals(scroll.getTeachesMoveId()))
			{
				JOptionPane.showMessageDialog(this, "That monster already knows this move!", "Already Learned", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
		}

		if (target.getMoves().size() < 4)
		{
			gameState.teachScrollMove(partyIdx, scroll.getId(), 0);
			return;
		}

		// Already has 4 moves — prompt user to pick which existing move to replace
		String[] moveNames = new String[target.getMoves().size()];
		for (int i = 0; i < target.getMoves().size(); i++)
		{
			Move mv = MoveRegistry.get(target.getMoves().get(i).getMoveId());
			moveNames[i] = mv.getName() + " (" + mv.getType().getDisplayName() + ", " + mv.describePower() + ")";
		}
		Object replaceChoice = JOptionPane.showInputDialog(
			this,
			"Monster already knows 4 moves.\nSelect which move to REPLACE with " + MoveRegistry.get(scroll.getTeachesMoveId()).getName() + ":",
			"Replace Move",
			JOptionPane.WARNING_MESSAGE,
			null,
			moveNames,
			moveNames[0]
		);
		if (replaceChoice == null)
		{
			return;
		}
		for (int i = 0; i < moveNames.length; i++)
		{
			if (moveNames[i].equals(replaceChoice))
			{
				gameState.teachScrollMove(partyIdx, scroll.getId(), i);
				return;
			}
		}
	}

	private void openEquipDialog(ItemDefinition item)
	{
		List<MonsterInstance> party = gameState.getSave().getParty();
		if (party.isEmpty())
		{
			return;
		}
		String[] names = new String[party.size()];
		for (int i = 0; i < party.size(); i++)
		{
			MonsterInstance m = party.get(i);
			MonsterSpecies sp = SpeciesRegistry.get(m.getSpeciesId());
			names[i] = m.getDisplayName(sp) + " (Lv." + m.getLevel() + ")";
		}
		Object selected = JOptionPane.showInputDialog(
			this,
			"Equip " + item.getName() + " on which monster?",
			"Equip Held Item",
			JOptionPane.PLAIN_MESSAGE,
			null,
			names,
			names[0]
		);
		if (selected == null)
		{
			return;
		}
		for (int i = 0; i < names.length; i++)
		{
			if (names[i].equals(selected))
			{
				gameState.equipHeldItem(i, item.getId());
				return;
			}
		}
	}

	private JPanel buildDexTab()
	{
		// The sort box lives outside the rebuilt list so state refreshes never close its popup.
		JPanel header = new JPanel();
		header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
		header.setBackground(ColorScheme.DARK_GRAY_COLOR);
		header.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));

		dexSortBox.setFocusable(false);
		dexSortBox.addActionListener(e -> showDexPage(0));
		dexSearch.setIcon(IconTextField.Icon.SEARCH);
		dexSearch.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		dexSearch.setHoverBackgroundColor(ColorScheme.DARK_GRAY_HOVER_COLOR);
		dexSearch.setAlignmentX(Component.LEFT_ALIGNMENT);
		dexSearch.setPreferredSize(new Dimension(0, 26));
		dexSearch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		dexSearch.setToolTipText("Search the monsters you have seen");
		dexSearch.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				showDexPage(0);
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				showDexPage(0);
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
			}
		});
		dexPrevButton.addActionListener(e -> showDexPage(dexPage - 1));
		dexNextButton.addActionListener(e -> showDexPage(dexPage + 1));
		dexPageLabel.setForeground(TEXT_MUTED);
		JPanel pageRow = new JPanel(new BorderLayout(4, 0));
		pageRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
		pageRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		pageRow.add(dexPrevButton, BorderLayout.WEST);
		pageRow.add(dexPageLabel, BorderLayout.CENTER);
		pageRow.add(dexNextButton, BorderLayout.EAST);
		JLabel sortLabel = new JLabel("Sort by");
		sortLabel.setForeground(TEXT_MUTED);
		JPanel sortRow = new JPanel(new BorderLayout(6, 0));
		sortRow.setBackground(ColorScheme.DARK_GRAY_COLOR);
		sortRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		sortRow.add(sortLabel, BorderLayout.WEST);
		sortRow.add(dexSortBox, BorderLayout.CENTER);

		header.add(dexCountLabel);
		header.add(dexStatsLabel);
		header.add(Box.createVerticalStrut(3));
		header.add(sortRow);
		header.add(Box.createVerticalStrut(3));
		header.add(dexSearch);
		header.add(Box.createVerticalStrut(3));
		header.add(pageRow);

		JPanel tab = new JPanel(new BorderLayout());
		tab.setBackground(ColorScheme.DARK_GRAY_COLOR);
		tab.add(header, BorderLayout.NORTH);
		dexScroll = wrapScroll(dexPanel);
		tab.add(dexScroll, BorderLayout.CENTER);
		return tab;
	}

	private void showDexPage(int page)
	{
		dexPage = page;
		rebuildDexTab(gameState.getSave());
		dexScroll.getVerticalScrollBar().setValue(0);
	}

	private void sortDex(List<MonsterSpecies> species, PlayerSave save)
	{
		Comparator<MonsterSpecies> byNumber = Comparator.comparingInt(MonsterSpecies::getDexNumber);
		DexSort sort = (DexSort) dexSortBox.getSelectedItem();
		if (sort == DexSort.TYPE)
		{
			species.sort(Comparator.comparing(MonsterSpecies::getPrimaryType).thenComparing(byNumber));
		}
		else if (sort == DexSort.RECENT)
		{
			// Newest first, then caught species with no recorded order, then uncaught ones.
			Map<String, Integer> order = new HashMap<>();
			for (String speciesId : save.getRuneDexCaughtOrder())
			{
				order.put(speciesId, order.size());
			}
			species.sort(Comparator
				.comparingInt((MonsterSpecies sp) -> -order.getOrDefault(sp.getId(), -1))
				.thenComparing(sp -> !save.getRuneDexCaught().contains(sp.getId()))
				.thenComparing(byNumber));
		}
		else
		{
			species.sort(byNumber);
		}
	}

	private String dexToggleText(MonsterSpecies sp)
	{
		return dexNormalSprites.contains(sp.getId()) ? "Show Shiny" : "Show Normal";
	}

	private void updateDexSprite(JLabel label, MonsterSpecies sp, boolean shinyCaught)
	{
		boolean showShiny = shinyCaught && !dexNormalSprites.contains(sp.getId());
		// Re-resolve on load, as the toggle may have changed while the image was downloading.
		label.setIcon(spriteService.getSprite(sp, 28, showShiny, icon -> updateDexSprite(label, sp, shinyCaught)));
	}

	private void rebuildDexTab(PlayerSave save)
	{
		dexPanel.removeAll();
		List<MonsterSpecies> all = SpeciesRegistry.all();
		sortDex(all, save);
		int total = all.size();
		String query = dexSearch.getText().trim().toLowerCase(Locale.ROOT);
		if (!query.isEmpty())
		{
			// Unseen monsters stay hidden, so searching cannot reveal them
			all.removeIf(sp -> !sp.getName().toLowerCase(Locale.ROOT).contains(query)
				|| !(save.getRuneDexSeen().contains(sp.getId()) || save.getRuneDexCaught().contains(sp.getId())));
		}
		int pages = Math.max(1, (all.size() + DEX_PAGE_SIZE - 1) / DEX_PAGE_SIZE);
		dexPage = Math.max(0, Math.min(dexPage, pages - 1));
		dexPageLabel.setText("Page " + (dexPage + 1) + " / " + pages);
		dexPrevButton.setEnabled(dexPage > 0);
		dexNextButton.setEnabled(dexPage < pages - 1);
		dexCountLabel.setText("Caught: " + save.getRuneDexCaught().size() + "/" + total);
		dexStatsLabel.setText(wrapHtml("Seen: " + save.getRuneDexSeen().size() + " &bull; Shiny: " + save.getRuneDexShiny().size()
			+ " &bull; Total catches: " + save.getTotalCaptures()));

		if (all.isEmpty())
		{
			dexPanel.add(mutedLabel("No seen monster matches your search."));
		}
		int from = dexPage * DEX_PAGE_SIZE;
		for (MonsterSpecies sp : all.subList(from, Math.min(all.size(), from + DEX_PAGE_SIZE)))
		{
			boolean seen = save.getRuneDexSeen().contains(sp.getId());
			boolean caught = save.getRuneDexCaught().contains(sp.getId());
			boolean shiny = save.getRuneDexShiny().contains(sp.getId());
			String prefix = String.format("#%02d ", sp.getDexNumber());

			JPanel card = cardPanel();
			JLabel dexLabel = boldLabel(prefix + (seen || caught ? sp.getName() : "???") + (shiny ? " ★" : ""));
			if (seen || caught)
			{
				updateDexSprite(dexLabel, sp, shiny);
				dexLabel.setIconTextGap(6);
			}
			card.add(dexLabel);
			if (seen || caught)
			{
				card.add(mutedLabel(RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType())));
				card.add(mutedLabel((caught ? "Caught: " + save.getCatchCount(sp.getId()) : "Not caught yet")
					+ " &bull; Catch rate: " + sp.getCatchRate()));
				card.setToolTipText("Click to see its moves, stats and evolutions");
				makeClickable(card, () -> new SpeciesDialog(this, gameState.getSave(), spriteService, sp,
					shiny && !dexNormalSprites.contains(sp.getId())).setVisible(true));
			}
			if (shiny)
			{
				JButton spriteToggle = smallButton(dexToggleText(sp));
				spriteToggle.addActionListener(e ->
				{
					if (!dexNormalSprites.remove(sp.getId()))
					{
						dexNormalSprites.add(sp.getId());
					}
					spriteToggle.setText(dexToggleText(sp));
					updateDexSprite(dexLabel, sp, true);
				});
				card.add(Box.createVerticalStrut(3));
				card.add(spriteToggle);
			}
			dexPanel.add(card);
			dexPanel.add(Box.createVerticalStrut(3));
		}

		dexPanel.revalidate();
		dexPanel.repaint();
	}

	private void rebuildChallengeTab(PlayerSave save)
	{
		challengePanel.removeAll();
		challengePanel.add(sectionLabel("Guide"));
		challengePanel.add(mutedLabel("Click a topic to read about it."));
		challengePanel.add(Box.createVerticalStrut(3));
		for (GuideTopic topic : GuideTopic.values())
		{
			challengePanel.add(guideCard(topic, save));
			challengePanel.add(Box.createVerticalStrut(3));
		}

		challengePanel.add(Box.createVerticalStrut(10));
		challengePanel.add(sectionLabel("Challenge Mode"));

		JCheckBox nuzlocke = new JCheckBox("Nuzlocke (No revive)", save.isChallengeModeNuzlocke());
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

		JCheckBox levelCap = new JCheckBox("Level Cap (" + GymRegistry.getLevelCap(save.getBadges()) + ")", save.isChallengeModeLevelCap());
		styleCheckbox(levelCap);
		levelCap.addActionListener(e ->
		{
			save.setChallengeModeLevelCap(levelCap.isSelected());
			gameState.save();
		});

		challengePanel.add(nuzlocke);
		challengePanel.add(hardcore);
		challengePanel.add(levelCap);

		challengePanel.add(Box.createVerticalStrut(10));
		challengePanel.add(sectionLabel("Trainer Stats"));
		List<TrainerData> eliteFour = GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR);
		long eliteFourBeaten = eliteFour.stream().filter(member -> save.getEliteFourDefeated().contains(member.getId())).count();
		challengePanel.add(mutedLabel("Kills Tracked: " + save.getTotalKills()));
		challengePanel.add(mutedLabel("Monsters Caught: " + save.getTotalCaptures()));
		challengePanel.add(mutedLabel("Battles Won: " + save.getTotalBattlesWon()));
		challengePanel.add(mutedLabel("Badges: " + save.getBadges().size() + "/" + GymRegistry.getBadgeCount()));
		challengePanel.add(mutedLabel("Slayer Points: " + save.getSlayerPoints()));
		challengePanel.add(mutedLabel("Grandmasters & Champion: " + eliteFourBeaten + "/" + eliteFour.size()));

		challengePanel.add(Box.createVerticalStrut(12));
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

	private JPanel guideCard(GuideTopic topic, PlayerSave save)
	{
		JPanel card = cardPanel();
		boolean open = topic == openTopic;
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		card.add(boldLabel(topic.getTitle()));
		if (open)
		{
			card.add(Box.createVerticalStrut(3));
			card.add(mutedLabel(topic.getText()));
			if (topic == GuideTopic.PLACES)
			{
				JButton locations = smallButton("Show all locations");
				locations.addActionListener(e -> new LocationsDialog(this).setVisible(true));
				card.add(Box.createVerticalStrut(4));
				card.add(locations);
			}
		}
		makeClickable(card, () ->
		{
			openTopic = open ? null : topic;
			rebuildChallengeTab(save);
		});
		return card;
	}

	private static void makeClickable(JPanel card, Runnable onClick)
	{
		card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		card.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				card.setBackground(CARD_HOVER);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				card.setBackground(CARD_BG);
			}

			@Override
			public void mousePressed(MouseEvent e)
			{
				if (SwingUtilities.isLeftMouseButton(e))
				{
					onClick.run();
				}
			}
		});
	}

	private void launch(BattleEngine engine)
	{
		if (engine != null)
		{
			battleOpener.accept(engine);
		}
	}

	private JPanel cardPanel()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(CARD_BG);
		p.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(68, 68, 72)),
			BorderFactory.createEmptyBorder(6, 7, 6, 7)
		));
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
		return p;
	}

	private JLabel sectionLabel(String text)
	{
		JLabel l = new JLabel(text);
		l.setForeground(ACCENT);
		l.setFont(FontManager.getRunescapeBoldFont());
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private JLabel boldLabel(String text)
	{
		JLabel l = new JLabel(text);
		l.setForeground(TEXT_LIGHT);
		l.setFont(FontManager.getRunescapeBoldFont());
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private static String wrapHtml(String text)
	{
		return "<html><body style='width:" + TEXT_WIDTH + "px'>" + text + "</body></html>";
	}

	private JLabel mutedLabel(String text)
	{
		JLabel l = new JLabel(wrapHtml(text));
		l.setForeground(TEXT_MUTED);
		l.setFont(FontManager.getRunescapeFont());
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private JButton smallButton(String text)
	{
		JButton b = new JButton(text);
		b.setFocusable(false);
		b.setFont(FontManager.getRunescapeFont());
		b.setAlignmentX(Component.LEFT_ALIGNMENT);
		b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		return b;
	}

	private void styleCheckbox(JCheckBox cb)
	{
		cb.setBackground(ColorScheme.DARK_GRAY_COLOR);
		cb.setForeground(TEXT_LIGHT);
		cb.setFont(FontManager.getRunescapeFont());
		cb.setAlignmentX(Component.LEFT_ALIGNMENT);
	}
}
