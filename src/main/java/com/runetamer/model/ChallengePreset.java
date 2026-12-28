package com.runetamer.model;

import static com.runetamer.model.ChallengeRule.ITEM_DROP;
import static com.runetamer.model.ChallengeRule.LEVEL_CAP;
import static com.runetamer.model.ChallengeRule.PERMADEATH;
import static com.runetamer.model.ChallengeRule.RANDOMIZER;
import static com.runetamer.model.ChallengeRule.UIM;
import static com.runetamer.model.ChallengeRule.YAMA;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import lombok.Getter;

/**
 * A ready-made set of challenge rules.
 */
@Getter
public enum ChallengePreset
{
	HARDCORE_RUN("The Hardcore Run", "High stakes, zero bloat.", PERMADEATH, LEVEL_CAP, ITEM_DROP),
	CHAOS_MODE("Chaos Mode", "Pure unpredictability. Every kill could give anything.", RANDOMIZER, PERMADEATH, LEVEL_CAP),
	ULTIMATE_UIM("The Ultimate UIM", "Pure survival. Every token forces an immediate choice.", UIM, PERMADEATH, ITEM_DROP, LEVEL_CAP),
	YAMAS_TRIAL("Yama's Trial", "Complete the Runepedia step by step to open each arena.", YAMA, LEVEL_CAP, ITEM_DROP),
	EXTREME_YAMAS_TRIAL("Extreme Yama's Trial", "Yama's Trial, but the fallen never return. You can catch the same monster again.",
		YAMA, LEVEL_CAP, ITEM_DROP, PERMADEATH);

	private final String displayName;
	private final String description;
	private final Set<ChallengeRule> rules;

	ChallengePreset(String displayName, String description, ChallengeRule... rules)
	{
		this.displayName = displayName;
		this.description = description;
		this.rules = Collections.unmodifiableSet(EnumSet.copyOf(Arrays.asList(rules)));
	}

	/**
	 * What a save with these rules is called: the name of its preset, or a general one.
	 */
	public static String describe(Set<ChallengeRule> rules)
	{
		if (rules.isEmpty())
		{
			return "Normal";
		}
		for (ChallengePreset preset : values())
		{
			if (preset.rules.equals(rules))
			{
				return preset.displayName;
			}
		}
		return "Custom Challenge";
	}
}
