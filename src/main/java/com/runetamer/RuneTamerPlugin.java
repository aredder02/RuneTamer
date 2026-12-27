package com.runetamer;

import com.google.inject.Provides;
import com.runetamer.battle.BattleEngine;
import com.runetamer.data.NpcTrainerRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import com.runetamer.ui.BattleWindow;
import com.runetamer.ui.RuneTamerPanel;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.InteractingChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

@Slf4j
@PluginDescriptor(
	name = "RuneTamer",
	description = "A monster-catching, crafting, and turn-based battle RPG plugin for OSRS.",
	tags = {"mob", "taming", "monster", "pet", "combat", "rpg"}
)
public class RuneTamerPlugin extends Plugin
{
	private static final int MYTHIC_LURE_DENOMINATOR = 250;
	private static final int ROAMING_SPAWN_DENOMINATOR = 100;

	@Inject
	private Client client;

	@Inject
	private RuneTamerConfig config;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private GameStateManager gameState;

	@Inject
	private SpriteService spriteService;

	private final Random rng = new Random();
	private NavigationButton navButton;
	private RuneTamerPanel panel;
	private BattleWindow battleWindow;
	private Actor lastInteractedNpc;

	@Override
	protected void startUp() throws Exception
	{
		gameState.load();

		SwingUtilities.invokeLater(() ->
		{
			battleWindow = new BattleWindow(gameState, spriteService);
			panel = new RuneTamerPanel(
				gameState,
				battleWindow,
				spriteService,
				() -> Math.max(1, config.shinyOdds()),
				() -> Math.max(1, config.eliteOdds())
			);
			navButton = NavigationButton.builder()
				.tooltip("RuneTamer")
				.icon(buildIcon())
				.priority(7)
				.panel(panel)
				.build();
			clientToolbar.addNavigation(navButton);
		});

		log.debug("RuneTamer started!");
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
		if (battleWindow != null)
		{
			final BattleWindow toDispose = battleWindow;
			battleWindow = null;
			SwingUtilities.invokeLater(() ->
			{
				toDispose.setVisible(false);
				toDispose.dispose();
			});
		}
		lastInteractedNpc = null;
		log.debug("RuneTamer stopped!");
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged gameStateChanged)
	{
		if (gameStateChanged.getGameState() == GameState.LOGGED_IN && config.chatNotifications())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", "RuneTamer: " + config.greeting(), null);
		}
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() == InventoryID.INV)
		{
			gameState.updateInventoryCache(event.getItemContainer());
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
		TrainerData trainer = NpcTrainerRegistry.matchNpc(npc.getName());
		if (trainer == null)
		{
			return;
		}

		int avgLevel = NpcTrainerRegistry.getAverageLevel(trainer);
		String targetText = "<col=e6b840>" + trainer.getName() + " (Avg Lv." + avgLevel + ")</col>";

		// Avoid duplicate entries on the same menu open
		for (MenuEntry existing : client.getMenu().getMenuEntries())
		{
			if ("Challenge".equals(existing.getOption()) && targetText.equals(existing.getTarget()))
			{
				return;
			}
		}

		client.getMenu().createMenuEntry(-1)
			.setOption("Challenge")
			.setTarget(targetText)
			.setType(MenuAction.RUNELITE)
			.onClick(e ->
			{
				if (!gameState.getSave().isStarterChosen())
				{
					client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
						"<col=e6b840>RuneTamer:</col> Choose a starter in the RuneTamer sidebar first!", null);
					return;
				}
				if (!gameState.hasAlivePartyMember())
				{
					client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
						"<col=e6b840>RuneTamer:</col> Your party is fainted! Heal in the Party tab first.", null);
					return;
				}
				BattleEngine engine = gameState.startTrainerBattle(trainer);
				if (engine != null && battleWindow != null)
				{
					SwingUtilities.invokeLater(() -> battleWindow.openBattle(engine));
				}
			});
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
		// Only credit kills the local player was interacting with or that targeted the player
		if (actor != lastInteractedNpc && actor.getInteracting() != local)
		{
			return;
		}
		if (actor == lastInteractedNpc)
		{
			lastInteractedNpc = null;
		}

		String npcName = actor.getName();
		if (npcName == null)
		{
			return;
		}

		MonsterSpecies matched = SpeciesRegistry.matchOsrsNpcName(npcName);
		if (matched != null)
		{
			gameState.grantBankedEncounter(matched.getId(), 1);
			if (config.chatNotifications())
			{
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
					"<col=e6b840>RuneTamer:</col> Banked 1 " + matched.getName() + " encounter token!", null);
			}
		}

		// Rare Mythic Lure roll on high-tier bosses (1/250)
		if (SpeciesRegistry.isMythicLureBoss(npcName) && rng.nextInt(MYTHIC_LURE_DENOMINATOR) == 0)
		{
			gameState.getSave().addItem("mythic_lure", 1);
			gameState.save();
			gameState.notifyListeners();
			if (config.chatNotifications())
			{
				client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
					"<col=ff55ff>RuneTamer:</col> A Mythic Lure dropped from " + npcName + "!", null);
			}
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

	private BufferedImage buildIcon()
	{
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		// Top half (crimson)
		g.setColor(new Color(200, 55, 55));
		g.fillArc(1, 1, 14, 14, 0, 180);
		// Bottom half (off-white)
		g.setColor(new Color(235, 235, 235));
		g.fillArc(1, 1, 14, 14, 180, 180);
		// Center band
		g.setColor(new Color(30, 30, 30));
		g.fillRect(1, 7, 14, 2);
		g.drawOval(1, 1, 14, 14);
		// Center button (gold)
		g.setColor(new Color(235, 185, 65));
		g.fillOval(5, 5, 6, 6);
		g.setColor(new Color(30, 30, 30));
		g.drawOval(5, 5, 6, 6);
		g.dispose();
		return img;
	}

	@Provides
	RuneTamerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(RuneTamerConfig.class);
	}
}
