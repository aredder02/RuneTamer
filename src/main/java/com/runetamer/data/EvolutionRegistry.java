package com.runetamer.data;

import com.runetamer.model.Evolution;
import com.runetamer.model.EvolutionArea;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;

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
			List<Rectangle> tiles = new ArrayList<>();
			for (String place : row[2].split(","))
			{
				if (place.contains(":"))
				{
					tiles.add(parseTiles(place));
				}
				else
				{
					regionIds.add(Integer.parseInt(place));
				}
			}
			AREAS.put(row[0], new EvolutionArea(row[1], regionIds, tiles));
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

	/**
	 * Reads world coordinates such as "3235-3260:3185-3216", where the last tiles belong to the rectangle as well.
	 */
	private static Rectangle parseTiles(String text)
	{
		String[] numbers = text.split("[-:]");
		int x = Integer.parseInt(numbers[0]);
		int y = Integer.parseInt(numbers[2]);
		return new Rectangle(x, y, Integer.parseInt(numbers[1]) - x + 1, Integer.parseInt(numbers[3]) - y + 1);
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

	/**
	 * Every species that becomes this one by levelling up, with the earliest forms first.
	 */
	public static List<MonsterSpecies> getEarlierForms(String speciesId)
	{
		Set<MonsterSpecies> forms = new LinkedHashSet<>();
		for (MonsterSpecies before : SpeciesRegistry.all())
		{
			Evolution evolution = getLevelEvolution(before.getId());
			if (evolution != null && evolution.getToId().equals(speciesId))
			{
				forms.addAll(getEarlierForms(before.getId()));
				forms.add(before);
			}
		}
		return new ArrayList<>(forms);
	}

	public static List<Evolution> getHiddenEvolutions(String speciesId)
	{
		return HIDDEN_EVOLUTIONS.getOrDefault(speciesId, Collections.emptyList());
	}

	/**
	 * The hidden evolution whose conditions are all met, or null. If there are several, the one with the most conditions.
	 */
	public static Evolution findHiddenEvolution(MonsterInstance mon, PlayerSave save, WorldPoint location, LocalTime time)
	{
		Evolution best = null;
		for (Evolution evolution : getHiddenEvolutions(mon.getSpeciesId()))
		{
			if (getMissing(evolution, mon, save, location, time).isEmpty()
				&& (best == null || evolution.getConditionCount() > best.getConditionCount()))
			{
				best = evolution;
			}
		}
		return best;
	}

	/**
	 * What still keeps a monster from evolving, without giving away how to solve it. The location may be null.
	 */
	public static List<String> getMissing(Evolution evolution, MonsterInstance mon, PlayerSave save, WorldPoint location, LocalTime time)
	{
		List<String> missing = new ArrayList<>();
		boolean day = time.getHour() >= DAY_START_HOUR && time.getHour() < NIGHT_START_HOUR;
		if (mon.getLevel() < evolution.getLevel())
		{
			missing.add("its level is below " + evolution.getLevel());
		}
		if (evolution.getArea() != null && (location == null || !evolution.getArea().contains(location.getX(), location.getY())))
		{
			missing.add("this is not the right place");
		}
		if (evolution.getDay() != null && evolution.getDay() != day)
		{
			missing.add("this is not the right time of day");
		}
		if (evolution.getHeldItemId() != null && !evolution.getHeldItemId().equals(mon.getHeldItemId()))
		{
			missing.add("it doesn't hold the right item");
		}
		if (evolution.getPartySpeciesId() != null
			&& save.getParty().stream().noneMatch(member -> evolution.getPartySpeciesId().equals(member.getSpeciesId())))
		{
			missing.add("the right companion is not in your party");
		}
		return missing;
	}
}
