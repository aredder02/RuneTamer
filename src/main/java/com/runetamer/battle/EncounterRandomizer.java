package com.runetamer.battle;

import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Picks the monsters of saves with the Randomizer rule.
 */
public final class EncounterRandomizer
{
	/** How much higher the level of a boss is than that of other monsters from the same kill. */
	public static final int BOSS_LEVEL_BONUS = 5;
	/** One in this many tokens is for a boss, which can be any of them. */
	public static final int BOSS_DENOMINATOR = 200;
	/** Until the first crest there are no bosses, and nobody meets a species that is usually above this level. */
	private static final int EARLY_LEVEL = 40;

	private EncounterRandomizer()
	{
	}

	public static MonsterSpecies pick(PlayerSave save, Random rng)
	{
		if (save.getBadges().isEmpty())
		{
			return pick(rng, id -> !SpeciesRegistry.isBoss(id) && EncounterLevels.fromCombatLevel(SpeciesRegistry.getCombatLevel(id)) <= EARLY_LEVEL);
		}
		boolean boss = rng.nextInt(BOSS_DENOMINATOR) == 0;
		return pick(rng, id -> SpeciesRegistry.isBoss(id) == boss);
	}

	private static MonsterSpecies pick(Random rng, Predicate<String> filter)
	{
		List<MonsterSpecies> pool = SpeciesRegistry.all().stream().filter(species -> filter.test(species.getId())).collect(Collectors.toList());
		return pool.get(rng.nextInt(pool.size()));
	}
}
