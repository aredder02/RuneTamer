package com.runetamer.data;

import com.runetamer.model.BallTier;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.TrainerData;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.runelite.api.gameval.ItemID;

/**
 * Which items a player may use in a save with the Item Drop rule. Items unlock in steps: one for every crest, and then one for
 * every Grandmaster and their champion. An Unlock Scroll unlocks a single item early.
 */
public final class ItemLocks
{
	private static final String ORB_PREFIX = "orb_";
	private static final int CRESTS = GymRegistry.getBadgeCount();
	/** The step after which everything is unlocked. */
	public static final int LAST_STEP = CRESTS + GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR).size();
	/**
	 * The store value up to which OSRS items unlock with each step. The last step has no limit.
	 * Store values never change, unlike the prices of the Grand Exchange.
	 */
	private static final int[] FREE_VALUES = {150, 300, 500, 1_000, 1_500, 2_500, 4_000, 6_500, 10_000, 15_000, 25_000, 40_000, 65_000,
		80_000, 100_000, 115_000, 150_000, 200_000, 250_000, 280_000, 400_000, 800_000, 2_000_000};
	/** Raid rewards that are worth little in stores. They unlock with the second Grandmaster. */
	private static final List<Integer> RAID_REWARDS = Arrays.asList(ItemID.ANCESTRAL_HAT, ItemID.ANCESTRAL_ROBE_TOP, ItemID.ANCESTRAL_ROBE_BOTTOM,
		ItemID.KODAI_WAND, ItemID.KODAI_INSIGNIA, ItemID.DRAGONHUNTER_XBOW, ItemID.TWISTED_BUCKLER, ItemID.RAIDS_PRAYERSCROLL, ItemID.RAIDS_PRAYERSCROLL_AUGURY);
	private static final int RAID_STEP = CRESTS + 2;
	/** The steps of the RuneTamer items that no shop sells. */
	private static final Map<String, Integer> UNSOLD_STEPS = new HashMap<>();

	static
	{
		step(3, "sanfew_serum");
		step(4, "beer_of_wisdom");
		step(5, "antique_lamp");
		step(6, "holy_book", "skull_sceptre");
		step(7, "cape_of_skulls");
		step(8, "spirit_shield", "infinity_boots", "dragon_scimitar");
		step(9, "graceful_cape", "amulet_of_avarice", "granite_ring", "fire_tome");
		step(10, "guthans_warspear", "torags_hammers", "karils_crossbow", "blue_moon_spear", "bloodbark_helm");
		step(11, "dharoks_greataxe", "veracs_flail", "ahrims_staff", "arclight", "amulet_of_the_damned", "earth_tome");
		step(12, "berserker_ring", "seers_ring", "amulet_of_fury", "occult_necklace", "abyssal_whip", "slayer_helm");
		step(13, "dragonfire_shield", "serpentine_helm", "dark_bow", "staff_of_the_dead", "ring_of_the_gods", "toxic_blowpipe", "zamorakian_hasta");
		step(14, "trident_of_the_seas", "dragon_warhammer", "neitiznot_faceguard", "crystal_shield", "ring_of_endurance", "avas_assembler");
		step(15, "pegasian_boots", "primordial_boots", "eternal_boots", "ring_of_suffering", "imbued_heart", "noxious_halberd");
		step(16, "infernal_cape", "blood_fury", "amulet_of_torture", "tormented_bracelet", "necklace_of_anguish", "ferocious_gloves", "armadyl_crossbow");
		step(17, "hydra_heart", "lightbearer", "dragon_claws", "dragon_hunter_lance", "bow_of_faerdhinen");
		step(18, "sanguinesti_staff", "amulet_of_rancour", "osmumtens_fang");
		// The endgame
		step(19, "dragon_defender", "ultor_ring", "magus_ring", "bellator_ring", "venator_ring", "justiciar_chestguard");
		step(20, "ancestral_hat", "zaryte_crossbow", "soulreaper_axe", "nightmare_staff", "eldritch_orb");
		step(21, "oziachs_platebody", "elysian_spirit_shield", "voidwaker");
		step(22, "blue_partyhat", "scythe_of_vitur", "tumekens_shadow");
		step(23, "grim_reaper_hood");
	}

	private ItemLocks()
	{
	}

	private static void step(int step, String... itemIds)
	{
		for (String itemId : itemIds)
		{
			UNSOLD_STEPS.put(itemId, step);
		}
	}

	private static boolean isReached(PlayerSave save, int step)
	{
		return step <= CRESTS ? save.getBadges().size() >= step : save.getEliteFourDefeated().size() >= step - CRESTS;
	}

	/**
	 * The step that unlocks a RuneTamer item. 0 if it is never locked.
	 */
	public static int getStep(ItemDefinition item)
	{
		return item.getCategory() == ItemDefinition.Category.ELITE_DROP ? 0
			: item.getShopPrice() > 0 ? item.getRequiredBadges() : UNSOLD_STEPS.getOrDefault(item.getId(), CRESTS);
	}

	/**
	 * The step that unlocks a tradeable OSRS item, given its store value.
	 */
	public static int getStep(int itemId, int value)
	{
		int step = RAID_REWARDS.contains(itemId) ? RAID_STEP : 0;
		while (step < FREE_VALUES.length && value > FREE_VALUES[step])
		{
			step++;
		}
		return step;
	}

	/**
	 * What takes the player to a step, such as "5 crests" or "Grandmaster #1".
	 */
	public static String describeStep(int step)
	{
		return step <= CRESTS ? step + (step == 1 ? " crest" : " crests")
			: GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR).get(step - CRESTS - 1).getTitle().replaceAll(" \\(.*", "").replaceAll("^Champion", "the Champion");
	}

	/**
	 * Why something can't be used before a step, for the player.
	 */
	public static String describeLock(int step)
	{
		return step <= CRESTS ? "Locked until " + describeStep(step) : "Locked until you beat " + describeStep(step);
	}

	public static String describeLock(ItemDefinition item)
	{
		return describeLock(getStep(item));
	}

	/**
	 * The crests the player needs before they can buy a RuneTamer item in a shop. 0 if it was unlocked early.
	 */
	public static int getRequiredCrests(PlayerSave save, ItemDefinition item)
	{
		return isUnlockedEarly(save, item.getId()) ? 0 : item.getRequiredBadges();
	}

	public static int getRequiredCrests(PlayerSave save, BallTier orb)
	{
		return isUnlockedEarly(save, ORB_PREFIX + orb.name()) ? 0 : orb.getRequiredBadges();
	}

	private static boolean isUnlockedEarly(PlayerSave save, String id)
	{
		return save.hasRule(ChallengeRule.ITEM_DROP) && save.getUnlockedItems().contains(id);
	}

	public static boolean isUnlocked(PlayerSave save, ItemDefinition item)
	{
		return !save.hasRule(ChallengeRule.ITEM_DROP) || isUnlockedEarly(save, item.getId()) || isReached(save, getStep(item));
	}

	public static boolean isUnlocked(PlayerSave save, BallTier orb)
	{
		return !save.hasRule(ChallengeRule.ITEM_DROP) || save.getBadges().size() >= getRequiredCrests(save, orb);
	}

	/**
	 * How many orbs and RuneTamer items are unlocked.
	 */
	public static int countUnlocked(PlayerSave save)
	{
		return (int) (Arrays.stream(BallTier.values()).filter(orb -> isUnlocked(save, orb)).count()
			+ ItemRegistry.all().stream().filter(item -> isUnlocked(save, item)).count());
	}

	public static int countAll()
	{
		return BallTier.values().length + ItemRegistry.all().size();
	}

	/**
	 * Whether a tradeable OSRS item is free to use, given its store value.
	 */
	public static boolean isOsrsItemUnlocked(PlayerSave save, int itemId, int value)
	{
		return !save.hasRule(ChallengeRule.ITEM_DROP) || save.getUnlockedOsrsItems().contains(itemId) || isReached(save, getStep(itemId, value));
	}

	/**
	 * Remembers that a RuneTamer item was unlocked early, if that matters in this save.
	 */
	public static void unlock(PlayerSave save, ItemDefinition item)
	{
		if (save.hasRule(ChallengeRule.ITEM_DROP))
		{
			save.getUnlockedItems().add(item.getId());
		}
	}

	public static void unlock(PlayerSave save, BallTier orb)
	{
		if (save.hasRule(ChallengeRule.ITEM_DROP))
		{
			save.getUnlockedItems().add(ORB_PREFIX + orb.name());
		}
	}

	/**
	 * Unlocks everything that is in the bag.
	 */
	public static void unlockOwned(PlayerSave save)
	{
		ItemRegistry.all().stream().filter(item -> save.getItemCount(item.getId()) > 0).forEach(item -> unlock(save, item));
		Arrays.stream(BallTier.values()).filter(orb -> save.getBallCount(orb) > 0).forEach(orb -> unlock(save, orb));
	}

	/**
	 * Unlocks an OSRS item and the RuneTamer items that stand for it. Returns false if it was unlocked before.
	 */
	public static boolean unlockOsrsItem(PlayerSave save, int itemId)
	{
		if (!save.hasRule(ChallengeRule.ITEM_DROP) || !save.getUnlockedOsrsItems().add(itemId))
		{
			return false;
		}
		String bagItem = ItemRegistry.getBagItemForOsrsItem(itemId);
		for (ItemDefinition item : ItemRegistry.all())
		{
			if (item.getId().equals(bagItem) || item.getTeachesMoveId() == null && ItemIcons.getItemId(item.getId()) == itemId)
			{
				unlock(save, item);
			}
		}
		return true;
	}
}
