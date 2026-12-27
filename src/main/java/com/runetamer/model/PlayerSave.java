package com.runetamer.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PlayerSave
{
	private boolean starterChosen;
	private List<MonsterInstance> party = new ArrayList<>();
	private List<MonsterInstance> storage = new ArrayList<>();
	private Map<String, Integer> bankedEncounters = new HashMap<>();
	private Set<String> runeDexSeen = new HashSet<>();
	private Set<String> runeDexCaught = new HashSet<>();
	private Set<String> runeDexShiny = new HashSet<>();
	private Map<String, Integer> balls = new HashMap<>();
	private Map<String, Integer> items = new HashMap<>();
	private int coins = 500;
	private List<String> badges = new ArrayList<>();
	private List<String> eliteFourDefeated = new ArrayList<>();
	private boolean challengeModeHardcore;
	private boolean challengeModeNuzlocke;
	private boolean challengeModeLevelCap;
	private int totalKills;
	private int totalCaptures;
	private int totalBattlesWon;
	private String roamingSpeciesId;
	private double battleSpeed = 1.0;

	public PlayerSave()
	{
		ensureDefaults();
	}

	public void ensureDefaults()
	{
		if (party == null)
		{
			party = new ArrayList<>();
		}
		if (storage == null)
		{
			storage = new ArrayList<>();
		}
		if (bankedEncounters == null)
		{
			bankedEncounters = new HashMap<>();
		}
		if (runeDexSeen == null)
		{
			runeDexSeen = new HashSet<>();
		}
		if (runeDexCaught == null)
		{
			runeDexCaught = new HashSet<>();
		}
		if (runeDexShiny == null)
		{
			runeDexShiny = new HashSet<>();
		}
		if (balls == null)
		{
			balls = new HashMap<>();
		}
		if (items == null)
		{
			items = new HashMap<>();
		}
		if (badges == null)
		{
			badges = new ArrayList<>();
		}
		if (eliteFourDefeated == null)
		{
			eliteFourDefeated = new ArrayList<>();
		}
	}

	public void grantStarterSupplies()
	{
		addBall(BallTier.WOODEN_BRONZE, 10);
		addBall(BallTier.IRON_STEEL, 3);
		addItem("lobster_food", 5);
		addItem("anti_poison", 3);
		coins = Math.max(coins, 500);
	}

	public int getBallCount(BallTier tier)
	{
		return balls.getOrDefault(tier.name(), 0);
	}

	public void addBall(BallTier tier, int amount)
	{
		balls.put(tier.name(), Math.max(0, getBallCount(tier) + amount));
	}

	public boolean consumeBall(BallTier tier)
	{
		int count = getBallCount(tier);
		if (count <= 0)
		{
			return false;
		}
		balls.put(tier.name(), count - 1);
		return true;
	}

	public int getItemCount(String itemId)
	{
		return items.getOrDefault(itemId, 0);
	}

	public void addItem(String itemId, int amount)
	{
		items.put(itemId, Math.max(0, getItemCount(itemId) + amount));
	}

	public boolean consumeItem(String itemId)
	{
		int count = getItemCount(itemId);
		if (count <= 0)
		{
			return false;
		}
		items.put(itemId, count - 1);
		return true;
	}

	public int getBankedEncounterCount(String speciesId)
	{
		return bankedEncounters.getOrDefault(speciesId, 0);
	}

	public void addBankedEncounter(String speciesId, int amount)
	{
		bankedEncounters.put(speciesId, Math.max(0, getBankedEncounterCount(speciesId) + amount));
	}

	public boolean consumeBankedEncounter(String speciesId)
	{
		int count = getBankedEncounterCount(speciesId);
		if (count <= 0)
		{
			return false;
		}
		if (count == 1)
		{
			bankedEncounters.remove(speciesId);
		}
		else
		{
			bankedEncounters.put(speciesId, count - 1);
		}
		return true;
	}

	public Map<BallTier, Integer> getBallCountsView()
	{
		Map<BallTier, Integer> map = new EnumMap<>(BallTier.class);
		for (BallTier tier : BallTier.values())
		{
			map.put(tier, getBallCount(tier));
		}
		return map;
	}

	public int getCurrentLevelCap()
	{
		// Progressive cap: 15 at 0 badges, +10 per badge, 99 after 4+ badges/E4
		int b = badges.size();
		if (b >= 4)
		{
			return 99;
		}
		return 15 + (b * 12);
	}

	public boolean isStarterChosen()
	{
		return starterChosen;
	}

	public void setStarterChosen(boolean starterChosen)
	{
		this.starterChosen = starterChosen;
	}

	public List<MonsterInstance> getParty()
	{
		return party;
	}

	public List<MonsterInstance> getStorage()
	{
		return storage;
	}

	public Map<String, Integer> getBankedEncounters()
	{
		return bankedEncounters;
	}

	public Set<String> getRuneDexSeen()
	{
		return runeDexSeen;
	}

	public Set<String> getRuneDexCaught()
	{
		return runeDexCaught;
	}

	public Set<String> getRuneDexShiny()
	{
		return runeDexShiny;
	}

	public Map<String, Integer> getBalls()
	{
		return balls;
	}

	public Map<String, Integer> getItems()
	{
		return items;
	}

	public int getCoins()
	{
		return coins;
	}

	public void setCoins(int coins)
	{
		this.coins = Math.max(0, coins);
	}

	public void addCoins(int amount)
	{
		this.coins = Math.max(0, this.coins + amount);
	}

	public List<String> getBadges()
	{
		return badges;
	}

	public List<String> getEliteFourDefeated()
	{
		return eliteFourDefeated;
	}

	public boolean isChallengeModeHardcore()
	{
		return challengeModeHardcore;
	}

	public void setChallengeModeHardcore(boolean challengeModeHardcore)
	{
		this.challengeModeHardcore = challengeModeHardcore;
	}

	public boolean isChallengeModeNuzlocke()
	{
		return challengeModeNuzlocke;
	}

	public void setChallengeModeNuzlocke(boolean challengeModeNuzlocke)
	{
		this.challengeModeNuzlocke = challengeModeNuzlocke;
	}

	public boolean isChallengeModeLevelCap()
	{
		return challengeModeLevelCap;
	}

	public void setChallengeModeLevelCap(boolean challengeModeLevelCap)
	{
		this.challengeModeLevelCap = challengeModeLevelCap;
	}

	public int getTotalKills()
	{
		return totalKills;
	}

	public void incrementTotalKills()
	{
		this.totalKills++;
	}

	public int getTotalCaptures()
	{
		return totalCaptures;
	}

	public void incrementTotalCaptures()
	{
		this.totalCaptures++;
	}

	public int getTotalBattlesWon()
	{
		return totalBattlesWon;
	}

	public void incrementTotalBattlesWon()
	{
		this.totalBattlesWon++;
	}

	public String getRoamingSpeciesId()
	{
		return roamingSpeciesId;
	}

	public void setRoamingSpeciesId(String roamingSpeciesId)
	{
		this.roamingSpeciesId = roamingSpeciesId;
	}

	public double getBattleSpeed()
	{
		if (battleSpeed != 1.0 && battleSpeed != 1.75 && battleSpeed != 2.5 && battleSpeed != 4.0)
		{
			return 1.0;
		}
		return battleSpeed;
	}

	public void setBattleSpeed(double battleSpeed)
	{
		this.battleSpeed = battleSpeed;
	}
}
