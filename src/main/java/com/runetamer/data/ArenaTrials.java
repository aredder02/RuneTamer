package com.runetamer.data;

import com.runetamer.model.ChallengeRule;
import com.runetamer.model.Evolution;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.TrainerData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * What the Runepedia has to hold before an arena leader battles a player with the Yama's Arena rule: the final form of every
 * monster that can be fully evolved by the level of that arena.
 */
public final class ArenaTrials
{
	private static final Map<String, List<MonsterSpecies>> REQUIRED = new HashMap<>();

	static
	{
		// The level at which each final form is reached
		Map<MonsterSpecies, Integer> finalForms = new HashMap<>();
		for (MonsterSpecies species : SpeciesRegistry.all())
		{
			Evolution last = null;
			for (Evolution next = EvolutionRegistry.getLevelEvolution(species.getId()); next != null; next = EvolutionRegistry.getLevelEvolution(next.getToId()))
			{
				last = next;
			}
			if (last != null)
			{
				finalForms.merge(SpeciesRegistry.get(last.getToId()), last.getLevel(), Math::min);
			}
		}
		for (TrainerData arena : GymRegistry.getByKind(TrainerData.Kind.CITY_GYM))
		{
			REQUIRED.put(arena.getId(), finalForms.keySet().stream()
				.filter(species -> finalForms.get(species) <= arena.getHighestLevel())
				.sorted(Comparator.comparing((MonsterSpecies species) -> finalForms.get(species)).thenComparing(MonsterSpecies::getName))
				.collect(Collectors.toList()));
		}
	}

	private ArenaTrials()
	{
	}

	/**
	 * Every species that has to be registered before an arena, in the order in which they can be reached.
	 * Empty if the save does not have the rule or the trainer leads no arena.
	 */
	public static List<MonsterSpecies> getRequired(PlayerSave save, TrainerData arena)
	{
		return save.hasRule(ChallengeRule.YAMA) ? REQUIRED.getOrDefault(arena.getId(), Collections.emptyList()) : Collections.emptyList();
	}

	public static List<MonsterSpecies> getMissing(PlayerSave save, TrainerData arena)
	{
		List<MonsterSpecies> missing = new ArrayList<>(getRequired(save, arena));
		missing.removeIf(species -> save.getRuneDexCaught().contains(species.getId()));
		return missing;
	}
}
