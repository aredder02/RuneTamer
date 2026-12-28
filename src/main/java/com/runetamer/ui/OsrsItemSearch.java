package com.runetamer.ui;

import java.util.List;
import java.util.function.Consumer;
import lombok.Value;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Knows the real OSRS items.
 */
public interface OsrsItemSearch
{
	@Value
	class OsrsItem
	{
		int itemId;
		String name;
		/** The store value, which decides when the Item Drop rule unlocks the item. */
		int value;
	}

	/**
	 * Lists every tradeable item. This can take a moment, and the listener is called on the Swing thread.
	 */
	void listTradeables(Consumer<List<OsrsItem>> listener);

	AsyncBufferedImage getImage(int itemId);
}
