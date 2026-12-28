package com.runetamer.service;

import com.google.gson.Gson;
import com.runetamer.RuneTamerConfig;
import com.runetamer.battle.BattleEngine;
import com.runetamer.battle.EncounterLevels;
import com.runetamer.battle.EncounterRandomizer;
import com.runetamer.battle.ItemUse;
import com.runetamer.battle.Leveling;
import com.runetamer.battle.MonsterFactory;
import com.runetamer.battle.TrainerTeamBuilder;
import com.runetamer.data.ArenaTrials;
import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SlayerRewards;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.Evolution;
import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.SaveSlot;
import com.runetamer.model.StatusCondition;
import com.runetamer.model.TrainerData;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.config.ConfigManager;

@Slf4j
@Singleton
public class GameStateManager
{
	public static final int MAX_NAME_LENGTH = 16;
	public static final int MAX_SLOT_NAME_LENGTH = 28;
	/** Names are shown in HTML labels, so only plain text is allowed in them. */
	private static final Pattern UNSAFE_NAME_CHARACTERS = Pattern.compile("[^\\p{L}\\p{N} '._!?-]");

	private final SaveStore store;
	private final RuneTamerConfig config;
	private final Random rng = new Random();
	private final List<Runnable> listeners = new ArrayList<>();

	private final List<Runnable> leaveListeners = new ArrayList<>();
	private final List<SaveSlot> slots = new ArrayList<>(Collections.singletonList(new SaveSlot(SaveSlot.MAIN_ID, "Main save")));

	private volatile SaveSlot activeSlot = slots.get(0);
	private volatile PlayerSave save = new PlayerSave();
	private Map<Integer, Integer> previousInventoryCounts = new HashMap<>();
	private boolean inventoryInitialized;
	private volatile boolean atBank;
	/** Where the player is in OSRS, or null. */
	private volatile WorldPoint location;
	/** Whether a battle is on screen and not decided yet. */
	private volatile boolean inBattle;

	@Inject
	public GameStateManager(ConfigManager configManager, Gson gson, RuneTamerConfig config)
	{
		this.config = config;
		this.store = new SaveStore(configManager, gson);
	}

	public void load()
	{
		slots.clear();
		slots.addAll(store.readSlots());
		String activeId = store.readActiveId();
		activeSlot = slots.stream().filter(slot -> slot.getId().equals(activeId)).findFirst().orElse(slots.get(0));
		readActiveSave();
	}

	private void readActiveSave()
	{
		PlayerSave loaded = store.read(activeSlot.getId());
		if (loaded == null)
		{
			loaded = new PlayerSave();
		}
		convertSlayerBadges(loaded);
		fixAbilities(loaded);
		save = loaded;
		log.debug("Loaded RuneTamer save: {} party, {} coins", save.getParty().size(), save.getCoins());
		notifyListeners();
	}

	/**
	 * Slayer masters used to give a badge. Those in older saves become the Slayer points that a first win gives now.
	 */
	private static void convertSlayerBadges(PlayerSave loaded)
	{
		for (TrainerData master : GymRegistry.getByKind(TrainerData.Kind.SLAYER_GYM))
		{
			if (loaded.getBadges().remove(GymRegistry.getOldSlayerBadge(master)))
			{
				loaded.getSlayerMastersDefeated().add(master.getId());
				loaded.addSlayerPoints(master.getSlayerPoints() * BattleEngine.FIRST_WIN_POINT_FACTOR);
			}
		}
	}

	/**
	 * Monsters used to keep abilities that their species can't have when they evolved.
	 */
	private static void fixAbilities(PlayerSave loaded)
	{
		for (List<MonsterInstance> monsters : Arrays.asList(loaded.getParty(), loaded.getStorage()))
		{
			for (MonsterInstance monster : monsters)
			{
				MonsterSpecies species = SpeciesRegistry.get(monster.getSpeciesId());
				if (species != null)
				{
					MonsterFactory.fitAbility(monster, species);
				}
			}
		}
	}

	public void save()
	{
		store.write(activeSlot.getId(), save);
		if (activeSlot.describe(save))
		{
			store.writeSlots(slots);
		}
	}

	/**
	 * Starts the active save over, with the same rules.
	 */
	public boolean resetSave()
	{
		return !inBattle && replaceSave(activeSlot, createSave(save.getRules()));
	}

	/**
	 * All saves, with the oldest first.
	 */
	public List<SaveSlot> getSlots()
	{
		return Collections.unmodifiableList(slots);
	}

	public SaveSlot getActiveSlot()
	{
		return activeSlot;
	}

	/**
	 * Adds a save with the given rules and switches to it. The current one stays in the list. Does nothing during a battle.
	 */
	public boolean startNewSave(String name, Set<ChallengeRule> rules)
	{
		if (inBattle)
		{
			return false;
		}
		int number = 2;
		while (isSlotTaken(String.valueOf(number)))
		{
			number++;
		}
		SaveSlot slot = new SaveSlot(String.valueOf(number), cleanName(name, MAX_SLOT_NAME_LENGTH));
		slots.add(slot);
		return replaceSave(slot, createSave(rules));
	}

	private boolean isSlotTaken(String id)
	{
		return slots.stream().anyMatch(slot -> slot.getId().equals(id));
	}

	private PlayerSave createSave(Set<ChallengeRule> rules)
	{
		PlayerSave created = new PlayerSave();
		created.getRules().addAll(rules);
		created.setBattleSpeed(save.getBattleSpeed());
		created.setBattleSoundMuted(save.isBattleSoundMuted());
		return created;
	}

	private boolean replaceSave(SaveSlot slot, PlayerSave newSave)
	{
		leaveSave();
		activeSlot = slot;
		save = newSave;
		store.writeActiveId(slot.getId());
		slot.describe(newSave);
		store.writeSlots(slots);
		save();
		notifyListeners();
		return true;
	}

	/**
	 * Switches to another save. Does nothing during a battle.
	 */
	public boolean loadSlot(SaveSlot slot)
	{
		if (inBattle || slot == activeSlot || !slots.contains(slot))
		{
			return false;
		}
		leaveSave();
		activeSlot = slot;
		store.writeActiveId(slot.getId());
		readActiveSave();
		return true;
	}

	/**
	 * Closes what belongs to the current save before another one takes its place.
	 */
	private void leaveSave()
	{
		new ArrayList<>(leaveListeners).forEach(Runnable::run);
		save();
	}

	/**
	 * Listeners that run right before the player leaves a save for another one.
	 */
	public void addLeaveListener(Runnable listener)
	{
		leaveListeners.add(listener);
	}

	public void removeLeaveListener(Runnable listener)
	{
		leaveListeners.remove(listener);
	}

	public void renameSlot(SaveSlot slot, String name)
	{
		String cleaned = cleanName(name, MAX_SLOT_NAME_LENGTH);
		if (!cleaned.isEmpty())
		{
			slot.setName(cleaned);
			store.writeSlots(slots);
			notifyListeners();
		}
	}

	/**
	 * Deletes a save for good. The active one can't be deleted.
	 */
	public boolean deleteSlot(SaveSlot slot)
	{
		if (slot == activeSlot || !slots.remove(slot))
		{
			return false;
		}
		store.delete(slot.getId());
		store.writeSlots(slots);
		notifyListeners();
		return true;
	}

	/**
	 * Turns off all rules of the active save, which is a normal one from then on.
	 */
	public void endChallenge()
	{
		save.getRules().clear();
		save();
		notifyListeners();
	}

	public PlayerSave getSave()
	{
		return save;
	}

	public void addListener(Runnable listener)
	{
		listeners.add(listener);
	}

	public void removeListener(Runnable listener)
	{
		listeners.remove(listener);
	}

	public void notifyListeners()
	{
		for (Runnable r : new ArrayList<>(listeners))
		{
			r.run();
		}
	}

	public void chooseStarter(String speciesId)
	{
		if (save.isStarterChosen())
		{
			return;
		}
		MonsterSpecies species = SpeciesRegistry.get(speciesId);
		if (species == null)
		{
			return;
		}
		MonsterInstance starter = MonsterFactory.create(speciesId, 5, false, false);
		save.getParty().clear();
		save.getParty().add(starter);
		save.recordCatch(speciesId, false);
		save.grantStarterSupplies();
		ItemLocks.unlockOwned(save);
		save.setStarterChosen(true);
		save();
		notifyListeners();
	}

	/**
	 * The coins that healing the party costs now: nothing while the player has free heals, and otherwise more
	 * the higher the level of the strongest party member is.
	 */
	public int getHealCost()
	{
		if (save.getHealCharges() > 0)
		{
			return 0;
		}
		int level = save.getParty().stream().mapToInt(MonsterInstance::getLevel).max().orElse(1);
		return 20 + 2 * level + level * level / 10;
	}

	/**
	 * Whether healing would do anything for the party.
	 */
	public boolean needsHealing()
	{
		return save.getParty().stream().anyMatch(mon -> canHeal(mon) && mon.needsHealing(SpeciesRegistry.get(mon.getSpeciesId())));
	}

	private boolean canHeal(MonsterInstance mon)
	{
		return SpeciesRegistry.get(mon.getSpeciesId()) != null && !(save.hasRule(ChallengeRule.PERMADEATH) && mon.isFainted());
	}

	/**
	 * Heals the party for a free heal or, if there is none left, for coins.
	 * Returns false and takes nothing if the party needs no healing or the player can't afford it.
	 */
	public boolean healParty()
	{
		int cost = getHealCost();
		if (!needsHealing() || save.getCoins() < cost)
		{
			return false;
		}
		if (cost == 0)
		{
			save.useHealCharge();
		}
		save.addCoins(-cost);
		for (MonsterInstance mon : save.getParty())
		{
			if (canHeal(mon))
			{
				mon.healFull(SpeciesRegistry.get(mon.getSpeciesId()));
			}
		}
		save();
		notifyListeners();
		return true;
	}

	/**
	 * Uses food or a potion on a party member outside of battle. Returns what it did. Uses nothing up if that is nothing.
	 */
	public List<String> useItem(MonsterInstance mon, ItemDefinition item)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		if (inBattle || !ItemLocks.isUnlocked(save, item) || !ItemUse.hasEffect(item, mon, species) || !save.consumeItem(item.getId()))
		{
			return Collections.emptyList();
		}
		List<String> effects = ItemUse.apply(item, mon, species);
		save();
		notifyListeners();
		return effects;
	}

	/**
	 * Whether a party member can use food, a potion or a drink outside of battle now.
	 */
	public boolean canUseItem(MonsterInstance mon, ItemDefinition item)
	{
		return !inBattle && ItemLocks.isUnlocked(save, item) && (item.getXpPercent() > 0
			? !mon.isFainted() && mon.getLevel() < Leveling.getCap(save)
			: ItemUse.hasEffect(item, mon, SpeciesRegistry.get(mon.getSpeciesId())));
	}

	/**
	 * Lets a party member drink something that gives XP. Passes a text for everything that happens to the log.
	 * Returns its evolution, or null if it did not evolve.
	 */
	public EvolutionEvent drinkXp(MonsterInstance mon, ItemDefinition item, Consumer<String> log)
	{
		if (item.getXpPercent() == 0 || !canUseItem(mon, item) || !save.consumeItem(item.getId()))
		{
			return null;
		}
		EvolutionEvent evolution = Leveling.grantXp(save, mon, Leveling.getLevelShare(mon, item.getXpPercent()), log);
		save();
		notifyListeners();
		return evolution;
	}

	/**
	 * Lets the status conditions of the party act for a minute, unless it is in battle. Returns a text for each that wore off.
	 */
	public List<String> passMinute()
	{
		List<String> messages = new ArrayList<>();
		boolean changed = false;
		if (inBattle)
		{
			return messages;
		}
		for (MonsterInstance mon : save.getParty())
		{
			MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
			if (species == null || mon.isFainted() || mon.getStatus() == StatusCondition.NONE)
			{
				continue;
			}
			changed = true;
			StatusCondition ended = mon.passMinute(species);
			if (ended != StatusCondition.NONE)
			{
				messages.add(mon.getDisplayName(species) + " is no longer " + ended.getDisplayName().toLowerCase(Locale.ROOT) + ".");
			}
		}
		if (changed)
		{
			save();
			notifyListeners();
		}
		return messages;
	}

	public boolean hasAlivePartyMember()
	{
		for (MonsterInstance mon : save.getParty())
		{
			if (!mon.isFainted())
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Banks one encounter token for a kill. A combat level of 0 falls back to the species' usual combat level.
	 * Returns the species that the token is for, which the Randomizer picks, or null if there is no room for a token.
	 */
	public MonsterSpecies grantBankedEncounter(String speciesId, int combatLevel)
	{
		if (!hasRoomForEncounter())
		{
			recordKill(speciesId);
			return null;
		}
		MonsterSpecies species = SpeciesRegistry.get(speciesId);
		int level = combatLevel;
		if (save.hasRule(ChallengeRule.RANDOMIZER))
		{
			species = EncounterRandomizer.pick(save, rng);
			// Its own combat level has nothing to do with this encounter
			level = Math.max(1, getEffectiveCombatLevel(speciesId, combatLevel));
			save.getRuneDexSeen().add(species.getId());
		}
		save.addBankedEncounter(species.getId(), 1);
		if (level > 0)
		{
			save.addBankedCombatLevel(species.getId(), level);
		}
		recordKill(speciesId);
		return species;
	}

	/**
	 * Whether the player can hold another encounter. A UIM only holds one.
	 */
	public boolean hasRoomForEncounter()
	{
		return !save.hasRule(ChallengeRule.UIM) || !save.hasEncounter();
	}

	/**
	 * Throws away the banked encounters with a species.
	 */
	public void discardEncounters(String speciesId)
	{
		save.discardBankedEncounters(speciesId);
		save();
		notifyListeners();
	}

	public void discardRoamer()
	{
		save.setRoamingSpeciesId(null);
		save();
		notifyListeners();
	}

	/**
	 * Counts a kill and marks the species as seen, without banking an encounter.
	 */
	public void recordKill(String speciesId)
	{
		save.getRuneDexSeen().add(speciesId);
		save.incrementTotalKills();
		save.addHealKill();
		save();
		notifyListeners();
	}

	/**
	 * Lets a random Wilderness boss roam until the player fights it.
	 */
	public MonsterSpecies spawnRoamer()
	{
		List<MonsterSpecies> roamers = SpeciesRegistry.getWildernessBosses();
		MonsterSpecies picked = roamers.get(rng.nextInt(roamers.size()));
		save.setRoamingSpeciesId(picked.getId());
		save();
		notifyListeners();
		return picked;
	}

	public BattleEngine startBankedEncounter(String speciesId, int shinyOdds, int eliteOdds)
	{
		if (!isReadyForBattle())
		{
			return null;
		}
		if (!save.consumeBankedEncounter(speciesId))
		{
			return null;
		}
		int combatLevel = save.takeBankedCombatLevel(speciesId);
		boolean raidBoss = SpeciesRegistry.isRaidBoss(speciesId);
		int level = EncounterLevels.roll(getEffectiveCombatLevel(speciesId, combatLevel), rng) + getRandomizerBonus(speciesId);
		MonsterInstance wild = raidBoss && !save.hasRule(ChallengeRule.RANDOMIZER)
			? MonsterFactory.createRaidBoss(speciesId, shinyOdds)
			: MonsterFactory.createWild(speciesId, level, true, !raidBoss, shinyOdds, eliteOdds);
		save();
		notifyListeners();
		return new BattleEngine(save, wild);
	}

	/**
	 * How much higher the level of a boss is because the Randomizer picked it.
	 */
	private int getRandomizerBonus(String speciesId)
	{
		return save.hasRule(ChallengeRule.RANDOMIZER) && SpeciesRegistry.isBoss(speciesId) ? EncounterRandomizer.BOSS_LEVEL_BONUS : 0;
	}

	/**
	 * The lowest level that a banked encounter from a kill of this combat level can have, unless it turns out elite.
	 */
	public int getLowestLevel(MonsterSpecies species, int combatLevel)
	{
		return isFixedLevel(species) ? EncounterLevels.RAID_BOSS_LEVEL
			: EncounterLevels.clampWild(EncounterLevels.getLowest(combatLevel) + getRandomizerBonus(species.getId()));
	}

	public int getHighestLevel(MonsterSpecies species, int combatLevel)
	{
		return isFixedLevel(species) ? EncounterLevels.RAID_BOSS_LEVEL
			: EncounterLevels.clampWild(EncounterLevels.getHighest(combatLevel) + getRandomizerBonus(species.getId()));
	}

	private boolean isFixedLevel(MonsterSpecies species)
	{
		return SpeciesRegistry.isRaidBoss(species.getId()) && !save.hasRule(ChallengeRule.RANDOMIZER);
	}

	/**
	 * Whether nothing keeps the player from starting a battle now.
	 */
	private boolean isReadyForBattle()
	{
		return !inBattle && save.isStarterChosen() && save.getWaitingMonster() == null && hasAlivePartyMember();
	}

	/**
	 * The OSRS combat level that decides the level of the next banked encounter with a species.
	 */
	public int getBankedCombatLevel(String speciesId)
	{
		return getEffectiveCombatLevel(speciesId, save.getBankedCombatLevel(speciesId));
	}

	private static int getEffectiveCombatLevel(String speciesId, int combatLevel)
	{
		return combatLevel > 0 ? combatLevel : SpeciesRegistry.getCombatLevel(speciesId);
	}

	public BattleEngine startRoamingEncounter(int shinyOdds, int eliteOdds)
	{
		if (!isReadyForBattle() || save.getRoamingSpeciesId() == null)
		{
			return null;
		}
		String speciesId = save.getRoamingSpeciesId();
		save.setRoamingSpeciesId(null);
		int level = EncounterLevels.roll(SpeciesRegistry.getCombatLevel(speciesId), rng);
		MonsterInstance wild = MonsterFactory.createWild(speciesId, level, true, true, shinyOdds, eliteOdds);
		save();
		notifyListeners();
		return new BattleEngine(save, wild);
	}

	public BattleEngine startTrainerBattle(String trainerId)
	{
		return startTrainerBattle(GymRegistry.get(trainerId));
	}

	public BattleEngine startTrainerBattle(TrainerData trainer)
	{
		if (!isReadyForBattle() || trainer == null || getTrainerToBeatFirst(trainer) != null
			|| !ArenaTrials.getMissing(save, trainer).isEmpty() || getMinutesUntilReady(trainer) > 0)
		{
			return null;
		}
		return new BattleEngine(save, trainer, TrainerTeamBuilder.build(trainer));
	}

	/**
	 * The arena leader or Grandmaster that has to be beaten before the given trainer accepts a battle, or null.
	 */
	public TrainerData getTrainerToBeatFirst(TrainerData trainer)
	{
		return GymRegistry.getTrainerToBeatFirst(trainer, save);
	}

	/**
	 * How many minutes a trainer rests after losing a battle.
	 */
	public int getCooldown(TrainerData trainer)
	{
		if (trainer.isSlayerMaster())
		{
			return 0;
		}
		return Math.max(0, trainer.isLeader() ? config.gymCooldown() : config.trainerCooldown());
	}

	/**
	 * How many minutes a trainer still rests after a lost battle, or 0 if they are ready for another one.
	 */
	public int getMinutesUntilReady(TrainerData trainer)
	{
		long left = save.getTrainerDefeatTime(trainer.getId()) + TimeUnit.MINUTES.toMillis(getCooldown(trainer))
			- System.currentTimeMillis();
		return left <= 0 ? 0 : (int) TimeUnit.MILLISECONDS.toMinutes(left - 1) + 1;
	}

	/**
	 * Compares the inventory to its last state and auto-grants RuneBalls, food & potions
	 * when gaining skilling items (bars, ores, cooked food, potions) outside of a bank.
	 * Returns a list of human-readable reward notifications for chat feedback.
	 */
	public List<String> updateInventoryCache(ItemContainer inv)
	{
		List<String> rewards = new ArrayList<>();
		if (inv == null)
		{
			previousInventoryCounts.clear();
			inventoryInitialized = false;
			return rewards;
		}
		Map<Integer, Integer> currentCounts = new HashMap<>();
		for (Item item : inv.getItems())
		{
			if (item != null && item.getQuantity() > 0)
			{
				currentCounts.merge(item.getId(), item.getQuantity(), Integer::sum);
			}
		}

		// Grant skilling rewards only after first baseline snapshot and NOT while banking
		if (inventoryInitialized && !atBank && save.isStarterChosen())
		{
			boolean changed = false;
			for (Map.Entry<Integer, Integer> entry : currentCounts.entrySet())
			{
				int itemId = entry.getKey();
				int prev = previousInventoryCounts.getOrDefault(itemId, 0);
				int delta = entry.getValue() - prev;
				if (delta <= 0 || delta > 28)
				{
					continue;
				}

				BallTier barBall = ItemRegistry.getBallForBar(itemId);
				if (barBall != null)
				{
					save.addBall(barBall, delta);
					rewards.add("+" + delta + " " + barBall.getDisplayName());
					changed = true;
					continue;
				}

				BallTier oreBall = ItemRegistry.getBallForOre(itemId);
				if (oreBall != null)
				{
					int awarded = save.addOreProgress(oreBall, delta);
					if (awarded > 0)
					{
						rewards.add("+" + awarded + " " + oreBall.getDisplayName());
					}
					changed = true;
					continue;
				}

				String bagItemId = ItemRegistry.getBagItemForOsrsItem(itemId);
				if (bagItemId != null)
				{
					ItemDefinition def = ItemRegistry.get(bagItemId);
					if (def != null)
					{
						save.addItem(bagItemId, delta);
						rewards.add("+" + delta + " " + def.getName());
						changed = true;
					}
				}
			}
			if (changed)
			{
				save();
			}
		}

		previousInventoryCounts = currentCounts;
		inventoryInitialized = true;
		notifyListeners();
		return rewards;
	}

	public void resetInventoryBaseline()
	{
		inventoryInitialized = false;
		previousInventoryCounts.clear();
	}

	public void awardBall(BallTier tier)
	{
		save.addBall(tier, 1);
		save();
		notifyListeners();
	}

	/**
	 * Buys balls from a shop. Buys nothing if the player can't afford all of them.
	 */
	public boolean buyBall(BallTier tier, int amount)
	{
		if (!payShop(tier.getShopPrice(), ItemLocks.getRequiredCrests(save, tier), amount))
		{
			return false;
		}
		save.addBall(tier, amount);
		save();
		notifyListeners();
		return true;
	}

	/**
	 * Buys items from a shop. Buys nothing if the player can't afford all of them.
	 */
	public boolean buyShopItem(String itemId, int amount)
	{
		ItemDefinition def = ItemRegistry.get(itemId);
		if (def == null || !payShop(def.getShopPrice(), ItemLocks.getRequiredCrests(save, def), amount))
		{
			return false;
		}
		save.addItem(itemId, amount);
		save();
		notifyListeners();
		return true;
	}

	private boolean payShop(int price, int requiredBadges, int amount)
	{
		if (price <= 0 || amount <= 0 || save.getBadges().size() < requiredBadges || save.getCoins() < (long) price * amount)
		{
			return false;
		}
		save.addCoins(-price * amount);
		return true;
	}

	/**
	 * Trades Slayer points for a reward. Returns false if the player has too few.
	 */
	public boolean buySlayerReward(SlayerRewards.Reward reward)
	{
		if (save.getSlayerPoints() < reward.getCost())
		{
			return false;
		}
		save.addSlayerPoints(-reward.getCost());
		if (reward.getBall() != null)
		{
			save.addBall(reward.getBall(), 1);
		}
		else
		{
			save.addItem(reward.getItem().getId(), 1);
			ItemLocks.unlock(save, reward.getItem());
		}
		save();
		notifyListeners();
		return true;
	}

	/**
	 * Sells balls to a shop. Returns the coins received.
	 */
	public int sellBall(BallTier tier, int amount)
	{
		int sold = 0;
		while (sold < amount && save.consumeBall(tier))
		{
			sold++;
		}
		return receiveSale(sold * tier.getSellPrice());
	}

	/**
	 * Sells bag items to a shop. Returns the coins received.
	 */
	public int sellItem(String itemId, int amount)
	{
		int sold = 0;
		while (sold < amount && save.consumeItem(itemId))
		{
			sold++;
		}
		return receiveSale(sold * ItemRegistry.get(itemId).getSellPrice());
	}

	private int receiveSale(int coins)
	{
		save.addCoins(coins);
		save();
		notifyListeners();
		return coins;
	}

	/**
	 * Gives a monster a nickname. An empty name gives it back the name of its species.
	 */
	public void rename(MonsterInstance mon, String name)
	{
		String shortened = cleanName(name, MAX_NAME_LENGTH);
		mon.setNickname(shortened.isEmpty() ? null : shortened);
		save();
		notifyListeners();
	}

	private static String cleanName(String name, int maxLength)
	{
		String cleaned = UNSAFE_NAME_CHARACTERS.matcher(name).replaceAll("").trim();
		return cleaned.substring(0, Math.min(maxLength, cleaned.length())).trim();
	}

	/**
	 * Releases a party member forever. Its held item stays in the bag. The last monster of the party can't be released.
	 */
	public boolean release(MonsterInstance mon)
	{
		if (inBattle || save.getParty().size() <= 1 || !save.getParty().remove(mon))
		{
			return false;
		}
		returnHeldItem(mon);
		save();
		notifyListeners();
		return true;
	}

	private void returnHeldItem(MonsterInstance mon)
	{
		if (mon.getHeldItemId() != null)
		{
			save.addItem(mon.getHeldItemId(), 1);
			mon.setHeldItemId(null);
		}
	}

	/**
	 * Gives the caught monster that has no place the one of a party member, which is released forever.
	 * Without a party member, the caught one is let go instead.
	 */
	public void placeWaitingMonster(MonsterInstance released)
	{
		MonsterInstance waiting = save.getWaitingMonster();
		int index = save.getParty().indexOf(released);
		if (waiting == null || inBattle || released != null && index < 0)
		{
			return;
		}
		if (released != null)
		{
			returnHeldItem(released);
			save.getParty().set(index, waiting);
		}
		save.setWaitingMonster(null);
		save();
		notifyListeners();
	}

	/**
	 * Uses an Unlock Scroll on a RuneTamer item, which also gives the player one of it.
	 */
	public boolean useUnlockScroll(ItemDefinition item)
	{
		if (ItemLocks.isUnlocked(save, item) || !save.consumeItem(ItemRegistry.UNLOCK_SCROLL))
		{
			return false;
		}
		ItemLocks.unlock(save, item);
		save.addItem(item.getId(), 1);
		save();
		notifyListeners();
		return true;
	}

	/**
	 * Uses an Unlock Scroll on a kind of orb, which also gives the player one of it.
	 */
	public boolean useUnlockScroll(BallTier orb)
	{
		if (ItemLocks.isUnlocked(save, orb) || !save.consumeItem(ItemRegistry.UNLOCK_SCROLL))
		{
			return false;
		}
		ItemLocks.unlock(save, orb);
		save.addBall(orb, 1);
		save();
		notifyListeners();
		return true;
	}

	/**
	 * Uses an Unlock Scroll on an OSRS item.
	 */
	public boolean useUnlockScroll(int osrsItemId)
	{
		if (save.getItemCount(ItemRegistry.UNLOCK_SCROLL) == 0 || !ItemLocks.unlockOsrsItem(save, osrsItemId))
		{
			return false;
		}
		save.consumeItem(ItemRegistry.UNLOCK_SCROLL);
		save();
		notifyListeners();
		return true;
	}

	/**
	 * Unlocks the OSRS items that a monster dropped. Returns those that were not dropped before.
	 */
	public List<Integer> unlockDrops(Collection<Integer> itemIds)
	{
		List<Integer> unlocked = new ArrayList<>();
		for (int itemId : itemIds)
		{
			if (save.isStarterChosen() && ItemLocks.unlockOsrsItem(save, itemId))
			{
				unlocked.add(itemId);
			}
		}
		if (!unlocked.isEmpty())
		{
			save();
			notifyListeners();
		}
		return unlocked;
	}

	/**
	 * Moves the held item of a monster to another one, which gives its own in return.
	 */
	public void swapHeldItems(MonsterInstance from, MonsterInstance to)
	{
		String moved = from.getHeldItemId();
		from.setHeldItemId(to.getHeldItemId());
		to.setHeldItemId(moved);
		save();
		notifyListeners();
	}

	/**
	 * Puts the held item of a monster in the bag.
	 */
	public void unequipHeldItem(MonsterInstance mon)
	{
		if (mon.getHeldItemId() != null)
		{
			returnHeldItem(mon);
			save();
			notifyListeners();
		}
	}

	public boolean equipHeldItem(int partyIndex, String itemId)
	{
		if (partyIndex < 0 || partyIndex >= save.getParty().size())
		{
			return false;
		}
		ItemDefinition def = ItemRegistry.get(itemId);
		if (def == null || def.getCategory() != ItemDefinition.Category.HELD_ITEM || !ItemLocks.isUnlocked(save, def))
		{
			return false;
		}
		if (!save.consumeItem(itemId))
		{
			return false;
		}
		MonsterInstance mon = save.getParty().get(partyIndex);
		if (mon.getHeldItemId() != null)
		{
			save.addItem(mon.getHeldItemId(), 1);
		}
		mon.setHeldItemId(itemId);
		save();
		notifyListeners();
		return true;
	}

	public boolean teachScrollMove(int partyIndex, String itemId)
	{
		return teachScrollMove(partyIndex, itemId, 0);
	}

	public boolean teachScrollMove(int partyIndex, String itemId, int replaceSlotIndex)
	{
		if (partyIndex < 0 || partyIndex >= save.getParty().size())
		{
			return false;
		}
		ItemDefinition def = ItemRegistry.get(itemId);
		if (def == null || def.getCategory() != ItemDefinition.Category.TEACHABLE_SCROLL || def.getTeachesMoveId() == null
			|| !ItemLocks.isUnlocked(save, def))
		{
			return false;
		}
		MonsterInstance mon = save.getParty().get(partyIndex);
		for (MoveSlot slot : mon.getMoves())
		{
			if (slot.getMoveId().equals(def.getTeachesMoveId()))
			{
				return false;
			}
		}
		if (!save.consumeItem(itemId))
		{
			return false;
		}
		Move move = MoveRegistry.get(def.getTeachesMoveId());
		if (mon.getMoves().size() < 4)
		{
			mon.getMoves().add(new MoveSlot(move.getId(), move.getMaxPp()));
		}
		else
		{
			int safeIdx = Math.max(0, Math.min(3, replaceSlotIndex));
			mon.getMoves().set(safeIdx, new MoveSlot(move.getId(), move.getMaxPp()));
		}
		save();
		notifyListeners();
		return true;
	}

	/**
	 * The moves a monster can switch to: those its species learns up to its level and that it does not know.
	 */
	public static List<Move> getLearnableMoves(MonsterInstance mon)
	{
		List<Move> moves = new ArrayList<>();
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		for (Map.Entry<Integer, String> learned : species.getLearnset().entrySet())
		{
			boolean known = mon.getMoves().stream().anyMatch(slot -> slot.getMoveId().equals(learned.getValue()));
			if (learned.getKey() <= mon.getLevel() && !known)
			{
				moves.add(MoveRegistry.get(learned.getValue()));
			}
		}
		return moves;
	}

	/**
	 * Teaches a learnable move, in place of the given slot if the monster already knows 4 moves.
	 */
	public void changeMove(MonsterInstance mon, Move move, int slotIndex)
	{
		MoveSlot slot = new MoveSlot(move.getId(), move.getMaxPp());
		if (mon.getMoves().size() < 4)
		{
			mon.getMoves().add(slot);
		}
		else
		{
			// Used PP stays used, so switching moves is no way to restore them
			MoveSlot replaced = mon.getMoves().get(slotIndex);
			slot.setCurrentPp(move.getMaxPp() * replaced.getCurrentPp() / replaced.getMaxPp());
			mon.getMoves().set(slotIndex, slot);
		}
		save();
		notifyListeners();
	}

	/**
	 * Uses a Gilded Shard on a monster. Returns null, and keeps the shard, if the conditions of none of its
	 * hidden evolutions are met.
	 */
	public EvolutionEvent triggerHiddenEvolution(MonsterInstance mon)
	{
		Evolution evolution = EvolutionRegistry.findHiddenEvolution(mon, save, location, LocalTime.now());
		if (evolution == null || !save.consumeItem("gilded_shard"))
		{
			return null;
		}
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		MonsterSpecies target = SpeciesRegistry.get(evolution.getToId());
		EvolutionEvent event = new EvolutionEvent(mon.getDisplayName(species), species, target, mon.isShiny());
		MonsterFactory.evolve(mon, target);
		save.recordCaught(target.getId(), mon.isShiny());
		save();
		notifyListeners();
		return event;
	}

	public void setEvolutionStopped(MonsterInstance mon, boolean stopped)
	{
		mon.setEvolutionStopped(stopped);
		save();
		notifyListeners();
	}

	public boolean isInBattle()
	{
		return inBattle;
	}

	public void setInBattle(boolean inBattle)
	{
		this.inBattle = inBattle;
	}

	public WorldPoint getLocation()
	{
		return location;
	}

	public void setLocation(WorldPoint location)
	{
		this.location = location;
	}

	public boolean isAtBank()
	{
		return atBank;
	}

	public void setAtBank(boolean atBank)
	{
		if (this.atBank != atBank)
		{
			this.atBank = atBank;
			notifyListeners();
		}
	}

	public boolean depositToStorage(int partyIndex)
	{
		if (save.hasRule(ChallengeRule.UIM) || save.getParty().size() <= 1 || partyIndex < 0 || partyIndex >= save.getParty().size())
		{
			return false;
		}
		MonsterInstance mon = save.getParty().remove(partyIndex);
		save.getStorage().add(mon);
		save();
		notifyListeners();
		return true;
	}

	public boolean withdrawFromStorage(int storageIndex)
	{
		if (save.getParty().size() >= 6 || storageIndex < 0 || storageIndex >= save.getStorage().size())
		{
			return false;
		}
		MonsterInstance mon = save.getStorage().remove(storageIndex);
		save.getParty().add(mon);
		save();
		notifyListeners();
		return true;
	}

	public void moveToLead(int partyIndex)
	{
		if (partyIndex <= 0 || partyIndex >= save.getParty().size())
		{
			return;
		}
		MonsterInstance picked = save.getParty().remove(partyIndex);
		save.getParty().add(0, picked);
		save();
		notifyListeners();
	}
}
