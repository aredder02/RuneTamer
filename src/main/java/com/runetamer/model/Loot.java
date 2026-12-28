package com.runetamer.model;

import lombok.Value;

/**
 * Something a defeated monster dropped.
 */
@Value
public class Loot
{
	/** The id of coins, which are no bag item. */
	public static final String COINS = "coins";

	String itemId;
	String name;
	int amount;
}
