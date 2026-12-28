package com.runetamer.battle;

import com.runetamer.data.ItemRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.HeldEffect;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.StatusCondition;

/**
 * The held items that change numbers, rather than doing something at a certain moment of the battle.
 */
final class HeldItemRules
{
	private static final double LOW_HP_SHARE = 1.0 / 3.0;

	private HeldItemRules()
	{
	}

	/**
	 * The strength of an effect of the item that a monster holds, or 0.
	 */
	static int getStrength(MonsterInstance mon, HeldEffect effect)
	{
		ItemDefinition held = getItem(mon);
		return held == null ? 0 : held.getHeldStrength(effect);
	}

	static boolean has(MonsterInstance mon, HeldEffect effect)
	{
		return getStrength(mon, effect) > 0;
	}

	static ItemDefinition getItem(MonsterInstance mon)
	{
		return mon.getHeldItemId() == null ? null : ItemRegistry.get(mon.getHeldItemId());
	}

	static double getBonus(MonsterInstance mon, HeldEffect effect)
	{
		return 1.0 + getStrength(mon, effect) / 100.0;
	}

	/**
	 * What the item of the attacker multiplies the damage of a move by.
	 */
	static double getAttackMultiplier(MonsterInstance attacker, MonsterSpecies atkSpecies, Move move, MonsterInstance defender,
		double effectiveness, int repeats)
	{
		ItemDefinition item = getItem(attacker);
		if (item == null)
		{
			return 1.0;
		}
		double bonus = getBonus(attacker, HeldEffect.ALL_POWER)
			* getBonus(attacker, move.getCategory() == MoveCategory.PHYSICAL ? HeldEffect.PHYSICAL_POWER : HeldEffect.MAGIC_POWER)
			* (1.0 + repeats * getStrength(attacker, HeldEffect.MOMENTUM) / 100.0);
		if (item.getHeldType() == move.getType())
		{
			bonus *= getBonus(attacker, HeldEffect.TYPE_POWER);
		}
		if (SpeciesRegistry.isSlayerMonster(defender.getSpeciesId()))
		{
			bonus *= getBonus(attacker, HeldEffect.SLAYER_POWER);
		}
		if (item.getHeldFamily() != null && item.getHeldFamily().equals(SpeciesRegistry.getFamily(defender.getSpeciesId())))
		{
			bonus *= getBonus(attacker, HeldEffect.FAMILY_POWER);
		}
		if (effectiveness > 1.0)
		{
			bonus *= getBonus(attacker, HeldEffect.STRONG_POWER);
		}
		if (attacker.getCurrentHp() < attacker.getMaxHp(atkSpecies) * LOW_HP_SHARE)
		{
			bonus *= getBonus(attacker, HeldEffect.LOW_HP_POWER);
		}
		if (attacker.getStatus() != StatusCondition.NONE)
		{
			bonus *= getBonus(attacker, HeldEffect.STATUS_FURY);
		}
		if (defender.getStatus() != StatusCondition.NONE)
		{
			bonus *= getBonus(attacker, HeldEffect.STATUS_EXPLOIT);
		}
		return bonus;
	}

	/**
	 * What the item of the defender multiplies the damage of a move by.
	 */
	static double getDefenceMultiplier(MonsterInstance defender, MonsterSpecies defSpecies, Move move, double effectiveness)
	{
		ItemDefinition item = getItem(defender);
		if (item == null)
		{
			return 1.0;
		}
		double multiplier = 1.0 / getBonus(defender, move.getCategory() == MoveCategory.PHYSICAL ? HeldEffect.DEFENCE : HeldEffect.MAGIC_DEFENCE);
		if (item.getHeldType() == move.getType())
		{
			multiplier *= getReduction(defender, HeldEffect.TYPE_GUARD);
		}
		if (effectiveness > 1.0)
		{
			multiplier *= getReduction(defender, HeldEffect.STRONG_GUARD);
		}
		if (defender.getCurrentHp() >= defender.getMaxHp(defSpecies))
		{
			multiplier *= getReduction(defender, HeldEffect.FULL_HP_GUARD);
		}
		return multiplier;
	}

	private static double getReduction(MonsterInstance mon, HeldEffect effect)
	{
		return 1.0 - getStrength(mon, effect) / 100.0;
	}
}
