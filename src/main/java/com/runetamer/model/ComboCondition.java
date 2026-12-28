package com.runetamer.model;

/**
 * What has to be true for a combo move to do more than usual.
 */
public enum ComboCondition
{
	CRIT("On a critical hit", null),
	FROZEN("If the foe is frozen", StatusCondition.FREEZE),
	BURNED("If the foe is burned", StatusCondition.BURN),
	POISONED("If the foe is poisoned", StatusCondition.POISON),
	ASLEEP("If the foe is asleep", StatusCondition.SLEEP),
	STUNNED("If the foe is stunned", StatusCondition.STUN),
	/** The foe has a lowered stat. */
	LOWERED("If one of the foe's stats is lowered", null),
	WOUNDED("If the foe has less than half of its HP", null),
	DESPERATE("If its user has less than a third of its HP", null),
	/** The user was hit earlier in the same turn. */
	HURT("If its user was hit this turn", null);

	private final String description;
	private final StatusCondition status;

	ComboCondition(String description, StatusCondition status)
	{
		this.description = description;
		this.status = status;
	}

	public String getDescription()
	{
		return description;
	}

	/**
	 * The status condition that the foe must have, or null if it is about something else.
	 */
	public StatusCondition getStatus()
	{
		return status;
	}
}
