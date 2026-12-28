package com.runetamer.data;

import com.runetamer.model.*;
import java.util.*;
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
		for (String[] row : TsvResource.read("item_steps.tsv"))
		{
			TsvResource.list(row[1]).forEach(itemId -> UNSOLD_STEPS.put(itemId, Integer.parseInt(row[0])));
		}
	}

	private ItemLocks()
	{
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
