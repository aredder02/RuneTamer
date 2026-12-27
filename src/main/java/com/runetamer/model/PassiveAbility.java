package com.runetamer.model;

public enum PassiveAbility
{
	PROTECT_MELEE("Protect from Melee", "Reduces incoming Physical move damage by 25%."),
	PROTECT_MAGIC("Protect from Magic", "Reduces incoming Magic move damage by 25%."),
	SMITE("Smite", "Every attack drains 1 PP from the opponent's last-used move."),
	DRAGONHIDE("Dragonhide / Thick Fat", "Halves incoming Fire and Water damage."),
	VENOMOUS("Venomous", "20% chance on contact moves to inflict Poison (1/8 Max HP/turn)."),
	VENGEANCE("Vengeance", "Reflects 25% of damage taken back at the attacker once per battle.");

	private final String displayName;
	private final String description;

	PassiveAbility(String displayName, String description)
	{
		this.displayName = displayName;
		this.description = description;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getDescription()
	{
		return description;
	}
}
