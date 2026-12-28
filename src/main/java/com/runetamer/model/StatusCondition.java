package com.runetamer.model;

import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum StatusCondition
{
	NONE("Healthy", "", 1.0, 0, new Color(235, 235, 235)),
	POISON("Poisoned", "POISON", 1.5, 0, new Color(110, 205, 80)),
	BURN("Burned", "BURN", 1.5, 5, new Color(255, 140, 60)),
	STUN("Stunned", "STUN", 1.5, 3, new Color(245, 215, 80)),
	FREEZE("Frozen", "FROZEN", 2.0, 3, new Color(110, 210, 250)),
	SLEEP("Asleep", "SLEEP", 2.0, 3, new Color(180, 160, 255));

	@Getter
	private final String displayName;
	@Getter
	private final String shortCode;
	@Getter
	private final double catchBonus;
	private final int minutes;
	@Getter
	private final Color color;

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
