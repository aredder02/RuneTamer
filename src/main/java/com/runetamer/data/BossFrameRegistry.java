package com.runetamer.data;

import com.runetamer.model.BossFrame;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public final class BossFrameRegistry
{
	private static final Map<String, BossFrame> FRAMES = new HashMap<>();

	static
	{
		for (String[] row : TsvResource.read("boss_frames.tsv"))
		{
			FRAMES.put(row[0], new BossFrame(row[1], Color.decode("#" + row[2]), Color.decode("#" + row[3]), row[4], row[5]));
		}
	}

	private BossFrameRegistry()
	{
	}

	/**
	 * The frame of a boss, or null for other species.
	 */
	public static BossFrame get(String speciesId)
	{
		return FRAMES.get(speciesId);
	}
}
