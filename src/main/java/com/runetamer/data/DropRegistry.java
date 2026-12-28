package com.runetamer.data;

import java.util.*;

/**
 * Sources and odds for the special RuneBalls earned from regular OSRS gameplay.
 */
public final class DropRegistry
{
	public static final double SLAYER_BALL_CHANCE = 0.5;

	/**
	 * Bosses at or above this combat level drop the 3rd Age Ball at the full configured rate.
	 */
	private static final double FULL_RATE_BOSS_LEVEL = 750.0;

	/**
	 * Multiplier on the configured beginner clue chance.
	 */
	private static final Map<String, Double> CLUE_TIER_MULTIPLIERS = new HashMap<>();

	private static final Set<String> BOSSES = new HashSet<>();
	private static final Set<String> SUPERIOR_SLAYER_MONSTERS = new HashSet<>();

	static
	{
		CLUE_TIER_MULTIPLIERS.put("beginner", 1.0);
		CLUE_TIER_MULTIPLIERS.put("easy", 1.25);
		CLUE_TIER_MULTIPLIERS.put("medium", 5.0 / 3.0);
		CLUE_TIER_MULTIPLIERS.put("hard", 2.5);
		CLUE_TIER_MULTIPLIERS.put("elite", 4.0);
		CLUE_TIER_MULTIPLIERS.put("master", 20.0 / 3.0);

		for (String[] row : TsvResource.read("drop_sources.tsv"))
		{
			("BOSS".equals(row[0]) ? BOSSES : SUPERIOR_SLAYER_MONSTERS).addAll(TsvResource.list(row[1]));
		}
	}

	private DropRegistry()
	{
	}

	/**
	 * Chance of a Gilded Ball from one completed clue. With the default 1/500 beginner odds:
	 * easy 1/400, medium 1/300, hard 1/200, elite 1/125, master 1/75.
	 */
	public static double gildedBallChance(String clueTier, int beginnerOdds)
	{
		double multiplier = CLUE_TIER_MULTIPLIERS.getOrDefault(clueTier.toLowerCase(Locale.ROOT), 0.0);
		return Math.min(1.0, multiplier / Math.max(1, beginnerOdds));
	}

	/**
	 * Chance of a 3rd Age Ball from one boss kill, or 0 if the NPC is not a boss.
	 * Falls off with the cube of the combat level below {@link #FULL_RATE_BOSS_LEVEL}.
	 */
	public static double thirdAgeBallChance(String npcName, int combatLevel, int topBossOdds)
	{
		if (!BOSSES.contains(npcName.toLowerCase(Locale.ROOT)))
		{
			return 0.0;
		}
		double scale = Math.min(1.0, Math.max(0, combatLevel) / FULL_RATE_BOSS_LEVEL);
		return scale * scale * scale / Math.max(1, topBossOdds);
	}

	public static boolean isSuperiorSlayerMonster(String npcName)
	{
		return SUPERIOR_SLAYER_MONSTERS.contains(npcName.toLowerCase(Locale.ROOT));
	}
}
