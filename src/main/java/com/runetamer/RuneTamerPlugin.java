package com.runetamer;

import com.google.inject.Provides;
import com.runetamer.battle.BattleEngine;
import com.runetamer.data.DropRegistry;
import com.runetamer.data.HealerRegistry;
import com.runetamer.data.NpcTrainerRegistry;
import com.runetamer.data.ShopRegistry;
import com.runetamer.data.ShopRegistry.ShopStock;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.GameSound;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import com.runetamer.ui.BallPainter;
import com.runetamer.ui.BattleWindow;
import com.runetamer.ui.BossTokenOverlay;
import com.runetamer.ui.RuneTamerPanel;
import com.runetamer.ui.ShopWindow;
import com.runetamer.ui.SlayerRewardsWindow;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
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
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.InteractingChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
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
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "RuneTamer",
	description = "A monster-catching, crafting, and turn-based battle RPG plugin for OSRS.",
	tags = {"mob", "taming", "monster", "pet", "combat", "rpg"}
)
public class RuneTamerPlugin extends Plugin
{
	/** Shopkeepers often stand behind a counter, so this is slightly more than one tile. */
	private static final int MAX_INTERACT_DISTANCE = 3;
	private static final int ROAMING_SPAWN_DENOMINATOR = 100;
	private static final int BOSS_TOKEN_DENOMINATOR = 5;
	/** Raid bosses can die once per phase, so later deaths within 5 minutes count as the same kill. */
	private static final int RAID_BOSS_KILL_TICKS = 500;
	private static final int STATUS_TICKS = 100;
	/** The settings that change what the sidebar shows. */
	private static final Set<String> REFRESH_KEYS = Set.of("healAnywhere", "trainerCooldown", "gymCooldown");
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
	private BossTokenOverlay bossTokenOverlay;

	@Inject
	private Notifier notifier;

	private final Random rng = new Random();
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

	@Override
	protected void startUp() throws Exception
	{
		gameState.load();

		SwingUtilities.invokeLater(() ->
		{
			panel = new RuneTamerPanel(
				gameState,
				this::openBattle,
				spriteService,
				() -> Math.max(1, config.shinyOdds()),
				() -> Math.max(1, config.eliteOdds()),
				config::healAnywhere,
				this::playSound
			);
			navButton = NavigationButton.builder()
				.tooltip("RuneTamer")
				.icon(buildIcon())
				.priority(7)
				.panel(panel)
				.build();
			clientToolbar.addNavigation(navButton);
		});

		overlayManager.add(bossTokenOverlay);

		log.debug("RuneTamer started!");
	}

	/**
	 * Must be called on the Swing thread.
	 */
	private void openBattle(BattleEngine engine)
	{
		if (battleWindow == null)
		{
			Window owner = SwingUtilities.getWindowAncestor(client.getCanvas());
			battleWindow = new BattleWindow(owner, gameState, spriteService,
				(itemId, quantity) -> itemManager.getImage(itemId, quantity, quantity > 1), this::playSound);
		}
		battleWindow.openBattle(engine);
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
		overlayManager.remove(bossTokenOverlay);
		bossTokenOverlay.hide();
		SwingUtilities.invokeLater(() ->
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
		});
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
			if (config.chatNotifications() && !rewards.isEmpty())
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
		if ("runetamer".equals(event.getGroup()) && REFRESH_KEYS.contains(event.getKey()))
		{
			gameState.notifyListeners();
		}
	}

	/**
	 * Plays a sound, even if the game's own sound effects are muted, as battles and evolutions have their own toggles.
	 */
	private void playSound(GameSound sound)
	{
		if (sound.isEvolution() && !config.evolutionSound())
		{
			return;
		}
		clientThread.invoke(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				client.playSoundEffect(sound.getSoundId(), SoundEffectVolume.MEDIUM_LOW);
			}
		});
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
		if (++statusTicks >= STATUS_TICKS)
		{
			statusTicks = 0;
			SwingUtilities.invokeLater(this::passMinute);
		}
	}

	/**
	 * Lets status conditions act on the party, unless it is in battle. Must be called on the Swing thread.
	 */
	private void passMinute()
	{
		List<String> messages = gameState.passMinute();
		if (config.chatNotifications() && !messages.isEmpty())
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
						SwingUtilities.invokeLater(() -> openTrade(new ShopWindow(client.getCanvas(), gameState, npcName, shop)));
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
				TrainerData first = gameState.getEliteFourToBeatFirst(trainer);
				if (first != null)
				{
					sendMessage("You have to beat " + first.getName() + " before you can challenge " + trainer.getName() + ".");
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
		SwingUtilities.invokeLater(() -> openTrade(new SlayerRewardsWindow(client.getCanvas(), gameState)));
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
	public void onNpcDespawned(NpcDespawned event)
	{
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

		// Rare roaming encounter spawn across Gielinor
		if (gameState.getSave().getRoamingSpeciesId() == null && rng.nextInt(ROAMING_SPAWN_DENOMINATOR) == 0)
		{
			gameState.rollRoamingSpawn();
			String roamerId = gameState.getSave().getRoamingSpeciesId();
			MonsterSpecies roamer = SpeciesRegistry.get(roamerId);
			if (roamer != null && config.chatNotifications())
			{
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
					"<col=55ccff>RuneTamer:</col> A rare roaming " + roamer.getName() + " has appeared!", null);
			}
		}
	}

	/**
	 * Banks an encounter token for a kill. Bosses only have a chance to drop one.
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

		if (SpeciesRegistry.isBoss(id) && rng.nextInt(BOSS_TOKEN_DENOMINATOR) != 0)
		{
			gameState.recordKill(id);
			return;
		}

		gameState.grantBankedEncounter(id, combatLevel);
		if (SpeciesRegistry.isBoss(id))
		{
			announceBossToken(species);
			return;
		}
		if (config.chatNotifications())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
				"<col=e6b840>RuneTamer:</col> Banked 1 " + species.getName() + " encounter token!", null);
		}
	}

	/**
	 * Boss tokens are rare, so they get more than a line in the chat.
	 */
	private void announceBossToken(MonsterSpecies boss)
	{
		if (config.chatNotifications())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
				"<col=ff3b3b>RuneTamer: BOSS TOKEN!</col> <col=e6b840>" + boss.getName() + "</col> awaits you in the Battle tab.", null);
		}
		if (config.bossTokenAlert())
		{
			bossTokenOverlay.show(boss);
			playSound(GameSound.BOSS_TOKEN);
		}
		notifier.notify(config.bossTokenNotification(), "RuneTamer: you received a " + boss.getName() + " encounter token!");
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
		if (config.chatNotifications())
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
