package com.runetamer;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup("runetamer")
public interface RuneTamerConfig extends Config
{
	@ConfigItem(
		keyName = "trackNpcKills",
		name = "Bank Encounters on Kills",
		description = "Bank a RuneTamer encounter token when defeating OSRS monsters, and earn back free heals. Bosses and raid bosses have a 1/5 chance per kill.",
		position = 0
	)
	default boolean trackNpcKills()
	{
		return true;
	}

	@ConfigItem(
		keyName = "npcTrainers",
		name = "NPC Tamer Challenges",
		description = "Add right-click options to NPCs: Challenge for tamers, and the shops and rewards of RuneTamer.",
		position = 1
	)
	default boolean npcTrainers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "trainerCooldown",
		name = "Tamer Cooldown",
		description = "How long NPC tamers rest after you beat them. 0 lets you challenge them again at once. Slayer masters never rest.",
		position = 2
	)
	@Range(max = 1440)
	@Units(Units.MINUTES)
	default int trainerCooldown()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "gymCooldown",
		name = "Arena Cooldown",
		description = "How long arena leaders, the Grandmasters and the champion rest after you beat them. 0 lets you challenge them again at once.",
		position = 3
	)
	@Range(max = 1440)
	@Units(Units.MINUTES)
	default int gymCooldown()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "healAnywhere",
		name = "Heal Anywhere",
		description = "Allow healing from the sidebar instead of only at altars, priests and other healers. It uses free heals or coins as well.",
		position = 4
	)
	default boolean healAnywhere()
	{
		return false;
	}

	@ConfigItem(
		keyName = "loadWikiSprites",
		name = "Load OSRS Wiki Sprites",
		description = "Fetch pictures of OSRS monsters and leaders from the Old School RuneScape Wiki.",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers",
		position = 5
	)
	default boolean loadWikiSprites()
	{
		return false;
	}

	@ConfigItem(
		keyName = "wildernessRoamers",
		name = "Wilderness Roamers",
		description = "Meant for hardcore characters: killing a non-boss of combat level 50 or higher can make a random Wilderness boss roam into the Battle tab, instead of giving an encounter token.",
		position = 6
	)
	default boolean wildernessRoamers()
	{
		return false;
	}

	@ConfigItem(
		keyName = "runOverlay",
		name = "Progress Overlay",
		description = "Show your next battle, crests, champions and what your challenge rules make important in a small box over the game. Hold Alt to move it.",
		position = 7
	)
	default boolean runOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "lockedItemOverlay",
		name = "Locked Item Overlay",
		description = "In saves with the Item Drop rule, show a lock on the OSRS items that you have not unlocked yet.",
		position = 8
	)
	default boolean lockedItemOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "blockLockedItems",
		name = "Block Locked Items",
		description = "In saves with the Item Drop rule, ignore your clicks that would equip, eat or use a locked OSRS item. You can still drop, bank, sell and take off all items.",
		position = 9
	)
	default boolean blockLockedItems()
	{
		return true;
	}

	@ConfigSection(
		name = "NPC Markers",
		description = "The colored pins above NPCs that do something in RuneTamer",
		position = 10,
		closedByDefault = true
	)
	String markerSection = "markerSection";

	@ConfigItem(
		keyName = "markShopkeepers",
		name = "Shopkeepers",
		description = "Show a yellow pin above shopkeepers.",
		position = 11,
		section = markerSection
	)
	default boolean markShopkeepers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markHealers",
		name = "Healers",
		description = "Show a green pin above priests, nurses and other healers.",
		position = 12,
		section = markerSection
	)
	default boolean markHealers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markTamers",
		name = "Tamers",
		description = "Show a blue pin above the townsfolk you can challenge.",
		position = 13,
		section = markerSection
	)
	default boolean markTamers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markArenaLeaders",
		name = "Arena Leaders",
		description = "Show an orange pin above arena leaders.",
		position = 14,
		section = markerSection
	)
	default boolean markArenaLeaders()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markSlayerMasters",
		name = "Slayer Masters",
		description = "Show a red pin above Slayer masters.",
		position = 15,
		section = markerSection
	)
	default boolean markSlayerMasters()
	{
		return true;
	}

	@ConfigItem(
		keyName = "markChampions",
		name = "Champions",
		description = "Show a purple pin above the Grandmasters and their champion.",
		position = 16,
		section = markerSection
	)
	default boolean markChampions()
	{
		return true;
	}

	@ConfigSection(
		name = "Alerts",
		description = "What RuneTamer tells you about, and how",
		position = 17,
		closedByDefault = true
	)
	String alertSection = "alertSection";

	@ConfigItem(
		keyName = "chatNotifications",
		name = "Chat Messages",
		description = "Show RuneTamer messages in the chat. The settings below turn off single kinds of them. Answers to something you clicked always show.",
		position = 18,
		section = alertSection
	)
	default boolean chatNotifications()
	{
		return true;
	}

	@ConfigItem(
		keyName = "tokenChat",
		name = "Chat: Encounter Tokens",
		description = "Tell in the chat when a kill gives an encounter token.",
		position = 19,
		section = alertSection
	)
	default boolean tokenChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "eliteChat",
		name = "Chat: Elites",
		description = "Tell in the chat when you encounter a wild elite, and what it dropped.",
		position = 20,
		section = alertSection
	)
	default boolean eliteChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "radiantChat",
		name = "Chat: Radiants",
		description = "Tell in the chat when you encounter a radiant monster.",
		position = 21,
		section = alertSection
	)
	default boolean radiantChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "roamerChat",
		name = "Chat: Roamers",
		description = "Tell in the chat when a Wilderness boss starts to roam.",
		position = 22,
		section = alertSection
	)
	default boolean roamerChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "storageChat",
		name = "Chat: Sent to Storage",
		description = "Tell in the chat when a caught monster goes to your storage because your party is full.",
		position = 23,
		section = alertSection
	)
	default boolean storageChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bagChat",
		name = "Chat: Items and Orbs",
		description = "Tell in the chat when you receive items or orbs for your RuneTamer bag.",
		position = 24,
		section = alertSection
	)
	default boolean bagChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "statusChat",
		name = "Chat: Status Conditions",
		description = "Tell in the chat when a party member has a status condition after a battle, loses HP to it, or gets rid of it.",
		position = 25,
		section = alertSection
	)
	default boolean statusChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bossTokenAlert",
		name = "Boss Token Banner",
		description = "Show a banner over the game and play a sound when a boss gives an encounter token.",
		position = 26,
		section = alertSection
	)
	default boolean bossTokenAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "eliteAlert",
		name = "Elite Banner",
		description = "Show a banner and play a sound when you encounter a wild elite.",
		position = 27,
		section = alertSection
	)
	default boolean eliteAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "radiantAlert",
		name = "Radiant Banner",
		description = "Show a banner and play a sound when you encounter a radiant monster.",
		position = 28,
		section = alertSection
	)
	default boolean radiantAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fallenAlert",
		name = "Fallen Monster Banner",
		description = "In saves with permadeath, show a banner in the battle window and toll a bell when a monster is lost.",
		position = 29,
		section = alertSection
	)
	default boolean fallenAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "roamerAlert",
		name = "Roamer Banner",
		description = "Show a banner over the game and play a sound when a Wilderness boss starts to roam.",
		position = 30,
		section = alertSection
	)
	default boolean roamerAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "storageAlert",
		name = "Sent to Storage Banner",
		description = "Show a banner over the game when a caught monster goes to your storage because your party is full.",
		position = 31,
		section = alertSection
	)
	default boolean storageAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rareOrbAlert",
		name = "Rare Orb Banner",
		description = "Show a banner over the game and play a sound when a clue gives a Gilded Orb or a boss drops a 3rd Age Orb.",
		position = 32,
		section = alertSection
	)
	default boolean rareOrbAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bossTokenNotification",
		name = "Boss Token Notification",
		description = "Send a RuneLite notification when a boss gives an encounter token.",
		position = 33,
		section = alertSection
	)
	default Notification bossTokenNotification()
	{
		return Notification.ON;
	}

	@ConfigItem(
		keyName = "radiantNotification",
		name = "Radiant Notification",
		description = "Send a RuneLite notification when you encounter a radiant monster.",
		position = 34,
		section = alertSection
	)
	default Notification radiantNotification()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "roamerNotification",
		name = "Roamer Notification",
		description = "Send a RuneLite notification when a Wilderness boss starts to roam.",
		position = 35,
		section = alertSection
	)
	default Notification roamerNotification()
	{
		return Notification.ON;
	}

	@ConfigItem(
		keyName = "storageNotification",
		name = "Sent to Storage Notification",
		description = "Send a RuneLite notification when a caught monster goes to your storage because your party is full.",
		position = 36,
		section = alertSection
	)
	default Notification storageNotification()
	{
		return Notification.OFF;
	}

	@ConfigItem(
		keyName = "rareOrbNotification",
		name = "Rare Orb Notification",
		description = "Send a RuneLite notification when a clue gives a Gilded Orb or a boss drops a 3rd Age Orb.",
		position = 37,
		section = alertSection
	)
	default Notification rareOrbNotification()
	{
		return Notification.ON;
	}

	@ConfigSection(
		name = "Sounds",
		description = "Which sounds RuneTamer plays, and how loud",
		position = 38,
		closedByDefault = true
	)
	String soundSection = "soundSection";

	@ConfigItem(
		keyName = "soundVolume",
		name = "Volume",
		description = "How loud all RuneTamer sounds are. 0 turns them off.",
		position = 39,
		section = soundSection
	)
	@Range(max = 100)
	@Units(Units.PERCENT)
	default int soundVolume()
	{
		return 50;
	}

	@ConfigItem(
		keyName = "moveSound",
		name = "Moves and Hits",
		description = "Play sounds for moves, hits and fleeing in battle.",
		position = 40,
		section = soundSection
	)
	default boolean moveSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "deathSound",
		name = "Knockouts",
		description = "Play the death sound of a monster that is knocked out.",
		position = 41,
		section = soundSection
	)
	default boolean deathSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "orbSound",
		name = "Orbs",
		description = "Play sounds when you throw an orb.",
		position = 42,
		section = soundSection
	)
	default boolean orbSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "rewardSound",
		name = "Loot and Levels",
		description = "Play sounds for loot and new levels after a battle.",
		position = 43,
		section = soundSection
	)
	default boolean rewardSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "evolutionSound",
		name = "Evolutions",
		description = "Play sounds while a monster evolves.",
		position = 44,
		section = soundSection
	)
	default boolean evolutionSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "alertSound",
		name = "Banners",
		description = "Play a sound with the banners over the game.",
		position = 45,
		section = soundSection
	)
	default boolean alertSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bossMusic",
		name = "Boss Music",
		description = "Play the OSRS music of a boss while you battle it. Its volume is the music volume of the game.",
		position = 46,
		section = soundSection
	)
	default boolean bossMusic()
	{
		return true;
	}

	@ConfigSection(
		name = "Animations",
		description = "Which animations RuneTamer plays",
		position = 47,
		closedByDefault = true
	)
	String animationSection = "animationSection";

	@ConfigItem(
		keyName = "moveAnimations",
		name = "Moves",
		description = "Animate moves in battle. Turns are quicker without it.",
		position = 48,
		section = animationSection
	)
	default boolean moveAnimations()
	{
		return true;
	}

	@ConfigItem(
		keyName = "orbAnimations",
		name = "Orbs",
		description = "Animate thrown orbs. Without it, you see at once whether the catch worked.",
		position = 49,
		section = animationSection
	)
	default boolean orbAnimations()
	{
		return true;
	}

	@ConfigItem(
		keyName = "lootAnimations",
		name = "Loot",
		description = "Show dropped items flying over the battle. The battle log lists them either way.",
		position = 50,
		section = animationSection
	)
	default boolean lootAnimations()
	{
		return true;
	}

	@ConfigItem(
		keyName = "evolutionAnimations",
		name = "Evolutions",
		description = "Animate evolutions. Without it, only the new form is shown.",
		position = 51,
		section = animationSection
	)
	default boolean evolutionAnimations()
	{
		return true;
	}

	@ConfigItem(
		keyName = "barAnimations",
		name = "HP and XP Bars",
		description = "Let HP and XP bars run to their new value, and let low HP glow.",
		position = 52,
		section = animationSection
	)
	default boolean barAnimations()
	{
		return true;
	}

	@ConfigItem(
		keyName = "spriteAnimations",
		name = "Monsters",
		description = "Let monsters bounce, and let their card flash when they are hit.",
		position = 53,
		section = animationSection
	)
	default boolean spriteAnimations()
	{
		return true;
	}

	@ConfigSection(
		name = "Odds",
		description = "How rare some things are",
		position = 54,
		closedByDefault = true
	)
	String oddsSection = "oddsSection";

	@ConfigItem(
		keyName = "shinyOdds",
		name = "Radiant Odds (1 in X)",
		description = "Denominator for wild Radiant monster rolls.",
		position = 55,
		section = oddsSection
	)
	default int shinyOdds()
	{
		return 1280;
	}

	@ConfigItem(
		keyName = "eliteOdds",
		name = "Elite Odds (1 in X)",
		description = "Denominator for wild Elite monster rolls.",
		position = 56,
		section = oddsSection
	)
	default int eliteOdds()
	{
		return 75;
	}

	@ConfigItem(
		keyName = "roamerOdds",
		name = "Roamer Odds (1 in X)",
		description = "How rarely such a kill makes a Wilderness boss roam. Only used with Wilderness Roamers. Only one roams at a time.",
		position = 57,
		section = oddsSection
	)
	@Range(min = 1)
	default int roamerOdds()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "gildedBallOdds",
		name = "Gilded Orb Odds (1 in X)",
		description = "Gilded Orb odds per completed beginner clue. Higher clue tiers scale up to 6.7x more likely (master).",
		position = 58,
		section = oddsSection
	)
	@Range(min = 1)
	default int gildedBallOdds()
	{
		return 500;
	}

	@ConfigItem(
		keyName = "thirdAgeBallOdds",
		name = "3rd Age Orb Odds (1 in X)",
		description = "3rd Age Orb odds per kill for bosses of combat level 750+. Lower level bosses are much rarer.",
		position = 59,
		section = oddsSection
	)
	@Range(min = 1)
	default int thirdAgeBallOdds()
	{
		return 75;
	}

	@ConfigSection(
		name = "Debug",
		description = "For testing RuneTamer",
		position = 60,
		closedByDefault = true
	)
	String debugSection = "debugSection";

	@ConfigItem(
		keyName = "debugMode",
		name = "Debug Commands",
		description = "Allow chat commands that give tokens, XP, coins, items and more. Type ::rt help to list them. They change your real RuneTamer save.",
		position = 61,
		section = debugSection
	)
	default boolean debugMode()
	{
		return false;
	}
}
