package com.runetamer.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;

public class ItemDefinition
{
	public enum Category
	{
		CONSUMABLE,
		HELD_ITEM,
		TEACHABLE_SCROLL,
		ELITE_DROP
	}

	/** The part of its price that shops pay for an item. */
	static final double SELL_SHARE = 0.2;
	private static final int UNIQUE_SELL_PRICE = 750;

	private final String id;
	private final String name;
	private final Category category;
	private final int shopPrice;
	private final int healAmount;
	private final Set<StatusCondition> cures;
	private final boolean restoresPp;
	private final String teachesMoveId;
	private final String description;
	private final int requiredBadges;
	private final Map<HeldEffect, Integer> heldEffects;
	private final RuneType heldType;
	private final String heldFamily;
	private final List<StatChange> boosts;
	private final int xpPercent;

	public ItemDefinition(
		String id,
		String name,
		Category category,
		int shopPrice,
		int healAmount,
		Set<StatusCondition> cures,
		boolean restoresPp,
		String teachesMoveId,
		String description,
		int requiredBadges)
	{
		this(id, name, category, shopPrice, healAmount, cures, restoresPp, teachesMoveId, description,
			requiredBadges, Collections.emptyMap(), null, null, Collections.emptyList(), 0);
	}

	private ItemDefinition(
		String id,
		String name,
		Category category,
		int shopPrice,
		int healAmount,
		Set<StatusCondition> cures,
		boolean restoresPp,
		String teachesMoveId,
		String description,
		int requiredBadges,
		Map<HeldEffect, Integer> heldEffects,
		RuneType heldType,
		String heldFamily,
		List<StatChange> boosts,
		int xpPercent)
	{
		this.id = id;
		this.name = name;
		this.category = category;
		this.shopPrice = shopPrice;
		this.healAmount = healAmount;
		this.cures = Collections.unmodifiableSet(cures);
		this.restoresPp = restoresPp;
		this.teachesMoveId = teachesMoveId;
		this.description = description;
		this.requiredBadges = requiredBadges;
		this.heldEffects = Collections.unmodifiableMap(heldEffects);
		this.heldType = heldType;
		this.heldFamily = heldFamily;
		this.boosts = Collections.unmodifiableList(boosts);
		this.xpPercent = xpPercent;
	}

	/**
	 * Creates a held item. A price of 0 means shops never sell it. The type and the family are those that some effects are about, or null.
	 */
	public static ItemDefinition held(String id, String name, int shopPrice, int requiredBadges,
		Map<HeldEffect, Integer> effects, RuneType type, String family)
	{
		StringJoiner description = new StringJoiner(" ");
		effects.forEach((effect, strength) -> description.add(effect.describe(strength, type, family)));
		return new ItemDefinition(id, name, Category.HELD_ITEM, shopPrice, 0, Collections.emptySet(), false, null, description.toString(),
			requiredBadges, effects, type, family, Collections.emptyList(), 0);
	}

	/**
	 * Creates a potion that raises stats until the monster leaves the battle.
	 */
	public static ItemDefinition boost(String id, String name, int shopPrice, int requiredBadges, List<StatChange> boosts)
	{
		String description = boosts.stream().map(StatChange::describe).collect(Collectors.joining(", ", "", " until it leaves the battle."));
		return new ItemDefinition(id, name, Category.CONSUMABLE, shopPrice, 0, Collections.emptySet(), false, null, description,
			requiredBadges, Collections.emptyMap(), null, null, boosts, 0);
	}

	/**
	 * Creates a drink that gives a share of the XP between two levels. It can't be used in battle, and shops never sell it.
	 */
	public static ItemDefinition xp(String id, String name, int xpPercent)
	{
		return new ItemDefinition(id, name, Category.CONSUMABLE, 0, 0, Collections.emptySet(), false, null,
			"Gives " + xpPercent + "% of the XP between a monster's level and the next. Not for use in battle.",
			0, Collections.emptyMap(), null, null, Collections.emptyList(), xpPercent);
	}

	/**
	 * What shops pay for this item. Those they do not sell themselves have a fixed price.
	 */
	public int getSellPrice()
	{
		return shopPrice > 0 ? (int) (shopPrice * SELL_SHARE) : UNIQUE_SELL_PRICE;
	}

	/**
	 * Gym badges needed before shops sell this item.
	 */
	public int getRequiredBadges()
	{
		return requiredBadges;
	}

	/**
	 * The strength of the given effect, or 0 if this item does not have it.
	 */
	public int getHeldStrength(HeldEffect effect)
	{
		return heldEffects.getOrDefault(effect, 0);
	}

	/**
	 * The type that a held item is about, or null.
	 */
	public RuneType getHeldType()
	{
		return heldType;
	}

	/**
	 * The family of monsters that a held item is made against, or null.
	 */
	public String getHeldFamily()
	{
		return heldFamily;
	}

	public String getId()
	{
		return id;
	}

	public String getName()
	{
		return name;
	}

	public Category getCategory()
	{
		return category;
	}

	public int getShopPrice()
	{
		return shopPrice;
	}

	public int getHealAmount()
	{
		return healAmount;
	}

	/**
	 * The status conditions that this item cures.
	 */
	public Set<StatusCondition> getCures()
	{
		return cures;
	}

	/**
	 * How a potion changes the stats of the monster in battle.
	 */
	public List<StatChange> getBoosts()
	{
		return boosts;
	}

	/**
	 * How much of the XP between two levels a monster gets from this item, or 0 if it gives none.
	 */
	public int getXpPercent()
	{
		return xpPercent;
	}

	public boolean isRestoresPp()
	{
		return restoresPp;
	}

	public String getTeachesMoveId()
	{
		return teachesMoveId;
	}

	public String getDescription()
	{
		return description;
	}
}
