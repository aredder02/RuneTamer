package com.runetamer.model;

import java.util.*;
import lombok.Getter;

/**
 * What a combo move does on top of its damage when its condition is met. Without that, such moves are weak.
 */
public final class Combo
{
	@Getter
	private final ComboCondition condition;
	/** The percentage of its usual power that the move has. */
	private final int powerPercent;
	/** The percentage of its HP that the user restores. */
	@Getter
	private final int healPercent;
	@Getter
	private final StatusCondition inflicts;
	@Getter
	private final List<StatChange> statChanges;
	/** Whether the status condition that the combo needs is used up. */
	@Getter
	private final boolean endingStatus;

	private Combo(ComboCondition condition, int powerPercent, int healPercent, StatusCondition inflicts,
		List<StatChange> statChanges, boolean endingStatus)
	{
		this.condition = condition;
		this.powerPercent = powerPercent;
		this.healPercent = healPercent;
		this.inflicts = inflicts;
		this.statChanges = Collections.unmodifiableList(statChanges);
		this.endingStatus = endingStatus;
	}

	/**
	 * Reads a combo such as "FROZEN>POWER=300;END", "CRIT>STAT=foe:DEF:-2" or "WOUNDED>HEAL=25".
	 */
	public static Combo parse(String text)
	{
		int split = text.indexOf('>');
		int power = 100;
		int heal = 0;
		StatusCondition inflicts = StatusCondition.NONE;
		List<StatChange> changes = new ArrayList<>();
		boolean ending = false;
		for (String effect : text.substring(split + 1).split("[;,]"))
		{
			String value = effect.substring(effect.indexOf('=') + 1);
			switch (effect.substring(0, effect.length() - value.length()))
			{
				case "POWER=":
					power = Integer.parseInt(value);
					break;
				case "HEAL=":
					heal = Integer.parseInt(value);
					break;
				case "STATUS=":
					inflicts = StatusCondition.valueOf(value);
					break;
				case "STAT=":
					changes.addAll(StatChange.parse(value + ":100"));
					break;
				default:
					if (!"END".equals(value))
					{
						throw new IllegalArgumentException("Unknown combo effect: " + effect);
					}
					ending = true;
					break;
			}
		}
		return new Combo(ComboCondition.valueOf(text.substring(0, split)), power, heal, inflicts, changes, ending);
	}

	public double getPowerFactor()
	{
		return powerPercent / 100.0;
	}

	/**
	 * Text such as "If the foe is frozen: 3.2x power, ends the condition".
	 */
	public String describe()
	{
		StringJoiner effects = new StringJoiner(", ", condition.getDescription() + ": ", "");
		if (powerPercent != 100)
		{
			effects.add(powerPercent / 100 + "." + powerPercent / 10 % 10 + "x power");
		}
		if (healPercent > 0)
		{
			effects.add("heals " + healPercent + "% of its HP");
		}
		if (inflicts != StatusCondition.NONE)
		{
			effects.add(inflicts.getDisplayName());
		}
		statChanges.forEach(change -> effects.add(change.describe()));
		if (endingStatus)
		{
			effects.add("cures the foe of it");
		}
		return effects.toString();
	}
}
