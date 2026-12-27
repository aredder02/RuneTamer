package com.runetamer.model;

import java.util.Collections;
import java.util.List;

public class TrainerData
{
	private static final int MAX_SKILL_LEVEL = 99;

	public enum Kind
	{
		TOWNSFOLK,
		CITY_GYM,
		SLAYER_GYM,
		ELITE_FOUR
	}

	public static class TeamEntry
	{
		private final String speciesId;
		private final int level;
		private final boolean elite;

		public TeamEntry(String speciesId, int level, boolean elite)
		{
			this.speciesId = speciesId;
			this.level = level;
			this.elite = elite;
		}

		public String getSpeciesId()
		{
			return speciesId;
		}

		public int getLevel()
		{
			return level;
		}

		public boolean isElite()
		{
			return elite;
		}
	}

	private final String id;
	private final String name;
	private final String title;
	private final String badgeName;
	private final Kind kind;
	private final int coinReward;
	private final List<TeamEntry> team;
	private final List<String> npcNames;
	private final int requiredCombatLevel;
	private final int requiredSlayerLevel;

	public TrainerData(String id, String name, String title, int coinReward, List<TeamEntry> team)
	{
		this(id, name, title, null, Kind.TOWNSFOLK, coinReward, team, Collections.singletonList(name), 0, 0);
	}

	public TrainerData(
		String id,
		String name,
		String title,
		String badgeName,
		Kind kind,
		int coinReward,
		List<TeamEntry> team,
		List<String> npcNames,
		int requiredCombatLevel,
		int requiredSlayerLevel)
	{
		this.id = id;
		this.name = name;
		this.title = title;
		this.badgeName = badgeName;
		this.kind = kind;
		this.coinReward = coinReward;
		this.team = team;
		this.npcNames = npcNames;
		this.requiredCombatLevel = requiredCombatLevel;
		this.requiredSlayerLevel = requiredSlayerLevel;
	}

	/**
	 * The same trainer, led by the NPC that currently holds the post.
	 */
	public TrainerData withName(String npcName)
	{
		return new TrainerData(id, npcName, title, badgeName, kind, coinReward, team, npcNames,
			requiredCombatLevel, requiredSlayerLevel);
	}

	/**
	 * As in OSRS, level 99 Slayer waives the combat level.
	 */
	public boolean meetsRequirements(int combatLevel, int slayerLevel)
	{
		return slayerLevel >= requiredSlayerLevel
			&& (combatLevel >= requiredCombatLevel || slayerLevel >= MAX_SKILL_LEVEL);
	}

	/**
	 * Readable level requirements, or an empty string if there are none.
	 */
	public String getRequirementText()
	{
		String text = requiredCombatLevel > 0 ? "Combat " + requiredCombatLevel : "";
		return requiredSlayerLevel > 0 ? text + ", Slayer " + requiredSlayerLevel : text;
	}

	public String getId()
	{
		return id;
	}

	public String getName()
	{
		return name;
	}

	public String getTitle()
	{
		return title;
	}

	public String getBadgeName()
	{
		return badgeName;
	}

	public Kind getKind()
	{
		return kind;
	}

	/**
	 * Whether this is a gym leader or a member of the Elite Four, rather than one of the townsfolk.
	 */
	public boolean isLeader()
	{
		return kind != Kind.TOWNSFOLK;
	}

	public boolean isEliteFour()
	{
		return kind == Kind.ELITE_FOUR;
	}

	public int getCoinReward()
	{
		return coinReward;
	}

	public List<TeamEntry> getTeam()
	{
		return team;
	}

	/**
	 * Every NPC that can lead this gym, as some are replaced during quests.
	 */
	public List<String> getNpcNames()
	{
		return npcNames;
	}
}
