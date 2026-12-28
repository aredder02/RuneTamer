package com.runetamer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ShopKind
{
	GENERAL("General Store"),
	MAGIC("Rune & Scroll Shop"),
	METALS("Metal & RuneOrb Shop"),
	FOOD("Food & Provisions"),
	HERBLORE("Apothecary & Potions"),
	WEAPONS("Weapon Shop"),
	RANGED("Archery Shop"),
	ARMOUR("Armour Shop"),
	JEWELLERY("Jewellery & Relics"),
	CLOTHING("Clothing & Crafts"),
	HUNTER("Hunter Supplies");

	@Getter
	private final String displayName;
}
