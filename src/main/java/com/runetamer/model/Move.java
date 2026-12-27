package com.runetamer.model;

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
}
