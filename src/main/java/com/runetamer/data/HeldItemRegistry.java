package com.runetamer.data;

import static com.runetamer.model.HeldEffect.*;

import com.runetamer.model.HeldEffect;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.RuneType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.runelite.api.gameval.ItemID;

/**
 * All held items, with the OSRS items whose pictures they have.
 */
public final class HeldItemRegistry
{
	private static final Map<String, ItemDefinition> ITEMS = new LinkedHashMap<>();
	private static final Map<String, Integer> ICONS = new LinkedHashMap<>();
	private static final List<ItemDefinition> ELITE_ITEMS = new ArrayList<>();
	private static final Map<RuneType, List<ItemDefinition>> TYPE_ITEMS = new EnumMap<>(RuneType.class);

	static
	{
		// Sold in shops: id, name, picture, price, badges, and pairs of effects and their strength
		shop("leather_boots", "Leather Boots", ItemID.LEATHER_BOOTS, 400, 0, SPEED, 5);
		shop("leather_gloves", "Leather Gloves", ItemID.LEATHER_GLOVES, 400, 0, ACCURACY, 30);
		shop("leather_body", "Leather Body", ItemID.LEATHER_ARMOUR, 400, 0, DEFENCE, 5);
		shop("blue_wizard_hat", "Blue Wizard Hat", ItemID.BLUEWIZHAT, 400, 0, MAGIC_DEFENCE, 5);
		shop("iron_dagger", "Iron Dagger", ItemID.IRON_DAGGER, 450, 0, PHYSICAL_POWER, 8);
		shop("wizards_staff", "Staff", ItemID.PLAINSTAFF, 450, 0, MAGIC_POWER, 8);
		shop("purple_sweets", "Purple Sweets", ItemID.TRAIL_SWEETS, 500, 0, EMERGENCY_HEAL, 30);
		shop("ring_of_recoil", "Ring of Recoil", ItemID.RING_OF_RECOIL, 700, 1, RECOIL, 10);
		shop("amulet_of_magic", "Amulet of Magic", ItemID.AMULET_OF_MAGIC, 800, 1, MAGIC_POWER, 12);
		shop("amulet_of_strength", "Amulet of Strength", ItemID.AMULET_OF_STRENGTH, 800, 1, PHYSICAL_POWER, 12);
		shop("amulet_of_accuracy", "Amulet of Accuracy", ItemID.AMULET_OF_ACCURACY, 750, 1, ACCURACY, 60, ALL_POWER, 5);
		shop("rabbit_foot", "Strung Rabbit Foot", ItemID.HUNTING_STRUNG_RABBIT_FOOT, 800, 1, CRIT, 9);
		shop("steel_kiteshield", "Steel Kiteshield", ItemID.STEEL_KITESHIELD, 900, 2, DEFENCE, 13);
		shop("mystic_robes", "Mystic Robes", ItemID.MYSTIC_ROBE_TOP, 900, 2, MAGIC_DEFENCE, 13);
		shop("amulet_of_defence", "Amulet of Defence", ItemID.AMULET_OF_DEFENCE, 900, 2, DEFENCE, 8, MAGIC_DEFENCE, 8);
		shop("holy_symbol", "Holy Symbol", ItemID.BLESSEDSTAR, 900, 2, CURE_ONCE, 1);
		shop("boots_of_lightness", "Boots of Lightness", ItemID.IKOV_BOOTSOFLIGHTNESS, 900, 2, FIELD_GUARD, 1, SPEED, 5);
		shop("spiny_helmet", "Spiny Helmet", ItemID.WALLBEAST_SPIKE_HELMET, 950, 2, RECOIL, 10, DEFENCE, 5);
		shop("snakeskin_boots", "Snakeskin Boots", ItemID.SNAKESKIN_BOOTS, 950, 3, SPEED, 10);
		shop("amulet_of_power", "Amulet of Power", ItemID.AMULET_OF_POWER, 1000, 3, ALL_POWER, 13);
		shop("ring_of_life", "Ring of Life", ItemID.RING_OF_LIFE, 1100, 3, EMERGENCY_HEAL, 40);
		shop("spotted_cape", "Spotted Cape", ItemID.HUNTING_LIGHT_CAPE, 1200, 3, CATCH_BONUS, 25);
		shop("skills_necklace", "Skills Necklace", ItemID.JEWL_NECKLACE_OF_SKILLS_6, 1500, 3, XP_GAIN, 25);
		shop("lucky_cutlass", "Lucky Cutlass", ItemID.FEVER_CUTLASS_UNLUCKY_JENKINS_LUCKY_CUTLASS, 1500, 3, COIN_GAIN, 50);
		shop("ring_of_wealth", "Ring of Wealth", ItemID.RING_OF_WEALTH, 1200, 4, CRIT, 4);
		shop("climbing_boots", "Climbing Boots", ItemID.DEATH_CLIMBINGBOOTS, 1200, 4, QUICK, 20);
		shop("reinforced_goggles", "Reinforced Goggles", ItemID.SLAYER_REINFORCED_GOGGLES, 1200, 4, STAT_GUARD, 1);
		shop("combat_bracelet", "Combat Bracelet", ItemID.JEWL_BRACELET_OF_COMBAT, 2000, 4, EV_GAIN, 2);
		shop("dodgy_necklace", "Dodgy Necklace", ItemID.DODGY_NECKLACE, 1400, 5, EVASION, 8);
		shop("regen_bracelet", "Regen Bracelet", ItemID.JEWL_BRACELET_REGEN, 1600, 5, REGEN, 6);
		shop("magic_secateurs", "Magic Secateurs", ItemID.FAIRY_ENCHANTED_SECATEURS, 1500, 5, DRAIN_POWER, 60);
		shop("binding_necklace", "Binding Necklace", ItemID.MAGIC_EMERALD_NECKLACE, 1500, 5, FIELD_DURATION, 3);
		shop("granite_helm", "Granite Helm", ItemID.GRANITE_HELM, 1500, 5, RECOIL_GUARD, 1, DEFENCE, 5);
		shop("salve_amulet", "Salve Amulet", ItemID.CRYSTALSHARD_NECKLACE, 1500, 5, "The undead", FAMILY_POWER, 16);
		shop("dragon_dagger", "Dragon Dagger", ItemID.DRAGON_DAGGER, 1600, 6, POISON_HIT, 25);
		shop("bruma_torch", "Bruma Torch", ItemID.WINT_TORCH, 1600, 6, BURN_HIT, 25);
		shop("darklight", "Darklight", ItemID.DARKLIGHT, 1500, 6, "Demons", FAMILY_POWER, 16);
		shop("keris", "Keris", ItemID.CONTACT_KERIS, 1500, 6, "Shellbacks and insects", FAMILY_POWER, 16);
		shop("abyssal_bracelet", "Abyssal Bracelet", ItemID.JEWL_RUNERUNNING_BRACELET_5, 1700, 6, QUICK_CHARGE, 1);
		shop("mirror_shield", "Mirror Shield", ItemID.SLAYER_MIRROR_SHIELD, 1800, 6, STRONG_GUARD, 14);
		shop("amulet_of_glory", "Amulet of Glory", ItemID.AMULET_OF_GLORY, 1800, 6, ALL_POWER, 12, CRIT, 10);
		shop("black_mask", "Black Mask", ItemID.HARMLESS_BLACK_MASK, 2000, 7, STRONG_POWER, 16);
		shop("rune_defender", "Rune Defender", ItemID.RUNE_PARRYINGDAGGER, 1800, 7, PHYSICAL_POWER, 12, DEFENCE, 7);
		shop("mystic_boots", "Mystic Boots", ItemID.MYSTIC_BOOTS, 1800, 7, MAGIC_POWER, 12, MAGIC_DEFENCE, 7);
		shop("berserker_necklace", "Berserker Necklace", ItemID.JEWL_BESERKER_NECKLACE, 1800, 7, LOW_HP_POWER, 17);
		shop("proselyte_sallet", "Proselyte Sallet", ItemID.BASIC_TK_RANK2_HELM, 1700, 7, FULL_HP_GUARD, 16);
		shop("phoenix_necklace", "Phoenix Necklace", ItemID.JEWL_NECKLACE_OF_PHOENIX, 2400, 8, ENDURE, 1);
		shop("ice_gloves", "Ice Gloves", ItemID.ICE_GLOVES, 1900, 8, FREEZE_HIT, 8);
		shop("barrelchest_anchor", "Barrelchest Anchor", ItemID.BRAIN_ANCHOR, 1900, 8, STUN_HIT, 15);
		shop("ancient_staff", "Ancient Staff", ItemID.STAFF_OF_ZAROS, 1900, 8, STATUS_EXPLOIT, 16);
		shop("helm_of_neitiznot", "Helm of Neitiznot", ItemID.FRIS_KINGLY_HELM, 2100, 9, DEFENCE, 11, MAGIC_DEFENCE, 11);

		// The lesser items for one type
		shopType("bronze_scimitar", "Bronze Scimitar", ItemID.BRONZE_SCIMITAR, 600, 1, RuneType.NORMAL, TYPE_POWER, 14);
		shopType("air_tiara", "Air Tiara", ItemID.TIARA_AIR, 600, 1, RuneType.AIR, TYPE_POWER, 14);
		shopType("water_tiara", "Water Tiara", ItemID.TIARA_WATER, 600, 1, RuneType.WATER, TYPE_POWER, 14);
		shopType("earth_tiara", "Earth Tiara", ItemID.TIARA_EARTH, 600, 1, RuneType.EARTH, TYPE_POWER, 14);
		shopType("fire_tiara", "Fire Tiara", ItemID.TIARA_FIRE, 600, 1, RuneType.FIRE, TYPE_POWER, 14);
		shopType("nature_tiara", "Nature Tiara", ItemID.TIARA_NATURE, 600, 1, RuneType.NATURE, TYPE_POWER, 14);
		shopType("mind_tiara", "Mind Tiara", ItemID.TIARA_MIND, 600, 1, RuneType.MIND, TYPE_POWER, 14);
		shopType("chaos_tiara", "Chaos Tiara", ItemID.TIARA_CHAOS, 600, 1, RuneType.CHAOS, TYPE_POWER, 14);
		shopType("death_tiara", "Death Tiara", ItemID.TIARA_DEATH, 600, 1, RuneType.DEATH, TYPE_POWER, 14);
		shopType("blood_tiara", "Blood Tiara", ItemID.TIARA_BLOOD, 600, 1, RuneType.BLOOD, TYPE_POWER, 14);
		shopType("rock_shell_helm", "Rock-shell Helm", ItemID.DAGGANOTH_MELEE_HELM, 900, 2, RuneType.NORMAL, TYPE_GUARD, 18);
		shopType("insulated_boots", "Insulated Boots", ItemID.SLAYER_BOOTS, 900, 2, RuneType.AIR, TYPE_GUARD, 18);
		shopType("yak_hide_armour", "Yak-hide Armour", ItemID.YAK_HIDE_ARMOUR_BODY, 900, 2, RuneType.WATER, TYPE_GUARD, 18);
		shopType("granite_shield", "Granite Shield", ItemID.GRANITE_SHIELD, 900, 2, RuneType.EARTH, TYPE_GUARD, 18);
		shopType("anti_dragon_shield", "Anti-dragon Shield", ItemID.ANTIDRAGONBREATHSHIELD, 900, 2, RuneType.FIRE, TYPE_GUARD, 18);
		shopType("facemask", "Facemask", ItemID.SLAYER_FACEMASK, 900, 2, RuneType.NATURE, TYPE_GUARD, 18);
		shopType("earmuffs", "Earmuffs", ItemID.SLAYER_EARMUFFS, 900, 2, RuneType.MIND, TYPE_GUARD, 18);
		shopType("book_of_balance", "Book of Balance", ItemID.GUTHIXBOOK_COMPLETE, 900, 2, RuneType.CHAOS, TYPE_GUARD, 18);
		shopType("ghostspeak_amulet", "Ghostspeak Amulet", ItemID.AMULET_OF_GHOSTSPEAK, 900, 2, RuneType.DEATH, TYPE_GUARD, 18);
		shopType("garlic", "Garlic", ItemID.GARLIC, 900, 2, RuneType.BLOOD, TYPE_GUARD, 18);

		// Dropped by any elite
		elite("berserker_ring", "Berserker Ring", ItemID.BERZERKER_RING, PHYSICAL_POWER, 17);
		elite("seers_ring", "Seers Ring", ItemID.SEER_RING, MAGIC_POWER, 17);
		elite("amulet_of_fury", "Amulet of Fury", ItemID.ENCHANTED_ONYX_AMULET, ALL_POWER, 15);
		elite("dragonfire_shield", "Dragonfire Shield", ItemID.DRAGONFIRE_SHIELD, DEFENCE, 20);
		elite("spirit_shield", "Spirit Shield", ItemID.SPIRIT_SHIELD, MAGIC_DEFENCE, 20);
		elite("pegasian_boots", "Pegasian Boots", ItemID.PEGASIAN_BOOTS, SPEED, 20);
		elite("blood_fury", "Amulet of Blood Fury", ItemID.BLOOD_AMULET, LIFESTEAL, 17);
		elite("ring_of_suffering", "Ring of Suffering", ItemID.ZENYTE_RING_ENCHANTED, RECOIL, 18);
		elite("serpentine_helm", "Serpentine Helm", ItemID.SERPENTINE_HELM, STATUS_GUARD, 1);
		elite("antique_lamp", "Antique Lamp", ItemID.MACRO_GENILAMP, SHARED_XP, 50);
		elite("hydra_heart", "Hydra Heart", ItemID.HYDRA_HEART, REGEN, 10);
		elite("amulet_of_torture", "Amulet of Torture", ItemID.ZENYTE_AMULET_ENCHANTED, PHYSICAL_POWER, 14, ACCURACY, 50);
		elite("tormented_bracelet", "Tormented Bracelet", ItemID.ZENYTE_BRACELET_ENCHANTED, MAGIC_POWER, 14, ACCURACY, 50);
		elite("necklace_of_anguish", "Necklace of Anguish", ItemID.ZENYTE_NECKLACE_ENCHANTED, ALL_POWER, 11, CRIT, 8);
		elite("amulet_of_rancour", "Amulet of Rancour", ItemID.AMULET_OF_RANCOUR, PHYSICAL_POWER, 13, LIFESTEAL, 8);
		elite("ultor_ring", "Ultor Ring", ItemID.ULTOR_RING, PHYSICAL_POWER, 13, CRIT, 8);
		elite("magus_ring", "Magus Ring", ItemID.MAGUS_RING, MAGIC_POWER, 13, CRIT, 8);
		elite("bellator_ring", "Bellator Ring", ItemID.BELLATOR_RING, STRONG_POWER, 20);
		elite("venator_ring", "Venator Ring", ItemID.VENATOR_RING, SPEED, 13, CRIT, 8);
		elite("lightbearer", "Lightbearer", ItemID.LIGHTBEARER, QUICK_CHARGE, 1, PP_SAVE, 30, ALL_POWER, 5);
		elite("dharoks_greataxe", "Dharok's Greataxe", ItemID.BARROWS_DHAROK_WEAPON, LOW_HP_POWER, 20);
		elite("veracs_flail", "Verac's Flail", ItemID.BARROWS_VERAC_WEAPON, PIERCE, 1, ALL_POWER, 10);
		elite("guthans_warspear", "Guthan's Warspear", ItemID.BARROWS_GUTHAN_WEAPON, LIFESTEAL, 12, DEFENCE, 8);
		elite("torags_hammers", "Torag's Hammers", ItemID.BARROWS_TORAG_WEAPON, SLOW_HIT, 40, PHYSICAL_POWER, 10);
		elite("karils_crossbow", "Karil's Crossbow", ItemID.BARROWS_KARIL_WEAPON, SPEED, 10, PHYSICAL_POWER, 10);
		elite("ahrims_staff", "Ahrim's Staff", ItemID.BARROWS_AHRIM_WEAPON, WEAKEN_HIT, 25, MAGIC_POWER, 10);
		elite("dragon_claws", "Dragon Claws", ItemID.DRAGON_CLAWS, MOMENTUM, 5);
		elite("dragon_warhammer", "Dragon Warhammer", ItemID.DRAGON_WARHAMMER, BREAK_HIT, 30);
		elite("scythe_of_vitur", "Scythe of Vitur", ItemID.SCYTHE_OF_VITUR, ALL_POWER, 20, STRAIN, 4);
		elite("soulreaper_axe", "Soulreaper Axe", ItemID.SOULREAPER, PHYSICAL_POWER, 20, STRAIN, 3);
		elite("nightmare_staff", "Nightmare Staff", ItemID.NIGHTMARE_STAFF, MAGIC_POWER, 20, STRAIN, 3);
		elite("dark_bow", "Dark Bow", ItemID.DARKBOW, PHYSICAL_POWER, 20, CRIT, 6, MOVE_LOCK, 1);
		elite("tumekens_shadow", "Tumeken's Shadow", ItemID.TUMEKENS_SHADOW, MAGIC_POWER, 20, ACCURACY, 100, MOVE_LOCK, 1);
		elite("graceful_cape", "Graceful Cape", ItemID.GRACEFUL_CAPE, SPEED, 20, EVASION, 10, MOVE_LOCK, 1);
		elite("zaryte_crossbow", "Zaryte Crossbow", ItemID.ZARYTE_XBOW, CRIT, 6, CRIT_DAMAGE, 20);
		elite("elysian_spirit_shield", "Elysian Spirit Shield", ItemID.ELYSIAN, DEFENCE, 16, MAGIC_DEFENCE, 16);
		elite("justiciar_chestguard", "Justiciar Chestguard", ItemID.JUSTICIAR_CHESTGUARD, STRONG_GUARD, 20);
		elite("neitiznot_faceguard", "Neitiznot Faceguard", ItemID.NEITIZNOT_FACEGUARD, FULL_HP_GUARD, 20);
		elite("crystal_shield", "Crystal Shield", ItemID.CRYSTAL_SHIELD, CRIT_GUARD, 1, DEFENCE, 12);
		elite("imbued_heart", "Imbued Heart", ItemID.IMBUED_HEART, MAGIC_POWER, 12, MAGIC_DEFENCE, 12);
		elite("primordial_boots", "Primordial Boots", ItemID.PRIMORDIAL_BOOTS, PHYSICAL_POWER, 10, SPEED, 10);
		elite("eternal_boots", "Eternal Boots", ItemID.ETERNAL_BOOTS, MAGIC_POWER, 10, SPEED, 10);
		elite("ferocious_gloves", "Ferocious Gloves", ItemID.FEROCIOUS_GLOVES, VENGEFUL, 20);
		elite("amulet_of_avarice", "Amulet of Avarice", ItemID.WILD_CAVE_AMULET, COIN_GAIN, 100, ALL_POWER, 7);
		elite("ring_of_endurance", "Ring of Endurance", ItemID.RING_OF_ENDURANCE, REGEN, 6, PP_SAVE, 40);
		elite("infinity_boots", "Infinity Boots", ItemID.MAGICTRAINING_INFINITYBOOTS, QUICK, 20, MAGIC_POWER, 10);
		elite("avas_assembler", "Ava's Assembler", ItemID.AVAS_ASSEMBLER, ACCURACY, 100, SPEED, 10);
		elite("staff_of_the_dead", "Staff of the Dead", ItemID.SOTD, MAGIC_POWER, 10, RECOIL, 10);
		elite("cape_of_skulls", "Cape of Skulls", ItemID.CAPE_OF_SKULLS, STATUS_FURY, 20);
		elite("ring_of_the_gods", "Ring of the Gods", ItemID.ROTG, REGEN, 6, MAGIC_DEFENCE, 10);
		elite("holy_book", "Holy Book", ItemID.SARADOMINBOOK_COMPLETE, CURE_ONCE, 1, EMERGENCY_HEAL, 35);
		elite("dragon_hunter_lance", "Dragon Hunter Lance", ItemID.DRAGONHUNTER_LANCE, "Dragons", FAMILY_POWER, 20);
		elite("arclight", "Arclight", ItemID.ARCLIGHT, "Demons", FAMILY_POWER, 20);

		// Dropped by elites of one type. The first of a type is the one that leaders use.
		eliteType("dragon_scimitar", "Dragon Scimitar", ItemID.DRAGON_SCIMITAR, RuneType.NORMAL, TYPE_POWER, 20);
		eliteType("armadyl_crossbow", "Armadyl Crossbow", ItemID.ACB, RuneType.AIR, TYPE_POWER, 20);
		eliteType("trident_of_the_seas", "Trident of the Seas", ItemID.TOTS, RuneType.WATER, TYPE_POWER, 20);
		eliteType("granite_ring", "Granite Ring", ItemID.GRANITE_RING, RuneType.EARTH, TYPE_POWER, 20);
		eliteType("infernal_cape", "Infernal Cape", ItemID.INFERNAL_CAPE, RuneType.FIRE, TYPE_POWER, 20);
		eliteType("toxic_blowpipe", "Toxic Blowpipe", ItemID.TOXIC_BLOWPIPE, RuneType.NATURE, TYPE_POWER, 20);
		eliteType("occult_necklace", "Occult Necklace", ItemID.OCCULT_NECKLACE, RuneType.MIND, TYPE_POWER, 20);
		eliteType("zamorakian_hasta", "Zamorakian Hasta", ItemID.ZAMORAK_HASTA, RuneType.CHAOS, TYPE_POWER, 20);
		eliteType("abyssal_whip", "Abyssal Whip", ItemID.ABYSSAL_WHIP, RuneType.CHAOS, TYPE_POWER, 20);
		eliteType("amulet_of_the_damned", "Amulet of the Damned", ItemID.DAMNED_AMULET, RuneType.DEATH, TYPE_POWER, 20);
		eliteType("sanguinesti_staff", "Sanguinesti Staff", ItemID.SANGUINESTI_STAFF, RuneType.BLOOD, TYPE_POWER, 20);
		eliteType("osmumtens_fang", "Osmumten's Fang", ItemID.OSMUMTENS_FANG, RuneType.NORMAL, TYPE_POWER, 17, ACCURACY, 60);
		eliteType("bow_of_faerdhinen", "Bow of Faerdhinen", ItemID.BOW_OF_FAERDHINEN, RuneType.AIR, TYPE_POWER, 17, SPEED, 7);
		eliteType("blue_moon_spear", "Blue Moon Spear", ItemID.FROSTMOON_SPEAR, RuneType.WATER, TYPE_POWER, 17, FREEZE_HIT, 5);
		eliteType("earth_tome", "Tome of Earth", ItemID.TOME_OF_EARTH, RuneType.EARTH, TYPE_POWER, 17, DEFENCE, 7);
		eliteType("fire_tome", "Tome of Fire", ItemID.TOME_OF_FIRE, RuneType.FIRE, TYPE_POWER, 17, BURN_HIT, 10);
		eliteType("noxious_halberd", "Noxious Halberd", ItemID.NOXIOUS_HALBERD, RuneType.NATURE, TYPE_POWER, 17, POISON_HIT, 15);
		eliteType("eldritch_orb", "Eldritch Orb", ItemID.ELDRITCH_ORB, RuneType.MIND, TYPE_POWER, 17, PP_SAVE, 30);
		eliteType("voidwaker", "Voidwaker", ItemID.VOIDWAKER, RuneType.CHAOS, TYPE_POWER, 17, CRIT, 9);
		eliteType("skull_sceptre", "Skull Sceptre", ItemID.SOS_SKULL_SCEPTRE, RuneType.DEATH, TYPE_POWER, 17, WEAKEN_HIT, 10);
		eliteType("bloodbark_helm", "Bloodbark Helm", ItemID.BLOODBARK_HELM, RuneType.BLOOD, TYPE_POWER, 17, LIFESTEAL, 8);

		// Only from the Grandmasters, their champion and Slayer masters
		shop("dragon_defender", "Dragon Defender", ItemID.DRAGON_PARRYINGDAGGER, 0, 0, PHYSICAL_POWER, 20, DEFENCE, 10);
		shop("ancestral_hat", "Ancestral Hat", ItemID.ANCESTRAL_HAT, 0, 0, MAGIC_POWER, 20, MAGIC_DEFENCE, 10);
		shop("oziachs_platebody", "Oziach's Rune Platebody", ItemID.RUNE_PLATEBODY, 0, 0, DEFENCE, 20, MAGIC_DEFENCE, 10);
		shop("blue_partyhat", "Blue Partyhat", ItemID.BLUE_PARTYHAT, 0, 0, ALL_POWER, 20);
		shop("grim_reaper_hood", "Grim Reaper Hood", ItemID.HW07_GRIM_HOOD, 0, 0, LIFESTEAL, 20);
		shop("slayer_helm", "Slayer Helm", ItemID.SLAYER_HELM, 0, 0, SLAYER_POWER, 20);
	}

	private HeldItemRegistry()
	{
	}

	private static ItemDefinition reg(String id, String name, int icon, int price, int badges, RuneType type, Object... effects)
	{
		String family = effects[0] instanceof String ? (String) effects[0] : null;
		Map<HeldEffect, Integer> strengths = new EnumMap<>(HeldEffect.class);
		for (int i = family == null ? 0 : 1; i < effects.length; i += 2)
		{
			strengths.put((HeldEffect) effects[i], (Integer) effects[i + 1]);
		}
		ItemDefinition item = ItemDefinition.held(id, name, price, badges, strengths, type, family);
		ITEMS.put(id, item);
		ICONS.put(id, icon);
		return item;
	}

	private static void shop(String id, String name, int icon, int price, int badges, Object... effects)
	{
		reg(id, name, icon, price, badges, null, effects);
	}

	private static void shopType(String id, String name, int icon, int price, int badges, RuneType type, Object... effects)
	{
		reg(id, name, icon, price, badges, type, effects);
	}

	private static void elite(String id, String name, int icon, Object... effects)
	{
		ELITE_ITEMS.add(reg(id, name, icon, 0, 0, null, effects));
	}

	private static void eliteType(String id, String name, int icon, RuneType type, Object... effects)
	{
		TYPE_ITEMS.computeIfAbsent(type, t -> new ArrayList<>()).add(reg(id, name, icon, 0, 0, type, effects));
	}

	static Map<String, ItemDefinition> getItems()
	{
		return Collections.unmodifiableMap(ITEMS);
	}

	static Map<String, Integer> getIcons()
	{
		return Collections.unmodifiableMap(ICONS);
	}

	/**
	 * Rolls the held item an elite drops: half the time one tied to its type, otherwise one any elite can drop.
	 */
	public static ItemDefinition rollEliteDrop(RuneType primary, RuneType secondary, Random rng)
	{
		List<ItemDefinition> items = rng.nextBoolean()
			? TYPE_ITEMS.get(secondary != null && rng.nextBoolean() ? secondary : primary)
			: ELITE_ITEMS;
		return items.get(rng.nextInt(items.size()));
	}

	/**
	 * The best item that boosts moves of the type.
	 */
	public static ItemDefinition getTypeItem(RuneType type)
	{
		return TYPE_ITEMS.get(type).get(0);
	}

	/**
	 * The held items that wild elites drop.
	 */
	public static List<ItemDefinition> getEliteDrops()
	{
		List<ItemDefinition> drops = new ArrayList<>(ELITE_ITEMS);
		TYPE_ITEMS.values().forEach(drops::addAll);
		return drops;
	}
}
