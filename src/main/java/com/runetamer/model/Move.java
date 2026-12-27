package com.runetamer.model;

import java.util.Collections;
import java.util.List;
import java.util.StringJoiner;

public class Move
{
	private final String id;
	private final String name;
	private final RuneType type;
	private final MoveCategory category;
	private final int power;
	private final int accuracy;
	private final int maxPp;
	private final int priority;
	private final boolean highCrit;
	private final boolean contact;
	private final StatusCondition inflictsStatus;
	private final int statusChance;
	private final String description;
	private final boolean draining;
	private final List<StatChange> statChanges;

	public Move(
		String id,
		String name,
		RuneType type,
		MoveCategory category,
		int power,
		int accuracy,
		int maxPp,
		int priority,
		boolean highCrit,
		boolean contact,
		StatusCondition inflictsStatus,
		int statusChance,
		String description)
	{
		this(id, name, type, category, power, accuracy, maxPp, priority, highCrit, contact, inflictsStatus, statusChance,
			description, false, Collections.emptyList());
	}

	public Move(
		String id,
		String name,
		RuneType type,
		MoveCategory category,
		int power,
		int accuracy,
		int maxPp,
		int priority,
		boolean highCrit,
		boolean contact,
		StatusCondition inflictsStatus,
		int statusChance,
		String description,
		boolean draining,
		List<StatChange> statChanges)
	{
		this.id = id;
		this.name = name;
		this.type = type;
		this.category = category;
		this.power = power;
		this.accuracy = accuracy;
		this.maxPp = maxPp;
		this.priority = priority;
		this.highCrit = highCrit;
		this.contact = contact;
		this.inflictsStatus = inflictsStatus == null ? StatusCondition.NONE : inflictsStatus;
		this.statusChance = statusChance;
		this.description = description;
		this.draining = draining;
		this.statChanges = Collections.unmodifiableList(statChanges);
	}

	public String getId()
	{
		return id;
	}

	public String getName()
	{
		return name;
	}

	public RuneType getType()
	{
		return type;
	}

	public MoveCategory getCategory()
	{
		return category;
	}

	public int getPower()
	{
		return power;
	}

	public int getAccuracy()
	{
		return accuracy;
	}

	public int getMaxPp()
	{
		return maxPp;
	}

	public int getPriority()
	{
		return priority;
	}

	public boolean isHighCrit()
	{
		return highCrit;
	}

	public boolean isContact()
	{
		return contact;
	}

	public StatusCondition getInflictsStatus()
	{
		return inflictsStatus;
	}

	public int getStatusChance()
	{
		return statusChance;
	}

	public String getDescription()
	{
		return description;
	}

	/**
	 * Whether the move heals its user for half of the damage it deals.
	 */
	public boolean isDraining()
	{
		return draining;
	}

	public List<StatChange> getStatChanges()
	{
		return statChanges;
	}

	/**
	 * Whether the move only affects its user.
	 */
	public boolean isSelfOnly()
	{
		return category == MoveCategory.STATUS && inflictsStatus == StatusCondition.NONE
			&& statChanges.stream().allMatch(StatChange::isSelf);
	}

	/**
	 * The power of the move, or its effects if it deals no damage.
	 */
	public String describePower()
	{
		return category == MoveCategory.STATUS ? describeEffects() : "Pwr " + power;
	}

	/**
	 * Everything the move does besides damage in a few words, or an empty string.
	 */
	public String describeEffects()
	{
		StringJoiner effects = new StringJoiner(", ");
		if (inflictsStatus != StatusCondition.NONE)
		{
			effects.add((statusChance < 100 ? statusChance + "% " : "") + inflictsStatus.getDisplayName());
		}
		statChanges.forEach(change -> effects.add(change.describe()));
		if (draining)
		{
			effects.add("Heals half the damage");
		}
		if (highCrit)
		{
			effects.add("High crit");
		}
		if (priority > 0)
		{
			effects.add("Strikes first");
		}
		return effects.toString();
	}
}
