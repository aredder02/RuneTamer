package com.runetamer.ui;

import com.runetamer.battle.BattleEngine;
import com.runetamer.battle.EncounterLevels;
import com.runetamer.battle.Leveling;
import com.runetamer.battle.MonsterFactory;
import com.runetamer.battle.TrainerTeamBuilder;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.NpcTrainerRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.StatusCondition;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * The chat commands for testing, which are only available in debug mode. They change the save directly.
 */
public class DebugCommands
{
	private static final int MAX_AMOUNT = 1_000_000;
	private static final int PARTY_SIZE = 6;

	private static final List<String> HELP = Arrays.asList(
		"token (monster|bosses|all) [amount] [combat level] - bank encounter tokens",
		"kill (monster) [combat level] - as if you had killed it in OSRS",
		"roamer [monster] - let a Wilderness boss or another monster roam",
		"battle (monster) [level] [elite] [radiant] - start a wild battle",
		"challenge (tamer) - battle a tamer or leader from anywhere",
		"arena, slayer or champion [number|name] - battle an arena leader, Slayer master or Grandmaster. Without a number it is the next one",
		"add (monster) [level] [radiant] - add a monster to your party or storage",
		"xp (amount), level (level), hp (amount), status (condition) - change your lead monster",
		"coins (amount), points (amount) - get coins or Slayer points",
		"orb (orb|all) [amount], item (item|all) [amount] - get orbs or items",
		"crests (number), grandmasters (number) - set how many leaders you have beaten",
		"heal - heal the party and refill your free heals",
		"rested - let all tamers battle again at once",
		"alert (token|elite|radiant|roamer|storage|gilded|thirdage) - show an alert",
		"sound (number) - play a sound of the game");

	/** The words of a command, with the numbers at the end and the words elite and radiant taken out. */
	private static final class Arguments
	{
		private final List<Integer> numbers = new ArrayList<>();
		private final String name;
		private final boolean elite;
		private final boolean radiant;

		private Arguments(List<String> words)
		{
			List<String> left = new ArrayList<>(words);
			elite = left.removeIf("elite"::equalsIgnoreCase);
			radiant = left.removeIf("radiant"::equalsIgnoreCase);
			while (!left.isEmpty() && left.get(left.size() - 1).matches("\\d{1,9}"))
			{
				numbers.add(0, Integer.parseInt(left.remove(left.size() - 1)));
			}
			name = String.join(" ", left);
		}

		private int getNumber(int index, int fallback)
		{
			return index < numbers.size() ? Math.min(MAX_AMOUNT, numbers.get(index)) : fallback;
		}
	}

	private final GameStateManager gameState;
	private final Consumer<BattleEngine> battleOpener;
	private final Consumer<EvolutionEvent> evolutionListener;

	/**
	 * The evolution listener is given null if a monster gained XP without evolving.
	 */
	public DebugCommands(GameStateManager gameState, Consumer<BattleEngine> battleOpener, Consumer<EvolutionEvent> evolutionListener)
	{
		this.evolutionListener = evolutionListener;
		this.gameState = gameState;
		this.battleOpener = battleOpener;
	}

	/**
	 * Runs a command and returns what to tell the player. Must be called on the Swing thread.
	 */
	public List<String> run(String[] words)
	{
		if (words.length == 0 || "help".equalsIgnoreCase(words[0]))
		{
			return HELP;
		}
		if (!gameState.getSave().isStarterChosen())
		{
			return Collections.singletonList("Choose a starter first.");
		}
		String answer = run(words[0].toLowerCase(Locale.ROOT), new Arguments(Arrays.asList(words).subList(1, words.length)));
		gameState.save();
		gameState.notifyListeners();
		return Collections.singletonList(answer);
	}

	private String run(String command, Arguments args)
	{
		PlayerSave save = gameState.getSave();
		switch (command)
		{
			case "token":
				return giveTokens(args);
			case "roamer":
				return spawnRoamer(args);
			case "battle":
				return startWildBattle(args);
			case "challenge":
				return startTrainerBattle(args);
			case "arena":
				return startLeaderBattle(TrainerData.Kind.CITY_GYM, args);
			case "slayer":
				return startLeaderBattle(TrainerData.Kind.SLAYER_GYM, args);
			case "champion":
				return startLeaderBattle(TrainerData.Kind.ELITE_FOUR, args);
			case "add":
				return addMonster(args);
			case "xp":
			case "level":
			case "hp":
			case "status":
				return changeLead(command, args);
			case "coins":
				save.addCoins(args.getNumber(0, 10_000));
				return "You now have " + save.getCoins() + " coins.";
			case "points":
				save.addSlayerPoints(args.getNumber(0, 100));
				return "You now have " + save.getSlayerPoints() + " Slayer points.";
			case "orb":
				return giveOrbs(args);
			case "item":
				return giveItems(args);
			case "crests":
				return setCrests(args.getNumber(0, GymRegistry.getBadgeCount()));
			case "grandmasters":
				return setGrandmasters(args.getNumber(0, GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR).size()));
			case "heal":
				return heal();
			case "rested":
				save.clearTrainerDefeatTimes();
				return "All tamers are ready for another battle.";
			default:
				return "Unknown command. Type ::rt help to list them.";
		}
	}

	/**
	 * Finds something by its name, or by the first one that starts with it.
	 */
	private static <T> T find(Iterable<T> all, Function<T, String> name, String wanted)
	{
		String simple = simplify(wanted);
		if (simple.isEmpty())
		{
			return null;
		}
		T closest = null;
		for (T one : all)
		{
			String candidate = simplify(name.apply(one));
			if (candidate.equals(simple))
			{
				return one;
			}
			if (closest == null && candidate.startsWith(simple))
			{
				closest = one;
			}
		}
		return closest;
	}

	private static String simplify(String name)
	{
		return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	public static MonsterSpecies findSpecies(String name)
	{
		return find(SpeciesRegistry.all(), MonsterSpecies::getName, name);
	}

	private static String unknown(String kind, String name)
	{
		return name.isEmpty() ? "Which " + kind + "? Type ::rt help for examples." : "There is no " + kind + " called " + name + ".";
	}

	private String giveTokens(Arguments args)
	{
		int amount = Math.max(1, args.getNumber(0, 1));
		int combatLevel = args.getNumber(1, 0);
		List<MonsterSpecies> chosen = new ArrayList<>();
		if ("all".equalsIgnoreCase(args.name) || "bosses".equalsIgnoreCase(args.name))
		{
			for (MonsterSpecies species : SpeciesRegistry.all())
			{
				if ("all".equalsIgnoreCase(args.name) || SpeciesRegistry.isBoss(species.getId()))
				{
					chosen.add(species);
				}
			}
		}
		else if (findSpecies(args.name) != null)
		{
			chosen.add(findSpecies(args.name));
		}
		else
		{
			return unknown("monster", args.name);
		}
		PlayerSave save = gameState.getSave();
		for (MonsterSpecies species : chosen)
		{
			save.addBankedEncounter(species.getId(), amount);
			for (int i = 0; combatLevel > 0 && i < Math.min(amount, 100); i++)
			{
				save.addBankedCombatLevel(species.getId(), combatLevel);
			}
			save.getRuneDexSeen().add(species.getId());
		}
		return "Banked " + amount + " of " + (chosen.size() == 1 ? chosen.get(0).getName() : chosen.size() + " monsters each") + ".";
	}

	private String spawnRoamer(Arguments args)
	{
		if (args.name.isEmpty())
		{
			return gameState.spawnRoamer().getName() + " is roaming now.";
		}
		MonsterSpecies species = findSpecies(args.name);
		if (species == null)
		{
			return unknown("monster", args.name);
		}
		gameState.getSave().setRoamingSpeciesId(species.getId());
		return species.getName() + " is roaming now.";
	}

	/**
	 * Why no battle can start now, or null.
	 */
	private String getBattleObstacle()
	{
		return gameState.isInBattle() ? "Finish your battle first."
			: gameState.hasAlivePartyMember() ? null : "Your party is knocked out. Use ::rt heal first.";
	}

	private String startWildBattle(Arguments args)
	{
		MonsterSpecies species = findSpecies(args.name);
		if (species == null || getBattleObstacle() != null)
		{
			return species == null ? unknown("monster", args.name) : getBattleObstacle();
		}
		int level = clampLevel(args.getNumber(0, EncounterLevels.fromCombatLevel(SpeciesRegistry.getCombatLevel(species.getId()))));
		battleOpener.accept(new BattleEngine(gameState.getSave(), MonsterFactory.create(species.getId(), level, args.radiant, args.elite)));
		return "Started a battle with " + species.getName() + " Lv." + level + ".";
	}

	private String startTrainerBattle(Arguments args)
	{
		TrainerData trainer = NpcTrainerRegistry.matchNpc(args.name);
		return trainer == null ? unknown("tamer", args.name) : startTrainerBattle(trainer);
	}

	/**
	 * Battles a leader by its place in the order, by its name, or the first one that is not beaten yet.
	 */
	private String startLeaderBattle(TrainerData.Kind kind, Arguments args)
	{
		List<TrainerData> leaders = GymRegistry.getByKind(kind);
		if (!args.name.isEmpty())
		{
			String wanted = simplify(args.name);
			return leaders.stream().filter(leader -> simplify(leader.getNpcNames() + leader.getTitle()).contains(wanted)).findFirst()
				.map(this::startTrainerBattle).orElseGet(() -> unknown("leader", args.name));
		}
		if (args.numbers.isEmpty())
		{
			return startTrainerBattle(leaders.stream().filter(leader -> !gameState.getSave().hasBeaten(leader)).findFirst().orElse(leaders.get(0)));
		}
		int number = args.getNumber(0, 1);
		return number < 1 || number > leaders.size() ? "Choose a number from 1 to " + leaders.size() + "." : startTrainerBattle(leaders.get(number - 1));
	}

	private String startTrainerBattle(TrainerData trainer)
	{
		if (getBattleObstacle() != null)
		{
			return getBattleObstacle();
		}
		battleOpener.accept(new BattleEngine(gameState.getSave(), trainer, TrainerTeamBuilder.build(trainer)));
		return "Started a battle with " + trainer.getName() + ".";
	}

	private static int clampLevel(int level)
	{
		return Math.max(1, Math.min(MonsterInstance.MAX_LEVEL, level));
	}

	private String addMonster(Arguments args)
	{
		MonsterSpecies species = findSpecies(args.name);
		if (species == null)
		{
			return unknown("monster", args.name);
		}
		PlayerSave save = gameState.getSave();
		int level = clampLevel(args.getNumber(0, 50));
		boolean partyFull = save.getParty().size() >= PARTY_SIZE;
		if (partyFull && save.hasRule(ChallengeRule.UIM))
		{
			return "Your party is full, and you have no storage in UIM Mode.";
		}
		(partyFull ? save.getStorage() : save.getParty()).add(MonsterFactory.create(species.getId(), level, args.radiant, false));
		save.recordCaught(species.getId(), args.radiant);
		return species.getName() + " Lv." + level + (partyFull ? " is in your storage." : " joined your party.");
	}

	private String changeLead(String command, Arguments args)
	{
		if (gameState.isInBattle())
		{
			return "Finish your battle first.";
		}
		if (gameState.getSave().getParty().isEmpty())
		{
			return "Your party is empty.";
		}
		MonsterInstance lead = gameState.getSave().getParty().get(0);
		MonsterSpecies species = SpeciesRegistry.get(lead.getSpeciesId());
		String name = lead.getDisplayName(species);
		if ("status".equals(command))
		{
			StatusCondition status = find(Arrays.asList(StatusCondition.values()), StatusCondition::getDisplayName, args.name);
			if (status == null)
			{
				return unknown("status", args.name);
			}
			lead.setStatus(status);
			return name + " is now " + status.getDisplayName().toLowerCase(Locale.ROOT) + ".";
		}
		if (args.numbers.isEmpty())
		{
			return "Add a number, such as ::rt " + command + " 50.";
		}
		int number = args.getNumber(0, 0);
		if ("hp".equals(command))
		{
			lead.setCurrentHp(Math.min(number, lead.getMaxHp(species)));
			return name + " now has " + lead.getCurrentHp() + " HP.";
		}
		int xp = "xp".equals(command) ? number : MonsterInstance.xpForLevel(clampLevel(number)) - lead.getXp();
		if (xp < 0)
		{
			lead.setLevel(clampLevel(number));
			lead.setXp(MonsterInstance.xpForLevel(lead.getLevel()));
			lead.setCurrentHp(Math.min(lead.getCurrentHp(), lead.getMaxHp(species)));
		}
		else
		{
			evolutionListener.accept(Leveling.grantXp(gameState.getSave(), lead, xp, text ->
			{
			}));
		}
		return name + " is now Lv." + lead.getLevel() + " with " + lead.getXp() + " XP.";
	}

	private String giveOrbs(Arguments args)
	{
		int amount = Math.max(1, args.getNumber(0, 10));
		BallTier orb = find(Arrays.asList(BallTier.values()), BallTier::getDisplayName, args.name);
		if (orb == null && !"all".equalsIgnoreCase(args.name))
		{
			return unknown("orb", args.name);
		}
		for (BallTier tier : orb == null ? BallTier.values() : new BallTier[]{orb})
		{
			gameState.getSave().addBall(tier, amount);
		}
		return "Received " + amount + " " + (orb == null ? "of every orb" : orb.getDisplayName()) + ".";
	}

	private String giveItems(Arguments args)
	{
		int amount = Math.max(1, args.getNumber(0, 1));
		ItemDefinition item = find(ItemRegistry.all(), ItemDefinition::getName, args.name);
		if (item == null && !"all".equalsIgnoreCase(args.name))
		{
			return unknown("item", args.name);
		}
		for (ItemDefinition one : item == null ? ItemRegistry.all() : Collections.singletonList(item))
		{
			gameState.getSave().addItem(one.getId(), amount);
		}
		return "Received " + amount + " " + (item == null ? "of every item" : item.getName()) + ".";
	}

	private String setCrests(int count)
	{
		List<String> crests = gameState.getSave().getBadges();
		List<TrainerData> leaders = GymRegistry.getByKind(TrainerData.Kind.CITY_GYM);
		crests.clear();
		leaders.stream().limit(count).forEach(leader -> crests.add(leader.getBadgeName()));
		return "You now have " + crests.size() + "/" + leaders.size() + " crests.";
	}

	private String setGrandmasters(int count)
	{
		List<String> beaten = gameState.getSave().getEliteFourDefeated();
		List<TrainerData> members = GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR);
		beaten.clear();
		members.stream().limit(count).forEach(member -> beaten.add(member.getId()));
		return "You have now beaten " + beaten.size() + "/" + members.size() + " Grandmasters and champions.";
	}

	private String heal()
	{
		if (gameState.isInBattle())
		{
			return "Finish your battle first.";
		}
		PlayerSave save = gameState.getSave();
		for (MonsterInstance mon : save.getParty())
		{
			mon.healFull(SpeciesRegistry.get(mon.getSpeciesId()));
		}
		for (int i = 0; i < PlayerSave.MAX_HEAL_CHARGES * PlayerSave.KILLS_PER_HEAL_CHARGE; i++)
		{
			save.addHealKill();
		}
		return "Your party is healed, and you have " + save.getHealCharges() + " free heals.";
	}
}
