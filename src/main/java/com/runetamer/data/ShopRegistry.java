package com.runetamer.data;

import com.runetamer.model.BallTier;
import com.runetamer.model.ServiceNpc;
import com.runetamer.model.ShopKind;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class ShopRegistry
{
	public static class ShopStock
	{
		private final String shopName;
		private final List<BallTier> balls;
		private final List<String> itemIds;

		public ShopStock(String shopName, List<BallTier> balls, List<String> itemIds)
		{
			this.shopName = shopName;
			this.balls = balls;
			this.itemIds = itemIds;
		}

		public String getShopName()
		{
			return shopName;
		}

		public List<BallTier> getBalls()
		{
			return balls;
		}

		public List<String> getItemIds()
		{
			return itemIds;
		}
	}

	private static final Map<ShopKind, ShopStock> STOCK = new EnumMap<>(ShopKind.class);
	private static final Map<String, ShopStock> SHOPS_BY_NPC = new HashMap<>();
	private static final List<ServiceNpc> SHOPKEEPERS = new ArrayList<>();

	static
	{
		stock(ShopKind.GENERAL, Arrays.asList(BallTier.BRONZE, BallTier.IRON, BallTier.STEEL),
			"cooked_trout", "lobster_food", "anti_poison", "antifire_potion", "energy_potion", "prayer_potion", "ring_of_recoil", "leather_boots", "purple_sweets", "garlic", "strength_potion", "magic_potion");
		stock(ShopKind.MAGIC, Arrays.asList(BallTier.SILVER, BallTier.GOLD),
			"scroll_ice_shard", "tome_arcane_pulse", "scroll_war_cry", "scroll_tailwind", "scroll_chaos_bolt", "tome_calm_mind", "tome_soul_drain",
			"tome_parasitic_seeds", "tome_healing_pool", "tome_arcane_ward", "tome_gathering_storm",
			"tome_dark_bargain", "tome_spirit_beam", "scroll_confuse_hex", "tome_wind_wave", "tome_fire_wave",
			"tome_toxic_blow", "tome_psychic_bolt", "tome_death_bolt", "tome_blood_burst", "tome_tidal_surge",
			"tome_earth_surge", "tome_wild_rift", "tome_shadow_barrage", "tome_blood_barrage", "amulet_of_magic",
			"tome_thin_ice", "tome_smoke_rush", "scroll_ignite", "tome_swift_wind", "tome_toxic_spores", "tome_sanctuary", "tome_shatter", "tome_virulence", "tome_detonate", "tome_cursed_ground", "tome_shadow_veil", "tome_clarity", "tome_wind_surge", "tome_water_surge", "tome_fire_surge", "tome_ice_barrage", "tome_smoke_barrage",
			"wizards_staff", "blue_wizard_hat", "air_tiara", "water_tiara", "earth_tiara", "fire_tiara", "nature_tiara", "mind_tiara",
			"chaos_tiara", "death_tiara", "blood_tiara", "ancient_staff", "binding_necklace", "abyssal_bracelet", "mystic_boots");
		stock(ShopKind.METALS, Arrays.asList(BallTier.BRONZE, BallTier.IRON, BallTier.SILVER, BallTier.STEEL,
			BallTier.GOLD, BallTier.MITHRIL, BallTier.ADAMANTITE, BallTier.CUPRONICKEL, BallTier.RUNITE));
		stock(ShopKind.FOOD, Collections.singletonList(BallTier.BRONZE),
			"cooked_trout", "cooked_salmon", "cooked_tuna", "lobster_food", "cooked_bass", "cooked_swordfish",
			"cooked_monkfish", "cooked_karambwan", "shark_food", "cooked_sea_turtle", "cooked_manta_ray",
			"cooked_dark_crab", "cooked_anglerfish", "curry");
		stock(ShopKind.HERBLORE, Collections.emptyList(),
			"anti_poison", "super_antipoison", "antifire_potion", "energy_potion", "relicyms_balm", "prayer_potion",
			"super_restore", "saradomin_brew", "strength_potion", "magic_potion", "defence_potion", "stamina_potion",
			"super_strength", "forgotten_brew", "super_combat_potion", "battlemage_potion", "overload");
		stock(ShopKind.WEAPONS, Collections.singletonList(BallTier.STEEL),
			"scroll_quick_attack", "scroll_whip_lash", "scroll_rock_smash", "scroll_flame_claw", "scroll_demonic_claw",
			"scroll_sharpen", "scroll_shield_bash", "scroll_crush_slam", "scroll_granite_maul", "scroll_reckless_charge", "scroll_earthshaker",
			"amulet_of_strength", "iron_dagger", "bronze_scimitar", "scroll_pommel_strike", "scroll_stone_throw", "scroll_ember_jab",
			"scroll_sunder_armour", "scroll_sweep_aside", "scroll_battle_banner", "scroll_overhead_prayer", "scroll_executioners_swing",
			"scroll_second_wind", "dragon_dagger", "barrelchest_anchor", "rune_defender", "darklight", "keris", "lucky_cutlass");
		stock(ShopKind.RANGED, Collections.singletonList(BallTier.IRON),
			"scroll_quick_attack", "scroll_poison_sting", "scroll_gust_wing", "scroll_shadow_strike", "scroll_talon_dive", "snakeskin_boots", "scroll_feather_blade", "scroll_deadeye",
			"leather_gloves", "amulet_of_accuracy", "climbing_boots");
		stock(ShopKind.ARMOUR, Collections.singletonList(BallTier.IRON),
			"scroll_shield_bash", "scroll_stone_skin", "steel_kiteshield", "mystic_robes", "snakeskin_boots", "leather_body", "spiny_helmet", "rock_shell_helm",
			"granite_shield", "anti_dragon_shield", "yak_hide_armour", "granite_helm", "mirror_shield", "black_mask", "proselyte_sallet",
			"helm_of_neitiznot", "facemask", "earmuffs", "reinforced_goggles");
		stock(ShopKind.JEWELLERY, Arrays.asList(BallTier.GOLD, BallTier.CUPRONICKEL),
			"ring_of_recoil", "amulet_of_strength", "amulet_of_magic", "amulet_of_power", "ring_of_wealth",
			"regen_bracelet", "phoenix_necklace", "amulet_of_accuracy", "amulet_of_defence", "holy_symbol", "ring_of_life",
			"skills_necklace", "combat_bracelet", "dodgy_necklace", "amulet_of_glory", "berserker_necklace", "salve_amulet", "ghostspeak_amulet");
		stock(ShopKind.CLOTHING, Collections.singletonList(BallTier.BRONZE),
			"snakeskin_boots", "mystic_robes", "regen_bracelet", "leather_boots", "leather_gloves", "leather_body", "blue_wizard_hat",
			"insulated_boots", "yak_hide_armour", "ice_gloves", "boots_of_lightness", "climbing_boots", "book_of_balance");
		stock(ShopKind.HUNTER, Arrays.asList(BallTier.BRONZE, BallTier.IRON, BallTier.STEEL, BallTier.MITHRIL, BallTier.ADAMANTITE),
			"scroll_entangle", "scroll_poison_sting", "scroll_caltrops", "snakeskin_boots", "anti_poison", "spotted_cape", "rabbit_foot", "magic_secateurs", "bruma_torch");
		loadShopkeepers();
	}

	private static void stock(ShopKind kind, List<BallTier> balls, String... itemIds)
	{
		STOCK.put(kind, new ShopStock(kind.getDisplayName(), balls, Arrays.asList(itemIds)));
	}

	/**
	 * Loads which OSRS shopkeeper runs which kind of shop.
	 */
	private static void loadShopkeepers()
	{
		for (String[] row : TsvResource.read("shops.tsv"))
		{
			ShopStock shop = STOCK.get(ShopKind.valueOf(row[1]));
			SHOPS_BY_NPC.put(row[0].toLowerCase(Locale.ROOT), shop);
			SHOPKEEPERS.add(new ServiceNpc(row[0], shop.getShopName(), row[2]));
		}
	}

	private ShopRegistry()
	{
	}

	public static ShopStock matchNpc(String npcName)
	{
		return npcName == null ? null : SHOPS_BY_NPC.get(npcName.trim().toLowerCase(Locale.ROOT));
	}

	public static List<ServiceNpc> getShopkeepers()
	{
		return Collections.unmodifiableList(SHOPKEEPERS);
	}

	public static Collection<ShopStock> all()
	{
		return STOCK.values();
	}
}
