package com.runetamer.model;

public enum BallTier
{
	WOODEN_BRONZE("Wooden / Bronze Ball", 1.0, "1 Regular Log + 1 Copper/Tin Ore", 150, false),
	IRON_STEEL("Iron / Steel Ball", 1.5, "1 Oak/Willow Log + 1 Iron/Coal Ore", 400, false),
	MITHRIL_ADAMANT("Mithril / Adamant Ball", 2.0, "1 Maple/Yew Log + 1 Mithril/Adamantite Ore", 900, false),
	RUNE("Rune Ball", 2.5, "1 Magic Log + 1 Runite Ore", 2000, false),
	ELITE_GILDED("Elite / Gilded Jar", 3.5, "Elite Encounter Drop / Rare Crafting", 0, true);

	private final String displayName;
	private final double bonusMultiplier;
	private final String craftingHint;
	private final int shopPrice;
	private final boolean bonusOnElites;

	BallTier(String displayName, double bonusMultiplier, String craftingHint, int shopPrice, boolean bonusOnElites)
	{
		this.displayName = displayName;
		this.bonusMultiplier = bonusMultiplier;
		this.craftingHint = craftingHint;
		this.shopPrice = shopPrice;
		this.bonusOnElites = bonusOnElites;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public double getBonusMultiplier()
	{
		return bonusMultiplier;
	}

	public double getEffectiveMultiplier(boolean isElite)
	{
		if (bonusOnElites && isElite)
		{
			return bonusMultiplier * 1.5;
		}
		return bonusMultiplier;
	}

	public String getCraftingHint()
	{
		return craftingHint;
	}

	public int getShopPrice()
	{
		return shopPrice;
	}

	public boolean isBonusOnElites()
	{
		return bonusOnElites;
	}
}
