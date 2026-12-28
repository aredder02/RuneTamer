package com.runetamer.model;

import java.awt.Rectangle;
import java.util.List;
import java.util.Set;
import lombok.Value;

/**
 * A kind of place in OSRS, made up of whole map regions and of smaller rectangles of tiles.
 */
@Value
public class EvolutionArea
{
	String description;
	Set<Integer> regionIds;
	List<Rectangle> tiles;

	/**
	 * Whether the area contains the tile with the given world coordinates.
	 */
	public boolean contains(int x, int y)
	{
		return regionIds.contains(x >> 6 << 8 | y >> 6) || tiles.stream().anyMatch(rectangle -> rectangle.contains(x, y));
	}
}
