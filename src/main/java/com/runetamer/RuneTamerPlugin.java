package com.runetamer;

import com.google.inject.Provides;
import com.runetamer.battle.BattleEngine;
import com.runetamer.battle.MonsterFactory;
import com.runetamer.data.ArenaTrials;
import com.runetamer.data.DropRegistry;
import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.HealerRegistry;
import com.runetamer.data.ItemLocks;
import com.runetamer.data.NpcTrainerRegistry;
import com.runetamer.data.ShopRegistry;
import com.runetamer.data.ShopRegistry.ShopStock;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.Evolution;
import com.runetamer.model.GameSound;
import com.runetamer.model.Loot;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.TrainerData;
import com.runetamer.service.BossMusicPlayer;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import com.runetamer.service.StatusWatcher;
import com.runetamer.ui.AlertOverlay;
import com.runetamer.ui.AlertStyle;
import com.runetamer.ui.BallPainter;
import com.runetamer.ui.BattleWindow;
import com.runetamer.ui.DebugCommands;
import com.runetamer.ui.GameAudio;
import com.runetamer.ui.LockedItemOverlay;
import com.runetamer.ui.NpcMarkerOverlay;
import com.runetamer.ui.OsrsItemSearch;
import com.runetamer.ui.RunOverlay;
import com.runetamer.ui.RuneTamerPanel;
import com.runetamer.ui.ShopWindow;
import com.runetamer.ui.SlayerRewardsWindow;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.inject.Inject;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemComposition;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.SoundEffectVolume;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.CommandExecuted;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.InteractingChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.NpcChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.client.Notifier;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.ServerNpcLoot;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.AsyncBufferedImage;
import net.runelite.client.util.Text;
import net.runelite.http.api.item.ItemPrice;

@Slf4j
@PluginDescriptor(
	name = "RuneTamer",
	internalName = "rune-tamer",
	description = "A monster-taming minigame: catch OSRS monsters, evolve them and use them in turn-based battles.",
	tags = {"mob", "taming", "monster", "pet", "combat", "rpg"}
)
public class RuneTamerPlugin extends Plugin
{
	/** Shopkeepers often stand behind a counter, so this is slightly more than one tile. */
	private static final int MAX_INTERACT_DISTANCE = 3;
	/** The OSRS combat level from which kills can make a Wilderness boss roam. */
	private static final int MIN_ROAMER_KILL_LEVEL = 50;
	private static final int BOSS_TOKEN_DENOMINATOR = 5;
	private static final String DEBUG_COMMAND = "rt";
	/** Raid bosses can die once per phase, so later deaths within 5 minutes count as the same kill. */
	private static final int RAID_BOSS_KILL_TICKS = 500;
	private static final int STATUS_TICKS = 100;
	private static final int MAX_PRELOADED_SPRITES = 60;
	/** How many items to look up at once, so that the game doesn't stutter. */
	private static final int ITEMS_PER_CYCLE = 250;
	/** What still works with locked OSRS items in the inventory. */
	private static final Set<String> LOCKED_ITEM_OPTIONS = Set.of("Drop", "Destroy", "Release", "Examine", "Cancel");
	/** The options next to an open bank that use an item. The others only move it. */
	private static final Set<String> BANK_USE_OPTIONS = Set.of("Wear", "Wield", "Equip", "Eat", "Drink");
	/** The settings that change what the sidebar shows. */
	private static final Set<String> REFRESH_KEYS = Set.of("healAnywhere", "loadWikiSprites", "trainerCooldown", "gymCooldown");
	private static final Pattern CLUE_COMPLETED_PATTERN =
		Pattern.compile("You have completed [0-9,]+ ([a-z]+) Treasure Trails?\\.");

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private RuneTamerConfig config;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private GameStateManager gameState;

	@Inject
	private SpriteService spriteService;

	@Inject
	private ItemManager itemManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private AlertOverlay alertOverlay;

	@Inject
	private RunOverlay runOverlay;

	@Inject
	private LockedItemOverlay lockedItemOverlay;

	@Inject
	private NpcMarkerOverlay npcMarkerOverlay;

	@Inject
	private BossMusicPlayer bossMusicPlayer;

	@Inject
	private Notifier notifier;

	private final Random rng = new Random();
	private final OsrsItemSearch itemFinder = new ItemFinder();
	/** Whether the overlay has the OSRS items it counts, or will get them. */
	private volatile boolean osrsItemsRequested;
	private NavigationButton navButton;
	private RuneTamerPanel panel;
	/** Only used on the Swing thread, as is the trade window. */
	private BattleWindow battleWindow;
	/** The shop or the Slayer rewards, whichever was opened last. */
	private JDialog tradeWindow;
	private Actor lastInteractedNpc;
	/** Where the player stood when the storage box was opened, or null while it is closed. */
	private WorldPoint storageLocation;
	/** NPCs the local player has hit. */
	private final Set<NPC> damagedNpcs = new HashSet<>();
	/** Dead NPCs that were already credited, as one NPC may die several times before it despawns. */
	private final Set<NPC> creditedNpcs = new HashSet<>();
	/** Bosses credited on death whose loot has not arrived yet. */
	private final Set<String> bossesAwaitingLoot = new HashSet<>();
	private final Map<String, Integer> raidBossKillTicks = new HashMap<>();
	/** Game ticks since status conditions last acted on the party. */
	private int statusTicks;
	/** Only used on the Swing thread. */
	private final StatusWatcher statusWatcher = new StatusWatcher();
	private final GameAudio audio = new GameAudio()
	{
		@Override
		public void play(GameSound sound)
		{
			playSound(sound);
		}

		@Override
		public void setMusicCut(boolean cut)
		{
			bossMusicPlayer.setCut(cut);
		}
	};
	private final Runnable saveListener = this::updateOverlays;
	private final Runnable leaveListener = this::closeSaveWindows;

	@Override
	protected void startUp() throws Exception
	{
		gameState.addListener(saveListener);
		gameState.addLeaveListener(leaveListener);
		gameState.load();
		preloadSprites(Collections.emptyList());

		SwingUtilities.invokeLater(() ->
		{
			panel = new RuneTamerPanel(
				gameState,
				this::openBattle,
				spriteService,
				config,
				audio
			);
			panel.setItemSearch(itemFinder);
			navButton = NavigationButton.builder()
				.tooltip("RuneTamer")
				.icon(buildIcon())
				.priority(7)
				.panel(panel)
				.build();
			clientToolbar.addNavigation(navButton);
		});

		overlayManager.add(alertOverlay);
		overlayManager.add(runOverlay);
		overlayManager.add(lockedItemOverlay);
		overlayManager.add(npcMarkerOverlay);
		clientThread.invoke(() ->
		{
			// Those that spawned before the plugin was turned on
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				client.getTopLevelWorldView().npcs().forEach(npcMarkerOverlay::add);
			}
		});

		log.debug("RuneTamer started!");
	}

	private void updateOverlays()
	{
		runOverlay.update();
		lockedItemOverlay.update();
		if (!osrsItemsRequested && config.runOverlay() && gameState.getSave().hasRule(ChallengeRule.ITEM_DROP))
		{
			osrsItemsRequested = true;
			itemFinder.listTradeables(items ->
			{
				// The prices may not have arrived yet, and it tries again with the next change then
				osrsItemsRequested = !items.isEmpty();
				runOverlay.setOsrsItems(items);
			});
		}
	}

	/**
	 * Closes the windows that show the save the player is leaving. Must be called on the Swing thread.
	 */
	private void closeSaveWindows()
	{
		closeWindows();
		if (panel != null)
		{
			panel.closeStorage();
		}
	}

	private void closeWindows()
	{
		if (battleWindow != null)
		{
			battleWindow.dispose();
			battleWindow = null;
		}
		if (tradeWindow != null)
		{
			tradeWindow.dispose();
			tradeWindow = null;
		}
	}

	/**
	 * Looks up OSRS items on the client thread, and passes them on to the Swing thread.
	 */
	private final class ItemFinder implements OsrsItemSearch
	{
		/** Every tradeable item, once it was looked up. Only used on the client thread. */
		private List<OsrsItem> tradeables = Collections.emptyList();

		@Override
		public void listTradeables(Consumer<List<OsrsItem>> listener)
		{
			clientThread.invoke(() ->
			{
				if (client.getGameState().getState() < GameState.LOGIN_SCREEN.getState())
				{
					// The game has not loaded its items yet
					return false;
				}
				if (!tradeables.isEmpty())
				{
					deliver(tradeables, listener);
					return true;
				}
				Iterator<ItemPrice> left = itemManager.search("").iterator();
				List<OsrsItem> found = new ArrayList<>();
				clientThread.invokeLater(() ->
				{
					for (int i = 0; i < ITEMS_PER_CYCLE && left.hasNext(); i++)
					{
						ItemComposition item = itemManager.getItemComposition(left.next().getId());
						if (item.isTradeable())
						{
							found.add(new OsrsItem(item.getId(), item.getMembersName(), item.getPrice()));
						}
					}
					if (left.hasNext())
					{
						// Goes on in the next cycle
						return false;
					}
					tradeables = found;
					deliver(found, listener);
					return true;
				});
				return true;
			});
		}

		private void deliver(List<OsrsItem> items, Consumer<List<OsrsItem>> listener)
		{
			SwingUtilities.invokeLater(() -> listener.accept(items));
		}

		@Override
		public AsyncBufferedImage getImage(int itemId)
		{
			return itemManager.getImage(itemId);
		}
	}

	/**
	 * Must be called on the Swing thread.
	 */
	private void openBattle(BattleEngine engine)
	{
		preloadSprites(engine.getEnemyTeamSpecies());
		if (battleWindow == null)
		{
			Window owner = SwingUtilities.getWindowAncestor(client.getCanvas());
			battleWindow = new BattleWindow(owner, gameState, spriteService,
				(itemId, quantity) -> itemManager.getImage(itemId, quantity, quantity > 1), config, audio, this::announceStored, this::announceEliteLoot,
				bossMusicPlayer::setEnemy);
		}
		battleWindow.openBattle(engine);
		if (engine.isWildElite())
		{
			// There is only room for one banner, and radiants are rarer
			announceElite(engine.getEnemyMon(), !engine.isWildRadiant() || !config.radiantAlert());
		}
		if (engine.isWildRadiant())
		{
			announceRadiant(engine.getEnemyMon());
		}
	}

	/**
	 * Shows a shop or the Slayer rewards instead of the one that is open. Must be called on the Swing thread.
	 */
	private void openTrade(JDialog window)
	{
		if (tradeWindow != null)
		{
			tradeWindow.dispose();
		}
		tradeWindow = window;
		window.setVisible(true);
	}

	@Override
	protected void shutDown() throws Exception
	{
		gameState.save();
		gameState.removeListener(saveListener);
		gameState.removeLeaveListener(leaveListener);
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		if (panel != null)
		{
			panel.dispose();
			panel = null;
		}
		overlayManager.remove(alertOverlay);
		overlayManager.remove(runOverlay);
		overlayManager.remove(lockedItemOverlay);
		overlayManager.remove(npcMarkerOverlay);
		clientThread.invoke(npcMarkerOverlay::clear);
		clientThread.invoke(bossMusicPlayer::restoreVolume);
		alertOverlay.hide();
		SwingUtilities.invokeLater(this::closeWindows);
		lastInteractedNpc = null;
		storageLocation = null;
		clearKillTracking();
		log.debug("RuneTamer stopped!");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGIN_SCREEN || gameStateChanged.getGameState() == GameState.HOPPING)
		{
			gameState.resetInventoryBaseline();
			gameState.setAtBank(false);
			gameState.setLocation(null);
			clearKillTracking();
			npcMarkerOverlay.clear();
			bossMusicPlayer.reset();
		}
	}

	private void clearKillTracking()
	{
		damagedNpcs.clear();
		creditedNpcs.clear();
		bossesAwaitingLoot.clear();
		raidBossKillTicks.clear();
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INV)
		{
			List<String> rewards = gameState.updateInventoryCache(event.getItemContainer());
			if (config.chatNotifications() && config.bagChat() && !rewards.isEmpty())
			{
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
					"<col=70d670>RuneTamer Bag:</col> " + String.join(", ", rewards), null);
			}
		}
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (event.getGroupId() == InterfaceID.BANKMAIN)
		{
			gameState.setAtBank(true);
		}
	}

	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		if (event.getGroupId() == InterfaceID.BANKMAIN)
		{
			gameState.setAtBank(false);
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("runetamer".equals(event.getGroup()))
		{
			npcMarkerOverlay.update();
		}
		if ("runetamer".equals(event.getGroup()) && REFRESH_KEYS.contains(event.getKey()))
		{
			preloadSprites(Collections.emptyList());
			gameState.notifyListeners();
		}
	}

	/**
	 * Loads the pictures of the given species and of those the player is about to see, so that they show up at once.
	 */
	private void preloadSprites(List<MonsterSpecies> first)
	{
		PlayerSave save = gameState.getSave();
		Set<MonsterSpecies> wanted = new LinkedHashSet<>(first);
		if (!save.isStarterChosen())
		{
			wanted.addAll(SpeciesRegistry.getStarters());
		}
		for (MonsterInstance monster : new ArrayList<>(save.getParty()))
		{
			wanted.add(SpeciesRegistry.get(monster.getSpeciesId()));
			Evolution evolution = EvolutionRegistry.getLevelEvolution(monster.getSpeciesId());
			if (evolution != null)
			{
				wanted.add(SpeciesRegistry.get(evolution.getToId()));
			}
		}
		wanted.add(SpeciesRegistry.get(save.getRoamingSpeciesId()));
		List<String> banked = new ArrayList<>(save.getBankedOrder());
		Collections.reverse(banked);
		banked.forEach(id -> wanted.add(SpeciesRegistry.get(id)));
		wanted.remove(null);
		spriteService.preload(wanted.stream().limit(MAX_PRELOADED_SPRITES).collect(Collectors.toList()));
	}

	/**
	 * Plays a sound, even if the game's own sound effects are muted, as RuneTamer has its own volume.
	 */
	private void playSound(GameSound sound)
	{
		int volume = SoundEffectVolume.HIGH * config.soundVolume() / 100;
		if (volume <= 0 || sound.isBlacklisted() || !isSoundOn(sound.getKind()))
		{
			return;
		}
		clientThread.invoke(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				client.playSoundEffect(sound.getSoundId(), volume);
			}
		});
	}

	private boolean isSoundOn(GameSound.Kind kind)
	{
		switch (kind)
		{
			case MOVES:
				return config.moveSound();
			case DEATHS:
				return config.deathSound();
			case ORBS:
				return config.orbSound();
			case REWARDS:
				return config.rewardSound();
			case EVOLUTION:
				return config.evolutionSound();
			default:
				return config.alertSound();
		}
	}

	/**
	 * Adds client-side options below the ones that open a bank, pray at an altar or talk to a healer.
	 */
	@Subscribe
	public void onMenuOpened(MenuOpened event)
	{
		MenuEntry[] entries = event.getMenuEntries();
		boolean storageAdded = false;
		boolean healAdded = false;
		// From top to bottom, as inserting an entry only moves the ones above it
		for (int i = entries.length - 1; i >= 0; i--)
		{
			if (!storageAdded && isBankOption(entries[i]))
			{
				storageAdded = true;
				MenuEntry entry = entries[i];
				client.getMenu().createMenuEntry(i)
					.setOption("RuneTamer Storage")
					.setTarget(entry.getTarget())
					.setType(MenuAction.RUNELITE)
					.onClick(e -> openStorage(entry.getNpc(), entry.getParam0(), entry.getParam1()));
			}
			else if (!healAdded && isHealerOption(entries[i]))
			{
				healAdded = true;
				MenuEntry entry = entries[i];
				client.getMenu().createMenuEntry(i)
					.setOption("RuneTamer Heal " + describeHealPrice())
					.setTarget(entry.getTarget())
					.setType(MenuAction.RUNELITE)
					.onClick(e -> healParty(entry.getNpc(), entry.getParam0(), entry.getParam1()));
			}
		}
	}

	private static boolean isObjectOption(MenuAction type)
	{
		return type == MenuAction.GAME_OBJECT_FIRST_OPTION
			|| type == MenuAction.GAME_OBJECT_SECOND_OPTION
			|| type == MenuAction.GAME_OBJECT_THIRD_OPTION
			|| type == MenuAction.GAME_OBJECT_FOURTH_OPTION
			|| type == MenuAction.GAME_OBJECT_FIFTH_OPTION;
	}

	private static boolean isNpcOption(MenuAction type)
	{
		return type == MenuAction.NPC_FIRST_OPTION
			|| type == MenuAction.NPC_SECOND_OPTION
			|| type == MenuAction.NPC_THIRD_OPTION
			|| type == MenuAction.NPC_FOURTH_OPTION
			|| type == MenuAction.NPC_FIFTH_OPTION;
	}

	static boolean isHealerOption(MenuEntry entry)
	{
		if (isObjectOption(entry.getType()))
		{
			return "Pray".equals(entry.getOption()) || "Pray-at".equals(entry.getOption());
		}
		return isNpcOption(entry.getType()) && entry.getNpc() != null && entry.getNpc().getName() != null
			&& HealerRegistry.isHealer(Text.removeTags(entry.getNpc().getName()));
	}

	/**
	 * Heals the party at a healer NPC or, if there is none, at the altar on the given scene tile.
	 */
	private void healParty(NPC healer, int sceneX, int sceneY)
	{
		if (!isStarterChosen())
		{
			return;
		}
		if (!isNear(healer, sceneX, sceneY))
		{
			sendMessage("You need to be closer to heal your party.");
			return;
		}
		int cost = gameState.getHealCost();
		if (!gameState.needsHealing())
		{
			sendMessage("Your party doesn't need healing.");
		}
		else if (!gameState.healParty())
		{
			sendMessage("You have no free heals left, and healing costs " + cost + " RuneTamer coins. Your next free heal is "
				+ gameState.getSave().getKillsUntilHealCharge() + " kills away.");
		}
		else
		{
			sendMessage("Your party has been healed" + (cost > 0 ? " for " + cost + " RuneTamer coins."
				: ". Free heals left: " + gameState.getSave().getHealCharges() + "."));
		}
	}

	private String describeHealPrice()
	{
		int cost = gameState.getHealCost();
		return cost > 0 ? "(" + cost + " coins)" : "(" + gameState.getSave().getHealCharges() + " free)";
	}

	/**
	 * Whether the player is near an NPC or, if there is none, the object on the given scene tile.
	 */
	private boolean isNear(NPC npc, int sceneX, int sceneY)
	{
		if (npc != null)
		{
			return isNear(npc);
		}
		WorldPoint player = client.getLocalPlayer().getWorldLocation();
		return player.distanceTo(WorldPoint.fromScene(client, sceneX, sceneY, player.getPlane())) <= MAX_INTERACT_DISTANCE;
	}

	private boolean isNear(NPC npc)
	{
		return npc.getWorldArea().distanceTo(client.getLocalPlayer().getWorldLocation()) <= MAX_INTERACT_DISTANCE;
	}

	/**
	 * Whether the player picked a starter. Tells them to do so if not.
	 */
	private boolean isStarterChosen()
	{
		if (gameState.getSave().isStarterChosen())
		{
			return true;
		}
		sendMessage("Choose a starter in the RuneTamer sidebar first!");
		return false;
	}

	private void sendMessage(String message)
	{
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "<col=e6b840>RuneTamer:</col> " + message, null);
	}

	static boolean isBankOption(MenuEntry entry)
	{
		if (!isObjectOption(entry.getType()) && !isNpcOption(entry.getType()))
		{
			return false;
		}
		// Booths and bankers have a Bank option, while bank chests are opened with Use
		String target = Text.removeTags(entry.getTarget()).toLowerCase(Locale.ROOT);
		return "Bank".equals(entry.getOption())
			|| "Use".equals(entry.getOption()) && target.startsWith("bank chest");
	}

	/**
	 * Opens the storage box at a banker or, if there is none, at the bank on the given scene tile.
	 */
	private void openStorage(NPC banker, int sceneX, int sceneY)
	{
		if (!isStarterChosen())
		{
			return;
		}
		if (gameState.getSave().hasRule(ChallengeRule.UIM))
		{
			sendMessage("You have no storage in UIM Mode.");
			return;
		}
		if (!isNear(banker, sceneX, sceneY))
		{
			sendMessage("You need to be closer to the bank to open your storage.");
			return;
		}
		SwingUtilities.invokeLater(() ->
		{
			if (panel != null)
			{
				panel.openStorage();
			}
		});
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getLocalPlayer() != null)
		{
			// Instances report the place they are a copy of
			gameState.setLocation(WorldPoint.fromLocalInstance(client, client.getLocalPlayer().getLocalLocation()));
		}
		closeDistantStorage();
		bossMusicPlayer.update();
		boolean minutePassed = ++statusTicks >= STATUS_TICKS;
		if (minutePassed)
		{
			statusTicks = 0;
		}
		SwingUtilities.invokeLater(() -> updateStatus(minutePassed));
	}

	/**
	 * Lets status conditions act on the party after each minute, and tells which it got or lost. They wait while the party is in
	 * battle. Must be called on the Swing thread.
	 */
	private void updateStatus(boolean minutePassed)
	{
		if (gameState.isInBattle())
		{
			return;
		}
		List<String> messages = minutePassed ? gameState.passMinute() : new ArrayList<>();
		messages.addAll(statusWatcher.update(gameState.getSave()));
		if (config.chatNotifications() && config.statusChat() && !messages.isEmpty())
		{
			clientThread.invoke(() -> messages.forEach(this::sendMessage));
		}
	}

	/**
	 * Closes the storage box once the player walks away from where it was opened.
	 */
	private void closeDistantStorage()
	{
		if (panel == null || !panel.isStorageOpen() || client.getLocalPlayer() == null)
		{
			storageLocation = null;
			return;
		}
		WorldPoint player = client.getLocalPlayer().getWorldLocation();
		if (storageLocation == null)
		{
			storageLocation = player;
		}
		else if (player.distanceTo(storageLocation) > MAX_INTERACT_DISTANCE)
		{
			storageLocation = null;
			SwingUtilities.invokeLater(panel::closeStorage);
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!config.npcTrainers())
		{
			return;
		}
		MenuAction action = MenuAction.of(event.getType());
		if (action != MenuAction.EXAMINE_NPC)
		{
			return;
		}
		NPC npc = event.getMenuEntry().getNpc();
		if (npc == null || npc.getName() == null)
		{
			return;
		}
		String npcName = Text.removeTags(npc.getName());

		// Right-click Shop option for actual in-game shopkeepers
		ShopStock shop = ShopRegistry.matchNpc(npcName);
		if (shop != null)
		{
			String shopTarget = "<col=70d670>" + shop.getShopName() + "</col>";
			boolean exists = false;
			for (MenuEntry existing : client.getMenu().getMenuEntries())
			{
				if ("RuneTamer Shop".equals(existing.getOption()) && shopTarget.equals(existing.getTarget()))
				{
					exists = true;
					break;
				}
			}
			if (!exists)
			{
				client.getMenu().createMenuEntry(-1)
					.setOption("RuneTamer Shop")
					.setTarget(shopTarget)
					.setType(MenuAction.RUNELITE)
					.onClick(e ->
					{
						if (!isStarterChosen())
						{
							return;
						}
						if (!isNear(npc))
						{
							sendMessage("You need to be closer to " + npcName + " to trade.");
							return;
						}
						SwingUtilities.invokeLater(() -> openTrade(new ShopWindow(client.getCanvas(), gameState, npcName, shop, itemFinder)));
					});
			}
		}

		TrainerData trainer = NpcTrainerRegistry.matchNpc(npcName);
		if (trainer == null)
		{
			return;
		}

		String targetText = "<col=e6b840>" + trainer.getName() + " (Avg Lv." + trainer.getAverageLevel() + ")</col>";

		// Avoid duplicate entries on the same menu open
		for (MenuEntry existing : client.getMenu().getMenuEntries())
		{
			if ("Challenge".equals(existing.getOption()) && targetText.equals(existing.getTarget()))
			{
				return;
			}
		}

		if (trainer.isSlayerMaster())
		{
			client.getMenu().createMenuEntry(-1)
				.setOption("RuneTamer Rewards")
				.setTarget("<col=e6b840>" + trainer.getName() + "</col>")
				.setType(MenuAction.RUNELITE)
				.onClick(e -> openSlayerRewards(npc, trainer));
		}

		client.getMenu().createMenuEntry(-1)
			.setOption("Challenge")
			.setTarget(targetText)
			.setType(MenuAction.RUNELITE)
			.onClick(e ->
			{
				if (!isStarterChosen())
				{
					return;
				}
				if (!isNear(npc))
				{
					sendMessage("You need to be closer to " + trainer.getName() + " to challenge them.");
					return;
				}
				if (!trainer.meetsRequirements(client.getLocalPlayer().getCombatLevel(), client.getRealSkillLevel(Skill.SLAYER)))
				{
					sendMessage(trainer.getName() + " only battles players with these levels: " + trainer.getRequirementText() + ".");
					return;
				}
				if (gameState.isInBattle())
				{
					sendMessage("Finish your battle first.");
					return;
				}
				TrainerData first = gameState.getTrainerToBeatFirst(trainer);
				if (first != null)
				{
					sendMessage("You have to beat " + first.getName() + " before you can challenge " + trainer.getName() + ".");
					return;
				}
				int missing = ArenaTrials.getMissing(gameState.getSave(), trainer).size();
				if (missing > 0)
				{
					sendMessage("Yama's Trial: you still have to register " + missing + (missing == 1 ? " monster" : " monsters")
						+ " in your Runepedia before you can challenge " + trainer.getName() + ". The Battle tab shows which.");
					return;
				}
				if (gameState.getSave().getWaitingMonster() != null)
				{
					sendMessage("Choose what happens to the monster you caught first. It is waiting in the Party tab.");
					return;
				}
				int minutes = gameState.getMinutesUntilReady(trainer);
				if (minutes > 0)
				{
					sendMessage(trainer.getName() + " is resting after your last battle. Come back in "
						+ minutes + (minutes == 1 ? " minute." : " minutes."));
					return;
				}
				if (!gameState.hasAlivePartyMember())
				{
					sendMessage("Your party is knocked out! Heal at an altar, priest or nurse first.");
					return;
				}
				BattleEngine engine = gameState.startTrainerBattle(trainer);
				if (engine != null)
				{
					SwingUtilities.invokeLater(() -> openBattle(engine));
				}
			});
	}

	private void openSlayerRewards(NPC npc, TrainerData master)
	{
		if (!isStarterChosen())
		{
			return;
		}
		if (!isNear(npc))
		{
			sendMessage("You need to be closer to " + master.getName() + " to spend your points.");
			return;
		}
		SwingUtilities.invokeLater(() -> openTrade(new SlayerRewardsWindow(client.getCanvas(), gameState, itemFinder)));
	}

	/**
	 * Keeps the player from using locked items in saves with the Item Drop rule. They can still be dropped, banked, sold or taken off.
	 */
	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		PlayerSave save = gameState.getSave();
		if (!config.blockLockedItems() || !save.hasRule(ChallengeRule.ITEM_DROP) || !save.isStarterChosen())
		{
			return;
		}
		int itemId = getUsedItem(event);
		if (itemId > 0 && lockedItemOverlay.isLocked(save, itemId))
		{
			event.consume();
			ItemComposition item = itemManager.getItemComposition(itemManager.canonicalize(itemId));
			sendMessage(item.getMembersName() + " can't be used yet. " + ItemLocks.describeLock(ItemLocks.getStep(item.getId(), item.getPrice())) + ".");
		}
	}

	/**
	 * The item that a click would use, or -1 if it uses none.
	 */
	static int getUsedItem(MenuOptionClicked event)
	{
		Widget widget = event.getWidget();
		MenuAction action = event.getMenuAction();
		if (widget == null || action == MenuAction.EXAMINE_ITEM
			|| action != MenuAction.CC_OP && action != MenuAction.CC_OP_LOW_PRIORITY && action != MenuAction.WIDGET_TARGET && action != MenuAction.WIDGET_TARGET_ON_WIDGET)
		{
			return -1;
		}
		String option = Text.removeTags(event.getMenuOption());
		switch (WidgetUtil.componentToInterface(widget.getId()))
		{
			case InterfaceID.INVENTORY:
			case InterfaceID.EQUIPMENT_SIDE:
				return LOCKED_ITEM_OPTIONS.contains(option) ? -1 : widget.getItemId();
			case InterfaceID.BANKSIDE:
				return BANK_USE_OPTIONS.contains(option) ? widget.getItemId() : -1;
			case InterfaceID.WORNITEMS:
			{
				// Each slot is a widget with its item in the second child
				Widget item = widget.getChild(1);
				return item == null || "Remove".equals(option) || "Examine".equals(option) ? -1 : item.getItemId();
			}
			default:
				return -1;
		}
	}

	@Subscribe
	public void onInteractingChanged(InteractingChanged event)
	{
		Player local = client.getLocalPlayer();
		if (local != null && event.getSource() == local && event.getTarget() instanceof NPC)
		{
			lastInteractedNpc = event.getTarget();
		}
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		if (event.getActor() instanceof NPC && event.getHitsplat().isMine())
		{
			damagedNpcs.add((NPC) event.getActor());
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		npcMarkerOverlay.add(event.getNpc());
	}

	@Subscribe
	public void onNpcChanged(NpcChanged event)
	{
		npcMarkerOverlay.add(event.getNpc());
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		npcMarkerOverlay.remove(event.getNpc());
		damagedNpcs.remove(event.getNpc());
		creditedNpcs.remove(event.getNpc());
	}

	@Subscribe
	public void onActorDeath(ActorDeath event)
	{
		if (!config.trackNpcKills())
		{
			return;
		}
		Actor actor = event.getActor();
		if (!(actor instanceof NPC))
		{
			return;
		}
		Player local = client.getLocalPlayer();
		if (local == null)
		{
			return;
		}
		// Only credit kills the local player damaged, was interacting with or that targeted the player
		if (!damagedNpcs.contains(actor) && actor != lastInteractedNpc && actor.getInteracting() != local)
		{
			return;
		}
		if (actor == lastInteractedNpc)
		{
			lastInteractedNpc = null;
		}

		if (actor.getName() == null || !creditedNpcs.add((NPC) actor))
		{
			return;
		}
		String npcName = Text.removeTags(actor.getName());

		MonsterSpecies matched = SpeciesRegistry.matchOsrsNpcName(npcName);
		if (matched != null)
		{
			if (SpeciesRegistry.isBoss(matched.getId()))
			{
				bossesAwaitingLoot.add(matched.getId());
			}
			creditKill(matched, actor.getCombatLevel());
		}
	}

	/**
	 * Banks an encounter token for a kill. Bosses only have a chance to drop one, and other strong monsters may make a
	 * Wilderness boss roam instead.
	 */
	private void creditKill(MonsterSpecies species, int combatLevel)
	{
		String id = species.getId();
		if (SpeciesRegistry.isRaidBoss(id))
		{
			Integer lastKill = raidBossKillTicks.get(id);
			if (lastKill != null && client.getTickCount() - lastKill < RAID_BOSS_KILL_TICKS)
			{
				return;
			}
			raidBossKillTicks.put(id, client.getTickCount());
		}

		boolean boss = SpeciesRegistry.isBoss(id);
		if (boss && rng.nextInt(BOSS_TOKEN_DENOMINATOR) != 0)
		{
			gameState.recordKill(id);
			return;
		}
		if (!boss && gameState.hasRoomForEncounter() && isRoamerDue(combatLevel))
		{
			gameState.recordKill(id);
			announceRoamer(gameState.spawnRoamer());
			return;
		}

		MonsterSpecies granted = gameState.grantBankedEncounter(id, combatLevel);
		if (granted == null)
		{
			if (config.chatNotifications() && config.tokenChat())
			{
				sendMessage("You can only hold one encounter in UIM Mode. Use or discard it to get another.");
			}
			return;
		}
		spriteService.preload(Collections.singletonList(granted));
		if (SpeciesRegistry.isBoss(granted.getId()))
		{
			announceBossToken(granted);
		}
		else if (config.chatNotifications() && config.tokenChat())
		{
			sendMessage(granted == species ? "Banked 1 " + species.getName() + " encounter token!"
				: "The Randomizer turned " + species.getName() + " into a " + granted.getName() + " encounter token!");
		}
	}

	private boolean isRoamerDue(int combatLevel)
	{
		return config.wildernessRoamers()
			&& combatLevel >= MIN_ROAMER_KILL_LEVEL
			&& gameState.getSave().getRoamingSpeciesId() == null
			&& rng.nextInt(Math.max(1, config.roamerOdds())) == 0;
	}

	private void announceBossToken(MonsterSpecies boss)
	{
		if (config.tokenChat())
		{
			sendAlert(AlertStyle.BOSS_TOKEN, "BOSS TOKEN!", boss.getName(), "awaits you in the Battle tab.");
		}
		if (config.bossTokenAlert())
		{
			showBanner(AlertStyle.BOSS_TOKEN, boss, false, "Boss encounter token!", boss.getName() + " awaits you in the Battle tab");
		}
		notifier.notify(config.bossTokenNotification(), "RuneTamer: you received a " + boss.getName() + " encounter token!");
	}

	/**
	 * Tells the player about an orb that is too rare to miss.
	 */
	private void announceRareOrb(BallTier orb, String source)
	{
		AlertStyle style = orb == BallTier.GILDED ? AlertStyle.GILDED_ORB : AlertStyle.THIRD_AGE_ORB;
		if (config.bagChat())
		{
			sendAlert(style, "RARE ORB!", "You received a " + orb.getDisplayName(), "from " + source + "!");
		}
		if (config.rareOrbAlert())
		{
			alertOverlay.show(style, orb, "You received a " + orb.getDisplayName() + "!", "A very rare find from " + source);
			playSound(style.getSound());
		}
		notifier.notify(config.rareOrbNotification(), "RuneTamer: you received a " + orb.getDisplayName() + " from " + source + "!");
	}

	private void announceRoamer(MonsterSpecies roamer)
	{
		if (config.roamerChat())
		{
			sendAlert(AlertStyle.ROAMER, "ROAMING BOSS!", roamer.getName(), "roams in the Battle tab until you fight it.");
		}
		if (config.roamerAlert())
		{
			showBanner(AlertStyle.ROAMER, roamer, false, "Roaming Wilderness boss!", roamer.getName() + " awaits you in the Battle tab");
		}
		notifier.notify(config.roamerNotification(), "RuneTamer: " + roamer.getName() + " is roaming!");
	}

	/**
	 * Tells the player that a caught monster went to the storage because the party was full. May be called from any thread.
	 */
	private void announceStored(MonsterInstance monster)
	{
		clientThread.invoke(() ->
		{
			MonsterSpecies species = SpeciesRegistry.get(monster.getSpeciesId());
			String name = monster.getDisplayName(species);
			if (config.storageChat())
			{
				sendAlert(AlertStyle.STORAGE, "Party full!", name, "was sent to your storage. Visit a bank to swap monsters.");
			}
			if (config.storageAlert())
			{
				showBanner(AlertStyle.STORAGE, species, monster.isShiny(), "Your party is full", name + " was sent to your storage");
			}
			notifier.notify(config.storageNotification(), "RuneTamer: your party is full, so " + name + " was sent to your storage.");
		});
	}

	/**
	 * May be called from any thread.
	 */
	private void announceElite(MonsterInstance elite, boolean banner)
	{
		clientThread.invoke(() ->
		{
			MonsterSpecies species = SpeciesRegistry.get(elite.getSpeciesId());
			String name = species.getName() + " Lv." + elite.getLevel();
			if (config.eliteChat())
			{
				sendAlert(AlertStyle.ELITE, "ELITE ENCOUNTER!", name, "is much stronger than others of its kind.");
			}
			if (banner && config.eliteAlert())
			{
				showBanner(AlertStyle.ELITE, species, elite.isShiny(), "Elite encounter!", name + " is much stronger than others");
			}
		});
	}

	/**
	 * May be called from any thread.
	 */
	private void announceRadiant(MonsterInstance radiant)
	{
		clientThread.invoke(() ->
		{
			MonsterSpecies species = SpeciesRegistry.get(radiant.getSpeciesId());
			String name = (radiant.isElite() ? "Elite " : "") + species.getName() + " Lv." + radiant.getLevel();
			if (config.radiantChat())
			{
				sendAlert(AlertStyle.RADIANT, "RADIANT ENCOUNTER!", name, "shines in rare colors. Don't let it get away!");
			}
			if (config.radiantAlert())
			{
				showBanner(AlertStyle.RADIANT, species, true, "Radiant encounter!", name + " shines in rare colors");
			}
			notifier.notify(config.radiantNotification(), "RuneTamer: you encountered a radiant " + species.getName() + "!");
		});
	}

	/**
	 * May be called from any thread.
	 */
	private void announceEliteLoot(MonsterInstance elite, List<Loot> loot)
	{
		String drops = loot.stream()
			.map(drop -> Loot.COINS.equals(drop.getItemId()) ? drop.getAmount() + " coins" : drop.getAmount() + "x " + drop.getName())
			.collect(Collectors.joining(", "));
		clientThread.invoke(() ->
		{
			if (config.chatNotifications() && config.eliteChat())
			{
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "<col=" + AlertStyle.ELITE.getChatColor() + ">RuneTamer:</col> The elite "
					+ SpeciesRegistry.get(elite.getSpeciesId()).getName() + " dropped <col=e6b840>" + drops + "</col>.", null);
			}
		});
	}

	private void showBanner(AlertStyle style, MonsterSpecies species, boolean radiant, String title, String text)
	{
		alertOverlay.show(style, species, radiant, title, text);
		if (style.getSound() != null)
		{
			playSound(style.getSound());
		}
	}

	/**
	 * Rare events stand out from the other lines in the chat.
	 */
	private void sendAlert(AlertStyle style, String title, String subject, String text)
	{
		if (config.chatNotifications())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
				"<col=" + style.getChatColor() + ">RuneTamer: " + title + "</col> <col=e6b840>" + subject + "</col> " + text, null);
		}
	}

	/**
	 * Runs the ::rt commands of the debug mode.
	 */
	@Subscribe
	public void onCommandExecuted(CommandExecuted event)
	{
		if (!config.debugMode() || !DEBUG_COMMAND.equalsIgnoreCase(event.getCommand()))
		{
			return;
		}
		String[] words = event.getArguments();
		String first = words.length == 0 ? "" : words[0].toLowerCase(Locale.ROOT);
		if ("kill".equals(first) || "alert".equals(first) || "sound".equals(first))
		{
			String rest = String.join(" ", Arrays.copyOfRange(words, 1, words.length));
			sendMessage("kill".equals(first) ? simulateKill(rest) : "alert".equals(first) ? simulateAlert(rest) : testSound(rest));
			return;
		}
		SwingUtilities.invokeLater(() ->
		{
			if (panel == null)
			{
				return;
			}
			List<String> answers = new DebugCommands(gameState, this::openBattle, panel::showEvolution).run(words);
			clientThread.invoke(() -> answers.forEach(this::sendMessage));
		});
	}

	private String simulateKill(String nameAndLevel)
	{
		if (!isStarterChosen())
		{
			return "No kill was simulated.";
		}
		String name = nameAndLevel.replaceAll("\\s+\\d{1,4}$", "");
		MonsterSpecies species = DebugCommands.findSpecies(name);
		if (species == null)
		{
			return "There is no monster called " + name + ".";
		}
		int combatLevel = name.length() == nameAndLevel.length()
			? SpeciesRegistry.getCombatLevel(species.getId())
			: Integer.parseInt(nameAndLevel.substring(name.length()).trim());
		raidBossKillTicks.remove(species.getId());
		creditKill(species, combatLevel);
		return "Simulated a kill of " + species.getName() + " (level " + combatLevel + ").";
	}

	private String testSound(String id)
	{
		if (!id.matches("\\d{1,5}"))
		{
			return "Add the number of a sound, such as ::rt sound 2655.";
		}
		GameSound sound = GameSound.forTest(Integer.parseInt(id));
		if (sound.isBlacklisted())
		{
			return "Sound " + id + " is on the blacklist and never plays.";
		}
		playSound(sound);
		return "Played sound " + id + ".";
	}

	private String simulateAlert(String kind)
	{
		MonsterSpecies example = SpeciesRegistry.get("king_black_dragon");
		switch (kind.toLowerCase(Locale.ROOT))
		{
			case "token":
				announceBossToken(example);
				break;
			case "elite":
				announceElite(MonsterFactory.create(example.getId(), 50, false, true), true);
				break;
			case "radiant":
				announceRadiant(MonsterFactory.create(example.getId(), 50, true, false));
				break;
			case "roamer":
				announceRoamer(example);
				break;
			case "storage":
				announceStored(MonsterFactory.create(example.getId(), 50, false, false));
				break;
			case "gilded":
				announceRareOrb(BallTier.GILDED, "your master clue");
				break;
			case "thirdage":
				announceRareOrb(BallTier.THIRD_AGE, example.getName());
				break;
			default:
				return "Choose token, elite, radiant, roamer, storage, gilded or thirdage.";
		}
		return "This was only a test.";
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE && event.getType() != ChatMessageType.SPAM)
		{
			return;
		}
		Matcher matcher = CLUE_COMPLETED_PATTERN.matcher(Text.removeTags(event.getMessage()));
		if (matcher.find())
		{
			String tier = matcher.group(1);
			rollBallDrop(BallTier.GILDED, DropRegistry.gildedBallChance(tier, config.gildedBallOdds()), "your " + tier + " clue");
		}
	}

	@Subscribe
	public void onServerNpcLoot(ServerNpcLoot event)
	{
		NPCComposition npc = event.getComposition();
		String npcName = Text.removeTags(npc.getName());

		// Some bosses never report a death, so their loot counts as the kill
		MonsterSpecies species = SpeciesRegistry.matchOsrsNpcName(npcName);
		if (config.trackNpcKills() && species != null && SpeciesRegistry.isBoss(species.getId())
			&& !bossesAwaitingLoot.remove(species.getId()))
		{
			creditKill(species, npc.getCombatLevel());
		}

		rollBallDrop(BallTier.THIRD_AGE,
			DropRegistry.thirdAgeBallChance(npcName, npc.getCombatLevel(), config.thirdAgeBallOdds()), npcName);
		if (DropRegistry.isSuperiorSlayerMonster(npcName))
		{
			rollBallDrop(BallTier.SLAYER, DropRegistry.SLAYER_BALL_CHANCE, npcName);
		}
	}

	private void rollBallDrop(BallTier tier, double chance, String source)
	{
		if (!gameState.getSave().isStarterChosen() || rng.nextDouble() >= chance)
		{
			return;
		}
		gameState.awardBall(tier);
		if (tier == BallTier.GILDED || tier == BallTier.THIRD_AGE)
		{
			announceRareOrb(tier, source);
		}
		else if (config.chatNotifications() && config.bagChat())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
				"<col=ff55ff>RuneTamer:</col> You received a " + tier.getDisplayName() + " from " + source + "!", null);
		}
	}

	private BufferedImage buildIcon()
	{
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		BallPainter.paintBall(g, BallTier.RUNITE, 8, 8, 7, 0, 0);
		g.dispose();
		return img;
	}

	@Provides
	RuneTamerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(RuneTamerConfig.class);
	}
}
