package com.runetamer.ui;

import static com.runetamer.ui.Ui.boldLabel;
import static com.runetamer.ui.Ui.makeClickable;
import static com.runetamer.ui.Ui.mutedLabel;
import static com.runetamer.ui.Ui.sectionLabel;
import static com.runetamer.ui.Ui.smallButton;
import com.runetamer.RuneTamerConfig;
import com.runetamer.battle.BattleEngine;
import com.runetamer.battle.EncounterLevels;
import com.runetamer.data.*;
import com.runetamer.model.*;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.*;
import java.util.stream.Collectors;
import javax.swing.*;
import lombok.RequiredArgsConstructor;
import net.runelite.client.ui.*;
import net.runelite.client.ui.components.IconTextField;

public class RuneTamerPanel extends PluginPanel
{
	private static final Color LOCK_COLOR = new Color(225, 135, 70);
	private static final Color BUTTON_DANGER = new Color(135, 45, 45);
	/** The width of text next to the picture of a monster. */
	private static final int ICON_TEXT_WIDTH = 110;
	private static final int LEADER_PICTURE_SIZE = 52;
	private static final int DEX_PAGE_SIZE = 40;
	private static final Color NEEDED_MISSING = new Color(225, 150, 70);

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

	@RequiredArgsConstructor
	private enum BagPage
	{
		BALLS("Orbs", "No RuneOrbs yet."),
		FOOD("Food", "No food or potions yet."),
		HELD("Held", "No held items yet."),
		SCROLLS("Scrolls", "No scrolls yet."),
		OTHER("Other", "No special drops yet.");

		private final String title;
		private final String emptyText;
	}

	@RequiredArgsConstructor
	private enum EncounterSort
	{
		RECENT("Recently gotten"),
		LEVEL("Level"),
		COUNT("Count"),
		BOSSES("Bosses first");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	/** What the Runepedia shows in saves with the Yama's Arena rule. */
	@RequiredArgsConstructor
	private enum DexView
	{
		NEXT_ARENA("Needed for next arena"),
		ALL("All monsters");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	@RequiredArgsConstructor
	private enum DexSort
	{
		NUMBER("Number"),
		RECENT("Recently caught"),
		TYPE("Type");

		private final String label;

		@Override
		public String toString()
		{
			return label;
		}
	}

	private final GameStateManager gameState;
	private final Consumer<BattleEngine> battleOpener;
	private final SpriteService spriteService;
	private final RuneTamerConfig config;
	private final GameAudio audio;

	private final JLabel coinLabel = Ui.label("", Ui.TEXT_LIGHT, 11f, Font.BOLD);
	private final JTabbedPane tabs = new JTabbedPane();
	private final JPanel partyPanel = createScrollContent();
	private final JTabbedPane battleTabs = new JTabbedPane();
	private final JComboBox<EncounterSort> encounterSortBox = new JComboBox<>(EncounterSort.values());
	private final IconTextField wildSearch = new IconTextField();
	private final JPanel wildPanel = createScrollContent();
	private final JPanel arenaPanel = createScrollContent();
	private final JPanel slayerPanel = createScrollContent();
	private final JPanel championPanel = createScrollContent();
	private final Map<BagPage, JPanel> bagPages = new EnumMap<>(BagPage.class);
	private final JPanel dexPanel = createScrollContent();
	private final JTabbedPane moreTabs = new JTabbedPane();
	private final JPanel runsPanel = createScrollContent();
	private final JPanel guidePanel = createScrollContent();
	private final JPanel statsPanel = createScrollContent();
	private final RunsPage runsPage;
	private final JLabel dexCountLabel = sectionLabel("");
	private final JLabel dexStatsLabel = mutedLabel("");
	private final JComboBox<DexSort> dexSortBox = new JComboBox<>(DexSort.values());
	private final JComboBox<DexView> dexViewBox = new JComboBox<>(DexView.values());
	private final JPanel dexViewRow = boxRow("Show", dexViewBox);
	private final JPanel dexSortRow = boxRow("Sort by", dexSortBox);
	private final IconTextField dexSearch = new IconTextField();
	private int dexPage;
	private final JButton dexPrevButton = smallButton("<", () -> showDexPage(dexPage - 1));
	private final JButton dexNextButton = smallButton(">", () -> showDexPage(dexPage + 1));
	private final JLabel dexPageLabel = new JLabel("", SwingConstants.CENTER);
	private JScrollPane dexScroll;
	private GuideTopic openTopic;
	private volatile StorageWindow storageWindow;
	private OsrsItemSearch itemSearch;
	private ItemPictures pictures = new ItemPictures(null);
	private ItemUnlocksDialog unlocksDialog;
	/** Shiny-caught species the player switched back to the normal sprite. */
	private final Set<String> dexNormalSprites = new HashSet<>();

	private final Runnable stateListener = () -> SwingUtilities.invokeLater(this::refreshAll);

	public RuneTamerPanel(
		GameStateManager gameState,
		Consumer<BattleEngine> battleOpener,
		SpriteService spriteService,
		RuneTamerConfig config,
		GameAudio audio)
	{
		super(false);
		this.gameState = gameState;
		this.battleOpener = battleOpener;
		this.spriteService = spriteService;
		this.config = config;
		this.audio = audio;
		this.runsPage = new RunsPage(runsPanel, gameState, spriteService, this::openItemUnlocks);

		setLayout(new BorderLayout(0, 6));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));

		JPanel header = darkPanel(new BorderLayout());
		header.add(Ui.label("RuneTamer", Ui.GOLD, 16f, Font.BOLD), BorderLayout.WEST);
		header.add(coinLabel, BorderLayout.EAST);
		add(header, BorderLayout.NORTH);

		styleTabs(tabs, 4, 6);
		tabs.addTab("Party", wrapScroll(partyPanel));
		tabs.addTab("Battle", buildBattleTab());
		tabs.addTab("Bag", buildBagTab());
		tabs.addTab("Runepedia", buildDexTab());
		tabs.addTab("More", buildMoreTab());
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
			if (unlocksDialog != null)
			{
				unlocksDialog.dispose();
				unlocksDialog = null;
			}
		});
	}

	/**
	 * Sets how to find real OSRS items. Must be called before the panel is shown.
	 */
	public void setItemSearch(OsrsItemSearch itemSearch)
	{
		this.itemSearch = itemSearch;
		this.pictures = new ItemPictures(itemSearch::getImage);
	}

	/**
	 * Shows the storage box, reusing the window if it is already open. Must be called on the Swing thread.
	 */
	public void openStorage()
	{
		if (storageWindow == null || !storageWindow.isDisplayable())
		{
			storageWindow = new StorageWindow(this, gameState, spriteService, config::spriteAnimations);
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

	private static JPanel createScrollContent()
	{
		JPanel content = Ui.column(new ScrollablePanel(), ColorScheme.DARK_GRAY_COLOR);
		content.setBorder(BorderFactory.createEmptyBorder(4, 2, 10, 2));
		return content;
	}

	private static JScrollPane wrapScroll(JPanel panel)
	{
		JScrollPane scroll = Ui.scroll(panel, BorderFactory.createEmptyBorder());
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		return scroll;
	}

	private static JPanel darkPanel(LayoutManager layout)
	{
		return Ui.panel(layout, ColorScheme.DARK_GRAY_COLOR);
	}

	private static void styleTabs(JTabbedPane pane, int vertical, int horizontal)
	{
		pane.setFont(FontManager.getRunescapeSmallFont());
		pane.putClientProperty("JTabbedPane.tabInsets", new Insets(vertical, horizontal, vertical, horizontal));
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
				rebuildBattleTab(save);
				break;
			case 2:
				rebuildBagTab(save);
				break;
			case 3:
				rebuildDexTab(save);
				break;
			default:
				rebuildMoreTab(save);
				break;
		}
	}

	private void rebuildPartyTab(PlayerSave save)
	{
		partyPanel.removeAll();
		if (!save.isStarterChosen())
		{
			Ui.add(partyPanel, sectionLabel("Choose Your Lv.5 Starter"), 6);
			for (MonsterSpecies starter : SpeciesRegistry.getStarters())
			{
				JPanel card = Ui.sidebarCard();
				JLabel headerRow = boldLabel(starter.getName());
				headerRow.setIcon(spriteService.getSprite(starter, 38, false, headerRow::setIcon));
				headerRow.setIconTextGap(6);
				card.add(headerRow);
				card.add(mutedLabel(RuneType.formatColoredTypes(starter.getPrimaryType(), starter.getSecondaryType())));
				card.add(mutedLabel(starter.getDescription()));
				Ui.add(card, 4, smallButton("Pick " + starter.getName(), () -> gameState.chooseStarter(starter.getId())));
				Ui.add(partyPanel, card, 6);
			}
			Ui.refresh(partyPanel);
			return;
		}

		JPanel topBtns = darkPanel(new GridLayout(1, 2, 4, 0));
		topBtns.setAlignmentX(Component.LEFT_ALIGNMENT);
		topBtns.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

		boolean canHeal = config.healAnywhere();
		int healCost = gameState.getHealCost();
		String healPrice = healCost > 0 ? healCost + " gp" : save.getHealCharges() + " free";
		JButton healBtn = smallButton(canHeal ? "Heal (" + healPrice + ")" : "Healer Only", gameState::healParty);
		healBtn.setEnabled(canHeal && gameState.needsHealing() && save.getCoins() >= healCost);
		healBtn.setToolTipText(canHeal
			? "Fully heal your party."
			: "Right-click an altar, priest or other healer in-game to heal your party.");
		healBtn.setBackground(canHeal ? Ui.BUTTON_GO : null);
		healBtn.setForeground(Color.WHITE);

		boolean noStorage = save.hasRule(ChallengeRule.UIM);
		boolean atBank = gameState.isAtBank() && !noStorage;
		JButton storageBtn = smallButton(noStorage ? "No Storage" : atBank ? "Storage (" + save.getStorage().size() + ")" : "Bank Only",
			this::openStorage);
		storageBtn.setEnabled(atBank);
		storageBtn.setToolTipText(noStorage ? "A UIM has no storage box." : atBank
			? "Open your Storage Box to deposit or withdraw monsters."
			: "Open any OSRS bank, or right-click one, to access your Storage Box.");

		topBtns.add(healBtn);
		topBtns.add(storageBtn);
		partyPanel.add(topBtns);
		partyPanel.add(Box.createVerticalStrut(4));
		partyPanel.add(mutedLabel("Free heals: " + save.getHealCharges() + "/" + PlayerSave.MAX_HEAL_CHARGES
			+ (save.getHealCharges() < PlayerSave.MAX_HEAL_CHARGES ? " &bull; next in " + save.getKillsUntilHealCharge() + " kills" : "")));
		partyPanel.add(Box.createVerticalStrut(5));

		addPartyNotices(save);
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
			MonsterCard card = Ui.styleSidebarCard(new MonsterCard(null, config::spriteAnimations));
			if (mon.isShiny())
			{
				card.setRadiant(new Rectangle(8, 6, 32, 34));
			}
			card.setToolTipText("Click to inspect " + mon.getDisplayName(sp));
			makeClickable(card, () -> new MonsterInspectDialog(this, gameState, spriteService, config, audio, idx).setVisible(true));

			String leadTag = i == 0 ? " <font color='#ebb941'>(Lead)</font>" : "";
			JLabel headerRow = boldLabel("<html>" + mon.getDisplayName(sp) + " Lv." + mon.getLevel() + leadTag + "</html>");
			headerRow.setIcon(spriteService.getSprite(sp, 32, mon.isShiny(), headerRow::setIcon));
			headerRow.setIconTextGap(6);
			card.add(headerRow);

			String coloredTypes = RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType());
			card.add(mutedLabel(coloredTypes + " &bull; " + mon.getNature().getDisplayName()
				+ "<br>Ability: " + mon.getAbility().getDisplayName()
				+ ColoredText.status(mon, "<br>")));

			// The bars want no width of their own, so that they never make the sidebar too wide
			JProgressBar hpBar = Ui.hpBar(mon, sp, "/", 0, 15);
			hpBar.setBackground(new Color(32, 32, 34));
			hpBar.setFont(hpBar.getFont().deriveFont(Font.BOLD, 10f));
			hpBar.setAlignmentX(Component.LEFT_ALIGNMENT);
			Ui.add(card, 3, hpBar);
			JProgressBar xpBar = Ui.xpBar(mon, save, "/", "MAX", "LEVEL CAP", 0, 13);
			xpBar.setFont(xpBar.getFont().deriveFont(Font.BOLD, 9f));
			xpBar.setAlignmentX(Component.LEFT_ALIGNMENT);
			Ui.add(card, 2, xpBar);
			Ui.add(card, 4, new HeldItemSlot(gameState, mon));
			Ui.add(partyPanel, card, 5);
		}

		if (!noStorage)
		{
			partyPanel.add(mutedLabel("Storage: " + save.getStorage().size()));
		}
		Ui.refresh(partyPanel);
	}

	/**
	 * What needs the attention of the player: a caught monster without a place, or a party that is gone.
	 */
	private void addPartyNotices(PlayerSave save)
	{
		MonsterInstance waiting = save.getWaitingMonster();
		if (waiting == null && !save.getParty().isEmpty())
		{
			return;
		}
		JPanel card = Ui.sidebarCard();
		if (waiting != null)
		{
			card.add(boldLabel("No room!"));
			card.add(mutedLabel(waiting.getDisplayName(SpeciesRegistry.get(waiting.getSpeciesId())) + " Lv." + waiting.getLevel()
				+ " waits for a place in your party. You can't battle until you choose who to release."));
			Ui.add(card, 3, smallButton("Choose...", () -> ReleaseDialog.placeWaitingMonster(this, gameState)));
		}
		else
		{
			card.add(boldLabel(save.isRunOver() ? "Run over" : "Your party is gone"));
			card.add(mutedLabel(save.isRunOver()
				? "All your monsters have fallen. The More tab has your memorial and run card, and lets you try again."
				: "Visit a bank and take a monster out of your storage to go on."));
		}
		Ui.add(partyPanel, card, 5);
	}

	private JTabbedPane buildMoreTab()
	{
		styleTabs(moreTabs, 3, 5);
		moreTabs.addTab("Saves & Challenges", wrapScroll(runsPanel));
		moreTabs.addTab("Guide", wrapScroll(guidePanel));
		moreTabs.addTab("Stats", wrapScroll(statsPanel));
		moreTabs.addChangeListener(e -> refreshAll());
		return moreTabs;
	}

	private JTabbedPane buildBattleTab()
	{
		// The sort box lives outside the rebuilt list so state refreshes never close its popup
		encounterSortBox.setFocusable(false);
		encounterSortBox.addActionListener(e -> refreshAll());
		JPanel wildTab = darkPanel(new BorderLayout());
		setUpSearch(wildSearch, this::refreshAll);
		JPanel header = darkPanel(new BorderLayout(0, 4));
		header.setBorder(BorderFactory.createEmptyBorder(6, 2, 2, 2));
		header.add(wildSearch, BorderLayout.NORTH);
		header.add(boxRow("Sort by", encounterSortBox), BorderLayout.CENTER);
		wildTab.add(header, BorderLayout.NORTH);
		wildTab.add(wrapScroll(wildPanel), BorderLayout.CENTER);

		styleTabs(battleTabs, 3, 5);
		battleTabs.addTab("Wild", wildTab);
		battleTabs.addTab("Arenas", wrapScroll(arenaPanel));
		battleTabs.addTab("Slayer", wrapScroll(slayerPanel));
		battleTabs.addTab("Champions", wrapScroll(championPanel));
		battleTabs.addChangeListener(e -> refreshAll());
		return battleTabs;
	}

	private void rebuildBattleTab(PlayerSave save)
	{
		switch (battleTabs.getSelectedIndex())
		{
			case 0:
				rebuildWildPage(save);
				break;
			case 1:
				rebuildLeaderPage(arenaPanel, TrainerData.Kind.CITY_GYM, "Crests: " + save.getBadges().size() + "/" + GymRegistry.getBadgeCount(),
					"Right-click a leader in-game to challenge them.");
				break;
			case 2:
				rebuildLeaderPage(slayerPanel, TrainerData.Kind.SLAYER_GYM, "Slayer points: " + save.getSlayerPoints(),
					"Right-click one in-game to battle or spend points.");
				break;
			default:
				rebuildLeaderPage(championPanel, TrainerData.Kind.ELITE_FOUR, "Grandmasters & Champion",
					GymRegistry.hasBeatenAllGyms(save)
						? "Right-click one in-game to challenge them."
						: "Beat all " + GymRegistry.getBadgeCount() + " arena leaders to unlock them.");
				break;
		}
	}

	private void rebuildWildPage(PlayerSave save)
	{
		wildPanel.removeAll();
		MonsterSpecies roamer = save.getRoamingSpeciesId() == null ? null : SpeciesRegistry.get(save.getRoamingSpeciesId());
		String query = wildSearch.getText().trim().toLowerCase(Locale.ROOT);
		List<MonsterSpecies> banked = getSortedEncounters(save);
		boolean noneBanked = banked.isEmpty();
		banked.removeIf(species -> !matchesSearch(species, query));
		if (!save.isStarterChosen())
		{
			wildPanel.add(mutedLabel("Pick a starter in the Party tab first."));
		}
		else
		{
			if (roamer != null && matchesSearch(roamer, query))
			{
				int level = SpeciesRegistry.getCombatLevel(roamer.getId());
				addEncounterCard(roamer, "Roaming", EncounterLevels.getLowest(level), EncounterLevels.getHighest(level),
					() -> gameState.startRoamingEncounter(config.shinyOdds(), config.eliteOdds()), gameState::discardRoamer);
			}
			for (MonsterSpecies species : banked)
			{
				int combatLevel = gameState.getBankedCombatLevel(species.getId());
				addEncounterCard(species, "x" + save.getBankedEncounterCount(species.getId()),
					gameState.getLowestLevel(species, combatLevel), gameState.getHighestLevel(species, combatLevel),
					() -> gameState.startBankedEncounter(species.getId(), config.shinyOdds(), config.eliteOdds()),
					() -> gameState.discardEncounters(species.getId()));
			}
			if (noneBanked)
			{
				wildPanel.add(mutedLabel("Defeat monsters in OSRS to bank encounters with them."));
			}
			else if (wildPanel.getComponentCount() == 0)
			{
				wildPanel.add(mutedLabel("No encounter matches your search."));
			}
		}
		Ui.refresh(wildPanel);
	}

	/**
	 * Finds monsters by a part of their name, or by a type.
	 */
	private static boolean matchesSearch(MonsterSpecies species, String query)
	{
		return species.getName().toLowerCase(Locale.ROOT).contains(query)
			|| species.getPrimaryType().getDisplayName().equalsIgnoreCase(query)
			|| species.getSecondaryType() != null && species.getSecondaryType().getDisplayName().equalsIgnoreCase(query);
	}

	private List<MonsterSpecies> getSortedEncounters(PlayerSave save)
	{
		List<MonsterSpecies> banked = new ArrayList<>();
		for (String speciesId : save.getBankedEncounters().keySet())
		{
			MonsterSpecies species = SpeciesRegistry.get(speciesId);
			if (species != null)
			{
				banked.add(species);
			}
		}
		banked.sort(Comparator.comparing(MonsterSpecies::getName));
		// Sorting keeps the order of those that are equal
		Comparator<MonsterSpecies> byLevel = Comparator.comparingInt(species ->
			-gameState.getHighestLevel(species, gameState.getBankedCombatLevel(species.getId())));
		EncounterSort sort = (EncounterSort) encounterSortBox.getSelectedItem();
		if (sort == EncounterSort.LEVEL)
		{
			banked.sort(byLevel);
		}
		else if (sort == EncounterSort.COUNT)
		{
			banked.sort(Comparator.comparingInt((MonsterSpecies species) -> -save.getBankedEncounterCount(species.getId())).thenComparing(byLevel));
		}
		else if (sort == EncounterSort.BOSSES)
		{
			banked.sort(Comparator.comparing((MonsterSpecies species) -> !SpeciesRegistry.isBoss(species.getId())).thenComparing(byLevel));
		}
		else
		{
			banked.sort(Comparator.comparingInt(species -> -save.getBankedOrder().indexOf(species.getId())));
		}
		return banked;
	}

	private void addEncounterCard(MonsterSpecies species, String amount, int lowest, int highest, Supplier<BattleEngine> encounter, Runnable discard)
	{
		JPanel card = Ui.sidebarCard();
		JLabel title = boldLabel(Ui.wrap(ICON_TEXT_WIDTH, species.getName()));
		title.setIcon(spriteService.getSprite(species, 34, false, title::setIcon));
		title.setIconTextGap(6);
		card.add(title);
		JLabel info = mutedLabel(amount + " &bull; Lv.&nbsp;" + formatLevels(lowest, highest)
			+ (SpeciesRegistry.isBoss(species.getId()) ? " &bull; Boss" : "")
			+ "<br>" + RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType()));
		if (!SpeciesRegistry.isRaidBoss(species.getId()))
		{
			info.setToolTipText("An elite would be Lv. " + formatLevels(EncounterLevels.toEliteLevel(lowest), EncounterLevels.toEliteLevel(highest)));
		}
		card.add(info);
		Ui.add(card, 3, smallButton("Fight", () -> launch(encounter.get())));
		if (gameState.getSave().hasRule(ChallengeRule.UIM))
		{
			JButton throwAway = Ui.color(smallButton("Discard", () ->
			{
				if (JOptionPane.showConfirmDialog(WindowOwner.near(this), "Discard your encounter with " + species.getName() + "?", "Discard",
					JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
				{
					discard.run();
				}
			}), BUTTON_DANGER);
			throwAway.setToolTipText("Throw this encounter away to make room for another one.");
			Ui.add(card, 3, throwAway);
		}
		Ui.add(wildPanel, card, 5);
	}

	private static String formatLevels(int lowest, int highest)
	{
		return lowest == highest ? String.valueOf(lowest) : lowest + "-" + highest;
	}

	/**
	 * Lists all leaders of a kind. Those that are not revealed yet only show question marks.
	 */
	private void rebuildLeaderPage(JPanel page, TrainerData.Kind kind, String title, String help)
	{
		page.removeAll();
		page.add(sectionLabel(title));
		List<TrainerData> leaders = GymRegistry.getByKind(kind);
		Ui.add(page, mutedLabel(help), 5);
		List<TrainerData> revealed = GymRegistry.getRevealed(kind, gameState.getSave());
		for (TrainerData leader : leaders)
		{
			Ui.add(page, revealed.contains(leader) ? leaderCard(leader) : hiddenLeaderCard(), 3);
		}
		Ui.refresh(page);
	}

	private JPanel hiddenLeaderCard()
	{
		JPanel card = Ui.sidebarCard();
		JLabel name = boldLabel("???");
		name.setForeground(Ui.TEXT_MUTED);
		card.add(name);
		return card;
	}

	private JPanel leaderCard(TrainerData leader)
	{
		boolean beaten = gameState.getSave().hasBeaten(leader);
		String requirement = leader.getRequirementText();
		TrainerData first = gameState.getTrainerToBeatFirst(leader);
		ItemDefinition reward = leader.getFirstWinItemId() == null ? null : ItemRegistry.get(leader.getFirstWinItemId());
		int minutes = gameState.getMinutesUntilReady(leader);

		JPanel card = Ui.sidebarCard();
		JLabel name = boldLabel(Ui.wrap(ICON_TEXT_WIDTH, String.join(" / ", leader.getNpcNames()) + (beaten ? " ✓" : "")));
		name.setIcon(spriteService.getNpcPicture(leader.getName(), LEADER_PICTURE_SIZE, name::setIcon));
		name.setIconTextGap(8);
		card.add(name);
		card.add(mutedLabel(leader.getTitle() + " &bull; Lv.&nbsp;" + formatLevels(leader.getTeam().get(0).getLevel(), leader.getHighestLevel())
			+ "<br>" + leader.getLocation()
			+ (requirement.isEmpty() ? "" : "<br>Requires " + requirement)
			+ (first == null ? "" : "<br>Beat " + first.getName() + " first")
			+ (leader.getSlayerPoints() == 0 ? "" : "<br>" + leader.getSlayerPoints() * (beaten ? 1 : BattleEngine.FIRST_WIN_POINT_FACTOR) + " points")
			+ (reward == null || beaten ? "" : "<br>First win: " + reward.getName())
			+ (minutes == 0 ? "" : "<br>Rests for " + minutes + " min")));
		PlayerSave save = gameState.getSave();
		if (!beaten && !ArenaTrials.getRequired(save, leader).isEmpty())
		{
			Ui.add(card, 3, TrialDialog.createBar(save, leader));
			card.setToolTipText("Click to see which evolutions this arena asks for");
			makeClickable(card, () -> new TrialDialog(this, save, leader, spriteService).setVisible(true));
		}
		return card;
	}

	private void rebuildBagTab(PlayerSave save)
	{
		bagPages.values().forEach(JPanel::removeAll);

		JPanel balls = bagPages.get(BagPage.BALLS);
		for (BallTier tier : BallTier.values())
		{
			// Those the player has none of are listed too, to tell how to get them
			addBagCard(balls, ItemPictures.ofOrb(tier), tier.getDisplayName(), save.getBallCount(tier), "Catch bonus: " + tier.getEffectText()
					+ "<br><font color='#96b4d2'>" + tier.getSourceText() + "</font>", null,
				ItemLocks.isUnlocked(save, tier) ? null : ItemLocks.describeLock(tier.getRequiredBadges()));
		}

		fillBagPage(save, BagPage.FOOD, ItemDefinition.Category.CONSUMABLE, "Use...", this::openUseMenu);
		fillBagPage(save, BagPage.HELD, ItemDefinition.Category.HELD_ITEM, "Equip...", (button, item) -> openEquipDialog(item));
		fillBagPage(save, BagPage.SCROLLS, ItemDefinition.Category.TEACHABLE_SCROLL, "Teach...", (button, item) -> openTeachScrollDialog(item));
		fillBagPage(save, BagPage.OTHER, ItemDefinition.Category.ELITE_DROP, "Use...", (button, item) -> openUnlockScroll());

		for (Map.Entry<BagPage, JPanel> entry : bagPages.entrySet())
		{
			if (entry.getValue().getComponentCount() == 0)
			{
				entry.getValue().add(mutedLabel(entry.getKey().emptyText));
			}
		}

		bagPages.values().forEach(Ui::refresh);
	}

	private JTabbedPane buildBagTab()
	{
		JTabbedPane pane = new JTabbedPane();
		styleTabs(pane, 3, 5);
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
			boolean locked = !ItemLocks.isUnlocked(save, def);
			// Of the special drops, only the scroll is used from here
			boolean usable = def.getCategory() != ItemDefinition.Category.ELITE_DROP
				|| ItemRegistry.UNLOCK_SCROLL.equals(def.getId()) && save.hasRule(ChallengeRule.ITEM_DROP);
			if (usable && !locked)
			{
				button = smallButton(actionText, (JButton pressed) -> action.accept(pressed, def));
				button.setEnabled(!save.getParty().isEmpty());
			}
			addBagCard(bagPages.get(page), pictures.ofItem(def.getId(), this), def.getName(), count, def.getDescription(), button,
				locked ? ItemLocks.describeLock(def) : null);
		}
	}

	private void openItemUnlocks()
	{
		if (unlocksDialog == null || !unlocksDialog.isDisplayable())
		{
			unlocksDialog = new ItemUnlocksDialog(this, gameState, itemSearch);
		}
		unlocksDialog.setVisible(true);
		unlocksDialog.toFront();
	}

	private void openUnlockScroll()
	{
		new UnlockScrollDialog(this, gameState, itemSearch).setVisible(true);
	}

	/**
	 * The lock is the reason why the item can't be used, or null.
	 */
	private void addBagCard(JPanel page, Icon picture, String title, int count, String description, JButton button, String lock)
	{
		JPanel card = Ui.sidebarCard();
		JLabel name = boldLabel(Ui.wrap(ICON_TEXT_WIDTH, title + " x" + count));
		name.setIcon(picture);
		name.setIconTextGap(6);
		if (count == 0)
		{
			name.setForeground(Ui.TEXT_MUTED);
		}
		card.add(name);
		card.add(mutedLabel(description));
		if (lock != null)
		{
			name.setForeground(Ui.TEXT_MUTED);
			JLabel reason = mutedLabel(lock);
			reason.setIcon(new LockIcon(14));
			reason.setForeground(LOCK_COLOR);
			card.add(reason);
		}
		if (button != null)
		{
			Ui.add(card, 3, button);
		}
		Ui.add(page, card, 4);
	}

	/**
	 * Lets the player pick who gets food or a potion.
	 */
	private void openUseMenu(JButton button, ItemDefinition item)
	{
		JPopupMenu menu = new JPopupMenu();
		if (gameState.isInBattle())
		{
			addDisabledItem(menu, item.getXpPercent() > 0 ? "Finish your battle first" : "Finish your battle first, or use it there");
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
				JMenuItem entry = new JMenuItem(ColoredText.monster(mon, species));
				entry.setEnabled(gameState.canUseItem(mon, item));
				entry.addActionListener(e -> useItem(mon, item));
				menu.add(entry);
			}
		}
		menu.show(button, 0, button.getHeight());
	}

	private void useItem(MonsterInstance mon, ItemDefinition item)
	{
		if (item.getXpPercent() == 0)
		{
			gameState.useItem(mon, item);
			return;
		}
		List<String> messages = new ArrayList<>();
		EvolutionEvent evolution = gameState.drinkXp(mon, item, messages::add);
		// The first one only tells how much XP it was, which the XP bar shows
		if (messages.size() > 1)
		{
			JOptionPane.showMessageDialog(WindowOwner.near(this), String.join("\n", messages), item.getName(), JOptionPane.INFORMATION_MESSAGE);
		}
		showEvolution(evolution);
	}

	/**
	 * Plays an evolution that happened outside of battle, if there is one. Must be called on the Swing thread.
	 */
	public void showEvolution(EvolutionEvent evolution)
	{
		if (evolution != null)
		{
			EvolutionDialog.play(this, spriteService, audio, config.evolutionAnimations(), Collections.singletonList(evolution));
		}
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
		int partyIdx = ChoiceDialog.show(this, "Teach Move", "Choose a monster to teach " + scroll.getName() + ":",
			party.stream().map(mon -> describeMember(mon, " (" + mon.getMoves().size() + "/4 moves)")).collect(Collectors.toList()));
		if (partyIdx < 0)
		{
			return;
		}

		MonsterInstance target = party.get(partyIdx);
		for (MoveSlot slot : target.getMoves())
		{
			if (slot.getMoveId().equals(scroll.getTeachesMoveId()))
			{
				JOptionPane.showMessageDialog(WindowOwner.near(this), "That monster already knows this move!", "Already Learned", JOptionPane.INFORMATION_MESSAGE);
				return;
			}
		}

		if (target.getMoves().size() < 4)
		{
			gameState.teachScrollMove(partyIdx, scroll.getId(), 0);
			return;
		}

		// Already has 4 moves — prompt user to pick which existing move to replace
		int replaced = ChoiceDialog.show(this, "Replace Move",
			"Which move should " + MoveRegistry.get(scroll.getTeachesMoveId()).getName() + " replace?",
			target.getMoves().stream().map(slot -> ColoredText.move(MoveRegistry.get(slot.getMoveId()))).collect(Collectors.toList()));
		if (replaced >= 0)
		{
			gameState.teachScrollMove(partyIdx, scroll.getId(), replaced);
		}
	}

	private static String describeMember(MonsterInstance mon, String suffix)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		return "<html>" + mon.getDisplayName(species) + " Lv." + mon.getLevel() + "&nbsp; "
			+ RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType()) + suffix + "</html>";
	}

	private void openEquipDialog(ItemDefinition item)
	{
		List<MonsterInstance> party = gameState.getSave().getParty();
		if (party.isEmpty())
		{
			return;
		}
		int chosen = ChoiceDialog.show(this, "Equip Held Item", "Equip " + item.getName() + " on which monster?",
			party.stream().map(mon -> describeMember(mon, "")).collect(Collectors.toList()));
		if (chosen >= 0)
		{
			gameState.equipHeldItem(chosen, item.getId());
		}
	}

	private JPanel buildDexTab()
	{
		// The sort box lives outside the rebuilt list so state refreshes never close its popup.
		JPanel header = Ui.column(new JPanel(), ColorScheme.DARK_GRAY_COLOR);
		header.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));

		dexSortBox.setFocusable(false);
		dexSortBox.addActionListener(e -> showDexPage(0));
		dexViewBox.setFocusable(false);
		dexViewBox.addActionListener(e -> showDexPage(0));
		dexViewRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 3, 0));
		setUpSearch(dexSearch, () -> showDexPage(0));
		dexPageLabel.setForeground(Ui.TEXT_MUTED);
		JPanel pageRow = darkPanel(new BorderLayout(4, 0));
		pageRow.setAlignmentX(Component.LEFT_ALIGNMENT);
		pageRow.add(dexPrevButton, BorderLayout.WEST);
		pageRow.add(dexPageLabel, BorderLayout.CENTER);
		pageRow.add(dexNextButton, BorderLayout.EAST);

		header.add(dexCountLabel);
		Ui.add(header, dexStatsLabel, 3);
		header.add(dexViewRow);
		Ui.add(header, dexSortRow, 3);
		Ui.add(header, dexSearch, 3);
		header.add(pageRow);

		JPanel tab = darkPanel(new BorderLayout());
		tab.add(header, BorderLayout.NORTH);
		dexScroll = wrapScroll(dexPanel);
		tab.add(dexScroll, BorderLayout.CENTER);
		return tab;
	}

	private static void setUpSearch(IconTextField field, Runnable listener)
	{
		field.setIcon(IconTextField.Icon.SEARCH);
		field.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		field.setHoverBackgroundColor(ColorScheme.DARK_GRAY_HOVER_COLOR);
		field.setAlignmentX(Component.LEFT_ALIGNMENT);
		Ui.setHeight(field, 0, 26);
		Ui.onChange(field.getDocument(), listener);
	}

	private static JPanel boxRow(String text, JComboBox<?> box)
	{
		JLabel label = new JLabel(text);
		label.setForeground(Ui.TEXT_MUTED);
		JPanel row = darkPanel(new BorderLayout(6, 0));
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.add(label, BorderLayout.WEST);
		row.add(box, BorderLayout.CENTER);
		return row;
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
		return dexNormalSprites.contains(sp.getId()) ? "Show Radiant" : "Show Normal";
	}

	private void updateDexSprite(JLabel label, MonsterSpecies sp, boolean shinyCaught)
	{
		boolean showShiny = shinyCaught && !dexNormalSprites.contains(sp.getId());
		// Re-resolve on load, as the toggle may have changed while the image was downloading.
		label.setIcon(spriteService.getSprite(sp, 28, showShiny, icon -> updateDexSprite(label, sp, shinyCaught)));
	}

	private void updateDexPages(int size)
	{
		int pages = Math.max(1, (size + DEX_PAGE_SIZE - 1) / DEX_PAGE_SIZE);
		dexPage = Math.max(0, Math.min(dexPage, pages - 1));
		dexPageLabel.setText("Page " + (dexPage + 1) + " / " + pages);
		dexPrevButton.setEnabled(dexPage > 0);
		dexNextButton.setEnabled(dexPage < pages - 1);
	}

	private List<MonsterSpecies> getDexPage(List<MonsterSpecies> species)
	{
		int from = dexPage * DEX_PAGE_SIZE;
		return species.subList(from, Math.min(species.size(), from + DEX_PAGE_SIZE));
	}

	/**
	 * Fills the Runepedia with only the evolutions that the next arena asks for, and the monsters to catch for them.
	 * Their names are never hidden, as the player has to know what to look for.
	 */
	private void showNeeded(PlayerSave save, TrainerData arena)
	{
		Set<String> caught = save.getRuneDexCaught();
		String query = dexSearch.getText().trim().toLowerCase(Locale.ROOT);
		List<MonsterSpecies> needed = new ArrayList<>(ArenaTrials.getRequired(save, arena));
		needed.removeIf(sp -> !sp.getName().toLowerCase(Locale.ROOT).contains(query) && EvolutionRegistry.getEarlierForms(sp.getId()).stream()
			.noneMatch(form -> form.getName().toLowerCase(Locale.ROOT).contains(query)));
		// What is missing comes first
		needed.sort(Comparator.comparing(sp -> caught.contains(sp.getId())));
		updateDexPages(needed.size());

		if (dexPage == 0 && query.isEmpty())
		{
			JPanel progress = Ui.sidebarCard();
			progress.add(boldLabel("Next arena"));
			progress.add(mutedLabel(arena.getTitle() + " &bull; " + arena.getName()));
			progress.add(TrialDialog.createBar(save, arena));
			Ui.add(dexPanel, progress, 5);
		}
		if (needed.isEmpty())
		{
			dexPanel.add(mutedLabel("Nothing this arena asks for matches your search."));
		}
		for (MonsterSpecies sp : getDexPage(needed))
		{
			boolean done = caught.contains(sp.getId());
			JPanel card = Ui.sidebarCard();
			JLabel title = boldLabel(sp.getName());
			title.setIconTextGap(6);
			updateDexSprite(title, sp, false);
			card.add(title);
			JLabel status = mutedLabel(done ? "✓ Registered" : "Missing");
			status.setForeground(done ? Ui.GREEN : NEEDED_MISSING);
			card.add(status);
			if (!done)
			{
				for (MonsterSpecies form : EvolutionRegistry.getEarlierForms(sp.getId()))
				{
					card.add(mutedLabel((caught.contains(form.getId()) ? "✓ " : "&bull; ") + form.getName() + ", evolves at Lv.&nbsp;"
						+ EvolutionRegistry.getLevelEvolution(form.getId()).getLevel()));
				}
			}
			card.setToolTipText("Click to see its moves, stats and evolutions");
			makeClickable(card, () -> new SpeciesDialog(this, gameState.getSave(), spriteService, sp, false).setVisible(true));
			Ui.add(dexPanel, card, 3);
		}
	}

	private void rebuildDexTab(PlayerSave save)
	{
		dexPanel.removeAll();
		TrainerData arena = save.hasRule(ChallengeRule.YAMA) ? GymRegistry.getNextArena(save) : null;
		boolean onlyNeeded = arena != null && dexViewBox.getSelectedItem() == DexView.NEXT_ARENA;
		dexViewRow.setVisible(arena != null);
		dexSortRow.setVisible(!onlyNeeded);
		dexSearch.setToolTipText(onlyNeeded ? "Search what this arena asks for" : "Search the monsters you have seen");
		dexCountLabel.setText("Caught: " + save.getRuneDexCaught().size() + "/" + SpeciesRegistry.all().size());
		dexStatsLabel.setText(Ui.wrapSidebar("Seen: " + save.getRuneDexSeen().size() + " &bull; Radiant: " + save.getRuneDexShiny().size()));
		if (onlyNeeded)
		{
			showNeeded(save, arena);
			Ui.refresh(dexPanel);
			return;
		}
		List<MonsterSpecies> all = SpeciesRegistry.all();
		sortDex(all, save);
		String query = dexSearch.getText().trim().toLowerCase(Locale.ROOT);
		if (!query.isEmpty())
		{
			// Unseen monsters stay hidden, so searching cannot reveal them
			all.removeIf(sp -> !sp.getName().toLowerCase(Locale.ROOT).contains(query)
				|| !(save.getRuneDexSeen().contains(sp.getId()) || save.getRuneDexCaught().contains(sp.getId())));
		}
		updateDexPages(all.size());
		if (all.isEmpty())
		{
			dexPanel.add(mutedLabel("No seen monster matches your search."));
		}
		for (MonsterSpecies sp : getDexPage(all))
		{
			boolean seen = save.getRuneDexSeen().contains(sp.getId());
			boolean caught = save.getRuneDexCaught().contains(sp.getId());
			boolean shiny = save.getRuneDexShiny().contains(sp.getId());
			String prefix = String.format("#%02d ", sp.getDexNumber());

			JPanel card = Ui.sidebarCard();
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
				Ui.add(card, 3, smallButton(dexToggleText(sp), (JButton spriteToggle) ->
				{
					if (!dexNormalSprites.remove(sp.getId()))
					{
						dexNormalSprites.add(sp.getId());
					}
					spriteToggle.setText(dexToggleText(sp));
					updateDexSprite(dexLabel, sp, true);
				}));
			}
			Ui.add(dexPanel, card, 3);
		}

		Ui.refresh(dexPanel);
	}

	private void rebuildMoreTab(PlayerSave save)
	{
		switch (moreTabs.getSelectedIndex())
		{
			case 0:
				runsPage.rebuild();
				break;
			case 1:
				rebuildGuide(save);
				break;
			default:
				rebuildStats(save);
				break;
		}
	}

	private void rebuildGuide(PlayerSave save)
	{
		guidePanel.removeAll();
		for (GuideTopic topic : GuideTopic.values())
		{
			Ui.add(guidePanel, guideCard(topic, save), 3);
		}
		Ui.refresh(guidePanel);
	}

	private void rebuildStats(PlayerSave save)
	{
		statsPanel.removeAll();
		statsPanel.add(sectionLabel("Tamer Stats"));
		List<TrainerData> eliteFour = GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR);
		long eliteFourBeaten = eliteFour.stream().filter(member -> save.getEliteFourDefeated().contains(member.getId())).count();
		statsPanel.add(mutedLabel("Kills Tracked: " + save.getTotalKills()));
		statsPanel.add(mutedLabel("Monsters Caught: " + save.getTotalCaptures()));
		statsPanel.add(mutedLabel("Battles Won: " + save.getTotalBattlesWon()));
		statsPanel.add(mutedLabel("Crests: " + save.getBadges().size() + "/" + GymRegistry.getBadgeCount()));
		statsPanel.add(mutedLabel("Slayer Points: " + save.getSlayerPoints()));
		statsPanel.add(mutedLabel("Grandmasters & Champion: " + eliteFourBeaten + "/" + eliteFour.size()));
		if (!save.getFallen().isEmpty())
		{
			statsPanel.add(mutedLabel("Monsters Lost: " + save.getFallen().size()));
		}
		Ui.refresh(statsPanel);
	}

	private JPanel guideCard(GuideTopic topic, PlayerSave save)
	{
		JPanel card = Ui.sidebarCard();
		boolean open = topic == openTopic;
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		card.add(boldLabel(topic.getTitle()));
		if (open)
		{
			Ui.add(card, 3, mutedLabel(topic.getText()));
			if (topic == GuideTopic.PLACES)
			{
				Ui.add(card, 4, smallButton("Show all locations", () -> new LocationsDialog(this).setVisible(true)));
			}
		}
		makeClickable(card, () ->
		{
			openTopic = open ? null : topic;
			rebuildGuide(save);
		});
		return card;
	}

	private void launch(BattleEngine engine)
	{
		if (engine != null)
		{
			battleOpener.accept(engine);
		}
		else if (gameState.getSave().getWaitingMonster() != null)
		{
			ReleaseDialog.placeWaitingMonster(this, gameState);
		}
		else if (gameState.isInBattle())
		{
			JOptionPane.showMessageDialog(WindowOwner.near(this), "Finish your battle first.", "RuneTamer", JOptionPane.INFORMATION_MESSAGE);
		}
	}
}
