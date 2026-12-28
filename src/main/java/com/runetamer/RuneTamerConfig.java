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
		description = "Fetch official OSRS monster images from the Old School RuneScape Wiki for battle & Runepedia cards.",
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
		name = "Challenge Overlay",
		description = "Show the progress of a save with challenge rules in a small box over the game, for those who watch you. Hold Alt to move it.",
		position = 7
	)
	default boolean runOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "lockedItemOverlay",
		name = "Locked Item Overlay",
		description = "In saves with the Item Drop rule, show a lock on the OSRS items that no monster has dropped yet.",
		position = 8
	)
	default boolean lockedItemOverlay()
	{
		return true;
	}

	@ConfigSection(
		name = "Alerts",
		description = "What RuneTamer tells you about, and how",
		position = 9,
		closedByDefault = true
	)
	String alertSection = "alertSection";

	@ConfigItem(
		keyName = "chatNotifications",
		name = "Chat Messages",
		description = "Show RuneTamer messages in the chat. The settings below turn off single kinds of them. Answers to something you clicked always show.",
		position = 10,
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
		position = 11,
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
		position = 12,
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
		position = 13,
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
		position = 14,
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
		position = 15,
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
		position = 16,
		section = alertSection
	)
	default boolean bagChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "unlockChat",
		name = "Chat: Unlocked Items",
		description = "In saves with the Item Drop rule, tell in the chat which locked OSRS items a monster dropped.",
		position = 17,
		section = alertSection
	)
	default boolean unlockChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "statusChat",
		name = "Chat: Status Conditions",
		description = "Tell in the chat when a status condition of a party member wears off.",
		position = 18,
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
		position = 19,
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
		position = 20,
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
		position = 21,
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
		position = 22,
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
		position = 23,
		section = alertSection
	)
	default boolean roamerAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "storageAlert",
		name = "Sent to Storage Banner",
		description = "Show a banner over the game and play a sound when a caught monster goes to your storage because your party is full.",
		position = 24,
		section = alertSection
	)
	default boolean storageAlert()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bossTokenNotification",
		name = "Boss Token Notification",
		description = "Send a RuneLite notification when a boss gives an encounter token.",
		position = 25,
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
		position = 26,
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
		position = 27,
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
		position = 28,
		section = alertSection
	)
	default Notification storageNotification()
	{
		return Notification.OFF;
	}

	@ConfigSection(
		name = "Sounds",
		description = "Which sounds RuneTamer plays, and how loud",
		position = 29,
		closedByDefault = true
	)
	String soundSection = "soundSection";

	@ConfigItem(
		keyName = "soundVolume",
		name = "Volume",
		description = "How loud all RuneTamer sounds are. 0 turns them off.",
		position = 30,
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
		position = 31,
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
		position = 32,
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
		position = 33,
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
		position = 34,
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
		position = 35,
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
		position = 36,
		section = soundSection
	)
	default boolean alertSound()
	{
		return true;
	}

	@ConfigSection(
		name = "Animations",
		description = "Which animations RuneTamer plays",
		position = 37,
		closedByDefault = true
	)
	String animationSection = "animationSection";

	@ConfigItem(
		keyName = "moveAnimations",
		name = "Moves",
		description = "Animate moves in battle. Turns are quicker without it.",
		position = 38,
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
		position = 39,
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
		position = 40,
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
		position = 41,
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
		position = 42,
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
		position = 43,
		section = animationSection
	)
	default boolean spriteAnimations()
	{
		return true;
	}

	@ConfigSection(
		name = "Odds",
		description = "How rare some things are",
		position = 44,
		closedByDefault = true
	)
	String oddsSection = "oddsSection";

	@ConfigItem(
		keyName = "shinyOdds",
		name = "Radiant Odds (1 in X)",
		description = "Denominator for wild Radiant monster rolls.",
		position = 45,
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
		position = 46,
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
		position = 47,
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
		position = 48,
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
		position = 49,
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
		position = 50,
		closedByDefault = true
	)
	String debugSection = "debugSection";

	@ConfigItem(
		keyName = "debugMode",
		name = "Debug Commands",
		description = "Allow chat commands that give tokens, XP, coins, items and more. Type ::rt help to list them. They change your real RuneTamer save.",
		position = 51,
		section = debugSection
	)
	default boolean debugMode()
	{
		return false;
	}
}
