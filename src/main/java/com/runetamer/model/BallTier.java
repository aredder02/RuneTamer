package com.runetamer.model;

public enum BallTier
{
	BRONZE("Bronze Ball", 1.0, 0.65, "1 Bronze Bar or 2 Copper/Tin Ore", 120, 0),
	IRON("Iron Ball", 1.25, 0.6, "1 Iron Bar or 2 Iron Ore", 220, 0),
	SILVER("Silver Ball", 1.4, 0.55, "1 Silver Bar or 2 Silver Ore", 340, 1),
	STEEL("Steel Ball", 1.6, 0.5, "1 Steel Bar or 2 Coal", 480, 2),
	GOLD("Gold Ball", 1.8, 0.45, "1 Gold Bar or 2 Gold Ore", 680, 4),
	MITHRIL("Mithril Ball", 2.0, 0.35, "1 Mithril Bar or 2 Mithril Ore", 950, 7),
	ADAMANTITE("Adamantite Ball", 2.3, 0.25, "1 Adamantite Bar or 2 Adamantite Ore", 1350, 11),
	CUPRONICKEL("Cupronickel Ball", 2.6, 0.15, "1 Cupronickel Bar or 2 Cupronickel Ore", 1750, 14),
	RUNITE("Runite Ball", 3.0, 0, "1 Runite Bar or 2 Runite Ore", 2400, 18),
	SLAYER("Slayer Ball", 1.0, 0.65, "Superior slayer monster drop", 0, 0),
	GILDED("Gilded Ball", 3.8, 0, "Very rare Treasure Trail reward", 0, 0),
	THIRD_AGE("3rd Age Ball", 1.0, 0, "Very rare boss drop", 0, 0);

	private static final double SLAYER_MULTIPLIER = 10.0;
	/** Species below this catch rate are rare, and as rare as it gets at the lower rate. */
	private static final double RARE_CATCH_RATE = 60.0;
	private static final double RAREST_CATCH_RATE = 15.0;

	private final String displayName;
	private final double bonusMultiplier;
	/** The part of the bonus that is lost against the rarest species. */
	private final double rarePenalty;
	private final String craftingHint;
	private final int shopPrice;
	private final int requiredBadges;

	BallTier(String displayName, double bonusMultiplier, double rarePenalty, String craftingHint, int shopPrice, int requiredBadges)
	{
		this.displayName = displayName;
		this.bonusMultiplier = bonusMultiplier;
		this.rarePenalty = rarePenalty;
		this.craftingHint = craftingHint;
		this.shopPrice = shopPrice;
		this.requiredBadges = requiredBadges;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public double getBonusMultiplier()
	{
		return bonusMultiplier;
	}

	/**
	 * The bonus against a species. Lower balls get worse the rarer the species is.
	 */
	public double getEffectiveMultiplier(int catchRate, boolean slayerMonster)
	{
		if (this == SLAYER && slayerMonster)
		{
			return SLAYER_MULTIPLIER;
		}
		double rarity = (RARE_CATCH_RATE - catchRate) / (RARE_CATCH_RATE - RAREST_CATCH_RATE);
		return bonusMultiplier * (1.0 - rarePenalty * Math.max(0.0, Math.min(1.0, rarity)));
	}

	public boolean isGuaranteedCatch()
	{
		return this == THIRD_AGE;
	}

	/**
	 * Short catch-rate text for menus and the bag.
	 */
	public String getEffectText()
	{
		if (isGuaranteedCatch())
		{
			return "guaranteed";
		}
		if (this == SLAYER)
		{
			return "10x vs Slayer monsters";
		}
		return bonusMultiplier + "x";
	}

	public String getCraftingHint()
	{
		return craftingHint;
	}

	public int getShopPrice()
	{
		return shopPrice;
	}

	/**
	 * What shops pay for one ball. Those they do not sell have a fixed price.
	 */
	public int getSellPrice()
	{
		switch (this)
		{
			case SLAYER:
				return 300;
			case GILDED:
				return 1200;
			case THIRD_AGE:
				return 5000;
			default:
				return (int) (shopPrice * ItemDefinition.SELL_SHARE);
		}
	}

	/**
	 * Gym badges needed before shops sell this ball.
	 */
	public int getRequiredBadges()
	{
		return requiredBadges;
	}

	/**
	 * Backwards-compatibility helper for older saved keys.
	 */
	public static BallTier fromLegacyKey(String key)
	{
		if (key == null)
		{
			return null;
		}
		switch (key)
		{
			case "WOODEN_BRONZE":
				return BRONZE;
			case "IRON_STEEL":
				return STEEL;
			case "MITHRIL_ADAMANT":
				return MITHRIL;
			case "RUNE":
				return RUNITE;
			case "ELITE_GILDED":
				return GILDED;
			default:
				try
				{
					return valueOf(key);
				}
				catch (IllegalArgumentException e)
				{
					return null;
				}
		}
	}
}
