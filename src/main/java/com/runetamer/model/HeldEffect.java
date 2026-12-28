package com.runetamer.model;

/**
 * What a held item does in battle. In the descriptions %d is the strength of the effect, and {type} and {family} are what the item is for.
 */
public enum HeldEffect
{
	PHYSICAL_POWER("Physical moves deal %d%% more damage."),
	MAGIC_POWER("Magic moves deal %d%% more damage."),
	ALL_POWER("All moves deal %d%% more damage."),
	TYPE_POWER("{type} moves deal %d%% more damage."),
	SLAYER_POWER("All moves deal %d%% more damage to Slayer monsters."),
	FAMILY_POWER("All moves deal %d%% more damage to the family {family}."),
	STRONG_POWER("Strong hits deal %d%% more damage."),
	/** Raises the damage dealt while its holder has less than a third of its HP. */
	LOW_HP_POWER("Deals %d%% more damage below a third of its HP."),
	STATUS_FURY("Deals %d%% more damage while it has a status condition."),
	STATUS_EXPLOIT("Deals %d%% more damage to foes with a status condition."),
	/** Raises the damage of a move for every time in a row that it was used before. */
	MOMENTUM("Deals %d%% more damage each time it repeats a move, up to 4 times."),
	CRIT("Lands critical hits 1 in %d times."),
	CRIT_DAMAGE("Critical hits deal %d%% more damage."),
	PIERCE("Its moves ignore raised defences and wards."),
	ACCURACY("Its moves miss %d%% less often."),

	DEFENCE("Raises Defence by %d%%."),
	MAGIC_DEFENCE("Raises Magic Defence by %d%%."),
	SPEED("Raises Speed by %d%%."),
	QUICK("Has a %d%% chance to act before a faster foe."),
	TYPE_GUARD("Takes %d%% less damage from {type} moves."),
	STRONG_GUARD("Takes %d%% less damage from strong hits."),
	FULL_HP_GUARD("Takes %d%% less damage at full HP."),
	CRIT_GUARD("Can't be hit critically."),
	EVASION("Dodges %d%% of all moves."),
	ENDURE("Survives one lethal hit per battle with 1 HP."),

	REGEN("Restores %d%% of max HP every turn."),
	LIFESTEAL("Heals for %d%% of the damage dealt."),
	EMERGENCY_HEAL("Restores %d%% of its HP once per battle when it falls below half."),
	DRAIN_POWER("Draining moves heal %d%% more."),
	RECOIL("Returns %d%% of the damage taken."),
	RECOIL_GUARD("Its own moves don't hurt it."),

	STATUS_GUARD("Blocks new status conditions."),
	CURE_ONCE("Cures the first status condition it gets in a battle."),
	STAT_GUARD("Foes can't lower its stats."),
	FIELD_GUARD("Nothing on its side of the field can harm it."),
	POISON_HIT("Its hits have a %d%% chance to poison."),
	BURN_HIT("Its hits have a %d%% chance to burn."),
	FREEZE_HIT("Its hits have a %d%% chance to freeze."),
	STUN_HIT("Its hits have a %d%% chance to stun."),
	WEAKEN_HIT("Its hits have a %d%% chance to lower the foe's Attack and Magic Atk."),
	BREAK_HIT("Its hits have a %d%% chance to lower the foe's Defence and Magic Def."),
	SLOW_HIT("Its hits have a %d%% chance to lower the foe's Speed."),

	/** Raises the better attacking stat once per battle. */
	ENTRY_ATTACK("Raises its best attacking stat the first time it enters a battle."),
	ENTRY_SPEED("Raises its Speed the first time it enters a battle."),
	/** Raises the better attacking stat by 2 stages once per battle. */
	VENGEFUL("The first strong hit it takes in a battle sharply raises its best attacking stat."),
	/** Charged moves are unleashed right away once per battle. */
	QUICK_CHARGE("Unleashes its first charged move of a battle at once."),
	FIELD_DURATION("Its field effects last %d turns longer."),
	PP_SAVE("Moves have a %d%% chance to cost no RP."),

	SHARED_XP("Earns %d%% of the XP of battles its holder sits out."),
	XP_GAIN("Earns %d%% more XP."),
	COIN_GAIN("Monsters it defeats drop %d%% more coins."),
	EV_GAIN("Gains %d more points of Training from every monster it defeats."),
	CATCH_BONUS("Orbs work %d%% better while it is in battle."),

	// Drawbacks, which come last in the description
	/** The holder can only use the first move it chose until it leaves the battle. */
	MOVE_LOCK("But it can only repeat the first move it uses until it leaves the battle."),
	/** Costs the holder part of its max HP with every hit. */
	STRAIN("But every hit costs it %d%% of its HP.");

	private final String description;

	HeldEffect(String description)
	{
		this.description = description;
	}

	public String describe(int strength, RuneType type, String family)
	{
		return String.format(description, strength)
			.replace("{type}", type == null ? "" : type.getDisplayName())
			.replace("{family}", family == null ? "" : family);
	}
}
