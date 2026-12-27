package com.runetamer.service;

import com.google.gson.Gson;
import com.runetamer.battle.BattleEngine;
import com.runetamer.battle.MonsterFactory;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.ItemRegistry.CraftingRecipe;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.TrainerData;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.client.config.ConfigManager;

@Slf4j
@Singleton
public class GameStateManager
{
	private static final String CONFIG_GROUP = "runetamer";
	private static final String SAVE_KEY = "playerSaveJson";

	private final ConfigManager configManager;
	private final Gson gson;
	private final Random rng = new Random();
	private final List<Runnable> listeners = new ArrayList<>();

	private PlayerSave save = new PlayerSave();
	private volatile Set<Integer> cachedInventoryItemIds = Collections.emptySet();

	@Inject
	public GameStateManager(ConfigManager configManager, Gson gson)
	{
		this.configManager = configManager;
		this.gson = gson;
	}

	public void load()
	{
		try
		{
			String json = configManager.getConfiguration(CONFIG_GROUP, SAVE_KEY);
			if (json != null && !json.isEmpty())
			{
				PlayerSave loaded = gson.fromJson(json, PlayerSave.class);
				if (loaded != null)
				{
					loaded.ensureDefaults();
					this.save = loaded;
					log.debug("Loaded RuneTamer save: {} party, {} coins", save.getParty().size(), save.getCoins());
					notifyListeners();
					return;
				}
			}
		}
		catch (Exception e)
		{
			log.debug("Failed to load RuneTamer save, starting fresh: {}", e.getMessage());
		}
		this.save = new PlayerSave();
		notifyListeners();
	}

	public void save()
	{
		try
		{
			String json = gson.toJson(save);
			configManager.setConfiguration(CONFIG_GROUP, SAVE_KEY, json);
		}
		catch (Exception e)
		{
			log.debug("Failed to persist RuneTamer save: {}", e.getMessage());
		}
	}

	public void resetSave()
	{
		this.save = new PlayerSave();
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
		save.getRuneDexSeen().add(speciesId);
		save.getRuneDexCaught().add(speciesId);
		save.grantStarterSupplies();
		save.setStarterChosen(true);
		save();
		notifyListeners();
	}

	public void healAllParty()
	{
		for (MonsterInstance mon : save.getParty())
		{
			if (save.isChallengeModeNuzlocke() && mon.isFainted())
			{
				continue;
			}
			MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
			if (species != null)
			{
				mon.healFull(species);
			}
		}
		save();
		notifyListeners();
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

	public void grantBankedEncounter(String speciesId, int amount)
	{
		save.addBankedEncounter(speciesId, amount);
		save.getRuneDexSeen().add(speciesId);
		save.incrementTotalKills();
		save();
		notifyListeners();
	}

	public void rollRoamingSpawn()
	{
		List<MonsterSpecies> roamers = SpeciesRegistry.getRoaming();
		if (!roamers.isEmpty())
		{
			MonsterSpecies picked = roamers.get(rng.nextInt(roamers.size()));
			save.setRoamingSpeciesId(picked.getId());
			save();
			notifyListeners();
		}
	}

	public BattleEngine startBankedEncounter(String speciesId, int shinyOdds, int eliteOdds)
	{
		if (!save.isStarterChosen() || !hasAlivePartyMember())
		{
			return null;
		}
		if (!save.consumeBankedEncounter(speciesId))
		{
			return null;
		}
		int avgLevel = getAveragePartyLevel();
		int level = Math.max(3, Math.min(99, avgLevel + rng.nextInt(5) - 2));
		MonsterInstance wild = MonsterFactory.createWild(speciesId, level, true, true, shinyOdds, eliteOdds);
		save();
		notifyListeners();
		return new BattleEngine(save, wild);
	}

	public BattleEngine startPracticeEncounter(String speciesId, int shinyOdds, int eliteOdds)
	{
		if (!save.isStarterChosen() || !hasAlivePartyMember())
		{
			return null;
		}
		int level = Math.max(3, getAveragePartyLevel() - 1 + rng.nextInt(3));
		MonsterInstance wild = MonsterFactory.createWild(speciesId, level, true, true, shinyOdds, eliteOdds);
		return new BattleEngine(save, wild);
	}

	public BattleEngine startRoamingEncounter(int shinyOdds, int eliteOdds)
	{
		if (!save.isStarterChosen() || !hasAlivePartyMember() || save.getRoamingSpeciesId() == null)
		{
			return null;
		}
		String speciesId = save.getRoamingSpeciesId();
		save.setRoamingSpeciesId(null);
		int level = Math.max(20, getAveragePartyLevel() + 3);
		MonsterInstance wild = MonsterFactory.createWild(speciesId, level, true, true, shinyOdds, eliteOdds);
		save();
		notifyListeners();
		return new BattleEngine(save, wild);
	}

	public BattleEngine startMythicLureEncounter(int shinyOdds)
	{
		if (!save.isStarterChosen() || !hasAlivePartyMember())
		{
			return null;
		}
		if (!save.consumeItem("mythic_lure"))
		{
			return null;
		}
		List<MonsterSpecies> mythics = SpeciesRegistry.getMythics();
		MonsterSpecies picked = mythics.get(rng.nextInt(mythics.size()));
		int level = Math.max(40, getAveragePartyLevel() + 5);
		MonsterInstance mythic = MonsterFactory.createWild(picked.getId(), level, true, false, shinyOdds, 0);
		save();
		notifyListeners();
		return new BattleEngine(save, mythic);
	}

	public BattleEngine startTrainerBattle(String trainerId)
	{
		return startTrainerBattle(GymRegistry.get(trainerId));
	}

	public BattleEngine startTrainerBattle(TrainerData trainer)
	{
		if (!save.isStarterChosen() || !hasAlivePartyMember() || trainer == null)
		{
			return null;
		}
		List<MonsterInstance> team = new ArrayList<>();
		for (TeamEntry entry : trainer.getTeam())
		{
			team.add(MonsterFactory.create(entry.getSpeciesId(), entry.getLevel(), false, entry.isElite()));
		}
		return new BattleEngine(save, trainer, team);
	}

	public boolean craftBallWithCoins(CraftingRecipe recipe)
	{
		if (save.getCoins() < recipe.getCoinCostFallback())
		{
			return false;
		}
		save.addCoins(-recipe.getCoinCostFallback());
		save.addBall(recipe.getResultBall(), 1);
		save();
		notifyListeners();
		return true;
	}

	public void updateInventoryCache(ItemContainer inv)
	{
		if (inv == null)
		{
			cachedInventoryItemIds = Collections.emptySet();
			return;
		}
		Set<Integer> ids = new HashSet<>();
		for (Item item : inv.getItems())
		{
			if (item != null && item.getQuantity() > 0)
			{
				ids.add(item.getId());
			}
		}
		cachedInventoryItemIds = ids;
		notifyListeners();
	}

	public boolean hasOsrsCraftingMaterials(CraftingRecipe recipe)
	{
		Set<Integer> invIds = cachedInventoryItemIds;
		if (invIds.isEmpty())
		{
			return false;
		}
		return containsAny(invIds, recipe.getValidLogIds()) && containsAny(invIds, recipe.getValidOreIds());
	}

	private boolean containsAny(Set<Integer> invIds, int[] ids)
	{
		for (int targetId : ids)
		{
			if (invIds.contains(targetId))
			{
				return true;
			}
		}
		return false;
	}

	public boolean redeemGildedShardForJar()
	{
		if (!save.consumeItem("gilded_shard"))
		{
			return false;
		}
		save.addBall(BallTier.ELITE_GILDED, 1);
		save();
		notifyListeners();
		return true;
	}

	public boolean buyShopItem(String itemId)
	{
		ItemDefinition def = ItemRegistry.get(itemId);
		if (def == null || def.getShopPrice() <= 0 || save.getCoins() < def.getShopPrice())
		{
			return false;
		}
		save.addCoins(-def.getShopPrice());
		save.addItem(itemId, 1);
		save();
		notifyListeners();
		return true;
	}

	public boolean equipHeldItem(int partyIndex, String itemId)
	{
		if (partyIndex < 0 || partyIndex >= save.getParty().size())
		{
			return false;
		}
		ItemDefinition def = ItemRegistry.get(itemId);
		if (def == null || def.getCategory() != ItemDefinition.Category.HELD_ITEM)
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
		if (partyIndex < 0 || partyIndex >= save.getParty().size())
		{
			return false;
		}
		ItemDefinition def = ItemRegistry.get(itemId);
		if (def == null || def.getCategory() != ItemDefinition.Category.TEACHABLE_SCROLL || def.getTeachesMoveId() == null)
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
			mon.getMoves().set(0, new MoveSlot(move.getId(), move.getMaxPp()));
		}
		save();
		notifyListeners();
		return true;
	}

	public boolean triggerHiddenEvolution(int partyIndex)
	{
		if (partyIndex < 0 || partyIndex >= save.getParty().size())
		{
			return false;
		}
		MonsterInstance mon = save.getParty().get(partyIndex);
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		if (species == null || species.getHiddenEvolutionId() == null)
		{
			return false;
		}
		if (!save.consumeItem("gilded_shard"))
		{
			return false;
		}
		MonsterSpecies target = SpeciesRegistry.get(species.getHiddenEvolutionId());
		if (target == null)
		{
			return false;
		}
		mon.setSpeciesId(target.getId());
		save.getRuneDexSeen().add(target.getId());
		save.getRuneDexCaught().add(target.getId());
		mon.healFull(target);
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

	public int getAveragePartyLevel()
	{
		if (save.getParty().isEmpty())
		{
			return 5;
		}
		int sum = 0;
		for (MonsterInstance mon : save.getParty())
		{
			sum += mon.getLevel();
		}
		return Math.max(1, sum / save.getParty().size());
	}
}
