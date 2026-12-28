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

		// Held items
		ICONS.put("leather_boots", ItemID.LEATHER_BOOTS);
		ICONS.put("leather_gloves", ItemID.LEATHER_GLOVES);
		ICONS.put("leather_body", ItemID.LEATHER_ARMOUR);
		ICONS.put("blue_wizard_hat", ItemID.BLUEWIZHAT);
		ICONS.put("iron_dagger", ItemID.IRON_DAGGER);
		ICONS.put("wizards_staff", ItemID.PLAINSTAFF);
		ICONS.put("purple_sweets", ItemID.TRAIL_SWEETS);
		ICONS.put("ring_of_recoil", ItemID.RING_OF_RECOIL);
		ICONS.put("amulet_of_magic", ItemID.AMULET_OF_MAGIC);
		ICONS.put("amulet_of_strength", ItemID.AMULET_OF_STRENGTH);
		ICONS.put("amulet_of_accuracy", ItemID.AMULET_OF_ACCURACY);
		ICONS.put("rabbit_foot", ItemID.HUNTING_STRUNG_RABBIT_FOOT);
		ICONS.put("steel_kiteshield", ItemID.STEEL_KITESHIELD);
		ICONS.put("mystic_robes", ItemID.MYSTIC_ROBE_TOP);
		ICONS.put("amulet_of_defence", ItemID.AMULET_OF_DEFENCE);
		ICONS.put("holy_symbol", ItemID.BLESSEDSTAR);
		ICONS.put("boots_of_lightness", ItemID.IKOV_BOOTSOFLIGHTNESS);
		ICONS.put("spiny_helmet", ItemID.WALLBEAST_SPIKE_HELMET);
		ICONS.put("snakeskin_boots", ItemID.SNAKESKIN_BOOTS);
		ICONS.put("amulet_of_power", ItemID.AMULET_OF_POWER);
		ICONS.put("ring_of_life", ItemID.RING_OF_LIFE);
		ICONS.put("spotted_cape", ItemID.HUNTING_LIGHT_CAPE);
		ICONS.put("skills_necklace", ItemID.JEWL_NECKLACE_OF_SKILLS_6);
		ICONS.put("lucky_cutlass", ItemID.FEVER_CUTLASS_UNLUCKY_JENKINS_LUCKY_CUTLASS);
		ICONS.put("ring_of_wealth", ItemID.RING_OF_WEALTH);
		ICONS.put("climbing_boots", ItemID.DEATH_CLIMBINGBOOTS);
		ICONS.put("reinforced_goggles", ItemID.SLAYER_REINFORCED_GOGGLES);
		ICONS.put("combat_bracelet", ItemID.JEWL_BRACELET_OF_COMBAT);
		ICONS.put("dodgy_necklace", ItemID.DODGY_NECKLACE);
		ICONS.put("regen_bracelet", ItemID.JEWL_BRACELET_REGEN);
		ICONS.put("magic_secateurs", ItemID.FAIRY_ENCHANTED_SECATEURS);
		ICONS.put("binding_necklace", ItemID.MAGIC_EMERALD_NECKLACE);
		ICONS.put("granite_helm", ItemID.GRANITE_HELM);
		ICONS.put("salve_amulet", ItemID.CRYSTALSHARD_NECKLACE);
		ICONS.put("dragon_dagger", ItemID.DRAGON_DAGGER);
		ICONS.put("bruma_torch", ItemID.WINT_TORCH);
		ICONS.put("darklight", ItemID.DARKLIGHT);
		ICONS.put("keris", ItemID.CONTACT_KERIS);
		ICONS.put("abyssal_bracelet", ItemID.JEWL_RUNERUNNING_BRACELET_5);
		ICONS.put("mirror_shield", ItemID.SLAYER_MIRROR_SHIELD);
		ICONS.put("amulet_of_glory", ItemID.AMULET_OF_GLORY);
		ICONS.put("black_mask", ItemID.HARMLESS_BLACK_MASK);
		ICONS.put("rune_defender", ItemID.RUNE_PARRYINGDAGGER);
		ICONS.put("mystic_boots", ItemID.MYSTIC_BOOTS);
		ICONS.put("berserker_necklace", ItemID.JEWL_BESERKER_NECKLACE);
		ICONS.put("proselyte_sallet", ItemID.BASIC_TK_RANK2_HELM);
		ICONS.put("phoenix_necklace", ItemID.JEWL_NECKLACE_OF_PHOENIX);
		ICONS.put("ice_gloves", ItemID.ICE_GLOVES);
		ICONS.put("barrelchest_anchor", ItemID.BRAIN_ANCHOR);
		ICONS.put("ancient_staff", ItemID.STAFF_OF_ZAROS);
		ICONS.put("helm_of_neitiznot", ItemID.FRIS_KINGLY_HELM);
		ICONS.put("bronze_scimitar", ItemID.BRONZE_SCIMITAR);
		ICONS.put("air_tiara", ItemID.TIARA_AIR);
		ICONS.put("water_tiara", ItemID.TIARA_WATER);
		ICONS.put("earth_tiara", ItemID.TIARA_EARTH);
		ICONS.put("fire_tiara", ItemID.TIARA_FIRE);
		ICONS.put("nature_tiara", ItemID.TIARA_NATURE);
		ICONS.put("mind_tiara", ItemID.TIARA_MIND);
		ICONS.put("chaos_tiara", ItemID.TIARA_CHAOS);
		ICONS.put("death_tiara", ItemID.TIARA_DEATH);
		ICONS.put("blood_tiara", ItemID.TIARA_BLOOD);
		ICONS.put("rock_shell_helm", ItemID.DAGGANOTH_MELEE_HELM);
		ICONS.put("insulated_boots", ItemID.SLAYER_BOOTS);
		ICONS.put("yak_hide_armour", ItemID.YAK_HIDE_ARMOUR_BODY);
		ICONS.put("granite_shield", ItemID.GRANITE_SHIELD);
		ICONS.put("anti_dragon_shield", ItemID.ANTIDRAGONBREATHSHIELD);
		ICONS.put("facemask", ItemID.SLAYER_FACEMASK);
		ICONS.put("earmuffs", ItemID.SLAYER_EARMUFFS);
		ICONS.put("book_of_balance", ItemID.GUTHIXBOOK_COMPLETE);
		ICONS.put("ghostspeak_amulet", ItemID.AMULET_OF_GHOSTSPEAK);
		ICONS.put("garlic", ItemID.GARLIC);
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
		ICONS.put("amulet_of_torture", ItemID.ZENYTE_AMULET_ENCHANTED);
		ICONS.put("tormented_bracelet", ItemID.ZENYTE_BRACELET_ENCHANTED);
		ICONS.put("necklace_of_anguish", ItemID.ZENYTE_NECKLACE_ENCHANTED);
		ICONS.put("amulet_of_rancour", ItemID.AMULET_OF_RANCOUR);
		ICONS.put("ultor_ring", ItemID.ULTOR_RING);
		ICONS.put("magus_ring", ItemID.MAGUS_RING);
		ICONS.put("bellator_ring", ItemID.BELLATOR_RING);
		ICONS.put("venator_ring", ItemID.VENATOR_RING);
		ICONS.put("lightbearer", ItemID.LIGHTBEARER);
		ICONS.put("dharoks_greataxe", ItemID.BARROWS_DHAROK_WEAPON);
		ICONS.put("veracs_flail", ItemID.BARROWS_VERAC_WEAPON);
		ICONS.put("guthans_warspear", ItemID.BARROWS_GUTHAN_WEAPON);
		ICONS.put("torags_hammers", ItemID.BARROWS_TORAG_WEAPON);
		ICONS.put("karils_crossbow", ItemID.BARROWS_KARIL_WEAPON);
		ICONS.put("ahrims_staff", ItemID.BARROWS_AHRIM_WEAPON);
		ICONS.put("dragon_claws", ItemID.DRAGON_CLAWS);
		ICONS.put("dragon_warhammer", ItemID.DRAGON_WARHAMMER);
		ICONS.put("scythe_of_vitur", ItemID.SCYTHE_OF_VITUR);
		ICONS.put("soulreaper_axe", ItemID.SOULREAPER);
		ICONS.put("nightmare_staff", ItemID.NIGHTMARE_STAFF);
		ICONS.put("dark_bow", ItemID.DARKBOW);
		ICONS.put("tumekens_shadow", ItemID.TUMEKENS_SHADOW);
		ICONS.put("graceful_cape", ItemID.GRACEFUL_CAPE);
		ICONS.put("zaryte_crossbow", ItemID.ZARYTE_XBOW);
		ICONS.put("elysian_spirit_shield", ItemID.ELYSIAN);
		ICONS.put("justiciar_chestguard", ItemID.JUSTICIAR_CHESTGUARD);
		ICONS.put("neitiznot_faceguard", ItemID.NEITIZNOT_FACEGUARD);
		ICONS.put("crystal_shield", ItemID.CRYSTAL_SHIELD);
		ICONS.put("imbued_heart", ItemID.IMBUED_HEART);
		ICONS.put("primordial_boots", ItemID.PRIMORDIAL_BOOTS);
		ICONS.put("eternal_boots", ItemID.ETERNAL_BOOTS);
		ICONS.put("ferocious_gloves", ItemID.FEROCIOUS_GLOVES);
		ICONS.put("amulet_of_avarice", ItemID.WILD_CAVE_AMULET);
		ICONS.put("ring_of_endurance", ItemID.RING_OF_ENDURANCE);
		ICONS.put("infinity_boots", ItemID.MAGICTRAINING_INFINITYBOOTS);
		ICONS.put("avas_assembler", ItemID.AVAS_ASSEMBLER);
		ICONS.put("staff_of_the_dead", ItemID.SOTD);
		ICONS.put("cape_of_skulls", ItemID.CAPE_OF_SKULLS);
		ICONS.put("ring_of_the_gods", ItemID.ROTG);
		ICONS.put("holy_book", ItemID.SARADOMINBOOK_COMPLETE);
		ICONS.put("dragon_hunter_lance", ItemID.DRAGONHUNTER_LANCE);
		ICONS.put("arclight", ItemID.ARCLIGHT);
		ICONS.put("dragon_scimitar", ItemID.DRAGON_SCIMITAR);
		ICONS.put("armadyl_crossbow", ItemID.ACB);
		ICONS.put("trident_of_the_seas", ItemID.TOTS);
		ICONS.put("granite_ring", ItemID.GRANITE_RING);
		ICONS.put("infernal_cape", ItemID.INFERNAL_CAPE);
		ICONS.put("toxic_blowpipe", ItemID.TOXIC_BLOWPIPE);
		ICONS.put("occult_necklace", ItemID.OCCULT_NECKLACE);
		ICONS.put("zamorakian_hasta", ItemID.ZAMORAK_HASTA);
		ICONS.put("abyssal_whip", ItemID.ABYSSAL_WHIP);
		ICONS.put("amulet_of_the_damned", ItemID.DAMNED_AMULET);
		ICONS.put("sanguinesti_staff", ItemID.SANGUINESTI_STAFF);
		ICONS.put("osmumtens_fang", ItemID.OSMUMTENS_FANG);
		ICONS.put("bow_of_faerdhinen", ItemID.BOW_OF_FAERDHINEN);
		ICONS.put("blue_moon_spear", ItemID.FROSTMOON_SPEAR);
		ICONS.put("earth_tome", ItemID.TOME_OF_EARTH);
		ICONS.put("fire_tome", ItemID.TOME_OF_FIRE);
		ICONS.put("noxious_halberd", ItemID.NOXIOUS_HALBERD);
		ICONS.put("eldritch_orb", ItemID.ELDRITCH_ORB);
		ICONS.put("voidwaker", ItemID.VOIDWAKER);
		ICONS.put("skull_sceptre", ItemID.SOS_SKULL_SCEPTRE);
		ICONS.put("bloodbark_helm", ItemID.BLOODBARK_HELM);
		ICONS.put("dragon_defender", ItemID.DRAGON_PARRYINGDAGGER);
		ICONS.put("ancestral_hat", ItemID.ANCESTRAL_HAT);
		ICONS.put("oziachs_platebody", ItemID.RUNE_PLATEBODY);
		ICONS.put("blue_partyhat", ItemID.BLUE_PARTYHAT);
		ICONS.put("grim_reaper_hood", ItemID.HW07_GRIM_HOOD);
		ICONS.put("slayer_helm", ItemID.SLAYER_HELM);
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
