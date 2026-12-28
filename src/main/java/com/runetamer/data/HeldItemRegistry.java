package com.runetamer.data;

import com.runetamer.model.*;
import java.util.*;

/**
 * All held items.
 */
public final class HeldItemRegistry
{
	private static final Map<String, ItemDefinition> ITEMS = new LinkedHashMap<>();
	private static final List<ItemDefinition> ELITE_ITEMS = new ArrayList<>();
	private static final Map<RuneType, List<ItemDefinition>> TYPE_ITEMS = new EnumMap<>(RuneType.class);

	static
	{
		TsvResource.read("held_items.tsv").forEach(HeldItemRegistry::registerRow);
	}

	private HeldItemRegistry()
	{
	}

	private static void registerRow(String[] row)
	{
		RuneType type = row[5].isEmpty() ? null : RuneType.valueOf(row[5]);
		Map<HeldEffect, Integer> strengths = new EnumMap<>(HeldEffect.class);
		for (String effect : TsvResource.list(row[7]))
		{
			String[] parts = effect.split(":");
			strengths.put(HeldEffect.valueOf(parts[0]), Integer.parseInt(parts[1]));
		}
		ItemDefinition item = ItemDefinition.held(row[0], row[1], Integer.parseInt(row[2]), Integer.parseInt(row[3]), strengths, type,
			row[6].isEmpty() ? null : row[6]);
		ITEMS.put(item.getId(), item);
		if ("E".equals(row[4]))
		{
			(type == null ? ELITE_ITEMS : TYPE_ITEMS.computeIfAbsent(type, t -> new ArrayList<>())).add(item);
		}
	}

	static Map<String, ItemDefinition> getItems()
	{
		return Collections.unmodifiableMap(ITEMS);
	}

	/**
	 * Rolls the held item an elite drops: half the time one tied to its type, otherwise one any elite can drop.
	 */
	public static ItemDefinition rollEliteDrop(RuneType primary, RuneType secondary, Random rng)
	{
		List<ItemDefinition> items = rng.nextBoolean()
			? TYPE_ITEMS.get(secondary != null && rng.nextBoolean() ? secondary : primary)
			: ELITE_ITEMS;
		return items.get(rng.nextInt(items.size()));
	}

	/**
	 * The best item that boosts moves of the type.
	 */
	public static ItemDefinition getTypeItem(RuneType type)
	{
		return TYPE_ITEMS.get(type).get(0);
	}

	/**
	 * The held items that wild elites drop.
	 */
	public static List<ItemDefinition> getEliteDrops()
	{
		List<ItemDefinition> drops = new ArrayList<>(ELITE_ITEMS);
		TYPE_ITEMS.values().forEach(drops::addAll);
		return drops;
	}
}
