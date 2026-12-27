package com.runetamer.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class MonsterSpecies
{
	private final String id;
	private final int dexNumber;
	private final String name;
	private final RuneType primaryType;
	private final RuneType secondaryType;
	private final int baseHp;
	private final int baseAtk;
	private final int baseDef;
	private final int baseMagAtk;
	private final int baseMagDef;
	private final int baseSpeed;
	private final int catchRate;
	private final String evolvesToId;
	private final int evolveLevel;
	private final String hiddenEvolutionId;
	private final Map<Integer, String> learnset;
	private final List<PassiveAbility> possibleAbilities;
	private final boolean starter;
	private final boolean legendary;
	private final boolean roaming;
	private final List<String> osrsNpcNames;
	private final int coinDropMin;
	private final int coinDropMax;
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
		String evolvesToId,
		int evolveLevel,
		String hiddenEvolutionId,
		Map<Integer, String> learnset,
		List<PassiveAbility> possibleAbilities,
		boolean starter,
		boolean legendary,
		boolean roaming,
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
		this.evolvesToId = evolvesToId;
		this.evolveLevel = evolveLevel;
		this.hiddenEvolutionId = hiddenEvolutionId;
		this.learnset = learnset == null ? Collections.emptyMap() : learnset;
		this.possibleAbilities = possibleAbilities == null ? Collections.singletonList(PassiveAbility.PROTECT_MELEE) : possibleAbilities;
		this.starter = starter;
		this.legendary = legendary;
		this.roaming = roaming;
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

	public String getId()
	{
		return id;
	}

	public int getDexNumber()
	{
		return dexNumber;
	}

	public String getName()
	{
		return name;
	}

	public RuneType getPrimaryType()
	{
		return primaryType;
	}

	public RuneType getSecondaryType()
	{
		return secondaryType;
	}

	public int getBaseHp()
	{
		return baseHp;
	}

	public int getBaseAtk()
	{
		return baseAtk;
	}

	public int getBaseDef()
	{
		return baseDef;
	}

	public int getBaseMagAtk()
	{
		return baseMagAtk;
	}

	public int getBaseMagDef()
	{
		return baseMagDef;
	}

	public int getBaseSpeed()
	{
		return baseSpeed;
	}

	public int getCatchRate()
	{
		return catchRate;
	}

	public String getEvolvesToId()
	{
		return evolvesToId;
	}

	public int getEvolveLevel()
	{
		return evolveLevel;
	}

	public String getHiddenEvolutionId()
	{
		return hiddenEvolutionId;
	}

	public Map<Integer, String> getLearnset()
	{
		return learnset;
	}

	public List<PassiveAbility> getPossibleAbilities()
	{
		return possibleAbilities;
	}

	public boolean isStarter()
	{
		return starter;
	}

	public boolean isLegendary()
	{
		return legendary;
	}

	public boolean isRoaming()
	{
		return roaming;
	}

	public List<String> getOsrsNpcNames()
	{
		return osrsNpcNames;
	}

	public int getCoinDropMin()
	{
		return coinDropMin;
	}

	public int getCoinDropMax()
	{
		return coinDropMax;
	}

	public String getDescription()
	{
		return description;
	}
}
