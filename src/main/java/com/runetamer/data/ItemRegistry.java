package com.runetamer.data;

import com.runetamer.model.*;
import java.util.*;
import net.runelite.api.gameval.ItemID;

public final class ItemRegistry
{
	public static final String UNLOCK_SCROLL = "unlock_scroll";
	private static final Map<String, ItemDefinition> ITEMS = new LinkedHashMap<>();
	private static final Map<Integer, BallTier> BAR_TO_BALL = new LinkedHashMap<>();
	private static final Map<Integer, BallTier> ORE_TO_BALL = new LinkedHashMap<>();
	private static final Map<Integer, String> OSRS_ITEM_TO_BAG_ITEM = new LinkedHashMap<>();

	static
	{
		TsvResource.read("consumables.tsv").forEach(ItemRegistry::registerConsumable);
		reg(ItemDefinition.xp("beer_of_wisdom", "Beer of Wisdom", 25));

		HeldItemRegistry.getItems().values().forEach(ItemRegistry::reg);

		TsvResource.read("scrolls.tsv").forEach(row -> scroll(row[0], Integer.parseInt(row[1]), Integer.parseInt(row[2])));

		// Elite drops
		reg(new ItemDefinition(UNLOCK_SCROLL, "Unlock Scroll", ItemDefinition.Category.ELITE_DROP, 0, 0, Collections.emptySet(), false, null,
			"Unlocks any one item in saves with the Item Drop rule. Only wild elites drop it.", 0));
		reg(new ItemDefinition("gilded_shard", "Gilded Shard", ItemDefinition.Category.ELITE_DROP, 0, 0, Collections.emptySet(), false, null, "Dropped by every elite you defeat. Triggers Hidden Evolutions.", 0));
		reg(new ItemDefinition("elite_relic", "Elite Relic", ItemDefinition.Category.ELITE_DROP, 0, 0, Collections.emptySet(), false, null, "Prestigious trophy dropped by Elite monsters.", 0));

		// Auto-reward mappings: 1 bar = 1 ball, 2 ores = 1 ball
		mapBar(ItemID.BRONZE_BAR, BallTier.BRONZE);
		mapBar(ItemID.IRON_BAR, BallTier.IRON);
		mapBar(ItemID.SILVER_BAR, BallTier.SILVER);
		mapBar(ItemID.STEEL_BAR, BallTier.STEEL);
		mapBar(ItemID.GOLD_BAR, BallTier.GOLD);
		mapBar(ItemID.MITHRIL_BAR, BallTier.MITHRIL);
		mapBar(ItemID.ADAMANTITE_BAR, BallTier.ADAMANTITE);
		mapBar(ItemID.RUNITE_BAR, BallTier.RUNITE);

		mapOre(ItemID.COPPER_ORE, BallTier.BRONZE);
		mapOre(ItemID.TIN_ORE, BallTier.BRONZE);
		mapOre(ItemID.IRON_ORE, BallTier.IRON);
		mapOre(ItemID.SILVER_ORE, BallTier.SILVER);
		mapOre(ItemID.COAL, BallTier.STEEL);
		mapOre(ItemID.GOLD_ORE, BallTier.GOLD);
		mapOre(ItemID.MITHRIL_ORE, BallTier.MITHRIL);
		mapOre(ItemID.ADAMANTITE_ORE, BallTier.ADAMANTITE);
		mapOre(ItemID.RUNITE_ORE, BallTier.RUNITE);

		// Auto-reward mappings: Cooked Food & Potions
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.TROUT, "cooked_trout");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.SALMON, "cooked_salmon");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.TUNA, "cooked_tuna");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.LOBSTER, "lobster_food");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.SWORDFISH, "cooked_swordfish");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.MONKFISH, "cooked_monkfish");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.SHARK, "shark_food");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.BASS, "cooked_bass");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.TBWT_COOKED_KARAMBWAN, "cooked_karambwan");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.SEATURTLE, "cooked_sea_turtle");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.MANTARAY, "cooked_manta_ray");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.DARK_CRAB, "cooked_dark_crab");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.ANGLERFISH, "cooked_anglerfish");

		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.STRENGTH4, "strength_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE1MAGIC, "magic_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE1DEFENSE, "defence_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSESTAMINA, "stamina_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE2STRENGTH, "super_strength");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSEFORGOTTENBREW, "forgotten_brew");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE2COMBAT, "super_combat_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSEBATTLEMAGE, "battlemage_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE1ANTIDRAGON, "antifire_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.CURRY, "curry");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE1ENERGY, "energy_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID.RELICYMS_BALM4, "relicyms_balm");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSEANTIPOISON, "anti_poison");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE2ANTIPOISON, "super_antipoison");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSE2RESTORE, "super_restore");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSEPRAYERRESTORE, "prayer_potion");
		OSRS_ITEM_TO_BAG_ITEM.put(ItemID._4DOSEPOTIONOFSARADOMIN, "saradomin_brew");
	}

	private static void reg(ItemDefinition def)
	{
		ITEMS.put(def.getId(), def);
	}

	private static void registerConsumable(String[] row)
	{
		int price = Integer.parseInt(row[2]);
		int badges = Integer.parseInt(row[3]);
		Set<StatusCondition> cures = EnumSet.noneOf(StatusCondition.class);
		TsvResource.list(row[5]).forEach(cure -> cures.add(StatusCondition.valueOf(cure)));
		reg(!row[7].isEmpty() ? ItemDefinition.boost(row[0], row[1], price, badges, StatChange.parse(row[7]))
			: new ItemDefinition(row[0], row[1], ItemDefinition.Category.CONSUMABLE, price, Integer.parseInt(row[4]), cures,
				"Y".equals(row[6]), null, row[8], badges));
	}

	/**
	 * Registers the scroll for a move. Its id is the move id prefixed with scroll_ or tome_.
	 */
	private static void scroll(String id, int price, int badges)
	{
		Move move = MoveRegistry.get(id.substring(id.indexOf('_') + 1));
		String prefix = id.startsWith("tome_") ? "Tome: " : "Scroll: ";
		String power = move.getCategory() == MoveCategory.STATUS ? move.describeEffects() : move.getPower() + " Power";
		reg(new ItemDefinition(id, prefix + move.getName(), ItemDefinition.Category.TEACHABLE_SCROLL, price, 0, Collections.emptySet(), false,
			move.getId(), "Teaches " + move.getName() + " (" + move.getType().getDisplayName() + ", " + power + ").", badges));
	}

	private static void mapBar(int itemId, BallTier tier)
	{
		BAR_TO_BALL.put(itemId, tier);
	}

	private static void mapOre(int itemId, BallTier tier)
	{
		ORE_TO_BALL.put(itemId, tier);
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

	public static List<ItemDefinition> getByCategory(ItemDefinition.Category category)
	{
		List<ItemDefinition> list = new ArrayList<>();
		for (ItemDefinition def : ITEMS.values())
		{
			if (def.getCategory() == category)
			{
				list.add(def);
			}
		}
		return list;
	}

	public static BallTier getBallForBar(int osrsItemId)
	{
		return BAR_TO_BALL.get(osrsItemId);
	}

	public static BallTier getBallForOre(int osrsItemId)
	{
		return ORE_TO_BALL.get(osrsItemId);
	}

	/**
	 * The OSRS item that gives a bag item, or -1 if none does.
	 */
	static int getOsrsItemForBagItem(String itemId)
	{
		return OSRS_ITEM_TO_BAG_ITEM.entrySet().stream().filter(entry -> entry.getValue().equals(itemId)).map(Map.Entry::getKey).findFirst().orElse(-1);
	}

	public static String getBagItemForOsrsItem(int osrsItemId)
	{
		return OSRS_ITEM_TO_BAG_ITEM.get(osrsItemId);
	}
}
