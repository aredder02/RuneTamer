package com.runetamer.data;

import com.runetamer.model.BallTier;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.PlayerSave;
import java.util.Arrays;

/**
 * Which items a player may use in a save with the Item Drop rule: those that their crests allow, and those that a monster
 * dropped or a scroll unlocked.
 */
public final class ItemLocks
{
	private static final String ORB_PREFIX = "orb_";
	/**
	 * The store value up to which OSRS items are free, by the number of crests. With more crests there is no limit.
	 * Store values never change, unlike the prices of the Grand Exchange.
	 */
	private static final int[] FREE_VALUES = {150, 300, 500, 1_000, 1_500, 2_500, 4_000, 6_500, 10_000, 15_000, 25_000, 40_000, 65_000,
		80_000, 100_000, 150_000, 250_000, 500_000};

	private ItemLocks()
	{
	}

	/**
	 * The crests the player needs before they can use a RuneTamer item or buy it in a shop. 0 if it was unlocked early.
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
		if (!save.hasRule(ChallengeRule.ITEM_DROP) || item.getCategory() == ItemDefinition.Category.ELITE_DROP || isUnlockedEarly(save, item.getId()))
		{
			return true;
		}
		return item.getShopPrice() > 0 && save.getBadges().size() >= item.getRequiredBadges();
	}

	public static boolean isUnlocked(PlayerSave save, BallTier orb)
	{
		return !save.hasRule(ChallengeRule.ITEM_DROP) || save.getBadges().size() >= getRequiredCrests(save, orb);
	}

	/**
	 * Why a locked item can't be used, for the player.
	 */
	public static String describeLock(ItemDefinition item)
	{
		return item.getShopPrice() > 0 ? describeLock(item.getRequiredBadges()) : "Locked until a monster drops it";
	}

	public static String describeLock(int crests)
	{
		return "Locked until " + crests + (crests == 1 ? " crest" : " crests");
	}

	/**
	 * Whether a tradeable OSRS item is free to use, given its store value.
	 */
	public static boolean isOsrsItemUnlocked(PlayerSave save, int itemId, int value)
	{
		return !save.hasRule(ChallengeRule.ITEM_DROP) || value <= getFreeValue(save.getBadges().size()) || save.getUnlockedOsrsItems().contains(itemId);
	}

	/**
	 * The highest store value of OSRS items that are free with this many crests.
	 */
	public static int getFreeValue(int crests)
	{
		return crests < FREE_VALUES.length ? FREE_VALUES[crests] : Integer.MAX_VALUE;
	}

	/**
	 * With how many crests an OSRS item of this store value is free.
	 */
	public static int getFreeCrests(int value)
	{
		int crests = 0;
		while (value > getFreeValue(crests))
		{
			crests++;
		}
		return crests;
	}

	/**
	 * Remembers that a RuneTamer item was dropped or chosen, if that matters in this save.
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
