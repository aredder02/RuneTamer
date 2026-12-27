package com.runetamer.model;

public enum StatType
{
	HP("HP"),
	ATK("Attack"),
	DEF("Defence"),
	MAG_ATK("Magic Atk"),
	MAG_DEF("Magic Def"),
	SPEED("Speed");

	private final String displayName;

	StatType(String displayName)
	{
		this.displayName = displayName;
	}

	public String getDisplayName()
	{
		return displayName;
	}
}
