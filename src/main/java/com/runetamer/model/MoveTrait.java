package com.runetamer.model;

/**
 * Something special about how a move works.
 */
public enum MoveTrait
{
	/** Heals its user for half of the damage it deals. */
	DRAINING("Heals half the damage"),
	/** Hurts its user for a quarter of the damage it deals or, if it deals none, for a quarter of the user's HP. */
	RECOIL("Hurts its user"),
	/** Takes a turn to gather power before it is unleashed. */
	CHARGING("Charges for a turn");

	private final String description;

	MoveTrait(String description)
	{
		this.description = description;
	}

	public String getDescription()
	{
		return description;
	}
}
