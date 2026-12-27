package com.runetamer;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("runetamer")
public interface RuneTamerConfig extends Config
{
	@ConfigItem(
		keyName = "trackNpcKills",
		name = "Bank Encounters on Kills",
		description = "Grant a banked RuneTamer encounter token when defeating matching OSRS NPCs."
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
		keyName = "loadWikiSprites",
		name = "Load OSRS Wiki Sprites",
		description = "Fetch official OSRS monster images from the Old School RuneScape Wiki for battle & dex cards.",
		warning = "This feature submits your IP address to a 3rd-party server not controlled or verified by RuneLite developers"
	)
	default boolean loadWikiSprites()
	{
		return false;
	}

	@ConfigItem(
		keyName = "chatNotifications",
		name = "Chat Notifications",
		description = "Show RuneTamer chat notifications for banked encounters, roaming spawns, and Mythic Lures."
	)
	default boolean chatNotifications()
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
		return 128;
	}

	@ConfigItem(
		keyName = "eliteOdds",
		name = "Elite Odds (1 in X)",
		description = "Denominator for wild Elite monster rolls."
	)
	default int eliteOdds()
	{
		return 50;
	}

	@ConfigItem(
		keyName = "greeting",
		name = "Welcome Greeting",
		description = "Greeting shown in chat on login (kept for config compatibility)."
	)
	default String greeting()
	{
		return "Ready to tame!";
	}
}
