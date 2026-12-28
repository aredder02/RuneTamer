package com.runetamer.model;

import java.util.*;
import lombok.Getter;

public class Move
{
	public static final int MIN_HITS = 2;
	public static final int MAX_HITS = 4;

	@Getter
	private final String id;
	@Getter
	private final String name;
	@Getter
	private final RuneType type;
	@Getter
	private final MoveCategory category;
	@Getter
	private final int power;
	@Getter
	private final int accuracy;
	@Getter
	private final int maxPp;
	@Getter
	private final int priority;
	@Getter
	private final boolean highCrit;
	@Getter
	private final boolean contact;
	@Getter
	private final StatusCondition inflictsStatus;
	@Getter
	private final int statusChance;
	@Getter
	private final String description;
	private final Set<MoveTrait> traits;
	private final FieldEffect fieldEffect;
	@Getter
	private final List<StatChange> statChanges;
	private final Combo combo;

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
		Set<MoveTrait> traits,
		FieldEffect fieldEffect,
		List<StatChange> statChanges,
		Combo combo)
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
		this.traits = Collections.unmodifiableSet(traits);
		this.fieldEffect = fieldEffect;
		this.statChanges = Collections.unmodifiableList(statChanges);
		this.combo = combo;
	}

	/**
	 * The damage multiplier of this move against a species.
	 */
	public double getEffectiveness(MonsterSpecies target)
	{
		return has(MoveTrait.LAST_EFFORT) ? 1.0 : RuneType.getEffectiveness(type, target.getPrimaryType(), target.getSecondaryType());
	}

	public boolean has(MoveTrait trait)
	{
		return traits.contains(trait);
	}

	/**
	 * What the move leaves behind on the field, or null.
	 */
	public FieldEffect getFieldEffect()
	{
		return fieldEffect;
	}

	/**
	 * What the move does on top if a condition is met, or null.
	 */
	public Combo getCombo()
	{
		return combo;
	}

	/**
	 * How many times the move hits on average.
	 */
	public double getAverageHits()
	{
		return has(MoveTrait.MULTI_HIT) ? (MIN_HITS + MAX_HITS) / 2.0 : has(MoveTrait.DOUBLE_HIT) ? MIN_HITS : 1.0;
	}

	/**
	 * Whether the move only affects its user.
	 */
	public boolean isSelfOnly()
	{
		return category == MoveCategory.STATUS && inflictsStatus == StatusCondition.NONE
			&& statChanges.stream().allMatch(StatChange::isSelf) && (fieldEffect == null || !fieldEffect.isOnFoe());
	}

	/**
	 * The power of the move, or its effects if it deals no damage.
	 */
	public String describePower()
	{
		return fieldEffect != null ? "Field effect" : category == MoveCategory.STATUS ? describeEffects() : "Pwr " + power
			+ (has(MoveTrait.MULTI_HIT) ? " x" + MIN_HITS + "-" + MAX_HITS : has(MoveTrait.DOUBLE_HIT) ? " x" + MIN_HITS : "");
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
		if (fieldEffect != null)
		{
			effects.add(fieldEffect.getDescription());
		}
		traits.forEach(trait -> effects.add(trait.getDescription()));
		if (highCrit)
		{
			effects.add("High crit");
		}
		if (priority > 0 && !has(MoveTrait.GUARDING))
		{
			effects.add("Strikes first");
		}
		else if (priority < 0)
		{
			effects.add("Strikes last");
		}
		if (combo != null)
		{
			effects.add(combo.describe());
		}
		return effects.toString();
	}
}
