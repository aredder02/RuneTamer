package com.runetamer.model;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * An entry in the list of saves, with what the list shows about the save.
 */
@Getter
@NoArgsConstructor
public class SaveSlot
{
	/** The oldest save, which is all there was before there were several. */
	public static final String MAIN_ID = "main";

	private String id;
	@Setter
	private String name;
	private Set<ChallengeRule> rules = EnumSet.noneOf(ChallengeRule.class);
	private int crests;
	private int highestLevel;
	private int caught;
	private int deaths;
	private boolean over;

	public SaveSlot(String id, String name)
	{
		this.id = id;
		this.name = name;
	}

	/**
	 * Updates what the list shows. Returns whether anything changed.
	 */
	public boolean describe(PlayerSave save)
	{
		String before = toSummary();
		rules = EnumSet.noneOf(ChallengeRule.class);
		rules.addAll(save.getRules());
		crests = save.getBadges().size();
		highestLevel = Math.max(getHighestLevel(save.getParty()), getHighestLevel(save.getStorage()));
		caught = save.getRuneDexCaught().size();
		deaths = save.getFallen().size();
		over = save.isRunOver();
		return !before.equals(toSummary());
	}

	private static int getHighestLevel(List<MonsterInstance> monsters)
	{
		return monsters.stream().mapToInt(MonsterInstance::getLevel).max().orElse(0);
	}

	private String toSummary()
	{
		return rules + " " + crests + " " + highestLevel + " " + caught + " " + deaths + " " + over;
	}
}
