package com.runetamer.model;

public class ItemDefinition
{
	public enum Category
	{
		CONSUMABLE,
		HELD_ITEM,
		TEACHABLE_SCROLL,
		ELITE_DROP,
		SPECIAL
	}

	private final String id;
	private final String name;
	private final Category category;
	private final int shopPrice;
	private final int healAmount;
	private final boolean curesStatus;
	private final boolean restoresPp;
	private final String teachesMoveId;
	private final String description;

	public ItemDefinition(
		String id,
		String name,
		Category category,
		int shopPrice,
		int healAmount,
		boolean curesStatus,
		boolean restoresPp,
		String teachesMoveId,
		String description)
	{
		this.id = id;
		this.name = name;
		this.category = category;
		this.shopPrice = shopPrice;
		this.healAmount = healAmount;
		this.curesStatus = curesStatus;
		this.restoresPp = restoresPp;
		this.teachesMoveId = teachesMoveId;
		this.description = description;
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

	public boolean isCuresStatus()
	{
		return curesStatus;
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
