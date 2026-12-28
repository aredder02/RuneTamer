package com.runetamer.battle;

import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.Evolution;
import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.PlayerSave;
import java.util.function.Consumer;

/**
 * What happens to a monster that gains XP, in and out of battle.
 */
public final class Leveling
{
	private static final int MAX_MOVES = 4;

	private Leveling()
	{
	}

	/**
	 * The highest level that the player's monsters can reach now.
	 */
	public static int getCap(PlayerSave save)
	{
		return save.hasRule(ChallengeRule.LEVEL_CAP) ? GymRegistry.getLevelCap(save) : MonsterInstance.MAX_LEVEL;
	}

	/**
	 * The given share, in percent, of all XP between the level of a monster and its next one.
	 */
	public static int getLevelShare(MonsterInstance mon, int percent)
	{
		int needed = MonsterInstance.xpForLevel(mon.getLevel() + 1) - MonsterInstance.xpForLevel(mon.getLevel());
		return (needed * percent + 99) / 100;
	}

	/**
	 * Gives XP to a monster, which may level up, learn moves and evolve. Passes a text for everything that happens to the log.
	 * Returns its evolution, or null if it did not evolve.
	 */
	public static EvolutionEvent grantXp(PlayerSave save, MonsterInstance mon, int xpGain, Consumer<String> log)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		if (species == null)
		{
			return null;
		}
		MonsterSpecies oldSpecies = species;
		String oldName = mon.getDisplayName(species);
		int cap = getCap(save);
		if (cap < MonsterInstance.MAX_LEVEL && mon.getLevel() >= cap)
		{
			log.accept(oldName + " is at the level cap and gains no XP until your next crest.");
			return null;
		}
		mon.setXp(mon.getXp() + xpGain);
		log.accept(oldName + " gained " + xpGain + " XP.");

		while (mon.getLevel() < cap && mon.getXp() >= MonsterInstance.xpForLevel(mon.getLevel() + 1))
		{
			mon.setLevel(mon.getLevel() + 1);
			log.accept(mon.getDisplayName(species) + " leveled up to Lv." + mon.getLevel() + "!");
			learnMove(mon, species, log);

			Evolution evolution = EvolutionRegistry.getLevelEvolution(species.getId());
			if (evolution != null && mon.getLevel() >= evolution.getLevel() && !mon.isEvolutionStopped())
			{
				MonsterSpecies evolved = SpeciesRegistry.get(evolution.getToId());
				log.accept(species.getName() + " evolved into " + evolved.getName() + "!");
				if (MonsterFactory.evolve(mon, evolved))
				{
					log.accept(mon.getDisplayName(evolved) + "'s ability is now " + mon.getAbility().getDisplayName() + ".");
				}
				save.recordCaught(evolved.getId(), mon.isShiny());
				species = evolved;
			}
		}
		if (cap < MonsterInstance.MAX_LEVEL && mon.getLevel() >= cap)
		{
			mon.setXp(MonsterInstance.xpForLevel(mon.getLevel()));
			log.accept(mon.getDisplayName(species) + " reached the level cap.");
		}
		return species == oldSpecies ? null : new EvolutionEvent(oldName, oldSpecies, species, mon.isShiny());
	}

	/**
	 * Brings a monster above the level cap down to it, with the moves it knows at that level. Returns whether it was above the cap.
	 */
	public static boolean applyCap(PlayerSave save, MonsterInstance mon)
	{
		int cap = getCap(save);
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		if (mon.getLevel() <= cap || species == null)
		{
			return false;
		}
		int maxHp = mon.getMaxHp(species);
		mon.setLevel(cap);
		mon.setXp(MonsterInstance.xpForLevel(cap));
		mon.setMoves(MonsterFactory.buildStartingMoves(species, cap));
		if (!mon.isFainted())
		{
			mon.setCurrentHp(Math.max(1, mon.getCurrentHp() * mon.getMaxHp(species) / maxHp));
		}
		return true;
	}

	private static void learnMove(MonsterInstance mon, MonsterSpecies species, Consumer<String> log)
	{
		String moveId = species.getLearnset().get(mon.getLevel());
		if (moveId == null || mon.getMoves().stream().anyMatch(slot -> slot.getMoveId().equals(moveId)))
		{
			return;
		}
		Move move = MoveRegistry.get(moveId);
		if (mon.getMoves().size() < MAX_MOVES)
		{
			mon.getMoves().add(new MoveSlot(move.getId(), move.getMaxPp()));
			log.accept(mon.getDisplayName(species) + " learned " + move.getName() + "!");
		}
		else
		{
			log.accept(mon.getDisplayName(species) + " can learn " + move.getName() + " (inspect it in the Party tab to change its moves).");
		}
	}
}
