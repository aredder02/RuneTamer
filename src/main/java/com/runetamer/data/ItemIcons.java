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

		ICONS.put("ring_of_recoil", ItemID.RING_OF_RECOIL);
		ICONS.put("amulet_of_magic", ItemID.AMULET_OF_MAGIC);
		ICONS.put("amulet_of_strength", ItemID.AMULET_OF_STRENGTH);
		ICONS.put("steel_kiteshield", ItemID.STEEL_KITESHIELD);
		ICONS.put("mystic_robes", ItemID.MYSTIC_ROBE_TOP);
		ICONS.put("snakeskin_boots", ItemID.SNAKESKIN_BOOTS);
		ICONS.put("amulet_of_power", ItemID.AMULET_OF_POWER);
		ICONS.put("ring_of_wealth", ItemID.RING_OF_WEALTH);
		ICONS.put("regen_bracelet", ItemID.JEWL_BRACELET_REGEN);
		ICONS.put("phoenix_necklace", ItemID.JEWL_NECKLACE_OF_PHOENIX);

		ICONS.put("berserker_ring", ItemID.BERZERKER_RING);
		ICONS.put("seers_ring", ItemID.SEER_RING);
		ICONS.put("amulet_of_fury", ItemID.ENCHANTED_ONYX_AMULET);
		ICONS.put("dragonfire_shield", ItemID.DRAGONFIRE_SHIELD);
		ICONS.put("spirit_shield", ItemID.SPIRIT_SHIELD);
		ICONS.put("pegasian_boots", ItemID.PEGASIAN_BOOTS);
		ICONS.put("blood_fury", ItemID.BLOOD_AMULET);
		ICONS.put("ring_of_suffering", ItemID.ZENYTE_RING_ENCHANTED);
		ICONS.put("serpentine_helm", ItemID.SERPENTINE_HELM);
		ICONS.put("antique_lamp", ItemID.MACRO_GENILAMP);
		ICONS.put("hydra_heart", ItemID.HYDRA_HEART);

		ICONS.put("dragon_scimitar", ItemID.DRAGON_SCIMITAR);
		ICONS.put("abyssal_whip", ItemID.ABYSSAL_WHIP);
		ICONS.put("armadyl_crossbow", ItemID.ACB);
		ICONS.put("trident_of_the_seas", ItemID.TOTS);
		ICONS.put("granite_ring", ItemID.GRANITE_RING);
		ICONS.put("infernal_cape", ItemID.INFERNAL_CAPE);
		ICONS.put("toxic_blowpipe", ItemID.TOXIC_BLOWPIPE);
		ICONS.put("occult_necklace", ItemID.OCCULT_NECKLACE);
		ICONS.put("zamorakian_hasta", ItemID.ZAMORAK_HASTA);
		ICONS.put("amulet_of_the_damned", ItemID.DAMNED_AMULET);
		ICONS.put("sanguinesti_staff", ItemID.SANGUINESTI_STAFF);

		ICONS.put("dragon_defender", ItemID.DRAGON_PARRYINGDAGGER);
		ICONS.put("ancestral_hat", ItemID.ANCESTRAL_HAT);
		ICONS.put("oziachs_platebody", ItemID.RUNE_PLATEBODY);
		ICONS.put("blue_partyhat", ItemID.BLUE_PARTYHAT);
		ICONS.put("grim_reaper_hood", ItemID.HW07_GRIM_HOOD);
		ICONS.put("slayer_helm", ItemID.SLAYER_HELM);
		ICONS.put("sanfew_serum", ItemID.SANFEW_SALVE_4_DOSE);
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
