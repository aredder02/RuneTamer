package com.runetamer.battle;

import com.runetamer.battle.BattleLogEntry.Kind;
import com.runetamer.data.HeldItemRegistry;
import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.Combo;
import com.runetamer.model.ComboCondition;
import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.FallenMonster;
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
import java.util.Locale;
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
	/** Leaders only think of healing a monster below this share of its HP. They heal half of its maximum. */
	private static final double LEADER_HEAL_THRESHOLD = 0.5;
	private static final int GRANDMASTER_HEALS = 4;
	private static final int GYM_LEVELS_PER_HEAL = 25;
	public static final int EV_GAIN = 2;
	public static final int ELITE_EV_GAIN = 4;
	private static final double ELITE_COIN_FACTOR = 2.5;
	/** Coins are scarce early on: monsters drop this share of their coins at the lower level, and all of them at the higher one. */
	private static final double MIN_COIN_SHARE = 0.4;
	private static final int MIN_COIN_LEVEL = 10;
	private static final int FULL_COIN_LEVEL = 60;
	/** Fleeing succeeds if a roll below this comes out lower than the odds. */
	private static final int FLEE_ROLL = 256;
	private static final int FLEE_ODDS_PER_ATTEMPT = 30;
	/** The share of its reward that a leader pays for another win. */
	private static final double REMATCH_COIN_SHARE = 0.25;
	private static final double TRAINER_XP_FACTOR = 1.5;
	/** How many times the usual Slayer points the first win against a Slayer master gives. */
	public static final int FIRST_WIN_POINT_FACTOR = 5;
	private static final double SERUM_CHANCE = 0.15;
	/** The part of the damage of a recoil move, or of the user's HP if it deals none, that hurts its user. */
	private static final int RECOIL_DIVISOR = 4;
	/** What a monster takes of all damage while it gathers power for a move. */
	private static final double CHARGING_DAMAGE = 0.75;
	private static final double WARD_DAMAGE = 0.75;
	private static final double VEIL_DAMAGE = 0.85;
	private static final double VINES_DAMAGE = 0.85;
	private static final double BANNER_DAMAGE = 1.2;
	private static final double WIND_SPEED = 1.5;
	private static final double ICE_SPEED = 0.67;
	private static final int SHROUD_DODGE_PERCENT = 15;
	/** Critical hits land 1 in this many times after a move that studies the foe. */
	private static final int FOCUSED_CRIT_ODDS = 3;
	private static final int MAX_REPEATS = 4;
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
	/** The coins for the monsters of a tamer that were beaten so far. They are paid after the battle. */
	private int purse;
	private final List<BattleLogEntry> log = new ArrayList<>();
	private final List<Loot> loot = new ArrayList<>();
	private BallThrow lastThrow;
	private boolean playerHitFlash;
	private boolean enemyHitFlash;
	private BattleAction lastAction;
	private final List<EvolutionEvent> evolutions = new ArrayList<>();
	/** The monsters that were lost to permadeath since the window last asked. */
	private final List<FallenMonster> fallen = new ArrayList<>();
	/** The caught monster that went to the storage because the party was full, or null. */
	private MonsterInstance stored;
	/** The effects of held items that work once per battle, with the monsters that used them up. */
	private final Map<HeldEffect, Set<MonsterInstance>> usedEffects = new EnumMap<>(HeldEffect.class);
	/** Monsters that block the move of their foe this turn. */
	private final Set<MonsterInstance> guarding = new HashSet<>();
	/** Monsters that were hit this turn. */
	private final Set<MonsterInstance> hitThisTurn = new HashSet<>();
	/** Monsters whose moves crit more often until they leave the battle. */
	private final Set<MonsterInstance> focused = new HashSet<>();
	/** The only move that a monster can use because of its held item. */
	private final Map<MonsterInstance, MoveSlot> lockedMoves = new HashMap<>();
	/** How many times in a row a monster repeated its latest move. */
	private final Map<MonsterInstance, Integer> repeats = new HashMap<>();
	/** Monsters whose Undying ability already saved them this battle. */
	private final Set<MonsterInstance> undying = new HashSet<>();
	/** How many stages the stats of the monsters in battle are raised or lowered. */
	private final Map<MonsterInstance, Map<StatType, Integer>> statStages = new HashMap<>();
	/** The move that a monster gathers power for. */
	private final Map<MonsterInstance, MoveSlot> charging = new HashMap<>();
	/** The turns that the effects on each side of the field still last. */
	private final Map<FieldEffect, Integer> playerField = new EnumMap<>(FieldEffect.class);
	private final Map<FieldEffect, Integer> enemyField = new EnumMap<>(FieldEffect.class);
	private int fleeAttempts;
	private Runnable pendingAction;
	private final LeaderStrategy strategy = new LeaderStrategy(this, rng);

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
		addLog(trainer.getName() + " called on " + getEnemyMon().getDisplayName(getEnemySpecies()) + " (Lv." + getEnemyMon().getLevel() + ")!");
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
		startTurn();
		if (outcome != Outcome.ONGOING || playerMon == null || playerMon.isFainted())
		{
			return false;
		}
		boolean exhausted = isExhausted(playerMon);
		if (!exhausted && (moveSlotIndex < 0 || moveSlotIndex >= playerMon.getMoves().size()))
		{
			return false;
		}

		MoveSlot charged = charging.get(playerMon);
		MoveSlot playerSlot = charged != null ? charged : exhausted ? createLastEffort() : playerMon.getMoves().get(moveSlotIndex);
		if (charged == null && isLockedOut(playerMon, playerSlot))
		{
			addLog(Kind.FAILED, getName(playerMon) + " can only use " + MoveRegistry.get(lockedMoves.get(playerMon).getMoveId()).getName()
				+ " because of its " + HeldItemRules.getItem(playerMon).getName() + "!");
			return false;
		}
		if (charged == null && !exhausted && playerSlot.getCurrentPp() <= 0)
		{
			addLog(Kind.FAILED, "No RP left for " + MoveRegistry.get(playerSlot.getMoveId()).getName() + "!");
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

	private void startTurn()
	{
		clearFlashes();
		pendingAction = null;
		guarding.clear();
		hitThisTurn.clear();
	}

	/**
	 * Whether a monster has no RP left for any of its moves, so that all it can use is {@link MoveRegistry#LAST_EFFORT}.
	 */
	public boolean isExhausted(MonsterInstance mon)
	{
		return !charging.containsKey(mon) && mon.getMoves().stream().allMatch(slot -> slot.getCurrentPp() <= 0);
	}

	private static MoveSlot createLastEffort()
	{
		return new MoveSlot(MoveRegistry.LAST_EFFORT.getId(), 0);
	}

	/**
	 * Whether the held item of a monster keeps it from using this move, because it already used another one.
	 */
	public boolean isLockedOut(MonsterInstance mon, MoveSlot slot)
	{
		MoveSlot locked = lockedMoves.get(mon);
		return locked != null && locked != slot && locked.getCurrentPp() > 0 && HeldItemRules.has(mon, HeldEffect.MOVE_LOCK);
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
		useEmergencyItem(playerMon);
		useEmergencyItem(getEnemyMon());
		boolean enemyFainted = checkEnemyFainted();
		boolean playerFainted = outcome == Outcome.ONGOING && checkPlayerFainted();
		// It is lost even if it won the battle with its last blow
		buryFallen();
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
		boolean safe = HeldItemRules.has(mon, HeldEffect.FIELD_GUARD);
		if (!safe && field.containsKey(FieldEffect.SEEDS) && !mon.isFainted() && foe != null && !foe.isFainted())
		{
			int drained = Math.min(mon.getCurrentHp(), Math.max(1, maxHp / 12));
			hurt(mon, drained, isPlayer);
			addLog(Kind.STATUS, getName(mon) + " lost " + drained + " HP to the parasitic seeds!");
			heal(foe, foeSpecies, drained, FieldEffect.SEEDS.getDisplayName());
		}
		if (!safe && field.containsKey(FieldEffect.BURNING_GROUND) && !mon.isFainted())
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

	private boolean hasField(MonsterInstance mon, FieldEffect effect)
	{
		return getField(mon).containsKey(effect) && !(effect.isOnFoe() && HeldItemRules.has(mon, HeldEffect.FIELD_GUARD));
	}

	/**
	 * Removes what harms the side of a monster. Returns false if there is nothing.
	 */
	private boolean clearField(MonsterInstance mon)
	{
		if (!getField(mon).keySet().removeIf(FieldEffect::isOnFoe))
		{
			return false;
		}
		addLog(Kind.HEAL, getName(mon) + " cleared the ground around it!");
		return true;
	}

	/**
	 * Lets a move leave its effect on the field. Returns false if it is already there.
	 */
	private boolean placeField(FieldEffect effect, MonsterInstance user, MonsterInstance foe)
	{
		MonsterInstance target = effect.isOnFoe() ? foe : user;
		int turns = effect.getTurns() == 0 ? 0 : effect.getTurns() + HeldItemRules.getStrength(user, HeldEffect.FIELD_DURATION);
		if (getField(target).putIfAbsent(effect, turns) != null)
		{
			return false;
		}
		addLog(effect.isOnFoe() ? Kind.STATUS : Kind.HEAL, effect.getStartMessage(getName(target)));
		return true;
	}

	public boolean executeThrowBall(BallTier ball)
	{
		startTurn();
		if (outcome != Outcome.ONGOING)
		{
			return false;
		}
		if (trainerBattle)
		{
			addLog(Kind.FAILED, "You can't catch a tamer's monster!");
			return false;
		}
		MonsterInstance enemy = getEnemyMon();
		if (enemy != null && enemy.isElite())
		{
			addLog(Kind.FAILED, "Elite monsters are too powerful to be caught!");
			return false;
		}
		if (!ItemLocks.isUnlocked(save, ball))
		{
			addLog(Kind.FAILED, ball.getDisplayName() + "s are locked. " + ItemLocks.describeLock(ball.getRequiredBadges()) + ".");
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

		double ballBonus = ball.getEffectiveMultiplier(enemySpecies.getCatchRate(), SpeciesRegistry.isSlayerMonster(enemy.getSpeciesId()))
			* (playerMon == null ? 1.0 : HeldItemRules.getBonus(playerMon, HeldEffect.CATCH_BONUS));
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
			else if (save.hasRule(ChallengeRule.UIM))
			{
				save.setWaitingMonster(enemy);
				addLog(Kind.CAUGHT, "Success! But your party is full, and you have no storage. Choose who to release.");
			}
			else
			{
				save.getStorage().add(enemy);
				stored = enemy;
				addLog(Kind.CAUGHT, "Success! Your party is full, so " + enemy.getDisplayName(enemySpecies) + " was sent to storage!");
			}
			grantVictoryRewards(enemy, enemySpecies, true);
			if (Leveling.applyCap(save, enemy))
			{
				addLog(enemy.getDisplayName(enemySpecies) + " was brought down to the level cap, Lv." + enemy.getLevel() + ".");
			}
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

	/**
	 * Whether using an item on the monster in battle would do anything.
	 */
	public boolean canUseItem(ItemDefinition item)
	{
		return playerMon != null && !playerMon.isFainted() && item.getXpPercent() == 0 && ItemLocks.isUnlocked(save, item) && (ItemUse.hasEffect(item, playerMon, getPlayerSpecies())
			|| item.getBoosts().stream().anyMatch(boost -> getStage(playerMon, boost.getStat()) < StatChange.MAX_STAGE));
	}

	public boolean executeUseItem(String itemId)
	{
		startTurn();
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
		if (!canUseItem(def))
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
		def.getBoosts().forEach(boost -> changeStat(playerMon, boost.getStat(), boost.getStages(), false));

		// Queue enemy's turn after a short delay
		pendingAction = () -> finishTurn(chooseEnemyMoveSlot());
		return true;
	}

	public boolean executeSwitchMonster(int partyIndex)
	{
		startTurn();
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
		focused.remove(playerMon);
		lockedMoves.remove(playerMon);
		playerMon = target;
		playerMon.setVengeanceUsed(false);
		addLog(Kind.PLAYER_MOVE, "You called on " + playerMon.getDisplayName(getPlayerSpecies()) + "!");
		enterBattle(playerMon, getEnemyMon());

		if (!forcedSwitch)
		{
			pendingAction = () -> finishTurn(chooseEnemyMoveSlot());
			return true;
		}
		return false;
	}

	/**
	 * Tries to flee. Returns true if that failed and the enemy gets to act, see {@link #beginMoveTurn}.
	 */
	public boolean executeFlee()
	{
		startTurn();
		if (outcome != Outcome.ONGOING)
		{
			return false;
		}
		if (trainerBattle)
		{
			addLog(Kind.FAILED, "You can't flee from another tamer!");
			return false;
		}
		int odds = getFleeOdds();
		fleeAttempts++;
		if (rng.nextInt(FLEE_ROLL) < odds)
		{
			outcome = Outcome.FLED;
			addLog("You safely fled from the encounter.");
			return false;
		}
		addLog(Kind.FAILED, "You couldn't get away!");
		pendingAction = () -> finishTurn(chooseEnemyMoveSlot());
		return true;
	}

	/**
	 * How likely the next attempt to flee works, in percent.
	 */
	public int getFleeChance()
	{
		return trainerBattle ? 0 : getFleeOdds() * 100 / FLEE_ROLL;
	}

	/**
	 * A monster that is at least as fast as the enemy always gets away. Slower ones have better odds with every attempt.
	 */
	private int getFleeOdds()
	{
		if (playerMon == null || playerMon.isFainted() || save.hasRule(ChallengeRule.RANDOMIZER))
		{
			return FLEE_ROLL;
		}
		int speed = effectiveSpeed(playerMon, getPlayerSpecies());
		int enemySpeed = effectiveSpeed(getEnemyMon(), getEnemySpecies());
		if (speed >= enemySpeed || enemySpeed < 4)
		{
			return FLEE_ROLL;
		}
		return Math.min(FLEE_ROLL, speed * 32 / (enemySpeed / 4) + FLEE_ODDS_PER_ATTEMPT * (fleeAttempts + 1));
	}

	/**
	 * Uses up an effect of the monster's held item that works once per battle. Returns false if it has none left.
	 */
	private boolean useOnce(MonsterInstance mon, HeldEffect effect)
	{
		return HeldItemRules.has(mon, effect) && usedEffects.computeIfAbsent(effect, e -> new HashSet<>()).add(mon);
	}

	private boolean hasUsed(MonsterInstance mon, HeldEffect effect)
	{
		return usedEffects.getOrDefault(effect, Collections.emptySet()).contains(mon);
	}

	private void useEmergencyItem(MonsterInstance mon)
	{
		if (mon == null || mon.isFainted())
		{
			return;
		}
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		int maxHp = mon.getMaxHp(species);
		if (mon.getCurrentHp() < maxHp / 2 && useOnce(mon, HeldEffect.EMERGENCY_HEAL))
		{
			healFromItem(mon, species, maxHp * HeldItemRules.getStrength(mon, HeldEffect.EMERGENCY_HEAL) / 100);
		}
	}

	int effectiveSpeed(MonsterInstance mon, MonsterSpecies species)
	{
		return (int) (getBattleStat(mon, species, StatType.SPEED) * HeldItemRules.getBonus(mon, HeldEffect.SPEED) * AbilityRules.getSpeedMultiplier(mon)
			* (hasField(mon, FieldEffect.SWIFT_WIND) ? WIND_SPEED : 1.0) * (hasField(mon, FieldEffect.SLIPPERY_ICE) ? ICE_SPEED : 1.0));
	}

	/**
	 * The stat of a monster including its stages, but not its held item.
	 */
	private double getBattleStat(MonsterInstance mon, MonsterSpecies species, StatType stat)
	{
		return mon.getStat(species, stat) * StatChange.getMultiplier(getStage(mon, stat));
	}

	int getStage(MonsterInstance mon, StatType stat)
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
		if (byFoe && stages < 0 && preventsStatLoss(target))
		{
			addLog(Kind.ABILITY, getName(target) + "'s "
				+ (AbilityRules.preventsStatLoss(target) ? target.getAbility().getDisplayName() : HeldItemRules.getItem(target).getName()) + " kept its " + stat.getDisplayName() + " up!");
			return false;
		}
		int before = getStage(target, stat);
		int after = Math.max(-StatChange.MAX_STAGE, Math.min(StatChange.MAX_STAGE, before + stages));
		if (after == before)
		{
			addLog(Kind.FAILED, getName(target) + "'s " + stat.getDisplayName() + " is already at its " + (stages > 0 ? "highest!" : "lowest!"));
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
		addLog(stages > 0 ? Kind.STAT_UP : Kind.STAT_DOWN, getName(target) + "'s " + stat.getDisplayName() + (stages > 0 ? " rose" : " fell") + (Math.abs(stages) > 1 ? " a lot!" : "!"));
		return true;
	}

	static boolean preventsStatLoss(MonsterInstance mon)
	{
		return AbilityRules.preventsStatLoss(mon) || HeldItemRules.has(mon, HeldEffect.STAT_GUARD);
	}

	private static StatType getBestAttack(MonsterInstance mon)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		return species.getBaseAtk() >= species.getBaseMagAtk() ? StatType.ATK : StatType.MAG_ATK;
	}

	/**
	 * Applies the field, the held item and the ability of a monster that enters the battle.
	 */
	private void enterBattle(MonsterInstance mon, MonsterInstance foe)
	{
		if (mon == null || mon.isFainted())
		{
			return;
		}
		mon.setLastMoveUsedId(null);
		// The seeds left with the monster they grew on
		getField(mon).remove(FieldEffect.SEEDS);
		if (hasField(mon, FieldEffect.TOXIC_SPORES))
		{
			inflictStatus(mon, StatusCondition.POISON);
		}
		if (hasField(mon, FieldEffect.CALTROPS))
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

	private void logItem(MonsterInstance mon)
	{
		addLog(Kind.ABILITY, getName(mon) + "'s " + HeldItemRules.getItem(mon).getName() + "!");
	}

	private static String getName(MonsterInstance mon)
	{
		return mon.getDisplayName(SpeciesRegistry.get(mon.getSpeciesId()));
	}

	boolean canInflictStatus(MonsterInstance target, StatusCondition status)
	{
		return !target.isFainted() && target.getStatus() == StatusCondition.NONE
			&& !HeldItemRules.has(target, HeldEffect.STATUS_GUARD) && !hasField(target, FieldEffect.SANCTUARY) && !AbilityRules.preventsStatus(target, status);
	}

	private boolean inflictStatus(MonsterInstance target, StatusCondition status)
	{
		if (status == StatusCondition.NONE || !canInflictStatus(target, status))
		{
			return false;
		}
		target.setStatus(status);
		addLog(Kind.STATUS, getName(target) + " became " + status.getDisplayName() + "!");
		if (useOnce(target, HeldEffect.CURE_ONCE))
		{
			logItem(target);
			cure(target);
		}
		return true;
	}

	private void cure(MonsterInstance mon)
	{
		addLog(Kind.HEAL, getName(mon) + " is no longer " + mon.getStatus().getDisplayName().toLowerCase(Locale.ROOT) + ".");
		mon.setStatus(StatusCondition.NONE);
	}

	private boolean isQuick(MonsterInstance mon)
	{
		return rng.nextInt(100) < HeldItemRules.getStrength(mon, HeldEffect.QUICK);
	}

	private boolean determinePlayerFirst(Move playerMove, Move enemyMove)
	{
		if (playerMove.getPriority() != enemyMove.getPriority())
		{
			return playerMove.getPriority() > enemyMove.getPriority();
		}
		boolean playerQuick = isQuick(playerMon);
		boolean enemyQuick = isQuick(getEnemyMon());
		if (playerQuick != enemyQuick)
		{
			logItem(playerQuick ? playerMon : getEnemyMon());
			return playerQuick;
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
		int level = trainer.getHighestLevel();
		return trainer.isEliteFour() ? GRANDMASTER_HEALS : trainer.isSlayerMaster() ? 1 : 1 + level / GYM_LEVELS_PER_HEAL;
	}

	/**
	 * Lets the enemy attack, or a leader spend the turn on healing a weakened monster.
	 */
	private void performEnemyAction(MoveSlot slot)
	{
		MonsterInstance enemy = getEnemyMon();
		MonsterSpecies species = getEnemySpecies();
		int maxHp = enemy.getMaxHp(species);
		if (leaderHealsLeft > 0 && !enemy.isFainted() && enemy.getCurrentHp() < maxHp * LEADER_HEAL_THRESHOLD
			&& strategy.shouldHeal(enemy, playerMon, slot, maxHp / 2, countReserve(true)))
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
				addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " broke free of the ice!");
			}
			else
			{
				addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " is frozen and can't move!");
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
				addLog(Kind.STATUS, attacker.getDisplayName(atkSpecies) + " is sound asleep!");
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
		if (used != null && charged == null)
		{
			if (rng.nextInt(100) >= HeldItemRules.getStrength(attacker, HeldEffect.PP_SAVE))
			{
				used.drain(1);
			}
			if (HeldItemRules.has(attacker, HeldEffect.MOVE_LOCK) && !move.has(MoveTrait.LAST_EFFORT))
			{
				lockedMoves.putIfAbsent(attacker, used);
			}
			boolean repeated = move.getId().equals(attacker.getLastMoveUsedId());
			repeats.put(attacker, repeated ? Math.min(MAX_REPEATS, repeats.getOrDefault(attacker, 0) + 1) : 0);
		}
		boolean startsCharging = charged == null && used != null && move.has(MoveTrait.CHARGING) && !useOnce(attacker, HeldEffect.QUICK_CHARGE);
		boolean guardedBefore = attacker.getLastMoveUsedId() != null && MoveRegistry.get(attacker.getLastMoveUsedId()).has(MoveTrait.GUARDING);
		attacker.setLastMoveUsedId(move.getId());
		lastAction = new BattleAction(move, attackerIsPlayer, startsCharging);
		if (startsCharging)
		{
			charging.put(attacker, used);
			addLog(attackerIsPlayer ? Kind.PLAYER_MOVE : Kind.ENEMY_MOVE,
				attacker.getDisplayName(atkSpecies) + " gathers power for " + move.getName() + "!");
			return;
		}

		if (move.has(MoveTrait.LAST_EFFORT))
		{
			addLog(Kind.FAILED, attacker.getDisplayName(atkSpecies) + " has no RP left!");
		}
		addLog(attackerIsPlayer ? Kind.PLAYER_MOVE : Kind.ENEMY_MOVE, attacker.getDisplayName(atkSpecies) + " used " + move.getName() + "!");

		// Accuracy check
		if (rng.nextDouble() * 100.0 >= getHitChance(attacker, move))
		{
			addLog(Kind.FAILED, "...but it missed!");
			return;
		}

		if (!move.isSelfOnly() && guarding.contains(defender))
		{
			addLog(Kind.ABILITY, defender.getDisplayName(defSpecies) + " blocked it!");
			return;
		}

		if (!move.isSelfOnly() && rng.nextInt(100) < getDodgeChance(defender))
		{
			addLog(Kind.ABILITY, defender.getDisplayName(defSpecies) + " dodged it!");
			return;
		}

		// Status-only move
		if (move.getCategory() == MoveCategory.STATUS)
		{
			int cost = move.has(MoveTrait.RECOIL) && !HeldItemRules.has(attacker, HeldEffect.RECOIL_GUARD) ? attacker.getMaxHp(atkSpecies) / RECOIL_DIVISOR : 0;
			if (cost >= attacker.getCurrentHp())
			{
				addLog(Kind.FAILED, "But it is too weak for that!");
				return;
			}
			boolean changed = applyStatChanges(move, attacker, defender);
			boolean inflicted = inflictStatus(defender, move.getInflictsStatus());
			boolean placed = move.getFieldEffect() != null && placeField(move.getFieldEffect(), attacker, defender);
			boolean helped = applyStatusTraits(move, attacker, atkSpecies, guardedBefore);
			if (changed && cost > 0)
			{
				hurt(attacker, cost, attackerIsPlayer);
				addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " gave up " + cost + " HP!");
			}
			if (!changed && !inflicted && !placed && !helped)
			{
				addLog(Kind.FAILED, "But it had no effect!");
			}
			return;
		}

		double typeMult = move.getEffectiveness(defSpecies);
		if (typeMult == 0.0)
		{
			addLog(Kind.FAILED, "It has no effect on " + defender.getDisplayName(defSpecies) + "!");
			return;
		}

		Combo combo = move.getCombo();
		boolean comboActive = combo != null && isComboReady(combo, attacker, atkSpecies, defender, defSpecies);
		int hits = move.has(MoveTrait.MULTI_HIT) ? Move.MIN_HITS + rng.nextInt(Move.MAX_HITS - Move.MIN_HITS + 1)
			: move.has(MoveTrait.DOUBLE_HIT) ? Move.MIN_HITS : 1;
		double hitDamage = calculateDamage(attacker, atkSpecies, move, defender, defSpecies, comboActive);
		double critChance = getCritChance(attacker, move, defender);
		boolean crit = false;
		int damage = 0;
		for (int i = 0; i < hits; i++)
		{
			boolean hitCrits = rng.nextDouble() < critChance;
			crit |= hitCrits;
			damage += Math.max(1, (int) Math.floor(hitDamage * (hitCrits ? getCritMultiplier(attacker) : 1.0) * (0.85 + rng.nextDouble() * 0.15)));
		}
		comboActive |= combo != null && combo.getCondition() == ComboCondition.CRIT && crit;
		boolean savedByItem = damage >= defender.getCurrentHp() && useOnce(defender, HeldEffect.ENDURE);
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
		lastAction.setHit(typeMult, hits);
		int hpBefore = defender.getCurrentHp();
		defender.setCurrentHp(Math.max(0, hpBefore - damage));
		hitThisTurn.add(defender);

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
		if (hits > 1)
		{
			msg.append(" in ").append(hits).append(" hits");
		}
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
			heal(attacker, atkSpecies, (int) (damage / 2 * HeldItemRules.getBonus(attacker, HeldEffect.DRAIN_POWER)), move.getName());
		}
		if (comboActive)
		{
			applyCombo(combo, attacker, atkSpecies, defender);
		}
		if (move.has(MoveTrait.CLEARING))
		{
			clearField(attacker);
		}
		if (move.has(MoveTrait.RECOIL) && !attacker.isFainted() && !HeldItemRules.has(attacker, HeldEffect.RECOIL_GUARD))
		{
			int recoil = Math.max(1, damage / RECOIL_DIVISOR);
			hurt(attacker, recoil, attackerIsPlayer);
			addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " hurt itself for " + recoil + " damage!");
		}

		if (move.has(MoveTrait.LAST_EFFORT) && !attacker.isFainted())
		{
			int cost = Math.max(1, attacker.getMaxHp(atkSpecies) / RECOIL_DIVISOR);
			hurt(attacker, cost, attackerIsPlayer);
			addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " hurt itself for " + cost + " damage!");
		}

		// Passive Ability: Smite (drains 1 PP from opponent's last-used move)
		if (attacker.getAbility() == PassiveAbility.SMITE && defender.getLastMoveUsedId() != null)
		{
			for (MoveSlot defSlot : defender.getMoves())
			{
				if (defSlot.getMoveId().equals(defender.getLastMoveUsedId()) && defSlot.getCurrentPp() > 0)
				{
					defSlot.drain(1);
					addLog(Kind.ABILITY, "Smite drained 1 RP from " + defender.getDisplayName(defSpecies) + "'s " + MoveRegistry.get(defSlot.getMoveId()).getName() + "!");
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
		if (typeMult > 1.0 && !defender.isFainted() && useOnce(defender, HeldEffect.VENGEFUL))
		{
			logItem(defender);
			addLog(Kind.STATUS, getName(defender) + " is out for revenge!");
		}

		// Secondary effects of the move
		if (rng.nextInt(100) < move.getStatusChance())
		{
			inflictStatus(defender, move.getInflictsStatus());
		}
		applyStatChanges(move, attacker, defender);
	}

	/**
	 * What a hit deals if it is not critical, before the random part.
	 * Damage = (((2 * Level / 5 + 2) * Power * (Atk / Def)) / 50 + 2) * SameType * TypeMult * everything else
	 */
	double calculateDamage(MonsterInstance attacker, MonsterSpecies atkSpecies, Move move, MonsterInstance defender, MonsterSpecies defSpecies,
		boolean comboActive)
	{
		double effectiveness = move.getEffectiveness(defSpecies);
		if (effectiveness == 0.0)
		{
			return 0.0;
		}
		boolean physical = move.getCategory() == MoveCategory.PHYSICAL;
		StatType defenceStat = physical ? StatType.DEF : StatType.MAG_DEF;
		boolean piercing = move.has(MoveTrait.PIERCING) || HeldItemRules.has(attacker, HeldEffect.PIERCE);
		double attack = getBattleStat(attacker, atkSpecies, physical ? StatType.ATK : StatType.MAG_ATK);
		double defence = defender.getStat(defSpecies, defenceStat)
			* StatChange.getMultiplier(piercing ? Math.min(0, getStage(defender, defenceStat)) : getStage(defender, defenceStat));
		double power = move.getPower() * (comboActive ? move.getCombo().getPowerFactor() : 1.0);
		return (((2.0 * attacker.getLevel() / 5.0 + 2.0) * power * (attack / Math.max(1.0, defence))) / 50.0 + 2.0)
			* (AbilityRules.isOwnType(move, atkSpecies) ? 1.5 : 1.0) * effectiveness
			* HeldItemRules.getAttackMultiplier(attacker, atkSpecies, move, defender, effectiveness, repeats.getOrDefault(attacker, 0))
			* (hasUsed(attacker, HeldEffect.VENGEFUL) ? HeldItemRules.getBonus(attacker, HeldEffect.VENGEFUL) : 1.0)
			* HeldItemRules.getDefenceMultiplier(defender, defSpecies, move, effectiveness)
			* AbilityRules.getAttackMultiplier(attacker, atkSpecies, move, defender, defSpecies)
			* AbilityRules.getDefenceMultiplier(defender, defSpecies, move, effectiveness)
			* getFieldMultiplier(attacker, defender, piercing);
	}

	/**
	 * What the field and what the defender is doing multiply damage by.
	 */
	private double getFieldMultiplier(MonsterInstance attacker, MonsterInstance defender, boolean piercing)
	{
		return (hasField(attacker, FieldEffect.BATTLE_BANNER) ? BANNER_DAMAGE : 1.0)
			* (hasField(attacker, FieldEffect.GRASPING_VINES) ? VINES_DAMAGE : 1.0)
			* (!piercing && hasField(defender, FieldEffect.ARCANE_WARD) ? WARD_DAMAGE : 1.0)
			* (!piercing && hasField(defender, FieldEffect.SHADOW_VEIL) ? VEIL_DAMAGE : 1.0)
			* (charging.containsKey(defender) ? CHARGING_DAMAGE : 1.0);
	}

	/**
	 * The chance in percent that a move does not miss.
	 */
	double getHitChance(MonsterInstance attacker, Move move)
	{
		return 100.0 - (100.0 - move.getAccuracy()) * (1.0 - HeldItemRules.getStrength(attacker, HeldEffect.ACCURACY) / 100.0);
	}

	int getDodgeChance(MonsterInstance defender)
	{
		return (defender.getAbility() == PassiveAbility.EVASIVE ? 10 : 0) + HeldItemRules.getStrength(defender, HeldEffect.EVASION)
			+ (hasField(defender, FieldEffect.SHROUD) ? SHROUD_DODGE_PERCENT : 0);
	}

	/**
	 * Critical hits land 1 in 16 times, or more often with some moves, held items and abilities.
	 */
	double getCritChance(MonsterInstance attacker, Move move, MonsterInstance defender)
	{
		if (defender.getAbility() == PassiveAbility.CHITIN_SHELL || HeldItemRules.has(defender, HeldEffect.CRIT_GUARD)
			|| hasField(defender, FieldEffect.SHADOW_VEIL))
		{
			return 0.0;
		}
		int item = HeldItemRules.getStrength(attacker, HeldEffect.CRIT);
		int odds = move.isHighCrit() ? 4 : attacker.getAbility() == PassiveAbility.KEEN_EYE ? 8 : 16;
		odds = item > 0 ? Math.min(item, odds) : odds;
		return 1.0 / (focused.contains(attacker) ? Math.min(FOCUSED_CRIT_ODDS, odds) : odds);
	}

	static double getCritMultiplier(MonsterInstance attacker)
	{
		return 1.5 * HeldItemRules.getBonus(attacker, HeldEffect.CRIT_DAMAGE);
	}

	/**
	 * Whether the condition of a combo is met before its move hits. Critical hits are only known afterwards.
	 */
	boolean isComboReady(Combo combo, MonsterInstance attacker, MonsterSpecies atkSpecies, MonsterInstance defender, MonsterSpecies defSpecies)
	{
		ComboCondition condition = combo.getCondition();
		switch (condition)
		{
			case CRIT:
				return false;
			case LOWERED:
				return getStatStages(defender).values().stream().anyMatch(stage -> stage < 0);
			case WOUNDED:
				return defender.getCurrentHp() * 2 < defender.getMaxHp(defSpecies);
			case DESPERATE:
				return attacker.getCurrentHp() * 3 < attacker.getMaxHp(atkSpecies);
			case HURT:
				return hitThisTurn.contains(attacker);
			default:
				return defender.getStatus() == condition.getStatus();
		}
	}

	/**
	 * Applies what a combo does besides its power.
	 */
	private void applyCombo(Combo combo, MonsterInstance attacker, MonsterSpecies atkSpecies, MonsterInstance defender)
	{
		addLog(Kind.ABILITY, "Combo!");
		if (combo.getHealPercent() > 0)
		{
			heal(attacker, atkSpecies, attacker.getMaxHp(atkSpecies) * combo.getHealPercent() / 100, "combo");
		}
		if (defender.isFainted())
		{
			return;
		}
		if (combo.isEndingStatus())
		{
			cure(defender);
		}
		inflictStatus(defender, combo.getInflicts());
		for (StatChange change : combo.getStatChanges())
		{
			changeStat(change.isSelf() ? attacker : defender, change.getStat(), change.getStages(), !change.isSelf());
		}
	}

	/**
	 * Applies the traits of a status move. Returns whether they did anything.
	 */
	private boolean applyStatusTraits(Move move, MonsterInstance user, MonsterSpecies species, boolean guardedBefore)
	{
		boolean helped = false;
		if (move.has(MoveTrait.HEALING))
		{
			helped = heal(user, species, user.getMaxHp(species) / 2, move.getName());
		}
		if (move.has(MoveTrait.CLEANSING) && user.getStatus() != StatusCondition.NONE)
		{
			cure(user);
			helped = true;
		}
		if (move.has(MoveTrait.GUARDING) && !guardedBefore)
		{
			guarding.add(user);
			addLog(Kind.HEAL, getName(user) + " is protected this turn!");
			helped = true;
		}
		if (move.has(MoveTrait.FOCUSING) && focused.add(user))
		{
			addLog(Kind.STAT_UP, getName(user) + " found a weak spot!");
			helped = true;
		}
		return move.has(MoveTrait.CLEARING) && clearField(user) || helped;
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
		int recoil = damage * HeldItemRules.getStrength(defender, HeldEffect.RECOIL) / 100;
		if (recoil > 0)
		{
			attacker.setCurrentHp(Math.max(0, attacker.getCurrentHp() - recoil));
			addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " took " + recoil + " recoil damage!");
		}
		healFromItem(attacker, atkSpecies, damage * HeldItemRules.getStrength(attacker, HeldEffect.LIFESTEAL) / 100);
		int strain = attacker.isFainted() ? 0 : attacker.getMaxHp(atkSpecies) * HeldItemRules.getStrength(attacker, HeldEffect.STRAIN) / 100;
		if (strain > 0)
		{
			hurt(attacker, strain, attacker == playerMon);
			addLog(Kind.DAMAGE, attacker.getDisplayName(atkSpecies) + " lost " + strain + " HP to its " + HeldItemRules.getItem(attacker).getName() + ".");
		}
		if (defender.isFainted())
		{
			return;
		}
		inflictByItem(attacker, defender, HeldEffect.POISON_HIT, StatusCondition.POISON);
		inflictByItem(attacker, defender, HeldEffect.BURN_HIT, StatusCondition.BURN);
		inflictByItem(attacker, defender, HeldEffect.FREEZE_HIT, StatusCondition.FREEZE);
		inflictByItem(attacker, defender, HeldEffect.STUN_HIT, StatusCondition.STUN);
		lowerByItem(attacker, defender, HeldEffect.WEAKEN_HIT, StatType.ATK, StatType.MAG_ATK);
		lowerByItem(attacker, defender, HeldEffect.BREAK_HIT, StatType.DEF, StatType.MAG_DEF);
		lowerByItem(attacker, defender, HeldEffect.SLOW_HIT, StatType.SPEED);
	}

	private void inflictByItem(MonsterInstance attacker, MonsterInstance defender, HeldEffect effect, StatusCondition status)
	{
		if (rng.nextInt(100) < HeldItemRules.getStrength(attacker, effect) && canInflictStatus(defender, status))
		{
			logItem(attacker);
			inflictStatus(defender, status);
		}
	}

	private void lowerByItem(MonsterInstance attacker, MonsterInstance defender, HeldEffect effect, StatType... stats)
	{
		if (rng.nextInt(100) < HeldItemRules.getStrength(attacker, effect))
		{
			logItem(attacker);
			for (StatType stat : stats)
			{
				changeStat(defender, stat, -1, true);
			}
		}
	}

	private void healFromItem(MonsterInstance mon, MonsterSpecies species, int amount)
	{
		if (amount > 0)
		{
			heal(mon, species, amount, ItemRegistry.get(mon.getHeldItemId()).getName());
		}
	}

	private boolean heal(MonsterInstance mon, MonsterSpecies species, int amount, String source)
	{
		int possible = hasField(mon, FieldEffect.CURSED_GROUND) ? amount / 2 : amount;
		int healed = mon.isFainted() ? 0 : Math.min(possible, mon.getMaxHp(species) - mon.getCurrentHp());
		if (healed <= 0)
		{
			return false;
		}
		mon.setCurrentHp(mon.getCurrentHp() + healed);
		addLog(Kind.HEAL, mon.getDisplayName(species) + " restored " + healed + " HP with its " + source + ".");
		return true;
	}

	private void applyEndOfTurnStatus(MonsterInstance mon, MonsterSpecies species, boolean isPlayer)
	{
		if (mon == null || mon.isFainted())
		{
			return;
		}
		int maxHp = mon.getMaxHp(species);
		healFromItem(mon, species, maxHp * HeldItemRules.getStrength(mon, HeldEffect.REGEN) / 100);
		heal(mon, species, AbilityRules.getRegeneration(mon, maxHp), mon.getAbility().getDisplayName());
		if (mon.getAbility() == PassiveAbility.INVOCATION && rng.nextInt(100) < 30)
		{
			logAbility(mon);
			changeStat(mon, getBestAttack(mon), 1, false);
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
			chooseNextMonster();
			MonsterInstance next = getEnemyMon();
			markSeen(next);
			addLog(trainer.getName() + " called on " + next.getDisplayName(getEnemySpecies()) + " (Lv." + next.getLevel() + ")!");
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
	 * Lets a skilled leader send out the monster that does best against yours. The strongest one always comes last.
	 */
	private void chooseNextMonster()
	{
		if (trainer.getSkill() < 1.0)
		{
			return;
		}
		int best = enemyIndex;
		double bestScore = Double.NEGATIVE_INFINITY;
		for (int i = enemyIndex; i < enemyTeam.size() - 1; i++)
		{
			double score = strategy.rateMatchup(enemyTeam.get(i), playerMon, countReserve(true));
			if (score > bestScore)
			{
				bestScore = score;
				best = i;
			}
		}
		Collections.swap(enemyTeam, enemyIndex, best);
	}

	/**
	 * How many monsters besides the one in battle can still fight.
	 */
	int countReserve(boolean player)
	{
		return (int) (player ? save.getParty() : enemyTeam).stream()
			.filter(mon -> mon != (player ? playerMon : getEnemyMon()) && !mon.isFainted()).count();
	}

	/**
	 * Rewards a win against a trainer. The first win against a leader, Slayer master or one of the Grandmasters pays the most.
	 */
	private void grantTrainerRewards()
	{
		boolean firstWin = !save.hasBeaten(trainer);
		save.setTrainerDefeatTime(trainer.getId(), System.currentTimeMillis());

		int coins = purse + (trainer.isLeader() && !firstWin ? (int) (trainer.getCoinReward() * REMATCH_COIN_SHARE) : trainer.getCoinReward());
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
			addLog(Kind.REWARD, "You earned the " + trainer.getCrestTitle() + "!");
			if (save.hasRule(ChallengeRule.LEVEL_CAP))
			{
				addLog(Kind.REWARD, "The level cap is now Lv." + Leveling.getCap(save) + ".");
			}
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
		if (firstWin && !trainer.isSlayerMaster() && trainer.isLeader() && save.hasRule(ChallengeRule.ITEM_DROP))
		{
			addLog(Kind.REWARD, "More items are unlocked now.");
		}
		if (trainer.getFirstWinItemId() != null && save.getClaimedRewards().add(trainer.getId()))
		{
			ItemDefinition item = ItemRegistry.get(trainer.getFirstWinItemId());
			dropItem(item);
			ItemLocks.unlock(save, item);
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
		buryFallen();

		MonsterInstance next = findFirstAlivePlayerMon();
		if (next == null || next.isFainted())
		{
			outcome = Outcome.DEFEAT;
			addLog(Kind.FAINT, !save.hasRule(ChallengeRule.PERMADEATH) ? "All your monsters are knocked out! Heal them at an altar, priest or nurse to try again."
				: save.isRunOver() ? "All your monsters have fallen. Your run is over."
				: "Your whole party has fallen. The monsters in your storage are all you have left.");
			return true;
		}
		playerMon = next;
		addLog("You called on " + playerMon.getDisplayName(getPlayerSpecies()) + "!");
		enterBattle(playerMon, getEnemyMon());
		return true;
	}

	/**
	 * With permadeath, takes knocked out party members away for good. Their held items go back to the bag.
	 */
	private void buryFallen()
	{
		if (!save.hasRule(ChallengeRule.PERMADEATH))
		{
			return;
		}
		for (MonsterInstance mon : new ArrayList<>(save.getParty()))
		{
			if (!mon.isFainted())
			{
				continue;
			}
			save.getParty().remove(mon);
			if (mon.getHeldItemId() != null)
			{
				save.addItem(mon.getHeldItemId(), 1);
				mon.setHeldItemId(null);
			}
			MonsterInstance enemy = getEnemyMon();
			FallenMonster lost = new FallenMonster(mon.getSpeciesId(), getName(mon), mon.getLevel(), mon.isShiny(),
				enemy.getDisplayName(getEnemySpecies()) + " Lv." + enemy.getLevel(), trainerBattle ? trainer.getName() : null,
				save.getBadges().size(), System.currentTimeMillis());
			save.getFallen().add(lost);
			fallen.add(lost);
			addLog(Kind.FAINT, lost.getName() + " has fallen and is gone forever.");
		}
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
				* (enemy.isElite() ? ELITE_COIN_FACTOR : 1.0) * (playerMon == null ? 1.0 : HeldItemRules.getBonus(playerMon, HeldEffect.COIN_GAIN)));
			if (trainerBattle)
			{
				purse += coins;
			}
			else
			{
				dropCoins(coins);
				addLog(Kind.REWARD, "Found " + coins + " coins.");
			}
		}

		// Exclusive Elite drops
		if (enemy.isElite() && !captured)
		{
			dropItem(ItemRegistry.get("gilded_shard"));
			addLog(Kind.REWARD, "Elite drop! Obtained 1 Gilded Shard!");
			if (!trainerBattle && save.hasRule(ChallengeRule.ITEM_DROP))
			{
				dropEliteItem(ItemRegistry.get(ItemRegistry.UNLOCK_SCROLL));
			}
			// Trainers can be fought again and again, so only wild elites drop held items and serums
			if (!trainerBattle && rng.nextDouble() < ELITE_HELD_ITEM_CHANCE)
			{
				dropEliteItem(HeldItemRegistry.rollEliteDrop(enemySpecies.getPrimaryType(), enemySpecies.getSecondaryType(), rng));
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
			grantXp(playerMon, xpGain);
			playerMon.addEv(SpeciesRegistry.getEvStat(enemySpecies), (enemy.isElite() ? ELITE_EV_GAIN : EV_GAIN)
				+ HeldItemRules.getStrength(playerMon, HeldEffect.EV_GAIN));
		}

		// Some held items earn XP for a monster that did not fight
		for (MonsterInstance member : save.getParty())
		{
			int share = HeldItemRules.getStrength(member, HeldEffect.SHARED_XP);
			if (share > 0 && member != playerMon && member != enemy && !member.isFainted())
			{
				grantXp(member, Math.max(1, calculateScaledXp(enemy, enemySpecies, member, captured) * share / 100));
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
			scaled *= TRAINER_XP_FACTOR;
		}
		scaled *= HeldItemRules.getBonus(player, HeldEffect.XP_GAIN);
		if (captured)
		{
			scaled *= 0.75;
		}
		return Math.max(5, (int) Math.floor(scaled));
	}

	/**
	 * Gives XP to a party member, which may level up, learn moves and evolve.
	 */
	private void grantXp(MonsterInstance mon, int xpGain)
	{
		EvolutionEvent evolution = Leveling.grantXp(save, mon, xpGain, text -> addLog(Kind.LEVEL_UP, text));
		if (evolution != null)
		{
			evolutions.add(evolution);
		}
	}

	private MoveSlot chooseEnemyMoveSlot()
	{
		MonsterInstance enemy = getEnemyMon();
		if (enemy == null)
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
			if (slot.getCurrentPp() > 0 && !isLockedOut(enemy, slot))
			{
				usable.add(slot);
			}
		}
		if (usable.isEmpty())
		{
			return createLastEffort();
		}
		return trainer != null && trainer.isLeader()
			? strategy.chooseMove(enemy, playerMon, usable, countReserve(true), trainer.getSkill())
			: usable.get(rng.nextInt(usable.size()));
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
	 * The monsters that were lost for good since the last call.
	 */
	public List<FallenMonster> takeFallen()
	{
		List<FallenMonster> taken = new ArrayList<>(fallen);
		fallen.clear();
		return taken;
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
	 * The monster that was sent to the storage since the last call, or null.
	 */
	public MonsterInstance takeStored()
	{
		MonsterInstance taken = stored;
		stored = null;
		return taken;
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

	/**
	 * Whether this is an encounter with a radiant monster, and not one that belongs to a tamer.
	 */
	public boolean isWildRadiant()
	{
		return !trainerBattle && getEnemyMon() != null && getEnemyMon().isShiny();
	}

	/**
	 * Whether this is an encounter with an elite, and not one that belongs to a tamer.
	 */
	public boolean isWildElite()
	{
		return !trainerBattle && getEnemyMon() != null && getEnemyMon().isElite();
	}

	/**
	 * The species of all monsters that the enemy brought.
	 */
	public List<MonsterSpecies> getEnemyTeamSpecies()
	{
		return enemyTeam.stream().map(mon -> SpeciesRegistry.get(mon.getSpeciesId())).collect(Collectors.toList());
	}

	public PlayerSave getSave()
	{
		return save;
	}
}
