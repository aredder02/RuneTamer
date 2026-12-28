package com.runetamer.battle;

import lombok.Value;

/**
 * A line of the battle history.
 */
@Value
public class BattleLogEntry
{
	public enum Kind
	{
		INFO,
		PLAYER_MOVE,
		ENEMY_MOVE,
		DAMAGE,
		STRONG_DAMAGE,
		WEAK_DAMAGE,
		FAILED,
		HEAL,
		STATUS,
		STAT_UP,
		STAT_DOWN,
		ABILITY,
		FAINT,
		REWARD,
		LEVEL_UP,
		CAUGHT
	}

	Kind kind;
	String text;
}
