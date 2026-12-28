package com.runetamer.data;

import com.runetamer.model.ItemDefinition;
import com.runetamer.model.Loot;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.ItemID;

/**
 * The OSRS items whose pictures belong to the things that battles drop.
 */
public final class ItemIcons
{
	private static final Map<String, Integer> ICONS = new HashMap<>();

	static
	{
		ICONS.put(Loot.COINS, ItemID.COINS);
		ICONS.put("gilded_shard", ItemID.PRIF_CRYSTAL_SHARD);
		ICONS.put(ItemRegistry.UNLOCK_SCROLL, ItemID.RAIDS_PRAYERSCROLL);

		ICONS.put("sanfew_serum", ItemID.SANFEW_SALVE_4_DOSE);
		ICONS.putAll(HeldItemRegistry.getIcons());
	}

	private ItemIcons()
	{
	}

	/**
	 * The OSRS item id for a dropped item, or -1 if there is none.
	 */
	public static int getItemId(String id)
	{
		ItemDefinition item = ItemRegistry.get(id);
		return item != null && item.getTeachesMoveId() != null ? ItemID.CLUELESS_SCROLL : ICONS.getOrDefault(id, -1);
	}
}
