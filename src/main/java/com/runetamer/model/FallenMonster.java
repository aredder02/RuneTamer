package com.runetamer.model;

import lombok.Value;

/**
 * A monster that was lost for good in a save with permadeath.
 */
@Value
public class FallenMonster
{
	String speciesId;
	String name;
	int level;
	boolean shiny;
	/** What knocked it out, with its level. */
	String killer;
	/** Who sent out the killer, or null if it was wild. */
	String trainer;
	/** How many crests the player had. */
	int crests;
	/** In milliseconds. */
	long time;
}
