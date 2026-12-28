package com.runetamer.battle;

import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.Nature;
import com.runetamer.model.PassiveAbility;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

public final class MonsterFactory
{
	private static final int MAX_IV = MonsterInstance.MAX_IV;
	/** The lowest IV of shinies and elites. */
	private static final int MIN_SPECIAL_IV = 20;
	private static final int MAX_MOVES = 4;
	/** Together with their higher level and IVs, it makes wild elites about 60% stronger than others. */
	private static final int ELITE_STAT_BONUS = 25;
	private static final Random RNG = new Random();

	private MonsterFactory()
	{
	}

	/**
	 * Rolls a wild encounter. The level is held to the wild maximum unless the monster turns out elite.
	 */
	public static MonsterInstance createWild(String speciesId, int level, boolean allowShiny, boolean allowElite, int shinyOdds, int eliteOdds)
	{
		boolean shiny = allowShiny && shinyOdds > 0 && RNG.nextInt(shinyOdds) == 0;
		boolean elite = allowElite && eliteOdds > 0 && RNG.nextInt(eliteOdds) == 0;
		int wildLevel = EncounterLevels.clampWild(level);
		return create(speciesId, elite ? EncounterLevels.toEliteLevel(wildLevel) : wildLevel, shiny, elite);
	}

	/**
	 * Raid bosses always appear at a fixed level and never as elites, so they stay catchable.
	 */
	public static MonsterInstance createRaidBoss(String speciesId, int shinyOdds)
	{
		boolean shiny = shinyOdds > 0 && RNG.nextInt(shinyOdds) == 0;
		return create(speciesId, EncounterLevels.RAID_BOSS_LEVEL, shiny, false);
	}

	public static MonsterInstance create(String speciesId, int level, boolean shiny, boolean elite)
	{
		MonsterSpecies species = SpeciesRegistry.get(speciesId);
		if (species == null)
		{
			species = SpeciesRegistry.get("goblin");
		}

		int[] ivs = new int[6];
		for (int i = 0; i < 6; i++)
		{
			// Shinies roll evenly within the top range, elites are only raised to its minimum
			int iv = shiny ? MIN_SPECIAL_IV + RNG.nextInt(MAX_IV - MIN_SPECIAL_IV + 1) : RNG.nextInt(MAX_IV + 1);
			ivs[i] = elite ? Math.max(iv, MIN_SPECIAL_IV) : iv;
		}

		List<PassiveAbility> abilities = species.getPossibleAbilities();
		PassiveAbility ability = abilities.get(RNG.nextInt(abilities.size()));
		Nature nature = Nature.random(RNG);

		List<MoveSlot> moves = buildStartingMoves(species, level);
		MonsterInstance instance = new MonsterInstance(species.getId(), level, shiny, elite, nature, ability, ivs, moves);
		if (elite)
		{
			instance.setStatBonus(ELITE_STAT_BONUS);
		}
		instance.healFull(species);
		return instance;
	}

	/**
	 * Turns a monster into another species and heals it. It only keeps its ability if the new species can have it too.
	 * Returns whether its ability changed.
	 */
	public static boolean evolve(MonsterInstance monster, MonsterSpecies target)
	{
		monster.setSpeciesId(target.getId());
		boolean changed = fitAbility(monster, target);
		monster.healFull(target);
		return changed;
	}

	/**
	 * Gives a monster one of the abilities of its species if it has one that the species can't have.
	 * Returns whether its ability changed.
	 */
	public static boolean fitAbility(MonsterInstance monster, MonsterSpecies species)
	{
		List<PassiveAbility> abilities = species.getPossibleAbilities();
		if (abilities.contains(monster.getAbility()))
		{
			return false;
		}
		// Always the same one for a monster, so there is nothing to gain from trying again
		monster.setAbility(abilities.get(Math.floorMod(Objects.hashCode(monster.getUid()), abilities.size())));
		return true;
	}

	public static List<MoveSlot> buildStartingMoves(MonsterSpecies species, int level)
	{
		List<String> eligible = new ArrayList<>();
		for (Map.Entry<Integer, String> entry : species.getLearnset().entrySet())
		{
			if (entry.getKey() <= level)
			{
				eligible.add(entry.getValue());
			}
		}
		if (eligible.isEmpty())
		{
			eligible.add("slash");
		}
		int start = Math.max(0, eligible.size() - MAX_MOVES);
		String bossMove = MoveRegistry.getBossMoveId(species.getId());
		if (eligible.indexOf(bossMove) >= 0 && eligible.indexOf(bossMove) < start)
		{
			// Bosses never forget their unique move
			eligible.set(start, bossMove);
		}
		List<MoveSlot> slots = new ArrayList<>();
		for (int i = start; i < eligible.size(); i++)
		{
			Move move = MoveRegistry.get(eligible.get(i));
			slots.add(new MoveSlot(move.getId(), move.getMaxPp()));
		}
		return slots;
	}
}
