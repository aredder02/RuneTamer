package com.runetamer.battle;

import com.runetamer.battle.BattleLogEntry.Kind;
import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.Evolution;
import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.FieldEffect;
import com.runetamer.model.HeldEffect;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.Loot;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.MoveTrait;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatChange;
import com.runetamer.model.StatType;
import com.runetamer.model.StatusCondition;
import com.runetamer.model.TrainerData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class BattleEngine
{
	public enum Outcome
	{
		ONGOING,
		VICTORY,
		CAPTURED,
		DEFEAT,
		FLED
	}

	private static final double ELITE_HELD_ITEM_CHANCE = 0.5;
	/** Leaders heal a monster once it falls below this share of its HP, by half of its maximum. */
	private static final double LEADER_HEAL_THRESHOLD = 0.3;
	private static final int LEADER_STATUS_MOVE_PERCENT = 35;
	/** Leaders stop changing a stat once it is this many stages up or down. */
	private static final int LEADER_MAX_STAGE = 2;
	public static final int EV_GAIN = 2;
	public static final int ELITE_EV_GAIN = 4;
	private static final double ELITE_COIN_FACTOR = 2.5;
	/** Coins are scarce early on: monsters drop this share of their coins at the lower level, and all of them at the higher one. */
	private static final double MIN_COIN_SHARE = 0.4;
	private static final int MIN_COIN_LEVEL = 10;
	private static final int FULL_COIN_LEVEL = 60;
	/** The share of its reward that a leader pays for another win. */
	private static final double REMATCH_COIN_SHARE = 0.25;
	private static final double TRAINER_XP_FACTOR = 1.5;
	private static final double SLAYER_MASTER_XP_FACTOR = 2.0;
	/** How many times the usual Slayer points the first win against a Slayer master gives. */
	public static final int FIRST_WIN_POINT_FACTOR = 5;
	private static final double SERUM_CHANCE = 0.15;
	/** The part of the damage of a recoil move, or of the user's HP if it deals none, that hurts its user. */
	private static final int RECOIL_DIVISOR = 4;
	/** What a monster takes of all damage while it gathers power for a move. */
	private static final double CHARGING_DAMAGE = 0.75;
	private static final double WARD_DAMAGE = 0.75;
	private static final int MAX_LOG_ENTRIES = 80;
	private static final StatType[] BATTLE_STATS = {StatType.ATK, StatType.DEF, StatType.MAG_ATK, StatType.MAG_DEF, StatType.SPEED};

	private final Random rng = new Random();
	private final PlayerSave save;
	private final boolean trainerBattle;
	private final TrainerData trainer;
	private final List<MonsterInstance> enemyTeam;
	private int enemyIndex;
	private int leaderHealsLeft;
	private MonsterInstance playerMon;
	private Outcome outcome = Outcome.ONGOING;
	private final List<BattleLogEntry> log = new ArrayList<>();
	private final List<Loot> loot = new ArrayList<>();
	private BallThrow lastThrow;
	private boolean playerHitFlash;
	private boolean enemyHitFlash;
	private BattleAction lastAction;
	private final List<EvolutionEvent> evolutions = new ArrayList<>();
	/** Monsters whose held item already saved them from being knocked out this battle. */
	private final Set<MonsterInstance> endured = new HashSet<>();
	/** Monsters whose Undying ability already saved them this battle. */
	private final Set<MonsterInstance> undying = new HashSet<>();
	/** How many stages the stats of the monsters in battle are raised or lowered. */
	private final Map<MonsterInstance, Map<StatType, Integer>> statStages = new HashMap<>();
	/** The move that a monster gathers power for. */
	private final Map<MonsterInstance, MoveSlot> charging = new HashMap<>();
	/** The turns that the effects on each side of the field still last. */
	private final Map<FieldEffect, Integer> playerField = new EnumMap<>(FieldEffect.class);
	private final Map<FieldEffect, Integer> enemyField = new EnumMap<>(FieldEffect.class);
	private Runnable pendingAction;

	public BattleEngine(PlayerSave save, MonsterInstance wildEnemy)
	{
		this.save = save;
		this.trainerBattle = false;
		this.trainer = null;
		this.enemyTeam = new ArrayList<>();
		this.enemyTeam.add(wildEnemy);
		this.enemyIndex = 0;
		this.playerMon = findFirstAlivePlayerMon();
		markSeen(wildEnemy);
		addLog("You face a wild " + wildEnemy.getDisplayName(getEnemySpecies()) + " (Lv." + wildEnemy.getLevel() + ").");
		enterBattle(wildEnemy, playerMon);
		enterBattle(playerMon, wildEnemy);
	}

	public BattleEngine(PlayerSave save, TrainerData trainer, List<MonsterInstance> team)
	{
		this.save = save;
		this.trainerBattle = true;
		this.trainer = trainer;
		this.leaderHealsLeft = countLeaderHeals(trainer);
		this.enemyTeam = new ArrayList<>(team);
		this.enemyIndex = 0;
		this.playerMon = findFirstAlivePlayerMon();
		markSeen(getEnemyMon());
		addLog(trainer.getName() + " (" + trainer.getTitle() + ") challenges you!");
		addLog(trainer.getName() + " sent out " + getEnemyMon().getDisplayName(getEnemySpecies()) + " (Lv." + getEnemyMon().getLevel() + ")!");
		enterBattle(getEnemyMon(), playerMon);
		enterBattle(playerMon, getEnemyMon());
	}

	private void markSeen(MonsterInstance enemy)
	{
		if (enemy != null)
		{
			save.getRuneDexSeen().add(enemy.getSpeciesId());
		}
	}

	private MonsterInstance findFirstAlivePlayerMon()
	{
		for (MonsterInstance m : save.getParty())
		{
			if (!m.isFainted())
			{
				m.setVengeanceUsed(false);
				return m;
			}
		}
		return save.getParty().isEmpty() ? null : save.getParty().get(0);
	}

	public void executeMoveTurn(int moveSlotIndex)
	{
		if (beginMoveTurn(moveSlotIndex))
		{
			executePendingAction();
		}
	}

	/**
	 * Executes only the first action in a turn.
	 * Returns true if a follow-up action is queued and should be executed after a short delay via executePendingAction().
	 */
	public boolean beginMoveTurn(int moveSlotIndex)
	{
		clearFlashes();
		pendingAction = null;
		if (outcome != Outcome.ONGOING || playerMon == null || playerMon.isFainted())
		{
			return false;
		}
		if (moveSlotIndex < 0 || moveSlotIndex >= playerMon.getMoves().size())
		{
			return false;
		}

		MoveSlot charged = charging.get(playerMon);
		MoveSlot playerSlot = charged != null ? charged : playerMon.getMoves().get(moveSlotIndex);
		if (charged == null && playerSlot.getCurrentPp() <= 0)
		{
			addLog(Kind.FAILED, "No PP left for " + MoveRegistry.get(playerSlot.getMoveId()).getName() + "!");
			return false;
		}
		Move playerMove = MoveRegistry.get(playerSlot.getMoveId());
		MoveSlot enemySlot = chooseEnemyMoveSlot();
		Move enemyMove = enemySlot != null ? MoveRegistry.get(enemySlot.getMoveId()) : MoveRegistry.get("slash");

		// Turn order: Priority first, then Speed
		boolean playerFirst = determinePlayerFirst(playerMove, enemyMove);

		if (playerFirst)
		{
			performAttack(playerMon, getPlayerSpecies(), playerSlot, getEnemyMon(), getEnemySpecies(), true);
			if (checkFainted())
			{
				return false;
			}
			pendingAction = () -> finishTurn(enemySlot);
			return true;
		}
		else
		{
			performEnemyAction(enemySlot);
			if (checkFainted())
			{
				return false;
			}
			pendingAction = () ->
			{
				performAttack(playerMon, getPlayerSpecies(), playerSlot, getEnemyMon(), getEnemySpecies(), true);
				if (!checkFainted())
				{
					finishEndOfTurnStatus();
				}
			};
			return true;
		}
	}

	public boolean hasPendingAction()
	{
		return pendingAction != null;
	}

	public void executePendingAction()
	{
		clearFlashes();
		if (pendingAction == null)
		{
			return;
		}
		Runnable action = pendingAction;
		pendingAction = null;
		if (outcome == Outcome.ONGOING)
		{
			action.run();
		}
	}

	/**
	 * Ends the turn with the action of the enemy.
	 */
	private void finishTurn(MoveSlot enemySlot)
	{
		performEnemyAction(enemySlot);
		if (!checkFainted())
		{
			finishEndOfTurnStatus();
		}
	}

	private void finishEndOfTurnStatus()
	{
		applyEndOfTurnStatus(playerMon, getPlayerSpecies(), true);
		applyEndOfTurnStatus(getEnemyMon(), getEnemySpecies(), false);
		applyField(playerField, playerMon, getPlayerSpecies(), getEnemyMon(), getEnemySpecies(), true);
		applyField(enemyField, getEnemyMon(), getEnemySpecies(), playerMon, getPlayerSpecies(), false);
		checkFainted();
	}

	/**
	 * Handles monsters that were knocked out. Recoil and reflected damage can take down both at once.
	 */
	private boolean checkFainted()
	{
		boolean enemyFainted = checkEnemyFainted();
		boolean playerFainted = outcome == Outcome.ONGOING && checkPlayerFainted();
		return enemyFainted || playerFainted;
	}

	/**
	 * Lets the effects on one side of the field act on the monster there, and run out.
	 */
	private void applyField(Map<FieldEffect, Integer> field, MonsterInstance mon, MonsterSpecies species,
		MonsterInstance foe, MonsterSpecies foeSpecies, boolean isPlayer)
	{
		if (mon == null || field.isEmpty())
		{
			return;
		}
		int maxHp = mon.getMaxHp(species);
		if (field.containsKey(FieldEffect.SEEDS) && !mon.isFainted() && foe != null && !foe.isFainted())
		{
			int drained = Math.min(mon.getCurrentHp(), Math.max(1, maxHp / 12));
			hurt(mon, drained, isPlayer);
			addLog(Kind.STATUS, getName(mon) + " lost " + drained + " HP to the parasitic seeds!");
			heal(foe, foeSpecies, drained, FieldEffect.SEEDS.getDisplayName());
		}
		if (field.containsKey(FieldEffect.BURNING_GROUND) && !mon.isFainted())
		{
			int damage = Math.max(1, maxHp / 10);
			hurt(mon, damage, isPlayer);
			addLog(Kind.STATUS, getName(mon) + " took " + damage + " damage from the burning ground!");
		}
		if (field.containsKey(FieldEffect.HEALING_POOL))
		{
			heal(mon, species, maxHp / 12, FieldEffect.HEALING_POOL.getDisplayName());
		}
		for (FieldEffect effect : new ArrayList<>(field.keySet()))
		{
			if (effect.getTurns() > 0 && field.merge(effect, -1, Integer::sum) <= 0)
			{
				field.remove(effect);
				addLog(effect.getEndMessage(getName(mon)));
			}
		}
	}

	private void hurt(MonsterInstance mon, int damage, boolean isPlayer)
	{
		mon.setCurrentHp(Math.max(0, mon.getCurrentHp() - damage));
		playerHitFlash |= isPlayer;
		enemyHitFlash |= !isPlayer;
	}

	private Map<FieldEffect, Integer> getField(MonsterInstance mon)
	{
		return mon == playerMon ? playerField : enemyField;
	}

	/**
	 * The turns that the effects on the side of the monster still last. Those that do not run out have 0.
	 */
	public Map<FieldEffect, Integer> getFieldEffects(MonsterInstance mon)
	{
		return Collections.unmodifiableMap(getField(mon));
	}

	/**
	 * The move that a monster gathers power for and has to use next, or null.
	 */
	public MoveSlot getChargingMove(MonsterInstance mon)
	{
		return charging.get(mon);
	}

	/**
	 * Lets a move leave its effect on the field. Returns false if it is already there.
	 */
	private boolean placeField(FieldEffect effect, MonsterInstance user, MonsterInstance foe)
	{
		MonsterInstance target = effect.isOnFoe() ? foe : user;
		if (getField(target).putIfAbsent(effect, effect.getTurns()) != null)
		{
			return false;
		}
		addLog(effect.isOnFoe() ? Kind.STATUS : Kind.HEAL, effect.getStartMessage(getName(target)));
		return true;
	}

	public boolean executeThrowBall(BallTier ball)
	{
		clearFlashes();
		pendingAction = null;
		if (outcome != Outcome.ONGOING)
		{
			return false;
		}
		if (trainerBattle)
		{
			addLog(Kind.FAILED, "You can't catch a trainer's monster!");
			return false;
		}
		MonsterInstance enemy = getEnemyMon();
		if (enemy != null && enemy.isElite())
		{
			addLog(Kind.FAILED, "Elite monsters are too powerful to be caught!");
			return false;
		}
		if (!save.consumeBall(ball))
		{
			addLog(Kind.FAILED, "You don't have any " + ball.getDisplayName() + "s left!");
			return false;
		}

		MonsterSpecies enemySpecies = getEnemySpecies();
		int maxHp = enemy.getMaxHp(enemySpecies);
		int currentHp = enemy.getCurrentHp();

		double ballBonus = ball.getEffectiveMultiplier(enemySpecies.getCatchRate(), SpeciesRegistry.isSlayerMonster(enemy.getSpeciesId()));
		double statusBonus = enemy.getStatus().getCatchBonus();
		// Exact Catch Score Formula from GDD:
		// CatchScore = ((3 * MaxHP - 2 * CurrentHP) * SpeciesCatchRate * BallBonus * StatusBonus) / (3 * MaxHP)
		double catchScore = ((3.0 * maxHp - 2.0 * currentHp) * enemySpecies.getCatchRate() * ballBonus * statusBonus) / (3.0 * maxHp);

		addLog(Kind.PLAYER_MOVE, "You threw a " + ball.getDisplayName() + " at " + enemy.getDisplayName(enemySpecies) + "!");

		// Classic catch roll threshold against 255
		double roll = rng.nextDouble() * 255.0;
		boolean caught = ball.isGuaranteedCatch() || catchScore >= 255.0 || roll < catchScore;
		lastThrow = new BallThrow(ball, caught ? BallThrow.MAX_SHAKES : rollShakes(catchScore / 255.0), caught);
		if (caught)
		{
			outcome = Outcome.CAPTURED;
			save.recordCatch(enemy.getSpeciesId(), enemy.isShiny());
			save.incrementTotalCaptures();
			enemy.setVengeanceUsed(false);

			if (save.getParty().size() < 6)
			{
				save.getParty().add(enemy);
				addLog(Kind.CAUGHT, "Success! " + enemy.getDisplayName(enemySpecies) + " joined your party!");
			}
			else
			{
				save.getStorage().add(enemy);
				addLog(Kind.CAUGHT, "Success! " + enemy.getDisplayName(enemySpecies) + " was sent to storage!");
			}
			grantVictoryRewards(enemy, enemySpecies, true);
			return false;
		}
		else
		{
			addLog(Kind.FAILED, enemy.getDisplayName(enemySpecies) + " broke out of the " + ball.getDisplayName() + "!");
			// Queue enemy's free turn after a short delay
			pendingAction = () ->
			{
				MoveSlot enemySlot = chooseEnemyMoveSlot();
				performAttack(enemy, enemySpecies, enemySlot, playerMon, getPlayerSpecies(), false);
				if (!checkFainted())
				{
					finishEndOfTurnStatus();
				}
			};
			return true;
		}
	}

	/**
	 * How often a ball shakes before the monster breaks free: more often if it was close.
	 */
	private int rollShakes(double catchChance)
	{
		int shakes = 0;
		while (shakes < BallThrow.MAX_SHAKES && rng.nextDouble() < Math.sqrt(catchChance))
		{
			shakes++;
		}
		return shakes;
	}

	public boolean executeUseItem(String itemId)
	{
		clearFlashes();
		pendingAction = null;
		if (outcome != Outcome.ONGOING || playerMon == null || playerMon.isFainted())
		{
			return false;
		}
		ItemDefinition def = ItemRegistry.get(itemId);
		if (def == null || def.getCategory() != ItemDefinition.Category.CONSUMABLE)
		{
			addLog(Kind.FAILED, "That item can't be used in battle.");
			return false;
		}
		MonsterSpecies species = getPlayerSpecies();
		if (!ItemUse.hasEffect(def, playerMon, species))
		{
			addLog(Kind.FAILED, def.getName() + " would do nothing for " + playerMon.getDisplayName(species) + " now.");
			return false;
		}
		if (!save.consumeItem(itemId))
		{
			addLog(Kind.FAILED, "You don't have any " + def.getName() + " left!");
			return false;
		}
		addLog(Kind.PLAYER_MOVE, "You used " + def.getName() + ".");
		ItemUse.apply(def, playerMon, species).forEach(effect -> addLog(Kind.HEAL, effect));

		// Queue enemy's turn after a short delay
		pendingAction = () -> finishTurn(chooseEnemyMoveSlot());
		return true;
	}

	public boolean executeSwitchMonster(int partyIndex)
	{
		clearFlashes();
		pendingAction = null;
		if (outcome != Outcome.ONGOING)
		{
			return false;
		}
		if (partyIndex < 0 || partyIndex >= save.getParty().size())
		{
			return false;
		}
		MonsterInstance target = save.getParty().get(partyIndex);
		if (target == playerMon || target.isFainted())
		{
			return false;
		}
		boolean forcedSwitch = playerMon == null || playerMon.isFainted();
		statStages.remove(playerMon);
		charging.remove(playerMon);
		playerMon = target;
		playerMon.setVengeanceUsed(false);
		addLog(Kind.PLAYER_MOVE, "You sent out " + playerMon.getDisplayName(getPlayerSpecies()) + "!");
		enterBattle(playerMon, getEnemyMon());

		if (!forcedSwitch)
		{
			pendingAction = () -> finishTurn(chooseEnemyMoveSlot());
			return true;
		}
		return false;
	}

	public void executeFlee()
	{
		clearFlashes();
		if (outcome != Outcome.ONGOING)
		{
			return;
		}
		if (trainerBattle)
		{
			addLog(Kind.FAILED, "You can't flee from another trainer!");
			return;
		}
		outcome = Outcome.FLED;
		addLog("You safely fled from the encounter.");
	}

	private static int heldStrength(MonsterInstance mon, HeldEffect effect)
	{
		ItemDefinition held = mon.getHeldItemId() == null ? null : ItemRegistry.get(mon.getHeldItemId());
		return held == null ? 0 : held.getHeldStrength(effect);
	}

	private static double heldBonus(MonsterInstance mon, HeldEffect effect)
	{
		return 1.0 + heldStrength(mon, effect) / 100.0;
	}

	/**
	 * The damage bonus of the attacker's held item for the given move.
	 */
	private static double heldPower(MonsterInstance attacker, Move move, MonsterInstance defender)
	{
		double bonus = heldBonus(attacker, HeldEffect.ALL_POWER)
			* heldBonus(attacker, move.getCategory() == MoveCategory.PHYSICAL ? HeldEffect.PHYSICAL_POWER : HeldEffect.MAGIC_POWER);
		if (SpeciesRegistry.isSlayerMonster(defender.getSpeciesId()))
		{
			bonus *= heldBonus(attacker, HeldEffect.SLAYER_POWER);
		}
		int typeStrength = heldStrength(attacker, HeldEffect.TYPE_POWER);
		if (typeStrength > 0 && ItemRegistry.get(attacker.getHeldItemId()).getHeldType() == move.getType())
		{
			bonus *= 1.0 + typeStrength / 100.0;
		}
		return bonus;
	}

	private int effectiveSpeed(MonsterInstance mon, MonsterSpecies species)
	{
		return (int) (getBattleStat(mon, species, StatType.SPEED) * heldBonus(mon, HeldEffect.SPEED) * AbilityRules.getSpeedMultiplier(mon));
	}

	/**
	 * The stat of a monster including its stages, but not its held item.
	 */
	private double getBattleStat(MonsterInstance mon, MonsterSpecies species, StatType stat)
	{
		return mon.getStat(species, stat) * StatChange.getMultiplier(getStage(mon, stat));
	}

	private int getStage(MonsterInstance mon, StatType stat)
	{
		return getStatStages(mon).getOrDefault(stat, 0);
	}

	/**
	 * How many stages each stat of a monster is raised or lowered, without those that are unchanged.
	 */
	public Map<StatType, Integer> getStatStages(MonsterInstance mon)
	{
		return Collections.unmodifiableMap(statStages.getOrDefault(mon, Collections.emptyMap()));
	}

	/**
	 * Raises or lowers a stat. Returns false if that is not possible.
	 */
	private boolean changeStat(MonsterInstance target, StatType stat, int stages, boolean byFoe)
	{
		if (byFoe && stages < 0 && AbilityRules.preventsStatLoss(target))
		{
			addLog(Kind.ABILITY, getName(target) + "'s " + target.getAbility().getDisplayName() + " kept its " + stat.getDisplayName() + " up!");
			return false;
		}
		int before = getStage(target, stat);
		int after = Math.max(-StatChange.MAX_STAGE, Math.min(StatChange.MAX_STAGE, before + stages));
		if (after == before)
		{
			addLog(Kind.FAILED, getName(target) + "'s " + stat.getDisplayName() + " can't go any " + (stages > 0 ? "higher!" : "lower!"));
			return false;
		}
		Map<StatType, Integer> changed = statStages.computeIfAbsent(target, mon -> new EnumMap<>(StatType.class));
		if (after == 0)
		{
			changed.remove(stat);
		}
		else
		{
			changed.put(stat, after);
		}
		addLog(stages > 0 ? Kind.STAT_UP : Kind.STAT_DOWN, getName(target) + "'s " + stat.getDisplayName() + (stages > 0 ? " rose" : " fell") + (Math.abs(stages) > 1 ? " sharply!" : "!"));
		return true;
	}

	/**
	 * Applies the field and the ability of a monster that enters the battle.
	 */
	private void enterBattle(MonsterInstance mon, MonsterInstance foe)
	{
		if (mon == null || mon.isFainted())
		{
			return;
		}
		// The seeds left with the monster they grew on
		getField(mon).remove(FieldEffect.SEEDS);
		if (getField(mon).containsKey(FieldEffect.CALTROPS))
		{
			// Never enough to knock it out
			int damage = Math.min(mon.getCurrentHp() - 1, mon.getMaxHp(SpeciesRegistry.get(mon.getSpeciesId())) / 6);
			if (damage > 0)
			{
				hurt(mon, damage, mon == playerMon);
				addLog(Kind.DAMAGE, getName(mon) + " stepped on caltrops and took " + damage + " damage!");
			}
		}
		StatType[] lowered = {};
		switch (mon.getAbility())
		{
			case DISCIPLINE:
				logAbility(mon);
				changeStat(mon, StatType.DEF, 1, false);
				return;
			case INTIMIDATING:
				lowered = new StatType[]{StatType.ATK};
				break;
			case OVERWHELMING_PRESENCE:
				lowered = new StatType[]{StatType.ATK, StatType.MAG_ATK};
				break;
			case PETRIFYING_GAZE:
				lowered = new StatType[]{StatType.SPEED};
				break;
			case TERRIBLE_WAIL:
				lowered = new StatType[]{StatType.MAG_DEF};
				break;
			default:
				break;
		}
		if (lowered.length > 0 && foe != null && !foe.isFainted())
		{
			logAbility(mon);
			for (StatType stat : lowered)
			{
				changeStat(foe, stat, -1, true);
			}
		}
	}

	private void logAbility(MonsterInstance mon)
	{
		addLog(Kind.ABILITY, getName(mon) + "'s " + mon.getAbility().getDisplayName() + "!");
	}

	private static String getName(MonsterInstance mon)
	{
		return mon.getDisplayName(SpeciesRegistry.get(mon.getSpeciesId()));
	}

	private static boolean canInflictStatus(MonsterInstance target, StatusCondition status)
	{
		return !target.isFainted() && target.getStatus() == StatusCondition.NONE
			&& heldStrength(target, HeldEffect.STATUS_GUARD) == 0 && !AbilityRules.preventsStatus(target, status);
	}

	private boolean inflictStatus(MonsterInstance target, StatusCondition status)
	{
		if (status == StatusCondition.NONE || !canInflictStatus(target, status))
		{
			return false;
		}
		target.setStatus(status);
		addLog(Kind.STATUS, getName(target) + " became " + status.getDisplayName() + "!");
		return true;
	}

	private boolean determinePlayerFirst(Move playerMove, Move enemyMove)
	{
		if (playerMove.getPriority() != enemyMove.getPriority())
		{
			return playerMove.getPriority() > enemyMove.getPriority();
		}
		int pSpeed = effectiveSpeed(playerMon, getPlayerSpecies());
		int eSpeed = effectiveSpeed(getEnemyMon(), getEnemySpecies());
		if (pSpeed != eSpeed)
		{
			return pSpeed > eSpeed;
		}
		return rng.nextBoolean();
	}

	private static int countLeaderHeals(TrainerData trainer)
	{
		if (!trainer.isLeader())
		{
			return 0;
		}
		int level = trainer.getTeam().get(0).getLevel();
		return level < 25 ? 1 : level < 60 ? 2 : 3;
	}

	/**
	 * Lets the enemy attack, or a leader spend the turn on healing a weakened monster.
	 */
	private void performEnemyAction(MoveSlot slot)
	{
		MonsterInstance enemy = getEnemyMon();
		MonsterSpecies species = getEnemySpecies();
		int maxHp = enemy.getMaxHp(species);
		if (leaderHealsLeft > 0 && !enemy.isFainted() && enemy.getCurrentHp() < maxHp * LEADER_HEAL_THRESHOLD)
		{
			leaderHealsLeft--;
			enemy.setCurrentHp(enemy.getCurrentHp() + maxHp / 2);
			addLog(Kind.HEAL, trainer.getName() + " used a Saradomin Brew! " + enemy.getDisplayName(species) + " recovered "
				+ maxHp / 2 + " HP.");
			return;
		}
		performAttack(enemy, species, slot, playerMon, getPlayerSpecies(), false);
	}

	private void performAttack(
		MonsterInstance attacker,
		MonsterSpecies atkSpecies,
		MoveSlot slot,
		MonsterInstance defender,
		MonsterSpecies defSpecies,
		boolean attackerIsPlayer)
	{
		if (attacker.isFainted() || defender.isFainted())
		{
			return;
		}

		// Status checks before acting
		StatusCondition status = attacker.getStatus();
		if (status == StatusCondition.FREEZE)
		{
			if (rng.nextInt(100) < 25)
			{
				attacker.setStatus(StatusCondition.NONE);
				addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " thawed out!");
			}
			else
			{
				addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " is frozen solid!");
				return;
			}
		}
		else if (status == StatusCondition.SLEEP)
		{
			if (rng.nextInt(100) < 35)
			{
				attacker.setStatus(StatusCondition.NONE);
				addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " woke up!");
			}
			else
			{
				addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " is fast asleep!");
				return;
			}
		}
		else if (status == StatusCondition.STUN && rng.nextInt(100) < 30)
		{
			addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " is stunned and couldn't move!");
			return;
		}

		MoveSlot charged = charging.remove(attacker);
		MoveSlot used = charged != null ? charged : slot;
		Move move = used != null ? MoveRegistry.get(used.getMoveId()) : MoveRegistry.get("slash");
		boolean startsCharging = charged == null && used != null && move.has(MoveTrait.CHARGING);
		if (used != null && charged == null)
		{
			used.drain(1);
		}
		attacker.setLastMoveUsedId(move.getId());
		lastAction = new BattleAction(move, attackerIsPlayer, startsCharging);
		if (startsCharging)
		{
			charging.put(attacker, used);
			addLog(attackerIsPlayer ? Kind.PLAYER_MOVE : Kind.ENEMY_MOVE,
				attacker.getDisplayName(atkSpecies) + " gathers power for " + move.getName() + "!");
			return;
		}

		addLog(attackerIsPlayer ? Kind.PLAYER_MOVE : Kind.ENEMY_MOVE, attacker.getDisplayName(atkSpecies) + " used " + move.getName() + "!");

		// Accuracy check
		if (move.getAccuracy() < 100 && rng.nextInt(100) >= move.getAccuracy())
		{
			addLog(Kind.FAILED, "...but it missed!");
			return;
		}

		if (!move.isSelfOnly() && defender.getAbility() == PassiveAbility.EVASIVE && rng.nextInt(100) < 10)
		{
			addLog(Kind.ABILITY, defender.getDisplayName(defSpecies) + " dodged it!");
			return;
		}

		// Status-only move
		if (move.getCategory() == MoveCategory.STATUS)
		{
			int cost = move.has(MoveTrait.RECOIL) ? attacker.getMaxHp(atkSpecies) / RECOIL_DIVISOR : 0;
			if (cost >= attacker.getCurrentHp())
			{
				addLog(Kind.FAILED, "But it is too weak for that!");
				return;
			}
			boolean changed = applyStatChanges(move, attacker, defender);
			boolean inflicted = inflictStatus(defender, move.getInflictsStatus());
			boolean placed = move.getFieldEffect() != null && placeField(move.getFieldEffect(), attacker, defender);
			if (changed && cost > 0)
			{
				hurt(attacker, cost, attackerIsPlayer);
				addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " gave up " + cost + " HP!");
			}
			if (!changed && !inflicted && !placed)
			{
				addLog(Kind.FAILED, "But it had no effect!");
			}
			return;
		}

		// Exact Battle Damage Formula from GDD:
		// Damage = (((2 * Level / 5 + 2) * Power * (Atk / Def)) / 50 + 2) * SameType * TypeMult * Crit * Random(0.85..1.00)
		int level = attacker.getLevel();
		double power = move.getPower();
		boolean isPhysical = move.getCategory() == MoveCategory.PHYSICAL;

		double atkStat = getBattleStat(attacker, atkSpecies, isPhysical ? StatType.ATK : StatType.MAG_ATK);
		double defStat = Math.max(1.0, getBattleStat(defender, defSpecies, isPhysical ? StatType.DEF : StatType.MAG_DEF));

		atkStat *= heldPower(attacker, move, defender);
		defStat *= heldBonus(defender, isPhysical ? HeldEffect.DEFENCE : HeldEffect.MAGIC_DEFENCE);

		double sameType = AbilityRules.isOwnType(move, atkSpecies) ? 1.5 : 1.0;
		double typeMult = RuneType.getEffectiveness(move.getType(), defSpecies.getPrimaryType(), defSpecies.getSecondaryType());

		if (typeMult == 0.0)
		{
			addLog(Kind.FAILED, "It has no effect on " + defender.getDisplayName(defSpecies) + "!");
			return;
		}

		boolean crit = defender.getAbility() != PassiveAbility.CHITIN_SHELL && rng.nextInt(getCritOdds(attacker, move)) == 0;
		double critMult = crit ? 1.5 : 1.0;

		double randFactor = 0.85 + (rng.nextDouble() * 0.15);

		double rawDamage = (((2.0 * level / 5.0 + 2.0) * power * (atkStat / defStat)) / 50.0 + 2.0)
			* sameType * typeMult * critMult * randFactor
			* AbilityRules.getAttackMultiplier(attacker, atkSpecies, move, defender, defSpecies)
			* AbilityRules.getDefenceMultiplier(defender, defSpecies, move, typeMult)
			* getFieldMultiplier(defender);

		int damage = Math.max(1, (int) Math.floor(rawDamage));
		boolean savedByItem = damage >= defender.getCurrentHp() && heldStrength(defender, HeldEffect.ENDURE) > 0 && endured.add(defender);
		if (savedByItem)
		{
			damage = defender.getCurrentHp() - 1;
		}
		boolean savedByAbility = damage >= defender.getCurrentHp() && defender.getAbility() == PassiveAbility.UNDYING && undying.add(defender);
		if (savedByAbility)
		{
			int hpLeft = Math.max(1, Math.min(defender.getCurrentHp() - 1, defender.getMaxHp(defSpecies) / 10));
			damage = defender.getCurrentHp() - hpLeft;
		}
		lastAction.setHit(typeMult);
		int hpBefore = defender.getCurrentHp();
		defender.setCurrentHp(Math.max(0, hpBefore - damage));

		if (attackerIsPlayer)
		{
			enemyHitFlash = true;
		}
		else
		{
			playerHitFlash = true;
		}

		StringBuilder msg = new StringBuilder();
		msg.append("Dealt ").append(damage).append(" damage");
		if (crit)
		{
			msg.append(" (Critical Hit!)");
		}
		if (typeMult >= 2.0)
		{
			msg.append(" — Strong hit!");
		}
		else if (typeMult <= 0.5)
		{
			msg.append(" — Weak hit...");
		}
		addLog(typeMult >= 2.0 ? Kind.STRONG_DAMAGE : typeMult <= 0.5 ? Kind.WEAK_DAMAGE : Kind.DAMAGE, msg.toString());
		// Recoil and healing only count the HP that the foe really lost
		damage = Math.min(damage, hpBefore);
		if (savedByAbility)
		{
			addLog(Kind.ABILITY, defender.getDisplayName(defSpecies) + " refuses to die!");
		}
		applyHeldHitEffects(attacker, atkSpecies, defender, defSpecies, damage, savedByItem);
		if (move.has(MoveTrait.DRAINING))
		{
			heal(attacker, atkSpecies, damage / 2, move.getName());
		}
		if (move.has(MoveTrait.RECOIL) && !attacker.isFainted())
		{
			int recoil = Math.max(1, damage / RECOIL_DIVISOR);
			hurt(attacker, recoil, attackerIsPlayer);
			addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " hurt itself for " + recoil + " damage!");
		}

		// Passive Ability: Smite (drains 1 PP from opponent's last-used move)
		if (attacker.getAbility() == PassiveAbility.SMITE && defender.getLastMoveUsedId() != null)
		{
			for (MoveSlot defSlot : defender.getMoves())
			{
				if (defSlot.getMoveId().equals(defender.getLastMoveUsedId()) && defSlot.getCurrentPp() > 0)
				{
					defSlot.drain(1);
					addLog(Kind.ABILITY, "Smite drained 1 PP from " + defender.getDisplayName(defSpecies) + "'s " + MoveRegistry.get(defSlot.getMoveId()).getName() + "!");
					break;
				}
			}
		}

		// Passive Ability: Vengeance (reflects 25% damage once per battle)
		if (defender.getAbility() == PassiveAbility.VENGEANCE && !defender.isVengeanceUsed() && damage > 0)
		{
			defender.setVengeanceUsed(true);
			int reflect = Math.max(1, (int) Math.floor(damage * 0.25));
			attacker.setCurrentHp(Math.max(0, attacker.getCurrentHp() - reflect));
			addLog(Kind.ABILITY, "Taste Vengeance! Reflected " + reflect + " damage back!");
		}

		applyAttackerAbility(attacker, atkSpecies, move, defender, damage);
		applyDefenderAbility(attacker, atkSpecies, move, defender, damage, typeMult);

		// Secondary effects of the move
		if (rng.nextInt(100) < move.getStatusChance())
		{
			inflictStatus(defender, move.getInflictsStatus());
		}
		applyStatChanges(move, attacker, defender);
	}

	/**
	 * What a monster takes of the damage of a move because of the field and what it is doing.
	 */
	private double getFieldMultiplier(MonsterInstance defender)
	{
		return (getField(defender).containsKey(FieldEffect.ARCANE_WARD) ? WARD_DAMAGE : 1.0)
			* (charging.containsKey(defender) ? CHARGING_DAMAGE : 1.0);
	}

	/**
	 * Critical hits land 1 in 16 times, or more often with some moves, held items and abilities.
	 */
	private static int getCritOdds(MonsterInstance attacker, Move move)
	{
		int item = heldStrength(attacker, HeldEffect.CRIT);
		int odds = attacker.getAbility() == PassiveAbility.KEEN_EYE ? 8 : 16;
		return Math.min(move.isHighCrit() ? 4 : odds, item > 0 ? item : odds);
	}

	/**
	 * Applies the stat changes of a move, each at its own chance. Returns whether any stat changed.
	 */
	private boolean applyStatChanges(Move move, MonsterInstance attacker, MonsterInstance defender)
	{
		boolean changed = false;
		for (StatChange change : move.getStatChanges())
		{
			MonsterInstance target = change.isSelf() ? attacker : defender;
			if (!target.isFainted() && rng.nextInt(100) < change.getChance())
			{
				changed |= changeStat(target, change.getStat(), change.getStages(), !change.isSelf());
			}
		}
		return changed;
	}

	/**
	 * The abilities that do something when their owner lands a hit.
	 */
	private void applyAttackerAbility(MonsterInstance attacker, MonsterSpecies atkSpecies, Move move, MonsterInstance defender, int damage)
	{
		PassiveAbility ability = attacker.getAbility();
		heal(attacker, atkSpecies, damage * AbilityRules.getLifesteal(attacker) / 100, ability.getDisplayName());
		if (defender.isFainted())
		{
			return;
		}
		int roll = rng.nextInt(100);
		if (ability == PassiveAbility.VENOMOUS && move.isContact() && roll < 20)
		{
			inflictByAbility(attacker, defender, StatusCondition.POISON);
		}
		else if (ability == PassiveAbility.WAKING_NIGHTMARE && roll < 15)
		{
			inflictByAbility(attacker, defender, StatusCondition.SLEEP);
		}
		else if (ability == PassiveAbility.STICKY_WEB && roll < 30)
		{
			logAbility(attacker);
			changeStat(defender, StatType.SPEED, -1, true);
		}
		else if (ability == PassiveAbility.BARROWS_CURSE && roll < 25)
		{
			logAbility(attacker);
			changeStat(defender, BATTLE_STATS[rng.nextInt(BATTLE_STATS.length)], -1, true);
		}
	}

	/**
	 * The abilities that do something when their owner is hit.
	 */
	private void applyDefenderAbility(MonsterInstance attacker, MonsterSpecies atkSpecies, Move move, MonsterInstance defender,
		int damage, double effectiveness)
	{
		PassiveAbility ability = defender.getAbility();
		int roll = rng.nextInt(100);
		if (ability == PassiveAbility.DEMONIC_FURY && effectiveness > 1.0 && !defender.isFainted())
		{
			logAbility(defender);
			changeStat(defender, StatType.ATK, 1, false);
			changeStat(defender, StatType.MAG_ATK, 1, false);
		}
		if (!move.isContact() || attacker.isFainted())
		{
			return;
		}
		if (ability == PassiveAbility.SPIKED_HIDE)
		{
			int recoil = Math.max(1, damage * 15 / 100);
			attacker.setCurrentHp(attacker.getCurrentHp() - recoil);
			addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " took " + recoil + " damage from " + ability.getDisplayName() + "!");
		}
		else if (ability == PassiveAbility.BURNING_BODY && roll < 25)
		{
			inflictByAbility(defender, attacker, StatusCondition.BURN);
		}
		else if (ability == PassiveAbility.CHILLING_TOUCH && roll < 10)
		{
			inflictByAbility(defender, attacker, StatusCondition.FREEZE);
		}
		else if (ability == PassiveAbility.VILE_STENCH && roll < 30)
		{
			inflictByAbility(defender, attacker, StatusCondition.POISON);
		}
	}

	private void inflictByAbility(MonsterInstance owner, MonsterInstance target, StatusCondition status)
	{
		if (canInflictStatus(target, status))
		{
			logAbility(owner);
			inflictStatus(target, status);
		}
	}

	private void applyHeldHitEffects(MonsterInstance attacker, MonsterSpecies atkSpecies,
		MonsterInstance defender, MonsterSpecies defSpecies, int damage, boolean savedByItem)
	{
		if (savedByItem)
		{
			addLog(Kind.ABILITY, defender.getDisplayName(defSpecies) + " held on with its " + ItemRegistry.get(defender.getHeldItemId()).getName() + "!");
		}
		int recoil = damage * heldStrength(defender, HeldEffect.RECOIL) / 100;
		if (recoil > 0)
		{
			attacker.setCurrentHp(Math.max(0, attacker.getCurrentHp() - recoil));
			addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " took " + recoil + " recoil damage!");
		}
		healFromItem(attacker, atkSpecies, damage * heldStrength(attacker, HeldEffect.LIFESTEAL) / 100);
	}

	private void healFromItem(MonsterInstance mon, MonsterSpecies species, int amount)
	{
		if (amount > 0)
		{
			heal(mon, species, amount, ItemRegistry.get(mon.getHeldItemId()).getName());
		}
	}

	private void heal(MonsterInstance mon, MonsterSpecies species, int amount, String source)
	{
		int healed = mon.isFainted() ? 0 : Math.min(amount, mon.getMaxHp(species) - mon.getCurrentHp());
		if (healed > 0)
		{
			mon.setCurrentHp(mon.getCurrentHp() + healed);
			addLog(Kind.HEAL, mon.getDisplayName(species) + " restored " + healed + " HP with its " + source + ".");
		}
	}

	private void applyEndOfTurnStatus(MonsterInstance mon, MonsterSpecies species, boolean isPlayer)
	{
		if (mon == null || mon.isFainted())
		{
			return;
		}
		int maxHp = mon.getMaxHp(species);
		healFromItem(mon, species, maxHp * heldStrength(mon, HeldEffect.REGEN) / 100);
		heal(mon, species, AbilityRules.getRegeneration(mon, maxHp), mon.getAbility().getDisplayName());
		if (mon.getAbility() == PassiveAbility.INVOCATION && rng.nextInt(100) < 30)
		{
			logAbility(mon);
			changeStat(mon, species.getBaseAtk() >= species.getBaseMagAtk() ? StatType.ATK : StatType.MAG_ATK, 1, false);
		}
		StatusCondition status = mon.getStatus();
		if (status.isDamaging())
		{
			int dmg = Math.max(1, maxHp / 8);
			mon.setCurrentHp(Math.max(0, mon.getCurrentHp() - dmg));
			addLog(Kind.STATUS, mon.getDisplayName(species) + " took " + dmg + " " + status.getDisplayName().toLowerCase() + " damage!");
			if (isPlayer)
			{
				playerHitFlash = true;
			}
			else
			{
				enemyHitFlash = true;
			}
		}
	}

	private boolean checkEnemyFainted()
	{
		MonsterInstance enemy = getEnemyMon();
		MonsterSpecies enemySpecies = getEnemySpecies();
		if (enemy == null || !enemy.isFainted())
		{
			return false;
		}

		addLog(Kind.FAINT, enemy.getDisplayName(enemySpecies) + " was knocked out!");
		grantVictoryRewards(enemy, enemySpecies, false);

		if (trainerBattle && enemyIndex + 1 < enemyTeam.size())
		{
			enemyIndex++;
			MonsterInstance next = getEnemyMon();
			markSeen(next);
			addLog(trainer.getName() + " sent out " + next.getDisplayName(getEnemySpecies()) + " (Lv." + next.getLevel() + ")!");
			enterBattle(next, playerMon);
			return true;
		}

		outcome = Outcome.VICTORY;
		save.incrementTotalBattlesWon();

		if (trainerBattle)
		{
			grantTrainerRewards();
		}
		return true;
	}

	/**
	 * Rewards a win against a trainer. The first win against a leader, Slayer master or one of the Grandmasters pays the most.
	 */
	private void grantTrainerRewards()
	{
		boolean firstWin = !save.hasBeaten(trainer);
		save.setTrainerDefeatTime(trainer.getId(), System.currentTimeMillis());

		int coins = trainer.isLeader() && !firstWin ? (int) (trainer.getCoinReward() * REMATCH_COIN_SHARE) : trainer.getCoinReward();
		addLog(Kind.REWARD, "Defeated " + trainer.getName() + "!" + (coins > 0 ? " Earned " + coins + " coins." : ""));
		dropCoins(coins);

		if (trainer.getSlayerPoints() > 0)
		{
			int points = trainer.getSlayerPoints() * (firstWin ? FIRST_WIN_POINT_FACTOR : 1);
			save.addSlayerPoints(points);
			addLog(Kind.REWARD, "You received " + points + " Slayer points. You now have " + save.getSlayerPoints() + ".");
		}
		if (firstWin && trainer.getBadgeName() != null)
		{
			save.getBadges().add(trainer.getBadgeName());
			addLog(Kind.REWARD, "You earned the " + trainer.getBadgeName() + "!");
		}
		else if (firstWin && trainer.isEliteFour())
		{
			save.getEliteFourDefeated().add(trainer.getId());
			addLog(Kind.REWARD, "You conquered " + trainer.getTitle() + "!");
		}
		else if (firstWin && trainer.isSlayerMaster())
		{
			save.getSlayerMastersDefeated().add(trainer.getId());
		}
		if (trainer.getFirstWinItemId() != null && save.getClaimedRewards().add(trainer.getId()))
		{
			ItemDefinition item = ItemRegistry.get(trainer.getFirstWinItemId());
			dropItem(item);
			addLog(Kind.REWARD, trainer.getName() + " gave you a special reward: " + item.getName() + "!");
		}
	}

	private void dropCoins(int coins)
	{
		if (coins > 0)
		{
			save.addCoins(coins);
			loot.add(new Loot(Loot.COINS, coins + " gp", coins));
		}
	}

	private void dropEliteItem(ItemDefinition item)
	{
		dropItem(item);
		addLog(Kind.REWARD, "Elite drop! Obtained " + item.getName() + "!");
	}

	private void dropItem(ItemDefinition item)
	{
		save.addItem(item.getId(), 1);
		loot.add(new Loot(item.getId(), item.getName(), 1));
	}

	private boolean checkPlayerFainted()
	{
		if (playerMon == null || !playerMon.isFainted())
		{
			return false;
		}
		addLog(Kind.FAINT, playerMon.getDisplayName(getPlayerSpecies()) + " was knocked out!");

		MonsterInstance next = findFirstAlivePlayerMon();
		if (next == null || next.isFainted())
		{
			outcome = Outcome.DEFEAT;
			addLog(Kind.FAINT, "All your monsters are knocked out! Heal them at an altar, priest or nurse to try again.");
			return true;
		}
		playerMon = next;
		addLog("You sent out " + playerMon.getDisplayName(getPlayerSpecies()) + "!");
		enterBattle(playerMon, getEnemyMon());
		return true;
	}

	private void grantVictoryRewards(MonsterInstance enemy, MonsterSpecies enemySpecies, boolean captured)
	{
		// Slayer masters only give XP and points
		if (!trainerBattle || !trainer.isSlayerMaster())
		{
			int coinSpan = Math.max(1, enemySpecies.getCoinDropMax() - enemySpecies.getCoinDropMin() + 1);
			double coinShare = MIN_COIN_SHARE + (1.0 - MIN_COIN_SHARE)
				* Math.max(0.0, Math.min(1.0, (double) (enemy.getLevel() - MIN_COIN_LEVEL) / (FULL_COIN_LEVEL - MIN_COIN_LEVEL)));
			int coins = (int) Math.ceil((enemySpecies.getCoinDropMin() + rng.nextInt(coinSpan)) * coinShare
				* (enemy.isElite() ? ELITE_COIN_FACTOR : 1.0));
			dropCoins(coins);
			addLog(Kind.REWARD, "Found " + coins + " coins.");
		}

		// Exclusive Elite drops
		if (enemy.isElite() && !captured)
		{
			dropItem(ItemRegistry.get("gilded_shard"));
			addLog(Kind.REWARD, "Elite drop! Obtained 1 Gilded Shard!");
			// Trainers can be fought again and again, so only wild elites drop held items and serums
			if (!trainerBattle && rng.nextDouble() < ELITE_HELD_ITEM_CHANCE)
			{
				dropEliteItem(ItemRegistry.rollEliteHeldItem(enemySpecies.getPrimaryType(), enemySpecies.getSecondaryType(), rng));
			}
			if (!trainerBattle && rng.nextDouble() < SERUM_CHANCE)
			{
				dropEliteItem(ItemRegistry.get("sanfew_serum"));
			}
		}

		// Scaled XP & EVs for active player monster
		if (playerMon != null && !playerMon.isFainted())
		{
			int xpGain = calculateScaledXp(enemy, enemySpecies, playerMon, captured);
			grantXpAndCheckLevelUp(playerMon, xpGain);
			playerMon.addEv(SpeciesRegistry.getEvStat(enemySpecies), enemy.isElite() ? ELITE_EV_GAIN : EV_GAIN);
		}

		// Some held items earn XP for a monster that did not fight
		for (MonsterInstance member : save.getParty())
		{
			int share = heldStrength(member, HeldEffect.SHARED_XP);
			if (share > 0 && member != playerMon && member != enemy && !member.isFainted())
			{
				grantXpAndCheckLevelUp(member, Math.max(1, calculateScaledXp(enemy, enemySpecies, member, captured) * share / 100));
			}
		}
	}

	/**
	 * Scaled XP formula:
	 * XP = floor((BaseXP * Le / 5) * ((2 * Le + 10) / (Le + Lp + 10))^2.5 + 1) * TrainerBonus * CaptureMod
	 */
	private int calculateScaledXp(
		MonsterInstance enemy,
		MonsterSpecies enemySpecies,
		MonsterInstance player,
		boolean captured)
	{
		double baseXp = 40.0;
		if (enemySpecies.isLegendary())
		{
			baseXp = 70.0;
		}
		else if (enemy.isElite())
		{
			baseXp = 60.0;
		}

		double le = Math.max(1, enemy.getLevel());
		double lp = Math.max(1, player.getLevel());
		double ratio = (2.0 * le + 10.0) / (le + lp + 10.0);
		double scaled = ((baseXp * le) / 5.0) * Math.pow(ratio, 2.5) + 1.0;

		if (trainerBattle)
		{
			scaled *= trainer.isSlayerMaster() ? SLAYER_MASTER_XP_FACTOR : TRAINER_XP_FACTOR;
		}
		if (captured)
		{
			scaled *= 0.75;
		}
		return Math.max(5, (int) Math.floor(scaled));
	}

	private void grantXpAndCheckLevelUp(MonsterInstance mon, int xpGain)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		if (species == null)
		{
			return;
		}
		MonsterSpecies oldSpecies = species;
		String oldName = mon.getDisplayName(species);
		mon.setXp(mon.getXp() + xpGain);
		addLog(Kind.LEVEL_UP, mon.getDisplayName(species) + " gained " + xpGain + " XP.");

		int cap = save.isChallengeModeLevelCap() ? GymRegistry.getLevelCap(save.getBadges()) : MonsterInstance.MAX_LEVEL;
		while (mon.getLevel() < cap && mon.getXp() >= MonsterInstance.xpForLevel(mon.getLevel() + 1))
		{
			mon.setLevel(mon.getLevel() + 1);
			addLog(Kind.LEVEL_UP, mon.getDisplayName(species) + " leveled up to Lv." + mon.getLevel() + "!");

			// Learnset check
			String newMoveId = species.getLearnset().get(mon.getLevel());
			if (newMoveId != null && !hasMove(mon, newMoveId))
			{
				Move move = MoveRegistry.get(newMoveId);
				if (mon.getMoves().size() < 4)
				{
					mon.getMoves().add(new MoveSlot(move.getId(), move.getMaxPp()));
					addLog(Kind.LEVEL_UP, mon.getDisplayName(species) + " learned " + move.getName() + "!");
				}
				else
				{
					addLog(Kind.LEVEL_UP, mon.getDisplayName(species) + " can learn " + move.getName() + " (inspect it in the Party tab to change its moves).");
				}
			}

			// Level-based evolution check
			Evolution evolution = EvolutionRegistry.getLevelEvolution(species.getId());
			if (evolution != null && mon.getLevel() >= evolution.getLevel() && !mon.isEvolutionStopped())
			{
				MonsterSpecies evo = SpeciesRegistry.get(evolution.getToId());
				addLog(Kind.LEVEL_UP, species.getName() + " evolved into " + evo.getName() + "!");
				if (MonsterFactory.evolve(mon, evo))
				{
					addLog(Kind.LEVEL_UP, mon.getDisplayName(evo) + "'s ability is now " + mon.getAbility().getDisplayName() + ".");
				}
				save.recordCaught(evo.getId(), mon.isShiny());
				species = evo;
			}
		}
		if (species != oldSpecies)
		{
			evolutions.add(new EvolutionEvent(oldName, oldSpecies, species, mon.isShiny()));
		}
	}

	private boolean hasMove(MonsterInstance mon, String moveId)
	{
		for (MoveSlot slot : mon.getMoves())
		{
			if (slot.getMoveId().equals(moveId))
			{
				return true;
			}
		}
		return false;
	}

	private MoveSlot chooseEnemyMoveSlot()
	{
		MonsterInstance enemy = getEnemyMon();
		if (enemy == null || enemy.getMoves().isEmpty())
		{
			return null;
		}
		if (charging.containsKey(enemy))
		{
			return charging.get(enemy);
		}
		List<MoveSlot> usable = new ArrayList<>();
		for (MoveSlot slot : enemy.getMoves())
		{
			if (slot.getCurrentPp() > 0)
			{
				usable.add(slot);
			}
		}
		if (usable.isEmpty())
		{
			return enemy.getMoves().get(0);
		}
		return trainer != null && trainer.isLeader()
			? chooseLeaderMoveSlot(enemy, usable)
			: usable.get(rng.nextInt(usable.size()));
	}

	/**
	 * Leaders use the move that should deal the most damage, and sometimes a status move first.
	 */
	private MoveSlot chooseLeaderMoveSlot(MonsterInstance enemy, List<MoveSlot> usable)
	{
		MoveSlot best = usable.get(0);
		double bestDamage = -1;
		for (MoveSlot slot : usable)
		{
			Move move = MoveRegistry.get(slot.getMoveId());
			if (move.getCategory() == MoveCategory.STATUS)
			{
				if (isUsefulStatusMove(move, enemy) && rng.nextInt(100) < LEADER_STATUS_MOVE_PERCENT)
				{
					return slot;
				}
				continue;
			}
			double damage = estimateDamage(enemy, getEnemySpecies(), move, playerMon, getPlayerSpecies());
			if (damage > bestDamage)
			{
				bestDamage = damage;
				best = slot;
			}
		}
		return best;
	}

	/**
	 * Whether a status move would still do something for a leader's monster that is worth a turn.
	 */
	private boolean isUsefulStatusMove(Move move, MonsterInstance enemy)
	{
		if (move.getInflictsStatus() != StatusCondition.NONE)
		{
			return canInflictStatus(playerMon, move.getInflictsStatus());
		}
		if (move.getFieldEffect() != null)
		{
			return isUsefulField(move.getFieldEffect(), enemy);
		}
		if (enemy.getCurrentHp() < enemy.getMaxHp(getEnemySpecies()) / 2)
		{
			return false;
		}
		return move.getStatChanges().stream().anyMatch(change -> change.isSelf()
			? change.getStages() > 0 && getStage(enemy, change.getStat()) < LEADER_MAX_STAGE
			: !AbilityRules.preventsStatLoss(playerMon) && getStage(playerMon, change.getStat()) > -LEADER_MAX_STAGE);
	}

	private boolean isUsefulField(FieldEffect effect, MonsterInstance enemy)
	{
		if (getField(effect.isOnFoe() ? playerMon : enemy).containsKey(effect))
		{
			return false;
		}
		switch (effect)
		{
			case CALTROPS:
				return save.getParty().stream().filter(mon -> mon != playerMon && !mon.isFainted()).count() >= 2;
			case HEALING_POOL:
				return enemy.getCurrentHp() < enemy.getMaxHp(getEnemySpecies()) * 3 / 4;
			default:
				return true;
		}
	}

	/**
	 * A number to compare moves by. It leaves out everything that is the same for all moves of a monster.
	 */
	private double estimateDamage(MonsterInstance attacker, MonsterSpecies atkSpecies, Move move,
		MonsterInstance defender, MonsterSpecies defSpecies)
	{
		boolean physical = move.getCategory() == MoveCategory.PHYSICAL;
		double effectiveness = RuneType.getEffectiveness(move.getType(), defSpecies.getPrimaryType(), defSpecies.getSecondaryType());
		double attack = getBattleStat(attacker, atkSpecies, physical ? StatType.ATK : StatType.MAG_ATK) * heldPower(attacker, move, defender);
		double defence = Math.max(1.0, getBattleStat(defender, defSpecies, physical ? StatType.DEF : StatType.MAG_DEF))
			* heldBonus(defender, physical ? HeldEffect.DEFENCE : HeldEffect.MAGIC_DEFENCE);
		// It takes two turns to hit once
		double worth = move.has(MoveTrait.CHARGING) ? 0.5 : 1.0;
		return worth * move.getPower() * move.getAccuracy() * attack / defence * (AbilityRules.isOwnType(move, atkSpecies) ? 1.5 : 1.0)
			* effectiveness * AbilityRules.getAttackMultiplier(attacker, atkSpecies, move, defender, defSpecies)
			* AbilityRules.getDefenceMultiplier(defender, defSpecies, move, effectiveness);
	}

	private void clearFlashes()
	{
		playerHitFlash = false;
		enemyHitFlash = false;
		lastAction = null;
		lastThrow = null;
	}

	private void addLog(String message)
	{
		addLog(Kind.INFO, message);
	}

	private void addLog(Kind kind, String message)
	{
		log.add(new BattleLogEntry(kind, message));
		if (log.size() > MAX_LOG_ENTRIES)
		{
			log.remove(0);
		}
	}

	public MonsterInstance getPlayerMon()
	{
		return playerMon;
	}

	public MonsterSpecies getPlayerSpecies()
	{
		return playerMon == null ? null : SpeciesRegistry.get(playerMon.getSpeciesId());
	}

	public MonsterInstance getEnemyMon()
	{
		if (enemyIndex < 0 || enemyIndex >= enemyTeam.size())
		{
			return null;
		}
		return enemyTeam.get(enemyIndex);
	}

	public MonsterSpecies getEnemySpecies()
	{
		MonsterInstance enemy = getEnemyMon();
		return enemy == null ? null : SpeciesRegistry.get(enemy.getSpeciesId());
	}

	public boolean isTrainerBattle()
	{
		return trainerBattle;
	}

	public TrainerData getTrainer()
	{
		return trainer;
	}

	public Outcome getOutcome()
	{
		return outcome;
	}

	public List<String> getLog()
	{
		return log.stream().map(BattleLogEntry::getText).collect(Collectors.toList());
	}

	public List<BattleLogEntry> getLogEntries()
	{
		return Collections.unmodifiableList(log);
	}

	/**
	 * The ball that was thrown in the latest action, or null.
	 */
	public BallThrow getLastThrow()
	{
		return lastThrow;
	}

	/**
	 * What was dropped since the last call.
	 */
	public List<Loot> takeLoot()
	{
		List<Loot> taken = new ArrayList<>(loot);
		loot.clear();
		return taken;
	}

	/**
	 * The move that was used in the latest action, or null.
	 */
	public BattleAction getLastAction()
	{
		return lastAction;
	}

	/**
	 * The evolutions since the last call.
	 */
	public List<EvolutionEvent> takeEvolutions()
	{
		List<EvolutionEvent> taken = new ArrayList<>(evolutions);
		evolutions.clear();
		return taken;
	}

	public boolean isPlayerHitFlash()
	{
		return playerHitFlash;
	}

	public boolean isEnemyHitFlash()
	{
		return enemyHitFlash;
	}

	public PlayerSave getSave()
	{
		return save;
	}
}
