package com.runetamer.data;

import com.runetamer.model.Evolution;
import com.runetamer.model.EvolutionArea;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.PlayerSave;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * All evolutions, from evolutions.tsv, and the places they can depend on, from areas.tsv.
 */
public final class EvolutionRegistry
{
	private static final int DAY_START_HOUR = 6;
	private static final int NIGHT_START_HOUR = 18;

	private static final Map<String, EvolutionArea> AREAS = new HashMap<>();
	private static final Map<String, Evolution> LEVEL_EVOLUTIONS = new HashMap<>();
	private static final Map<String, List<Evolution>> HIDDEN_EVOLUTIONS = new HashMap<>();

	static
	{
		for (String[] row : TsvResource.read("areas.tsv"))
		{
			Set<Integer> regionIds = new HashSet<>();
			for (String regionId : row[2].split(","))
			{
				regionIds.add(Integer.parseInt(regionId));
			}
			AREAS.put(row[0], new EvolutionArea(row[1], regionIds));
		}
		for (String[] row : TsvResource.read("evolutions.tsv"))
		{
			Evolution evolution = parse(row);
			if (evolution.isHidden())
			{
				HIDDEN_EVOLUTIONS.computeIfAbsent(row[0], id -> new ArrayList<>()).add(evolution);
			}
			else
			{
				LEVEL_EVOLUTIONS.put(row[0], evolution);
			}
		}
	}

	private EvolutionRegistry()
	{
	}

	private static Evolution parse(String[] row)
	{
		Evolution.EvolutionBuilder evolution = Evolution.builder()
			.toId(row[1])
			.hidden("hidden".equals(row[2]))
			.hint(row[4]);
		for (String condition : row[3].split(";"))
		{
			String[] parts = condition.split("=");
			switch (parts[0])
			{
				case "level":
					evolution.level(Integer.parseInt(parts[1]));
					break;
				case "area":
					evolution.area(AREAS.get(parts[1]));
					break;
				case "time":
					evolution.day("day".equals(parts[1]));
					break;
				case "holding":
					evolution.heldItemId(parts[1]);
					break;
				case "party":
					evolution.partySpeciesId(parts[1]);
					break;
				default:
					throw new IllegalArgumentException("Unknown evolution condition " + condition);
			}
		}
		return evolution.build();
	}

	/**
	 * What the species evolves into by levelling up, or null.
	 */
	public static Evolution getLevelEvolution(String speciesId)
	{
		return LEVEL_EVOLUTIONS.get(speciesId);
	}

	public static List<Evolution> getHiddenEvolutions(String speciesId)
	{
		return HIDDEN_EVOLUTIONS.getOrDefault(speciesId, Collections.emptyList());
	}

	/**
	 * The hidden evolution whose conditions are all met, or null. If there are several, the one with the most conditions.
	 */
	public static Evolution findHiddenEvolution(MonsterInstance mon, PlayerSave save, int regionId, LocalTime time)
	{
		Evolution best = null;
		for (Evolution evolution : getHiddenEvolutions(mon.getSpeciesId()))
		{
			if (isMet(evolution, mon, save, regionId, time)
				&& (best == null || evolution.getConditionCount() > best.getConditionCount()))
			{
				best = evolution;
			}
		}
		return best;
	}

	private static boolean isMet(Evolution evolution, MonsterInstance mon, PlayerSave save, int regionId, LocalTime time)
	{
		boolean day = time.getHour() >= DAY_START_HOUR && time.getHour() < NIGHT_START_HOUR;
		return mon.getLevel() >= evolution.getLevel()
			&& (evolution.getArea() == null || evolution.getArea().getRegionIds().contains(regionId))
			&& (evolution.getDay() == null || evolution.getDay() == day)
			&& (evolution.getHeldItemId() == null || evolution.getHeldItemId().equals(mon.getHeldItemId()))
			&& (evolution.getPartySpeciesId() == null
				|| save.getParty().stream().anyMatch(member -> evolution.getPartySpeciesId().equals(member.getSpeciesId())));
	}
}
