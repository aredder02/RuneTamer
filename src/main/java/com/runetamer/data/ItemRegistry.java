package com.runetamer.data;

import com.runetamer.model.BallTier;
import com.runetamer.model.HeldEffect;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatusCondition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.runelite.api.gameval.ItemID;

public final class ItemRegistry
{
	private static final Map<String, ItemDefinition> ITEMS = new LinkedHashMap<>();
	private static final int TYPE_ITEM_POWER = 30;
	private static final List<ItemDefinition> ELITE_HELD_ITEMS = new ArrayList<>();
	private static final Map<RuneType, List<ItemDefinition>> TYPE_HELD_ITEMS = new EnumMap<>(RuneType.class);
	private static final Map<Integer, BallTier> BAR_TO_BALL = new LinkedHashMap<>();
	private static final Map<Integer, BallTier> ORE_TO_BALL = new LinkedHashMap<>();
	private static final Map<Integer, String> OSRS_ITEM_TO_BAG_ITEM = new LinkedHashMap<>();

	static
	{
		// Food
		food("cooked_trout", "Cooked Trout", 40, 20, 0);
		food("cooked_salmon", "Cooked Salmon", 60, 28, 0);
		food("cooked_tuna", "Cooked Tuna", 75, 32, 1);
		food("lobster_food", "Cooked Lobster", 100, 40, 1);
		food("cooked_bass", "Cooked Bass", 120, 46, 2);
		food("cooked_swordfish", "Cooked Swordfish", 150, 55, 3);
		food("cooked_monkfish", "Cooked Monkfish", 200, 70, 4);
		food("cooked_karambwan", "Cooked Karambwan", 240, 82, 5);
		food("shark_food", "Cooked Shark", 280, 95, 7);
		food("cooked_sea_turtle", "Cooked Sea Turtle", 330, 110, 8);
		food("cooked_manta_ray", "Cooked Manta Ray", 380, 125, 9);
		food("cooked_dark_crab", "Cooked Dark Crab", 430, 140, 11);
		food("cooked_anglerfish", "Cooked Anglerfish", 500, 160, 12);

		// Potions
		potion("anti_poison", "Antipoison", 90, 0, EnumSet.of(StatusCondition.POISON), false, 0, "Cures poison.");
		potion("super_antipoison", "Super Antipoison", 220, 25, EnumSet.of(StatusCondition.POISON), false, 3, "Cures poison and heals 25 HP.");
		potion("antifire_potion", "Antifire Potion", 110, 0, EnumSet.of(StatusCondition.BURN), false, 1, "Cures burns.");
		potion("curry", "Curry", 130, 20, EnumSet.of(StatusCondition.FREEZE), false, 1, "Thaws a frozen monster and heals 20 HP.");
		potion("energy_potion", "Energy Potion", 110, 0, EnumSet.of(StatusCondition.SLEEP), false, 1, "Wakes a sleeping monster.");
		potion("relicyms_balm", "Relicym's Balm", 110, 0, EnumSet.of(StatusCondition.STUN), false, 1, "Cures stuns.");
		potion("prayer_potion", "Prayer Potion", 260, 0, Collections.emptySet(), true, 1, "Restores the PP of all moves.");
		potion("super_restore", "Super Restore", 350, 30, Collections.emptySet(), true, 5, "Restores the PP of all moves and heals 30 HP.");
		potion("saradomin_brew", "Saradomin Brew", 600, 200, Collections.emptySet(), false, 10, "Heals 200 HP.");
		// Only from wild elites and Slayer masters
		potion("sanfew_serum", "Sanfew Serum", 0, 30, EnumSet.complementOf(EnumSet.of(StatusCondition.NONE)), true, 0,
			"Cures every status condition, restores the PP of all moves and heals 30 HP.");

		// Held items sold in shops
		held("ring_of_recoil", "Ring of Recoil", 700, 1, HeldEffect.RECOIL, 10, "Returns 10% of the damage taken.");
		held("amulet_of_magic", "Amulet of Magic", 800, 1, HeldEffect.MAGIC_POWER, 12, "Magic moves deal 12% more damage.");
		held("amulet_of_strength", "Amulet of Strength", 800, 1, HeldEffect.PHYSICAL_POWER, 12, "Physical moves deal 12% more damage.");
		held("steel_kiteshield", "Steel Kiteshield", 900, 2, HeldEffect.DEFENCE, 15, "Raises Defence by 15%.");
		held("mystic_robes", "Mystic Robes", 900, 2, HeldEffect.MAGIC_DEFENCE, 15, "Raises Magic Defence by 15%.");
		held("snakeskin_boots", "Snakeskin Boots", 950, 3, HeldEffect.SPEED, 15, "Raises Speed by 15%.");
		held("amulet_of_power", "Amulet of Power", 1000, 3, HeldEffect.ALL_POWER, 15, "All moves deal 15% more damage.");
		held("ring_of_wealth", "Ring of Wealth", 1200, 4, HeldEffect.CRIT, 4, "Boosts critical-hit chance to 1/4 (25%).");
		held("regen_bracelet", "Regen Bracelet", 1600, 5, HeldEffect.REGEN, 5, "Restores 5% of max HP every turn.");
		held("phoenix_necklace", "Phoenix Necklace", 2400, 8, HeldEffect.ENDURE, 1, "Survives one lethal hit per battle with 1 HP.");

		// Held items dropped by any elite
		eliteHeld("berserker_ring", "Berserker Ring", HeldEffect.PHYSICAL_POWER, 25, "Physical moves deal 25% more damage.");
		eliteHeld("seers_ring", "Seers Ring", HeldEffect.MAGIC_POWER, 25, "Magic moves deal 25% more damage.");
		eliteHeld("amulet_of_fury", "Amulet of Fury", HeldEffect.ALL_POWER, 20, "All moves deal 20% more damage.");
		eliteHeld("dragonfire_shield", "Dragonfire Shield", HeldEffect.DEFENCE, 30, "Raises Defence by 30%.");
		eliteHeld("spirit_shield", "Spirit Shield", HeldEffect.MAGIC_DEFENCE, 30, "Raises Magic Defence by 30%.");
		eliteHeld("pegasian_boots", "Pegasian Boots", HeldEffect.SPEED, 30, "Raises Speed by 30%.");
		eliteHeld("blood_fury", "Amulet of Blood Fury", HeldEffect.LIFESTEAL, 20, "Heals for 20% of the damage dealt.");
		eliteHeld("ring_of_suffering", "Ring of Suffering", HeldEffect.RECOIL, 25, "Returns 25% of the damage taken.");
		eliteHeld("serpentine_helm", "Serpentine Helm", HeldEffect.STATUS_GUARD, 1, "Blocks new status conditions.");
		eliteHeld("antique_lamp", "Antique Lamp", HeldEffect.SHARED_XP, 50, "Earns half the XP of battles its holder sits out.");
		eliteHeld("hydra_heart", "Hydra Heart", HeldEffect.REGEN, 10, "Restores 10% of max HP every turn.");

		// Held items dropped by elites of one type
		typeHeld("dragon_scimitar", "Dragon Scimitar", RuneType.NORMAL);
		typeHeld("armadyl_crossbow", "Armadyl Crossbow", RuneType.AIR);
		typeHeld("trident_of_the_seas", "Trident of the Seas", RuneType.WATER);
		typeHeld("granite_ring", "Granite Ring", RuneType.EARTH);
		typeHeld("infernal_cape", "Infernal Cape", RuneType.FIRE);
		typeHeld("toxic_blowpipe", "Toxic Blowpipe", RuneType.NATURE);
		typeHeld("occult_necklace", "Occult Necklace", RuneType.MIND);
		typeHeld("zamorakian_hasta", "Zamorakian Hasta", RuneType.CHAOS);
		typeHeld("abyssal_whip", "Abyssal Whip", RuneType.CHAOS);
		typeHeld("amulet_of_the_damned", "Amulet of the Damned", RuneType.DEATH);
		typeHeld("sanguinesti_staff", "Sanguinesti Staff", RuneType.BLOOD);

		// Held items that only the Grandmasters, their champion and Slayer masters give
		held("dragon_defender", "Dragon Defender", 0, 0, HeldEffect.PHYSICAL_POWER, 30, "Physical moves deal 30% more damage.");
		held("ancestral_hat", "Ancestral Hat", 0, 0, HeldEffect.MAGIC_POWER, 30, "Magic moves deal 30% more damage.");
		held("oziachs_platebody", "Oziach's Rune Platebody", 0, 0, HeldEffect.DEFENCE, 40, "Raises Defence by 40%.");
		held("blue_partyhat", "Blue Partyhat", 0, 0, HeldEffect.ALL_POWER, 25, "All moves deal 25% more damage.");
		held("grim_reaper_hood", "Grim Reaper Hood", 0, 0, HeldEffect.LIFESTEAL, 35, "Heals for 35% of the damage dealt.");
		held("slayer_helm", "Slayer Helm", 0, 0, HeldEffect.SLAYER_POWER, 35, "All moves deal 35% more damage to Slayer monsters.");

		// Teachable scrolls & tomes
		scroll("scroll_quick_attack", 500, 0);
		scroll("scroll_poison_sting", 500, 1);
		scroll("scroll_ice_shard", 600, 1);
		scroll("scroll_shield_bash", 650, 1);
		scroll("tome_arcane_pulse", 650, 1);
		scroll("scroll_war_cry", 700, 1);
		scroll("scroll_shadow_strike", 650, 1);
		scroll("scroll_gust_wing", 700, 1);
		scroll("scroll_rock_smash", 700, 2);
		scroll("scroll_chaos_bolt", 700, 2);
		scroll("scroll_entangle", 750, 2);
		scroll("scroll_flame_claw", 750, 3);
		scroll("scroll_confuse_hex", 900, 3);
		scroll("scroll_tailwind", 900, 3);
		scroll("scroll_stone_skin", 950, 3);
		scroll("scroll_whip_lash", 950, 3);
		scroll("scroll_caltrops", 900, 3);
		scroll("scroll_demonic_claw", 1000, 4);
		scroll("scroll_sharpen", 1200, 4);
		scroll("tome_calm_mind", 1200, 5);
		scroll("tome_death_bolt", 1000, 4);
		scroll("tome_blood_burst", 1000, 4);
		scroll("tome_wind_wave", 1100, 5);
		scroll("tome_fire_wave", 1100, 5);
		scroll("tome_toxic_blow", 1100, 5);
		scroll("tome_psychic_bolt", 1100, 5);
		scroll("scroll_talon_dive", 1200, 5);
		scroll("tome_soul_drain", 1300, 5);
		scroll("tome_parasitic_seeds", 1300, 5);
		scroll("tome_healing_pool", 1400, 6);
		scroll("scroll_crush_slam", 1300, 6);
		scroll("tome_spirit_beam", 1300, 6);
		scroll("tome_dark_bargain", 1600, 7);
		scroll("tome_arcane_ward", 1500, 7);
		scroll("scroll_granite_maul", 1500, 7);
		scroll("scroll_reckless_charge", 1900, 9);
		scroll("tome_tidal_surge", 1800, 9);
		scroll("tome_earth_surge", 1800, 9);
		scroll("scroll_earthshaker", 1900, 10);
		scroll("tome_gathering_storm", 1900, 10);
		scroll("tome_shadow_barrage", 2000, 10);
		scroll("tome_wild_rift", 2200, 11);
		scroll("tome_blood_barrage", 2200, 11);

		// Elite drops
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

	private static void food(String id, String name, int price, int heal, int badges)
	{
		reg(new ItemDefinition(id, name, ItemDefinition.Category.CONSUMABLE, price, heal, Collections.emptySet(), false, null,
			"Heals " + heal + " HP.", badges));
	}

	private static void potion(String id, String name, int price, int heal, Set<StatusCondition> cures, boolean restoresPp, int badges, String description)
	{
		reg(new ItemDefinition(id, name, ItemDefinition.Category.CONSUMABLE, price, heal, cures, restoresPp, null, description, badges));
	}

	private static void held(String id, String name, int price, int badges, HeldEffect effect, int strength, String description)
	{
		reg(ItemDefinition.held(id, name, price, badges, effect, strength, null, description));
	}

	private static void eliteHeld(String id, String name, HeldEffect effect, int strength, String description)
	{
		held(id, name, 0, 0, effect, strength, description);
		ELITE_HELD_ITEMS.add(ITEMS.get(id));
	}

	private static void typeHeld(String id, String name, RuneType type)
	{
		reg(ItemDefinition.held(id, name, 0, 0, HeldEffect.TYPE_POWER, TYPE_ITEM_POWER, type,
			type.getDisplayName() + " moves deal " + TYPE_ITEM_POWER + "% more damage."));
		TYPE_HELD_ITEMS.computeIfAbsent(type, t -> new ArrayList<>()).add(ITEMS.get(id));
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

	/**
	 * Rolls the held item an elite drops: half the time one tied to its type, otherwise one any elite can drop.
	 */
	public static ItemDefinition rollEliteHeldItem(RuneType primary, RuneType secondary, Random rng)
	{
		if (rng.nextBoolean())
		{
			List<ItemDefinition> items = TYPE_HELD_ITEMS.get(secondary != null && rng.nextBoolean() ? secondary : primary);
			return items.get(rng.nextInt(items.size()));
		}
		return ELITE_HELD_ITEMS.get(rng.nextInt(ELITE_HELD_ITEMS.size()));
	}

	/**
	 * The first item that boosts moves of the type.
	 */
	public static ItemDefinition getTypeHeldItem(RuneType type)
	{
		return TYPE_HELD_ITEMS.get(type).get(0);
	}

	/**
	 * The held items that wild elites drop.
	 */
	public static List<ItemDefinition> getEliteDrops()
	{
		List<ItemDefinition> drops = new ArrayList<>(ELITE_HELD_ITEMS);
		TYPE_HELD_ITEMS.values().forEach(drops::addAll);
		return drops;
	}

	public static BallTier getBallForBar(int osrsItemId)
	{
		return BAR_TO_BALL.get(osrsItemId);
	}

	public static BallTier getBallForOre(int osrsItemId)
	{
		return ORE_TO_BALL.get(osrsItemId);
	}

	public static String getBagItemForOsrsItem(int osrsItemId)
	{
		return OSRS_ITEM_TO_BAG_ITEM.get(osrsItemId);
	}
}
