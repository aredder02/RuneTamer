package com.runetamer.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A change to a stat that a move causes, in stages. Changes last until the monster leaves the battle.
 */
public class StatChange
{
	/** Stats go up and down by at most this many stages. */
	public static final int MAX_STAGE = 6;

	private final boolean self;
	private final StatType stat;
	private final int stages;
	private final int chance;

	private StatChange(boolean self, StatType stat, int stages, int chance)
	{
		this.self = self;
		this.stat = stat;
		this.stages = stages;
		this.chance = chance;
	}

	/**
	 * Reads a list such as "self:ATK:2:100,foe:DEF:-1:30".
	 */
	public static List<StatChange> parse(String text)
	{
		List<StatChange> changes = new ArrayList<>();
		if (!text.isEmpty())
		{
			for (String entry : text.split(","))
			{
				String[] parts = entry.split(":");
				changes.add(new StatChange("self".equals(parts[0]), StatType.valueOf(parts[1]),
					Integer.parseInt(parts[2]), Integer.parseInt(parts[3])));
			}
		}
		return changes;
	}

	/**
	 * What a stat is multiplied by at a stage: +2 doubles it, -2 halves it.
	 */
	public static double getMultiplier(int stage)
	{
		return stage >= 0 ? (2.0 + stage) / 2.0 : 2.0 / (2.0 - stage);
	}

	/**
	 * Whether the change is to the user of the move, rather than to its foe.
	 */
	public boolean isSelf()
	{
		return self;
	}

	public StatType getStat()
	{
		return stat;
	}

	public int getStages()
	{
		return stages;
	}

	public int getChance()
	{
		return chance;
	}

	/**
	 * Short text such as "+2 Attack" or "30% foe -1 Defence".
	 */
	public String describe()
	{
		return (chance < 100 ? chance + "% " : "") + (self ? "" : "foe ") + (stages > 0 ? "+" : "") + stages + " " + stat.getDisplayName();
	}
}
