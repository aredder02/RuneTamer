package com.runetamer.model;

import java.util.List;
import lombok.Builder;
import lombok.Value;

/**
 * An OSRS NPC that can be challenged to a battle.
 */
@Value
@Builder(toBuilder = true)
public class TrainerData
{
	private static final int MAX_SKILL_LEVEL = 99;
	private static final double SLAYER_MASTER_SKILL = 0.35;
	/** Gym leaders above this level always plan ahead. */
	private static final double SKILLED_LEVEL = 45.0;

	public enum Kind
	{
		TOWNSFOLK,
		CITY_GYM,
		SLAYER_GYM,
		ELITE_FOUR
	}

	@Value
	public static class TeamEntry
	{
		String speciesId;
		int level;
		boolean elite;
	}

	String id;
	String name;
	String title;
	/** Where to find townsfolk, or null. */
	String location;
	/** The badge of a city gym, or null. */
	String badgeName;
	Kind kind;
	/** How well a leader trains its monsters: 1 gives them the best IVs and half of all EVs. */
	double training;
	int coinReward;
	/** The Slayer points a Slayer master gives. */
	int slayerPoints;
	/** The item given for the first win, or null. */
	String firstWinItemId;
	List<TeamEntry> team;
	/** Every NPC that can hold this post, as some are replaced during quests. */
	List<String> npcNames;
	int requiredCombatLevel;
	int requiredSlayerLevel;

	/**
	 * The same trainer, led by the NPC that currently holds the post.
	 */
	public TrainerData withName(String npcName)
	{
		return toBuilder().name(npcName).build();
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

	/**
	 * Whether this is a gym leader, a Slayer master or one of the Grandmasters, rather than one of the townsfolk.
	 */
	public boolean isLeader()
	{
		return kind != Kind.TOWNSFOLK;
	}

	public boolean isEliteFour()
	{
		return kind == Kind.ELITE_FOUR;
	}

	public boolean isSlayerMaster()
	{
		return kind == Kind.SLAYER_GYM;
	}

	/**
	 * What the badge is called in the game. The name of the badge itself is stored in saves.
	 */
	public String getCrestTitle()
	{
		return badgeName.replace(" Badge", " Crest");
	}

	/**
	 * How often the trainer plans ahead rather than just using its strongest attack, from 0 to 1.
	 */
	public double getSkill()
	{
		return isEliteFour() ? 1.0 : isSlayerMaster() ? SLAYER_MASTER_SKILL : isLeader() ? Math.min(1.0, getHighestLevel() / SKILLED_LEVEL) : 0.0;
	}

	public int getAverageLevel()
	{
		return (int) Math.round(team.stream().mapToInt(TeamEntry::getLevel).average().orElse(1));
	}

	public int getHighestLevel()
	{
		return team.stream().mapToInt(TeamEntry::getLevel).max().orElse(1);
	}
}
