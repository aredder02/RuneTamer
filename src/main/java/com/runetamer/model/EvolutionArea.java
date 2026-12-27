package com.runetamer.model;

import java.util.Set;
import lombok.Value;

/**
 * A group of OSRS map regions that counts as one kind of place.
 */
@Value
public class EvolutionArea
{
	String description;
	Set<Integer> regionIds;
}
