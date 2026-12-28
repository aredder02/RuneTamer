package com.runetamer.data;

import com.runetamer.model.ItemDefinition;
import com.runetamer.model.Loot;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.ItemID;

/**
 * The OSRS items whose pictures belong to the items of RuneTamer.
 */
public final class ItemIcons
{
	private static final Map<String, Integer> ICONS = new HashMap<>();

	static
	{
		ICONS.put(Loot.COINS, ItemID.COINS);
		ICONS.put("gilded_shard", ItemID.PRIF_CRYSTAL_SHARD);
		ICONS.put(ItemRegistry.UNLOCK_SCROLL, ItemID.RAIDS_PRAYERSCROLL);

		ICONS.put("elite_relic", ItemID.HEMENSTER_FISHING_TROPHY);
		ICONS.put("overload", ItemID.NZONE4DOSEOVERLOADPOTION);
		ICONS.put("beer_of_wisdom", ItemID.WIZARDS_MIND_BOMB);
		ICONS.put("sanfew_serum", ItemID.SANFEW_SALVE_4_DOSE);
		ICONS.putAll(HeldItemRegistry.getIcons());
	}

	private ItemIcons()
	{
	}

	/**
	 * The OSRS item id for an item, or -1 if there is none.
	 */
	public static int getItemId(String id)
	{
		ItemDefinition item = ItemRegistry.get(id);
		if (item != null && item.getTeachesMoveId() != null)
		{
			return ItemID.CLUELESS_SCROLL;
		}
		Integer icon = ICONS.get(id);
		return icon != null ? icon : ItemRegistry.getOsrsItemForBagItem(id);
	}
}
