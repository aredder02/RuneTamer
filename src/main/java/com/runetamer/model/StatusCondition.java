package com.runetamer.model;

public enum StatusCondition
{
	NONE("Healthy", "", 1.0),
	POISON("Poisoned", "PSN", 1.5),
	BURN("Burned", "BRN", 1.5),
	STUN("Stunned", "STN", 1.5),
	FREEZE("Frozen", "FRZ", 2.0),
	SLEEP("Asleep", "SLP", 2.0);

	private final String displayName;
	private final String shortCode;
	private final double catchBonus;

	StatusCondition(String displayName, String shortCode, double catchBonus)
	{
		this.displayName = displayName;
		this.shortCode = shortCode;
		this.catchBonus = catchBonus;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getShortCode()
	{
		return shortCode;
	}

	public double getCatchBonus()
	{
		return catchBonus;
	}
}
