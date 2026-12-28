package com.runetamer.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class PlayerSave
{
	public static final int MAX_HEAL_CHARGES = 3;
	public static final int KILLS_PER_HEAL_CHARGE = 10;

	private boolean starterChosen;
	private List<MonsterInstance> party = new ArrayList<>();
	private List<MonsterInstance> storage = new ArrayList<>();
	private Map<String, Integer> bankedEncounters = new HashMap<>();
	/** Species id to (OSRS combat level of the kill to token count). Tokens banked before this was tracked are absent. */
	private Map<String, Map<Integer, Integer>> bankedCombatLevels = new HashMap<>();
	/** The species with banked encounters, with the one that was banked last at the end. Those from older saves are absent. */
	private List<String> bankedOrder = new ArrayList<>();
	private Set<String> runeDexSeen = new HashSet<>();
	private Set<String> runeDexCaught = new HashSet<>();
	private Set<String> runeDexShiny = new HashSet<>();
	private List<String> runeDexCaughtOrder = new ArrayList<>();
	private Map<String, Integer> catchCounts = new HashMap<>();
	private boolean battleSoundMuted;
	private Map<String, Integer> balls = new HashMap<>();
	private Map<String, Integer> oreProgress = new HashMap<>();
	private Map<String, Integer> items = new HashMap<>();
	private int coins = 500;
	private List<String> badges = new ArrayList<>();
	private List<String> eliteFourDefeated = new ArrayList<>();
	/** The rules that older saves could turn on, which are now in {@link #rules}. */
	private boolean challengeModeNuzlocke;
	private boolean challengeModeLevelCap;
	private Set<ChallengeRule> rules = EnumSet.noneOf(ChallengeRule.class);
	/** The monsters that were lost to permadeath, with the latest at the end. */
	private List<FallenMonster> fallen = new ArrayList<>();
	/** The RuneTamer items and orbs that were unlocked before their crest, by the ids that ItemLocks gives them. */
	private Set<String> unlockedItems = new HashSet<>();
	/** The ids of the OSRS items that a monster dropped or a scroll unlocked. */
	private Set<Integer> unlockedOsrsItems = new HashSet<>();
	/** A caught monster that has no place until the player releases another one, or null. */
	private MonsterInstance waitingMonster;
	private int totalKills;
	private int totalCaptures;
	private int totalBattlesWon;
	private String roamingSpeciesId;
	private double battleSpeed = 1.0;
	private int slayerPoints;
	/** Free heals that are left, and the kills since the last one was earned. */
	private int healCharges = MAX_HEAL_CHARGES;
	private int healKills;
	private Set<String> slayerMastersDefeated = new HashSet<>();
	/** The trainers whose reward for the first win was given. */
	private Set<String> claimedRewards = new HashSet<>();
	/** Trainer id to the time in milliseconds from which that trainer accepts another battle. */
	private Map<String, Long> trainerDefeatTimes = new HashMap<>();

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
		if (bankedCombatLevels == null)
		{
			bankedCombatLevels = new HashMap<>();
		}
		if (bankedOrder == null)
		{
			bankedOrder = new ArrayList<>();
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
		if (runeDexCaughtOrder == null)
		{
			runeDexCaughtOrder = new ArrayList<>();
		}
		if (catchCounts == null)
		{
			catchCounts = new HashMap<>();
		}
		for (String speciesId : runeDexCaught)
		{
			// Catches made before they were counted: assume one, or as many as the player still owns
			catchCounts.computeIfAbsent(speciesId, id -> Math.max(1, countOwned(id)));
		}
		if (balls == null)
		{
			balls = new HashMap<>();
		}
		else
		{
			// Migrate legacy ball tier keys seamlessly
			Map<String, Integer> migrated = new HashMap<>();
			for (Map.Entry<String, Integer> e : balls.entrySet())
			{
				BallTier tier = BallTier.fromLegacyKey(e.getKey());
				String k = tier != null ? tier.name() : e.getKey();
				migrated.put(k, migrated.getOrDefault(k, 0) + e.getValue());
			}
			balls = migrated;
		}
		if (oreProgress == null)
		{
			oreProgress = new HashMap<>();
		}
		if (items == null)
		{
			items = new HashMap<>();
		}
		convertBossTotems();
		if (badges == null)
		{
			badges = new ArrayList<>();
		}
		if (eliteFourDefeated == null)
		{
			eliteFourDefeated = new ArrayList<>();
		}
		if (slayerMastersDefeated == null)
		{
			slayerMastersDefeated = new HashSet<>();
		}
		if (claimedRewards == null)
		{
			claimedRewards = new HashSet<>();
		}
		if (trainerDefeatTimes == null)
		{
			trainerDefeatTimes = new HashMap<>();
		}
		if (fallen == null)
		{
			fallen = new ArrayList<>();
		}
		if (unlockedItems == null)
		{
			unlockedItems = new HashSet<>();
		}
		if (unlockedOsrsItems == null)
		{
			unlockedOsrsItems = new HashSet<>();
		}
		convertRules();
		party.forEach(MonsterInstance::convertOldIvs);
		storage.forEach(MonsterInstance::convertOldIvs);
	}

	private void convertRules()
	{
		Set<ChallengeRule> known = EnumSet.noneOf(ChallengeRule.class);
		if (rules != null)
		{
			// Rules of a newer version are null
			rules.stream().filter(Objects::nonNull).forEach(known::add);
		}
		if (challengeModeNuzlocke)
		{
			known.add(ChallengeRule.PERMADEATH);
			challengeModeNuzlocke = false;
		}
		if (challengeModeLevelCap)
		{
			known.add(ChallengeRule.LEVEL_CAP);
			challengeModeLevelCap = false;
		}
		rules = known;
	}

	/**
	 * Boss Totems no longer exist. Each one left in an older save becomes a banked encounter with a boss it could summon.
	 */
	private void convertBossTotems()
	{
		Integer totems = items.remove("mythic_lure");
		if (totems == null)
		{
			return;
		}
		String[] bosses = {"zulrah", "vorkath", "tztok_jad"};
		for (int i = 0; i < totems; i++)
		{
			addBankedEncounter(bosses[i % bosses.length], 1);
		}
	}

	public void grantStarterSupplies()
	{
		addBall(BallTier.BRONZE, 10);
		addBall(BallTier.IRON, 4);
		addBall(BallTier.STEEL, 2);
		addItem("lobster_food", 5);
		addItem("anti_poison", 3);
		coins = Math.max(coins, 500);
	}

	/**
	 * Adds ore progress toward a ball. Every 2 ores awards 1 RuneBall!
	 * Returns how many full balls were awarded.
	 */
	public int addOreProgress(BallTier tier, int oreCount)
	{
		int total = oreProgress.getOrDefault(tier.name(), 0) + oreCount;
		int awarded = total / 2;
		int remainder = total % 2;
		oreProgress.put(tier.name(), remainder);
		if (awarded > 0)
		{
			addBall(tier, awarded);
		}
		return awarded;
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
		bankedOrder.remove(speciesId);
		bankedOrder.add(speciesId);
	}

	public void addBankedCombatLevel(String speciesId, int combatLevel)
	{
		bankedCombatLevels.computeIfAbsent(speciesId, k -> new HashMap<>()).merge(combatLevel, 1, Integer::sum);
	}

	/**
	 * The highest combat level recorded for a species' banked tokens, which is used up first, or 0 if none is recorded.
	 */
	public int getBankedCombatLevel(String speciesId)
	{
		Map<Integer, Integer> levels = bankedCombatLevels.get(speciesId);
		return levels == null || levels.isEmpty() ? 0 : Collections.max(levels.keySet());
	}

	/**
	 * Takes the combat level of {@link #getBankedCombatLevel}.
	 */
	public int takeBankedCombatLevel(String speciesId)
	{
		int highest = getBankedCombatLevel(speciesId);
		if (highest == 0)
		{
			return 0;
		}
		Map<Integer, Integer> levels = bankedCombatLevels.get(speciesId);
		levels.computeIfPresent(highest, (k, count) -> count > 1 ? count - 1 : null);
		if (levels.isEmpty())
		{
			bankedCombatLevels.remove(speciesId);
		}
		return highest;
	}

	/**
	 * Throws away every banked encounter with a species.
	 */
	public void discardBankedEncounters(String speciesId)
	{
		bankedEncounters.remove(speciesId);
		bankedCombatLevels.remove(speciesId);
		bankedOrder.remove(speciesId);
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
			bankedOrder.remove(speciesId);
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

	public List<String> getBankedOrder()
	{
		return bankedOrder;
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

	/**
	 * Caught species ordered from oldest to most recent catch. Species caught before
	 * this was tracked are absent.
	 */
	public List<String> getRuneDexCaughtOrder()
	{
		return runeDexCaughtOrder;
	}

	/**
	 * Registers a species as owned, marking it as the most recent catch.
	 */
	public void recordCaught(String speciesId, boolean shiny)
	{
		runeDexSeen.add(speciesId);
		runeDexCaught.add(speciesId);
		catchCounts.putIfAbsent(speciesId, 0);
		runeDexCaughtOrder.remove(speciesId);
		runeDexCaughtOrder.add(speciesId);
		if (shiny)
		{
			runeDexShiny.add(speciesId);
		}
	}

	/**
	 * Registers a catch, which also adds to the species' catch count.
	 */
	public void recordCatch(String speciesId, boolean shiny)
	{
		recordCaught(speciesId, shiny);
		catchCounts.merge(speciesId, 1, Integer::sum);
	}

	/**
	 * How often a species was caught. Evolving into it does not count.
	 */
	public int getCatchCount(String speciesId)
	{
		return catchCounts.getOrDefault(speciesId, 0);
	}

	private int countOwned(String speciesId)
	{
		int owned = 0;
		for (MonsterInstance mon : party)
		{
			owned += speciesId.equals(mon.getSpeciesId()) ? 1 : 0;
		}
		for (MonsterInstance mon : storage)
		{
			owned += speciesId.equals(mon.getSpeciesId()) ? 1 : 0;
		}
		return owned;
	}

	public boolean isBattleSoundMuted()
	{
		return battleSoundMuted;
	}

	public void setBattleSoundMuted(boolean battleSoundMuted)
	{
		this.battleSoundMuted = battleSoundMuted;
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

	public Set<String> getSlayerMastersDefeated()
	{
		return slayerMastersDefeated;
	}

	public Set<String> getClaimedRewards()
	{
		return claimedRewards;
	}

	public int getHealCharges()
	{
		return healCharges;
	}

	public void useHealCharge()
	{
		healCharges = Math.max(0, healCharges - 1);
	}

	/**
	 * How many more kills earn the next free heal.
	 */
	public int getKillsUntilHealCharge()
	{
		return KILLS_PER_HEAL_CHARGE - healKills;
	}

	/**
	 * Counts a kill towards the next free heal, unless the player has all of them.
	 */
	public void addHealKill()
	{
		if (healCharges < MAX_HEAL_CHARGES && ++healKills >= KILLS_PER_HEAL_CHARGE)
		{
			healKills = 0;
			healCharges++;
		}
	}

	public int getSlayerPoints()
	{
		return slayerPoints;
	}

	public void addSlayerPoints(int amount)
	{
		slayerPoints = Math.max(0, slayerPoints + amount);
	}

	/**
	 * Whether a trainer was beaten before. Those of townsfolk are not remembered.
	 */
	public boolean hasBeaten(TrainerData trainer)
	{
		return badges.contains(trainer.getBadgeName())
			|| eliteFourDefeated.contains(trainer.getId())
			|| slayerMastersDefeated.contains(trainer.getId());
	}

	/**
	 * When a trainer was last beaten, or 0.
	 */
	public long getTrainerDefeatTime(String trainerId)
	{
		return trainerDefeatTimes.getOrDefault(trainerId, 0L);
	}

	public void clearTrainerDefeatTimes()
	{
		trainerDefeatTimes.clear();
	}

	public void setTrainerDefeatTime(String trainerId, long time)
	{
		// No trainer rests for longer than a day
		trainerDefeatTimes.values().removeIf(defeat -> defeat < time - TimeUnit.DAYS.toMillis(1));
		trainerDefeatTimes.put(trainerId, time);
	}

	public Set<ChallengeRule> getRules()
	{
		return rules;
	}

	public boolean hasRule(ChallengeRule rule)
	{
		return rules.contains(rule);
	}

	public List<FallenMonster> getFallen()
	{
		return fallen;
	}

	public Set<String> getUnlockedItems()
	{
		return unlockedItems;
	}

	public Set<Integer> getUnlockedOsrsItems()
	{
		return unlockedOsrsItems;
	}

	public MonsterInstance getWaitingMonster()
	{
		return waitingMonster;
	}

	public void setWaitingMonster(MonsterInstance waitingMonster)
	{
		this.waitingMonster = waitingMonster;
	}

	/**
	 * Whether the player has lost every monster for good.
	 */
	public boolean isRunOver()
	{
		return starterChosen && party.isEmpty() && storage.isEmpty() && waitingMonster == null;
	}

	/**
	 * Whether the player could start an encounter now, with a banked token or a roaming boss.
	 */
	public boolean hasEncounter()
	{
		return roamingSpeciesId != null || !bankedEncounters.isEmpty();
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
