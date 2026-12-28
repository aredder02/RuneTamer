package com.runetamer.model;

import java.util.*;
import lombok.Getter;

public class MonsterSpecies
{
	@Getter
	private final String id;
	@Getter
	private final int dexNumber;
	@Getter
	private final String name;
	@Getter
	private final RuneType primaryType;
	@Getter
	private final RuneType secondaryType;
	@Getter
	private final int baseHp;
	@Getter
	private final int baseAtk;
	@Getter
	private final int baseDef;
	@Getter
	private final int baseMagAtk;
	@Getter
	private final int baseMagDef;
	@Getter
	private final int baseSpeed;
	@Getter
	private final int catchRate;
	@Getter
	private final Map<Integer, String> learnset;
	@Getter
	private final List<PassiveAbility> possibleAbilities;
	@Getter
	private final boolean starter;
	@Getter
	private final boolean legendary;
	@Getter
	private final List<String> osrsNpcNames;
	@Getter
	private final int coinDropMin;
	@Getter
	private final int coinDropMax;
	@Getter
	private final String description;

	public MonsterSpecies(
		String id,
		int dexNumber,
		String name,
		RuneType primaryType,
		RuneType secondaryType,
		int baseHp,
		int baseAtk,
		int baseDef,
		int baseMagAtk,
		int baseMagDef,
		int baseSpeed,
		int catchRate,
		Map<Integer, String> learnset,
		List<PassiveAbility> possibleAbilities,
		boolean starter,
		boolean legendary,
		List<String> osrsNpcNames,
		int coinDropMin,
		int coinDropMax,
		String description)
	{
		this.id = id;
		this.dexNumber = dexNumber;
		this.name = name;
		this.primaryType = primaryType;
		this.secondaryType = secondaryType;
		this.baseHp = baseHp;
		this.baseAtk = baseAtk;
		this.baseDef = baseDef;
		this.baseMagAtk = baseMagAtk;
		this.baseMagDef = baseMagDef;
		this.baseSpeed = baseSpeed;
		this.catchRate = catchRate;
		this.learnset = learnset == null ? Collections.emptyMap() : learnset;
		this.possibleAbilities = possibleAbilities == null ? Collections.singletonList(PassiveAbility.PROTECT_MELEE) : possibleAbilities;
		this.starter = starter;
		this.legendary = legendary;
		this.osrsNpcNames = osrsNpcNames == null ? Collections.emptyList() : osrsNpcNames;
		this.coinDropMin = coinDropMin;
		this.coinDropMax = coinDropMax;
		this.description = description;
	}

	public int getBaseStat(StatType stat)
	{
		switch (stat)
		{
			case HP:
				return baseHp;
			case ATK:
				return baseAtk;
			case DEF:
				return baseDef;
			case MAG_ATK:
				return baseMagAtk;
			case MAG_DEF:
				return baseMagDef;
			case SPEED:
				return baseSpeed;
			default:
				return 50;
		}
	}

	public boolean isDualType()
	{
		return secondaryType != null && secondaryType != primaryType;
	}

	public String getTypeLabel()
	{
		if (isDualType())
		{
			return primaryType.getDisplayName() + " / " + secondaryType.getDisplayName();
		}
		return primaryType.getDisplayName();
	}
}
