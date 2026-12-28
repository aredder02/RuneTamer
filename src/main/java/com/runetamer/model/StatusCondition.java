package com.runetamer.model;

import java.awt.Color;

public enum StatusCondition
{
	NONE("Healthy", "", 1.0, 0, new Color(235, 235, 235)),
	POISON("Poisoned", "POISON", 1.5, 0, new Color(110, 205, 80)),
	BURN("Burned", "BURN", 1.5, 5, new Color(255, 140, 60)),
	STUN("Stunned", "STUN", 1.5, 3, new Color(245, 215, 80)),
	FREEZE("Frozen", "FROZEN", 2.0, 3, new Color(110, 210, 250)),
	SLEEP("Asleep", "SLEEP", 2.0, 3, new Color(180, 160, 255));

	private final String displayName;
	private final String shortCode;
	private final double catchBonus;
	private final int minutes;
	private final Color color;

	StatusCondition(String displayName, String shortCode, double catchBonus, int minutes, Color color)
	{
		this.displayName = displayName;
		this.shortCode = shortCode;
		this.catchBonus = catchBonus;
		this.minutes = minutes;
		this.color = color;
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

	public Color getColor()
	{
		return color;
	}
}
