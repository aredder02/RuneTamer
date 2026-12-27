package com.runetamer.data;

import com.runetamer.model.BallTier;
import com.runetamer.model.ItemDefinition;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.ItemID;

public final class ItemRegistry
{
	public static class CraftingRecipe
	{
		private final BallTier resultBall;
		private final String label;
		private final int[] validLogIds;
		private final int[] validOreIds;
		private final int coinCostFallback;

		public CraftingRecipe(BallTier resultBall, String label, int[] validLogIds, int[] validOreIds, int coinCostFallback)
		{
			this.resultBall = resultBall;
			this.label = label;
			this.validLogIds = validLogIds;
			this.validOreIds = validOreIds;
			this.coinCostFallback = coinCostFallback;
		}

		public BallTier getResultBall()
		{
			return resultBall;
		}

		public String getLabel()
		{
			return label;
		}

		public int[] getValidLogIds()
		{
			return validLogIds;
		}

		public int[] getValidOreIds()
		{
			return validOreIds;
		}

		public int getCoinCostFallback()
		{
			return coinCostFallback;
		}
	}

	private static final Map<String, ItemDefinition> ITEMS = new LinkedHashMap<>();
	private static final List<CraftingRecipe> RECIPES = new ArrayList<>();

	static
	{
		// Consumables
		reg(new ItemDefinition("lobster_food", "Lobster", ItemDefinition.Category.CONSUMABLE, 100, 35, false, false, null, "Heals 35 HP mid-battle."));
		reg(new ItemDefinition("shark_food", "Shark", ItemDefinition.Category.CONSUMABLE, 280, 90, false, false, null, "Heals 90 HP mid-battle."));
		reg(new ItemDefinition("anti_poison", "Antipoison", ItemDefinition.Category.CONSUMABLE, 120, 0, true, false, null, "Cures Poison, Burn, Freeze, Sleep & Stun."));
		reg(new ItemDefinition("super_restore", "Super Restore", ItemDefinition.Category.CONSUMABLE, 350, 0, true, true, null, "Cures status and restores all move PP."));

		// Held items
		reg(new ItemDefinition("ring_of_wealth", "Ring of Wealth", ItemDefinition.Category.HELD_ITEM, 1200, 0, false, false, null, "Boosts critical-hit chance to 1/4 (25%)."));
		reg(new ItemDefinition("amulet_of_power", "Amulet of Power", ItemDefinition.Category.HELD_ITEM, 1000, 0, false, false, null, "Boosts Attack & Magic Attack by 15%."));

		// Teachable scrolls & tomes
		reg(new ItemDefinition("scroll_ice_shard", "Scroll: Ice Shard", ItemDefinition.Category.TEACHABLE_SCROLL, 600, 0, false, false, "ice_shard", "Teaches Ice Shard (Water, Priority +1)."));
		reg(new ItemDefinition("scroll_quick_attack", "Scroll: Quick Attack", ItemDefinition.Category.TEACHABLE_SCROLL, 500, 0, false, false, "quick_attack", "Teaches Quick Attack (Normal, Priority +1)."));
		reg(new ItemDefinition("tome_fire_wave", "Tome: Fire Wave", ItemDefinition.Category.TEACHABLE_SCROLL, 1100, 0, false, false, "fire_wave", "Teaches Fire Wave (Fire, 85 Power)."));
		reg(new ItemDefinition("tome_toxic_blow", "Tome: Toxic Blow", ItemDefinition.Category.TEACHABLE_SCROLL, 1100, 0, false, false, "toxic_blow", "Teaches Toxic Blow (Nature, 40% Poison)."));

		// Special & Elite Drops
		reg(new ItemDefinition("mythic_lure", "Mythic Lure", ItemDefinition.Category.SPECIAL, 0, 0, false, false, null, "Rare boss drop (1/250). Summons Zulrah, Vorkath, or TzTok-Jad."));
		reg(new ItemDefinition("gilded_shard", "Gilded Shard", ItemDefinition.Category.ELITE_DROP, 0, 0, false, false, null, "Exclusive Elite drop. Can be redeemed for an Elite / Gilded Jar."));
		reg(new ItemDefinition("elite_relic", "Elite Relic", ItemDefinition.Category.ELITE_DROP, 0, 0, false, false, null, "Prestigious trophy dropped by Elite monsters."));

		// Crafting recipes using OSRS ItemID gamevals
		RECIPES.add(new CraftingRecipe(
			BallTier.WOODEN_BRONZE,
			"1 Regular Log + 1 Copper/Tin Ore",
			new int[]{ItemID.LOGS},
			new int[]{ItemID.COPPER_ORE, ItemID.TIN_ORE},
			150));

		RECIPES.add(new CraftingRecipe(
			BallTier.IRON_STEEL,
			"1 Oak/Willow Log + 1 Iron/Coal Ore",
			new int[]{ItemID.OAK_LOGS, ItemID.WILLOW_LOGS},
			new int[]{ItemID.IRON_ORE, ItemID.COAL},
			400));

		RECIPES.add(new CraftingRecipe(
			BallTier.MITHRIL_ADAMANT,
			"1 Maple/Yew Log + 1 Mithril/Adamantite Ore",
			new int[]{ItemID.MAPLE_LOGS, ItemID.YEW_LOGS},
			new int[]{ItemID.MITHRIL_ORE, ItemID.ADAMANTITE_ORE},
			900));

		RECIPES.add(new CraftingRecipe(
			BallTier.RUNE,
			"1 Magic Log + 1 Runite Ore",
			new int[]{ItemID.MAGIC_LOGS},
			new int[]{ItemID.RUNITE_ORE},
			2000));
	}

	private static void reg(ItemDefinition def)
	{
		ITEMS.put(def.getId(), def);
	}

	private ItemRegistry()
	{
	}

	public static ItemDefinition get(String id)
	{
		return ITEMS.get(id);
	}

	public static List<ItemDefinition> all()
	{
		return new ArrayList<>(ITEMS.values());
	}

	public static List<ItemDefinition> getShopItems()
	{
		List<ItemDefinition> list = new ArrayList<>();
		for (ItemDefinition def : ITEMS.values())
		{
			if (def.getShopPrice() > 0)
			{
				list.add(def);
			}
		}
		return list;
	}

	public static List<CraftingRecipe> getRecipes()
	{
		return RECIPES;
	}
}
