package com.runetamer.model;

public enum StatusCondition
{
	NONE("Healthy", "", 1.0, 0),
	POISON("Poisoned", "PSN", 1.5, 0),
	BURN("Burned", "BRN", 1.5, 5),
	STUN("Stunned", "STN", 1.5, 3),
	FREEZE("Frozen", "FRZ", 2.0, 3),
	SLEEP("Asleep", "SLP", 2.0, 3);

	private final String displayName;
	private final String shortCode;
	private final double catchBonus;
	private final int minutes;

	StatusCondition(String displayName, String shortCode, double catchBonus, int minutes)
	{
		this.displayName = displayName;
		this.shortCode = shortCode;
		this.catchBonus = catchBonus;
		this.minutes = minutes;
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

	/**
	 * After how many minutes outside of battle the condition wears off, or 0 if it has to be cured.
	 */
	public int getMinutes()
	{
		return minutes;
	}

	/**
	 * Whether the condition costs HP.
	 */
	public boolean isDamaging()
	{
		return this == POISON || this == BURN;
	}
}
