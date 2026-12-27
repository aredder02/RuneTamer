package com.runetamer.model;

import java.util.List;

public class TrainerData
{
	public static class TeamEntry
	{
		private final String speciesId;
		private final int level;
		private final boolean elite;

		public TeamEntry(String speciesId, int level, boolean elite)
		{
			this.speciesId = speciesId;
			this.level = level;
			this.elite = elite;
		}

		public String getSpeciesId()
		{
			return speciesId;
		}

		public int getLevel()
		{
			return level;
		}

		public boolean isElite()
		{
			return elite;
		}
	}

	private final String id;
	private final String name;
	private final String title;
	private final String badgeName;
	private final boolean eliteFour;
	private final int requiredBadges;
	private final int coinReward;
	private final List<TeamEntry> team;

	public TrainerData(
		String id,
		String name,
		String title,
		String badgeName,
		boolean eliteFour,
		int requiredBadges,
		int coinReward,
		List<TeamEntry> team)
	{
		this.id = id;
		this.name = name;
		this.title = title;
		this.badgeName = badgeName;
		this.eliteFour = eliteFour;
		this.requiredBadges = requiredBadges;
		this.coinReward = coinReward;
		this.team = team;
	}

	public String getId()
	{
		return id;
	}

	public String getName()
	{
		return name;
	}

	public String getTitle()
	{
		return title;
	}

	public String getBadgeName()
	{
		return badgeName;
	}

	public boolean isEliteFour()
	{
		return eliteFour;
	}

	public int getRequiredBadges()
	{
		return requiredBadges;
	}

	public int getCoinReward()
	{
		return coinReward;
	}

	public List<TeamEntry> getTeam()
	{
		return team;
	}
}
