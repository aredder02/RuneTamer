package com.runetamer.battle;

import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.StatusCondition;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What food and potions do to a monster, in and out of battle.
 */
public final class ItemUse
{
	private ItemUse()
	{
	}

	/**
	 * Whether using the item on the monster would do anything. Knocked out monsters can't eat or drink.
	 */
	public static boolean hasEffect(ItemDefinition item, MonsterInstance mon, MonsterSpecies species)
	{
		return item.getCategory() == ItemDefinition.Category.CONSUMABLE && !mon.isFainted()
			&& (item.getHealAmount() > 0 && mon.getCurrentHp() < mon.getMaxHp(species)
			|| item.getCures().contains(mon.getStatus())
			|| item.isRestoresPp() && mon.lacksPp());
	}

	/**
	 * Applies the item to the monster and returns what it did, one text for each effect.
	 */
	public static List<String> apply(ItemDefinition item, MonsterInstance mon, MonsterSpecies species)
	{
		List<String> effects = new ArrayList<>();
		if (!hasEffect(item, mon, species))
		{
			return effects;
		}
		String name = mon.getDisplayName(species);
		int healed = Math.min(item.getHealAmount(), mon.getMaxHp(species) - mon.getCurrentHp());
		if (healed > 0)
		{
			mon.setCurrentHp(mon.getCurrentHp() + healed);
			effects.add(name + " recovered " + healed + " HP.");
		}
		if (item.getCures().contains(mon.getStatus()))
		{
			effects.add(name + " is no longer " + mon.getStatus().getDisplayName().toLowerCase(Locale.ROOT) + ".");
			mon.setStatus(StatusCondition.NONE);
		}
		if (item.isRestoresPp() && mon.lacksPp())
		{
			mon.getMoves().forEach(MoveSlot::restore);
			effects.add("The PP of all moves of " + name + " were restored.");
		}
		return effects;
	}
}
