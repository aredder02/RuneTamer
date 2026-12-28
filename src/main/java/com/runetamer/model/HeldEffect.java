package com.runetamer.model;

/**
 * What a held item does in battle. The strength is a percentage unless noted otherwise.
 */
public enum HeldEffect
{
	/** Raises the damage of physical moves. */
	PHYSICAL_POWER,
	/** Raises the damage of magic moves. */
	MAGIC_POWER,
	/** Raises the damage of all moves. */
	ALL_POWER,
	/** Raises the damage of moves of the item's type. */
	TYPE_POWER,
	/** Raises Defence. */
	DEFENCE,
	/** Raises Magic Defence. */
	MAGIC_DEFENCE,
	/** Raises Speed. */
	SPEED,
	/** Critical hits land 1 in [strength] times. */
	CRIT,
	/** Restores part of max HP each turn. */
	REGEN,
	/** Heals for part of the damage dealt. */
	LIFESTEAL,
	/** Returns part of the damage taken. */
	RECOIL,
	/** Survives one lethal hit per battle with 1 HP. */
	ENDURE,
	/** Blocks new status conditions. */
	STATUS_GUARD,
	/** Raises the damage dealt to Slayer monsters. */
	SLAYER_POWER,
	/** Earns part of the XP of battles its holder did not fight in. */
	SHARED_XP
}
