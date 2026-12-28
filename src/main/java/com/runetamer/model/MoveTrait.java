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
	CHARGING("Charges for a turn"),
	DOUBLE_HIT("Hits twice"),
	MULTI_HIT("Hits 2 to 4 times"),
	/** Heals half of the HP of its user. */
	HEALING("Heals half of its HP"),
	/** Cures the status condition of its user. */
	CLEANSING("Cures its condition"),
	/** Blocks the move of the foe this turn. Fails if it was also the last move that its user used. */
	GUARDING("Blocks the foe's move this turn"),
	/** Ignores raised defences and wards. */
	PIERCING("Ignores raised defences and wards"),
	/** Makes the moves of its user crit more often until it leaves the battle. */
	FOCUSING("Its moves crit 1 in 3 times"),
	/** Removes what harms the user's side of the field. */
	CLEARING("Clears its side"),
	/** Costs its user a quarter of its HP, and deals the same damage to all types. */
	LAST_EFFORT("Costs a quarter of its user's HP. Ignores types");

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
