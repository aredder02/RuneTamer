package com.runetamer.ui;

import java.util.List;
import java.util.function.Consumer;
import lombok.Value;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Finds real OSRS items, and whether the Item Drop rule locks them in the current save. The listeners are called on the Swing thread.
 */
public interface OsrsItemSearch
{
	@Value
	class Result
	{
		int itemId;
		String name;
		boolean locked;
		/** With how many crests the item is free to use without a drop. */
		int freeCrests;
	}

	/**
	 * Looks for tradeable items by a part of their name.
	 */
	void search(String query, boolean lockedOnly, Consumer<List<Result>> listener);

	/**
	 * Lists the items that a drop or a scroll unlocked, by name. Leaves out those that were never locked.
	 */
	void listUnlocked(Consumer<List<Result>> listener);

	AsyncBufferedImage getImage(int itemId);
}
