package com.runetamer.battle;

import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveTrait;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatusCondition;

/**
 * The abilities that change numbers, rather than doing something at a certain moment of the battle.
 */
final class AbilityRules
{
	private AbilityRules()
	{
	}

	/**
	 * What the ability of the attacker multiplies the damage of a move by.
	 */
	static double getAttackMultiplier(MonsterInstance attacker, MonsterSpecies atkSpecies, Move move,
		MonsterInstance defender, MonsterSpecies defSpecies)
	{
		boolean physical = move.getCategory() == MoveCategory.PHYSICAL;
		switch (attacker.getAbility())
		{
			case BRUTE_FORCE:
				return physical ? 1.15 : 1.0;
			case GIANT_STRENGTH:
				return physical ? 1.2 : 1.0;
			case ARCANE_FOCUS:
				return physical ? 1.0 : 1.15;
			case ELEMENTAL_SURGE:
				return getHpShare(attacker, atkSpecies) < 1.0 / 3.0 && isOwnType(move, atkSpecies) ? 1.3 : 1.0;
			case PACK_HUNTER:
				return getHpShare(defender, defSpecies) < 0.5 ? 1.2 : 1.0;
			case GODS_CHAMPION:
				return 1.1;
			case ANCIENT_POWER:
				return 1.0 + 0.3 * (1.0 - getHpShare(attacker, atkSpecies));
			default:
				return 1.0;
		}
	}

	/**
	 * What the ability of the defender multiplies the damage of a move by.
	 */
	static double getDefenceMultiplier(MonsterInstance defender, MonsterSpecies defSpecies, Move move, double effectiveness)
	{
		boolean physical = move.getCategory() == MoveCategory.PHYSICAL;
		switch (defender.getAbility())
		{
			case PROTECT_MELEE:
				return physical ? 0.75 : 1.0;
			case PROTECT_MAGIC:
				return physical ? 1.0 : 0.75;
			case DRAGONHIDE:
				return move.getType() == RuneType.FIRE || move.getType() == RuneType.WATER ? 0.5 : 1.0;
			case DRAGON_SCALES:
				return move.getType() == RuneType.FIRE ? 0.5 : 0.9;
			case OBSIDIAN_SKIN:
				return physical ? 0.8 : 1.0;
			case CHITIN_SHELL:
				return physical ? 0.9 : 1.0;
			case CRYSTAL_BODY:
				return 0.85;
			case BLOOD_THEATRE:
				return 0.9;
			case XERICS_CRYSTAL:
				return getHpShare(defender, defSpecies) > 0.5 ? 0.75 : 1.0;
			case FRACTURED_POWER:
				return effectiveness > 1.0 ? 0.75 : 1.0;
			default:
				return 1.0;
		}
	}

	static double getSpeedMultiplier(MonsterInstance mon)
	{
		return mon.getAbility() == PassiveAbility.FLEET_FOOTED ? 1.2 : 1.0;
	}

	static boolean preventsStatus(MonsterInstance mon, StatusCondition status)
	{
		return mon.getAbility() == PassiveAbility.IRON_WILL
			|| mon.getAbility() == PassiveAbility.OBSIDIAN_SKIN && status == StatusCondition.BURN;
	}

	static boolean preventsStatLoss(MonsterInstance mon)
	{
		return mon.getAbility() == PassiveAbility.STEADFAST || mon.getAbility() == PassiveAbility.GODS_CHAMPION;
	}

	/**
	 * The percentage of the damage it deals that a monster heals for.
	 */
	static int getLifesteal(MonsterInstance mon)
	{
		return mon.getAbility() == PassiveAbility.BLOODTHIRST ? 20 : mon.getAbility() == PassiveAbility.BLOOD_THEATRE ? 15 : 0;
	}

	/**
	 * The HP a monster restores at the end of every turn.
	 */
	static int getRegeneration(MonsterInstance mon, int maxHp)
	{
		return mon.getAbility() == PassiveAbility.REGENERATION ? maxHp / 16
			: mon.getAbility() == PassiveAbility.LUNAR_BLESSING ? maxHp / 12 : 0;
	}

	static boolean isOwnType(Move move, MonsterSpecies species)
	{
		return !move.has(MoveTrait.LAST_EFFORT)
			&& (move.getType() == species.getPrimaryType() || move.getType() == species.getSecondaryType());
	}

	private static double getHpShare(MonsterInstance mon, MonsterSpecies species)
	{
		return (double) mon.getCurrentHp() / mon.getMaxHp(species);
	}
}
