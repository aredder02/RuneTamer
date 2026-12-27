package com.runetamer.data;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

/**
 * The colour each species has when it is shiny, as listed in shinies.tsv.
 */
public final class ShinyRegistry
{
	private static final Color DEFAULT_COLOR = new Color(230, 180, 34);
	private static final Map<String, Color> COLORS = new HashMap<>();

	static
	{
		for (String[] row : TsvResource.read("shinies.tsv"))
		{
			COLORS.put(row[0], new Color(Integer.parseInt(row[2], 16)));
		}
	}

	private ShinyRegistry()
	{
	}

	public static Color getColor(String speciesId)
	{
		return COLORS.getOrDefault(speciesId, DEFAULT_COLOR);
	}
}
