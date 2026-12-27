package com.runetamer.model;

import lombok.Value;

/**
 * A monster that just evolved.
 */
@Value
public class EvolutionEvent
{
	String monsterName;
	MonsterSpecies from;
	MonsterSpecies to;
	boolean shiny;
}
