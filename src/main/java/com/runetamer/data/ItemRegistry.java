package com.runetamer.data;

import com.runetamer.model.BallTier;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.StatChange;
import com.runetamer.model.StatusCondition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
		// Food
		food("cooked_trout", "Cooked Trout", 40, 20, 0);
		food("cooked_salmon", "Cooked Salmon", 60, 28, 0);
		food("cooked_tuna", "Cooked Tuna", 75, 32, 1);
		food("lobster_food", "Cooked Lobster", 100, 40, 1);
		food("cooked_bass", "Cooked Bass", 120, 46, 2);
		food("cooked_swordfish", "Cooked Swordfish", 150, 55, 3);
		food("cooked_monkfish", "Cooked Monkfish", 200, 70, 4);
		food("cooked_karambwan", "Cooked Karambwan", 240, 82, 5);
		food("shark_food", "Cooked Shark", 280, 105, 7);
		food("cooked_sea_turtle", "Cooked Sea Turtle", 330, 135, 8);
		food("cooked_manta_ray", "Cooked Manta Ray", 380, 165, 9);
		food("cooked_dark_crab", "Cooked Dark Crab", 430, 195, 11);
		food("cooked_anglerfish", "Cooked Anglerfish", 500, 230, 12);

		// Potions
		potion("anti_poison", "Antipoison", 90, 0, EnumSet.of(StatusCondition.POISON), false, 0, "Cures poison.");
		potion("super_antipoison", "Super Antipoison", 220, 25, EnumSet.of(StatusCondition.POISON), false, 3, "Cures poison and heals 25 HP.");
		potion("antifire_potion", "Antifire Potion", 110, 0, EnumSet.of(StatusCondition.BURN), false, 1, "Cures burns.");
		potion("curry", "Curry", 130, 20, EnumSet.of(StatusCondition.FREEZE), false, 1, "Thaws a frozen monster and heals 20 HP.");
		potion("energy_potion", "Energy Potion", 110, 0, EnumSet.of(StatusCondition.SLEEP), false, 1, "Wakes a sleeping monster.");
		potion("relicyms_balm", "Relicym's Balm", 110, 0, EnumSet.of(StatusCondition.STUN), false, 1, "Cures stuns.");
		potion("prayer_potion", "Prayer Potion", 260, 0, Collections.emptySet(), true, 1, "Restores the RP of all moves.");
		potion("super_restore", "Super Restore", 350, 30, Collections.emptySet(), true, 5, "Restores the RP of all moves and heals 30 HP.");
		potion("saradomin_brew", "Saradomin Brew", 600, 280, Collections.emptySet(), false, 10, "Heals 280 HP.");
		// Potions that only work in battle
		boost("strength_potion", "Strength Potion", 120, 0, "self:ATK:1:100");
		boost("magic_potion", "Magic Potion", 120, 0, "self:MAG_ATK:1:100");
		boost("defence_potion", "Defence Potion", 140, 1, "self:DEF:1:100,self:MAG_DEF:1:100");
		boost("stamina_potion", "Stamina Potion", 150, 3, "self:SPEED:1:100");
		boost("super_strength", "Super Strength", 300, 6, "self:ATK:2:100");
		boost("forgotten_brew", "Forgotten Brew", 300, 6, "self:MAG_ATK:2:100");
		boost("super_combat_potion", "Super Combat Potion", 400, 8, "self:ATK:1:100,self:DEF:1:100,self:MAG_DEF:1:100");
		boost("battlemage_potion", "Battlemage Potion", 400, 8, "self:MAG_ATK:1:100,self:DEF:1:100,self:MAG_DEF:1:100");
		boost("overload", "Overload", 500, 11, "self:ATK:1:100,self:MAG_ATK:1:100,self:SPEED:1:100");
		// Only from wild elites and Slayer masters
		potion("sanfew_serum", "Sanfew Serum", 0, 30, EnumSet.complementOf(EnumSet.of(StatusCondition.NONE)), true, 0,
			"Cures every status condition, restores the RP of all moves and heals 30 HP.");
		reg(ItemDefinition.xp("beer_of_wisdom", "Beer of Wisdom", 25));

		HeldItemRegistry.getItems().values().forEach(ItemRegistry::reg);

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
		scroll("scroll_pommel_strike", 500, 0);
		scroll("scroll_feather_blade", 500, 0);
		scroll("scroll_stone_throw", 500, 0);
		scroll("scroll_ember_jab", 500, 0);
		scroll("scroll_sunder_armour", 900, 2);
		scroll("tome_thin_ice", 1000, 2);
		scroll("tome_smoke_rush", 900, 2);
		scroll("scroll_ignite", 1000, 3);
		scroll("scroll_sweep_aside", 1000, 3);
		scroll("tome_swift_wind", 1300, 4);
		scroll("scroll_deadeye", 1300, 4);
		scroll("scroll_battle_banner", 1400, 5);
		scroll("tome_toxic_spores", 1300, 5);
		scroll("scroll_overhead_prayer", 1500, 6);
		scroll("tome_sanctuary", 1300, 6);
		scroll("tome_shatter", 1400, 6);
		scroll("tome_virulence", 1400, 6);
		scroll("tome_detonate", 1400, 6);
		scroll("tome_cursed_ground", 1500, 7);
		scroll("tome_shadow_veil", 1500, 7);
		scroll("scroll_executioners_swing", 1500, 7);
		scroll("scroll_second_wind", 2200, 8);
		scroll("tome_clarity", 1900, 8);
		scroll("tome_wind_surge", 2200, 11);
		scroll("tome_water_surge", 2200, 11);
		scroll("tome_fire_surge", 2300, 12);
		scroll("tome_ice_barrage", 2500, 13);
		scroll("tome_smoke_barrage", 2500, 13);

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

	private static void food(String id, String name, int price, int heal, int badges)
	{
		reg(new ItemDefinition(id, name, ItemDefinition.Category.CONSUMABLE, price, heal, Collections.emptySet(), false, null,
			"Heals " + heal + " HP.", badges));
	}

	private static void potion(String id, String name, int price, int heal, Set<StatusCondition> cures, boolean restoresPp, int badges, String description)
	{
		reg(new ItemDefinition(id, name, ItemDefinition.Category.CONSUMABLE, price, heal, cures, restoresPp, null, description, badges));
	}

	private static void boost(String id, String name, int price, int badges, String statChanges)
	{
		reg(ItemDefinition.boost(id, name, price, badges, StatChange.parse(statChanges)));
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
