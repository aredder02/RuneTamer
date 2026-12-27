package com.runetamer;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("runetamer")
public interface RuneTamerConfig extends Config
{
	@ConfigItem(
		keyName = "trackNpcKills",
		name = "Bank Encounters on Kills",
		description = "Bank a RuneTamer encounter token when defeating OSRS monsters. Bosses and raid bosses have a 1/5 chance per kill."
	)
	default boolean trackNpcKills()
	{
		return true;
	}

	@ConfigItem(
		keyName = "npcTrainers",
		name = "NPC Trainer Challenges",
		description = "Add a right-click Challenge option to townsfolk/NPCs to fight their team for high XP & coins."
	)
	default boolean npcTrainers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "healAnywhere",
		name = "Heal Anywhere",
		description = "Allow healing from the sidebar instead of only at altars, priests and other healers."
	)
	default boolean healAnywhere()
	{
		return false;
	}

	@ConfigItem(
		keyName = "loadWikiSprites",
		name = "Load OSRS Wiki Sprites",
		description = "Fetch official OSRS monster images from the Old School RuneScape Wiki for battle & Runepedia cards.",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers"
	)
	default boolean loadWikiSprites()
	{
		return false;
	}

	@ConfigItem(
		keyName = "chatNotifications",
		name = "Chat Notifications",
		description = "Show RuneTamer chat notifications for banked encounters, roaming spawns, and rare balls."
	)
	default boolean chatNotifications()
	{
		return true;
	}

	@ConfigItem(
		keyName = "evolutionSound",
		name = "Evolution Sound",
		description = "Play a sound when a monster evolves. Battle sounds have their own button in the battle window."
	)
	default boolean evolutionSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "shinyOdds",
		name = "Shiny Odds (1 in X)",
		description = "Denominator for wild Shiny monster rolls."
	)
	default int shinyOdds()
	{
		return 1280;
	}

	@ConfigItem(
		keyName = "eliteOdds",
		name = "Elite Odds (1 in X)",
		description = "Denominator for wild Elite monster rolls."
	)
	default int eliteOdds()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "gildedBallOdds",
		name = "Gilded Ball Odds (1 in X)",
		description = "Gilded Ball odds per completed beginner clue. Higher clue tiers scale up to 6.7x more likely (master)."
	)
	@Range(min = 1)
	default int gildedBallOdds()
	{
		return 500;
	}

	@ConfigItem(
		keyName = "thirdAgeBallOdds",
		name = "3rd Age Ball Odds (1 in X)",
		description = "3rd Age Ball odds per kill for bosses of combat level 750+. Lower level bosses are much rarer."
	)
	@Range(min = 1)
	default int thirdAgeBallOdds()
	{
		return 75;
	}
}
