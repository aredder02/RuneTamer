package com.runetamer.model;

import lombok.Builder;
import lombok.Value;

/**
 * One way a species can evolve. Conditions that are null (or level 0) do not apply.
 */
@Value
@Builder
public class Evolution
{
	String toId;
	/** Hidden evolutions use a Gilded Shard, the others happen by themselves on a level up. */
	boolean hidden;
	int level;
	EvolutionArea area;
	/** True for day only, false for night only. */
	Boolean day;
	String heldItemId;
	String partySpeciesId;
	String hint;

	/**
	 * How many conditions this evolution has.
	 */
	public int getConditionCount()
	{
		return (level > 0 ? 1 : 0) + (area != null ? 1 : 0) + (day != null ? 1 : 0)
			+ (heldItemId != null ? 1 : 0) + (partySpeciesId != null ? 1 : 0);
	}
}
