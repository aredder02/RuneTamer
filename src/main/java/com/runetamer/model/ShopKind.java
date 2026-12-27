package com.runetamer.model;

public enum ShopKind
{
	GENERAL("General Store"),
	MAGIC("Rune & Scroll Shop"),
	METALS("Metal & RuneBall Shop"),
	FOOD("Food & Provisions"),
	HERBLORE("Apothecary & Potions"),
	WEAPONS("Weapon Shop"),
	RANGED("Archery Shop"),
	ARMOUR("Armour Shop"),
	JEWELLERY("Jewellery & Relics"),
	CLOTHING("Clothing & Crafts"),
	HUNTER("Hunter Supplies");

	private final String displayName;

	ShopKind(String displayName)
	{
		this.displayName = displayName;
	}

	public String getDisplayName()
	{
		return displayName;
	}
}
