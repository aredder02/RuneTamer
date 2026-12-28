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
		"An arcane ward surrounds %s!", "The arcane ward around %s faded."),
	SWIFT_WIND("Swift Wind", false, 5, "The user's side is 50% faster for 5 turns",
		"A swift wind blows behind %s!", "The wind behind %s died down."),
	BATTLE_BANNER("Battle Banner", false, 5, "The user's side deals 20% more damage for 5 turns",
		"A battle banner flies above %s!", "The banner above %s fell."),
	SHROUD("Heat Haze", false, 5, "The user's side dodges 15% of all moves for 5 turns",
		"The air around %s shimmers!", "The air around %s is clear again."),
	SHADOW_VEIL("Shadow Veil", false, 5, "Critical hits don't work on the user's side and it takes 15% less damage for 5 turns",
		"Shadows gather around %s!", "The shadows around %s faded."),
	SANCTUARY("Sanctuary", false, 5, "The user's side can't get new status conditions for 5 turns",
		"%s stands on sacred ground!", "The ground beneath %s is no longer sacred."),
	SLIPPERY_ICE("Thin Ice", true, 5, "Monsters on the foe's side are 33% slower for 5 turns",
		"The ground beneath %s froze over!", "The ice beneath %s melted."),
	GRASPING_VINES("Grasping Vines", true, 5, "The foe's side deals 15% less damage for 5 turns",
		"Vines grab hold of %s!", "The vines around %s withered."),
	CURSED_GROUND("Cursed Ground", true, 5, "The foe's side heals half as much from moves, items it holds and abilities for 5 turns",
		"The ground beneath %s is cursed!", "The curse beneath %s was lifted."),
	TOXIC_SPORES("Plague Spores", true, 0, "Monsters that join the foe's side are poisoned",
		"Toxic spores drift around %s!", null);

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
