package com.runetamer.model;

/**
 * Something that a move leaves behind on one side of the battle.
 */
public enum FieldEffect
{
	SEEDS("Parasitic Seeds", true, 0, "Drains 1/12 of the foe's HP every turn until it leaves",
		"Parasitic seeds took root in %s!", null),
	BURNING_GROUND("Burning Ground", true, 4, "Burns the foe's side for 1/10 of its HP for 4 turns",
		"The ground beneath %s is on fire!", "The burning ground beneath %s went out."),
	CALTROPS("Caltrops", true, 0, "Monsters that join the foe's side lose 1/6 of their HP",
		"Caltrops lie scattered around %s!", null),
	HEALING_POOL("Healing Pool", false, 5, "Heals the user's side for 1/12 of its HP for 5 turns",
		"A healing pool wells up around %s!", "The healing pool around %s dried up."),
	ARCANE_WARD("Arcane Ward", false, 5, "The user's side takes 25% less damage for 5 turns",
		"An arcane ward surrounds %s!", "The arcane ward around %s faded.");

	private final String displayName;
	private final boolean onFoe;
	private final int turns;
	private final String description;
	private final String startMessage;
	private final String endMessage;

	FieldEffect(String displayName, boolean onFoe, int turns, String description, String startMessage, String endMessage)
	{
		this.displayName = displayName;
		this.onFoe = onFoe;
		this.turns = turns;
		this.description = description;
		this.startMessage = startMessage;
		this.endMessage = endMessage;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	/**
	 * Whether the effect lies on the side of the foe, rather than on that of the monster that causes it.
	 */
	public boolean isOnFoe()
	{
		return onFoe;
	}

	/**
	 * How many turns the effect lasts, or 0 if it does not run out.
	 */
	public int getTurns()
	{
		return turns;
	}

	public String getDescription()
	{
		return description;
	}

	public String getStartMessage(String monsterName)
	{
		return String.format(startMessage, monsterName);
	}

	public String getEndMessage(String monsterName)
	{
		return String.format(endMessage, monsterName);
	}
}
