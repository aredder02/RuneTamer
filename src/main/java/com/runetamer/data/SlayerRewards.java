package com.runetamer.data;

import com.runetamer.model.BallTier;
import com.runetamer.model.ItemDefinition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Value;

/**
 * What Slayer masters give for Slayer points.
 */
public final class SlayerRewards
{
	private static final int TYPE_ITEM_COST = 80;
	private static final int ELITE_ITEM_COST = 100;

	/**
	 * A ball or an item, the other one is null.
	 */
	@Value
	public static class Reward
	{
		BallTier ball;
		ItemDefinition item;
		int cost;

		public String getName()
		{
			return ball != null ? ball.getDisplayName() : item.getName();
		}

		public String getDescription()
		{
			return ball != null ? "Catch bonus: " + ball.getEffectText() : item.getDescription();
		}
	}

	private static final List<Reward> REWARDS = new ArrayList<>();

	static
	{
		REWARDS.add(new Reward(BallTier.SLAYER, null, 8));
		item("sanfew_serum", 15);
		item("beer_of_wisdom", 25);
		item("gilded_shard", 30);
		item("slayer_helm", 120);
		item("antique_lamp", 60);
		for (ItemDefinition item : HeldItemRegistry.getEliteDrops())
		{
			if (!"antique_lamp".equals(item.getId()))
			{
				item(item.getId(), item.getHeldType() == null ? ELITE_ITEM_COST : TYPE_ITEM_COST);
			}
		}
	}

	private SlayerRewards()
	{
	}

	private static void item(String itemId, int cost)
	{
		REWARDS.add(new Reward(null, ItemRegistry.get(itemId), cost));
	}

	public static List<Reward> all()
	{
		return Collections.unmodifiableList(REWARDS);
	}
}
