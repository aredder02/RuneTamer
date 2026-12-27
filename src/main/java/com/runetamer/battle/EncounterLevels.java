package com.runetamer.battle;

import com.runetamer.model.MonsterInstance;

/**
 * Converts OSRS combat levels into RuneTamer encounter levels.
 */
public final class EncounterLevels
{
	public static final int MIN_WILD_LEVEL = 3;
	public static final int MAX_WILD_LEVEL = 85;
	public static final int RAID_BOSS_LEVEL = 90;

	/**
	 * Combat level (rune dragon) at which encounters reach {@link #MAX_WILD_LEVEL}.
	 */
	private static final double TOP_COMBAT_LEVEL = 380.0;

	/**
	 * Below 1 so that low and mid level NPCs are not all squeezed into the first few levels.
	 */
	private static final double CURVE = 0.75;

	private EncounterLevels()
	{
	}

	public static int fromCombatLevel(int combatLevel)
	{
		double scale = Math.min(1.0, Math.max(0, combatLevel) / TOP_COMBAT_LEVEL);
		return clampWild((int) Math.round(MAX_WILD_LEVEL * Math.pow(scale, CURVE)));
	}

	public static int clampWild(int level)
	{
		return Math.max(MIN_WILD_LEVEL, Math.min(MAX_WILD_LEVEL, level));
	}

	/**
	 * Stretches a wild level so elites top out at the maximum monster level.
	 */
	public static int toEliteLevel(int wildLevel)
	{
		return (int) Math.round((double) wildLevel * MonsterInstance.MAX_LEVEL / MAX_WILD_LEVEL);
	}
}
