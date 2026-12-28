package com.runetamer.model;

import java.util.Collections;
import java.util.Set;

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
	private final HeldEffect heldEffect;
	private final int heldStrength;
	private final RuneType heldType;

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
			requiredBadges, null, 0, null);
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
		HeldEffect heldEffect,
		int heldStrength,
		RuneType heldType)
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
		this.heldEffect = heldEffect;
		this.heldStrength = heldStrength;
		this.heldType = heldType;
	}

	/**
	 * Creates a held item. A price of 0 means shops never sell it.
	 */
	public static ItemDefinition held(String id, String name, int shopPrice, int requiredBadges,
		HeldEffect effect, int strength, RuneType type, String description)
	{
		return new ItemDefinition(id, name, Category.HELD_ITEM, shopPrice, 0, Collections.emptySet(), false, null, description,
			requiredBadges, effect, strength, type);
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
		return heldEffect == effect ? heldStrength : 0;
	}

	/**
	 * The type of the moves a type item boosts and of the elites that drop it, or null.
	 */
	public RuneType getHeldType()
	{
		return heldType;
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
