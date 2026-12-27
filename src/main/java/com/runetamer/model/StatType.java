package com.runetamer.model;

public enum StatType
{
	HP("HP", "HP"),
	ATK("Attack", "Atk"),
	DEF("Defence", "Def"),
	MAG_ATK("Magic Atk", "M.Atk"),
	MAG_DEF("Magic Def", "M.Def"),
	SPEED("Speed", "Spd");

	private final String displayName;
	private final String shortName;

	StatType(String displayName, String shortName)
	{
		this.displayName = displayName;
		this.shortName = shortName;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getShortName()
	{
		return shortName;
	}
}
