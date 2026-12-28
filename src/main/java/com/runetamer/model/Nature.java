package com.runetamer.model;

import java.util.Random;

public enum Nature
{
	BALANCED("Balanced", null, null),
	AGGRESSIVE("Aggressive", StatType.ATK, StatType.MAG_ATK),
	BRUTAL("Brutal", StatType.ATK, StatType.DEF),
	FIERCE("Fierce", StatType.ATK, StatType.MAG_DEF),
	HEAVY("Heavy", StatType.ATK, StatType.SPEED),
	STURDY("Stout", StatType.DEF, StatType.ATK),
	GUARDED("Guarded", StatType.DEF, StatType.MAG_ATK),
	STOIC("Stoic", StatType.DEF, StatType.SPEED),
	MYSTIC("Mystic", StatType.MAG_ATK, StatType.ATK),
	ARCANE("Arcane", StatType.MAG_ATK, StatType.DEF),
	FOCUSED("Focused", StatType.MAG_ATK, StatType.SPEED),
	WARDED("Warded", StatType.MAG_DEF, StatType.ATK),
	SERENE("Serene", StatType.MAG_DEF, StatType.MAG_ATK),
	STEADFAST("Resolute", StatType.MAG_DEF, StatType.SPEED),
	SWIFT("Swift", StatType.SPEED, StatType.DEF),
	NIMBLE("Nimble", StatType.SPEED, StatType.ATK),
	HASTY("Restless", StatType.SPEED, StatType.MAG_DEF);

	private final String displayName;
	private final StatType boosted;
	private final StatType lowered;

	Nature(String displayName, StatType boosted, StatType lowered)
	{
		this.displayName = displayName;
		this.boosted = boosted;
		this.lowered = lowered;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public double getModifier(StatType stat)
	{
		if (stat == boosted)
		{
			return 1.1;
		}
		if (stat == lowered)
		{
			return 0.9;
		}
		return 1.0;
	}

	public String getSummary()
	{
		if (boosted == null)
		{
			return "Neutral";
		}
		return "+" + boosted.getDisplayName() + " / -" + lowered.getDisplayName();
	}

	public static Nature random(Random rng)
	{
		Nature[] values = values();
		return values[rng.nextInt(values.length)];
	}
}
