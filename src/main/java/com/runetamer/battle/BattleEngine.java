package com.runetamer.battle;

import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.Evolution;
import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.HeldEffect;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatType;
import com.runetamer.model.StatusCondition;
import com.runetamer.model.TrainerData;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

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

	private final Random rng = new Random();
	private final PlayerSave save;
	private final boolean trainerBattle;
	private final TrainerData trainer;
	private final List<MonsterInstance> enemyTeam;
	private int enemyIndex;
	private int leaderHealsLeft;
	private MonsterInstance playerMon;
	private Outcome outcome = Outcome.ONGOING;
	private final List<String> log = new ArrayList<>();
	private boolean playerHitFlash;
	private boolean enemyHitFlash;
	private boolean attackLanded;
	private final List<EvolutionEvent> evolutions = new ArrayList<>();
	/** Monsters whose held item already saved them from fainting this battle. */
	private final Set<MonsterInstance> endured = new HashSet<>();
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
		addLog("A wild " + wildEnemy.getDisplayName(getEnemySpecies()) + " (Lv." + wildEnemy.getLevel() + ") appeared!");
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

		MoveSlot playerSlot = playerMon.getMoves().get(moveSlotIndex);
		if (playerSlot.getCurrentPp() <= 0)
		{
			addLog("No PP left for " + MoveRegistry.get(playerSlot.getMoveId()).getName() + "!");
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
			if (checkEnemyFainted())
			{
				return false;
			}
			pendingAction = () ->
			{
				performEnemyAction(enemySlot);
				if (checkPlayerFainted())
				{
					return;
				}
				finishEndOfTurnStatus();
			};
			return true;
		}
		else
		{
			performEnemyAction(enemySlot);
			if (checkPlayerFainted())
			{
				return false;
			}
			pendingAction = () ->
			{
				performAttack(playerMon, getPlayerSpecies(), playerSlot, getEnemyMon(), getEnemySpecies(), true);
				if (checkEnemyFainted())
				{
					return;
				}
				finishEndOfTurnStatus();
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

	private void finishEndOfTurnStatus()
	{
		applyEndOfTurnStatus(playerMon, getPlayerSpecies(), true);
		if (checkPlayerFainted())
		{
			return;
		}
		applyEndOfTurnStatus(getEnemyMon(), getEnemySpecies(), false);
		checkEnemyFainted();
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
			addLog("You can't catch a trainer's monster!");
			return false;
		}
		MonsterInstance enemy = getEnemyMon();
		if (enemy != null && enemy.isElite())
		{
			addLog("Elite monsters are too powerful to be caught!");
			return false;
		}
		if (!save.consumeBall(ball))
		{
			addLog("You don't have any " + ball.getDisplayName() + "s left!");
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

		addLog("You threw a " + ball.getDisplayName() + " at " + enemy.getDisplayName(enemySpecies) + "!");

		// Classic catch roll threshold against 255
		double roll = rng.nextDouble() * 255.0;
		if (ball.isGuaranteedCatch() || catchScore >= 255.0 || roll < catchScore)
		{
			outcome = Outcome.CAPTURED;
			save.recordCatch(enemy.getSpeciesId(), enemy.isShiny());
			save.incrementTotalCaptures();
			enemy.setVengeanceUsed(false);

			if (save.getParty().size() < 6)
			{
				save.getParty().add(enemy);
				addLog("Success! " + enemy.getDisplayName(enemySpecies) + " joined your party!");
			}
			else
			{
				save.getStorage().add(enemy);
				addLog("Success! " + enemy.getDisplayName(enemySpecies) + " was sent to storage!");
			}
			grantVictoryRewards(enemy, enemySpecies, true);
			return false;
		}
		else
		{
			addLog("Oh no! " + enemy.getDisplayName(enemySpecies) + " broke free!");
			// Queue enemy's free turn after a short delay
			pendingAction = () ->
			{
				MoveSlot enemySlot = chooseEnemyMoveSlot();
				performAttack(enemy, enemySpecies, enemySlot, playerMon, getPlayerSpecies(), false);
				if (!checkPlayerFainted())
				{
					finishEndOfTurnStatus();
				}
			};
			return true;
		}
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
			addLog("That item can't be used in battle.");
			return false;
		}
		if (!save.consumeItem(itemId))
		{
			addLog("You don't have any " + def.getName() + " left!");
			return false;
		}

		MonsterSpecies ps = getPlayerSpecies();
		if (def.getHealAmount() > 0)
		{
			int maxHp = playerMon.getMaxHp(ps);
			int healed = Math.min(def.getHealAmount(), maxHp - playerMon.getCurrentHp());
			playerMon.setCurrentHp(Math.min(maxHp, playerMon.getCurrentHp() + def.getHealAmount()));
			addLog("Used " + def.getName() + "! Restored " + healed + " HP.");
		}
		if (def.isCuresStatus() && playerMon.getStatus() != StatusCondition.NONE)
		{
			playerMon.setStatus(StatusCondition.NONE);
			addLog(playerMon.getDisplayName(ps) + "'s status was cured!");
		}
		if (def.isRestoresPp())
		{
			for (MoveSlot slot : playerMon.getMoves())
			{
				slot.restore();
			}
			addLog("All move PP restored!");
		}

		// Queue enemy's turn after a short delay
		pendingAction = () ->
		{
			MoveSlot enemySlot = chooseEnemyMoveSlot();
			performEnemyAction(enemySlot);
			if (!checkPlayerFainted())
			{
				finishEndOfTurnStatus();
			}
		};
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
		playerMon = target;
		playerMon.setVengeanceUsed(false);
		addLog("Go, " + playerMon.getDisplayName(getPlayerSpecies()) + "!");

		if (!forcedSwitch)
		{
			pendingAction = () ->
			{
				MoveSlot enemySlot = chooseEnemyMoveSlot();
				performEnemyAction(enemySlot);
				checkPlayerFainted();
			};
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
			addLog("You can't flee from a Gym or Elite Four battle!");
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
	private static double heldPower(MonsterInstance attacker, Move move)
	{
		double bonus = heldBonus(attacker, HeldEffect.ALL_POWER)
			* heldBonus(attacker, move.getCategory() == MoveCategory.PHYSICAL ? HeldEffect.PHYSICAL_POWER : HeldEffect.MAGIC_POWER);
		int typeStrength = heldStrength(attacker, HeldEffect.TYPE_POWER);
		if (typeStrength > 0 && ItemRegistry.get(attacker.getHeldItemId()).getHeldType() == move.getType())
		{
			bonus *= 1.0 + typeStrength / 100.0;
		}
		return bonus;
	}

	private static int effectiveSpeed(MonsterInstance mon, MonsterSpecies species)
	{
		return (int) (mon.getStat(species, StatType.SPEED) * heldBonus(mon, HeldEffect.SPEED));
	}

	private static boolean canInflictStatus(MonsterInstance target)
	{
		return target.getStatus() == StatusCondition.NONE && heldStrength(target, HeldEffect.STATUS_GUARD) == 0;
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
			enemy.setStatus(StatusCondition.NONE);
			addLog(trainer.getName() + " used a Saradomin Brew! " + enemy.getDisplayName(species) + " recovered "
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
				addLog(attacker.getDisplayName(atkSpecies) + " thawed out!");
			}
			else
			{
				addLog(attacker.getDisplayName(atkSpecies) + " is frozen solid!");
				return;
			}
		}
		else if (status == StatusCondition.SLEEP)
		{
			if (rng.nextInt(100) < 35)
			{
				attacker.setStatus(StatusCondition.NONE);
				addLog(attacker.getDisplayName(atkSpecies) + " woke up!");
			}
			else
			{
				addLog(attacker.getDisplayName(atkSpecies) + " is fast asleep!");
				return;
			}
		}
		else if (status == StatusCondition.STUN && rng.nextInt(100) < 30)
		{
			addLog(attacker.getDisplayName(atkSpecies) + " is stunned and couldn't move!");
			return;
		}

		Move move = slot != null ? MoveRegistry.get(slot.getMoveId()) : MoveRegistry.get("slash");
		if (slot != null)
		{
			slot.drain(1);
		}
		attacker.setLastMoveUsedId(move.getId());

		addLog(attacker.getDisplayName(atkSpecies) + " used " + move.getName() + "!");

		// Accuracy check
		if (move.getAccuracy() < 100 && rng.nextInt(100) >= move.getAccuracy())
		{
			addLog("...but it missed!");
			return;
		}

		// Status-only move
		if (move.getCategory() == MoveCategory.STATUS)
		{
			if (move.getInflictsStatus() != StatusCondition.NONE && canInflictStatus(defender))
			{
				defender.setStatus(move.getInflictsStatus());
				addLog(defender.getDisplayName(defSpecies) + " became " + move.getInflictsStatus().getDisplayName() + "!");
			}
			else
			{
				addLog("But it had no effect!");
			}
			return;
		}

		// Exact Battle Damage Formula from GDD:
		// Damage = (((2 * Level / 5 + 2) * Power * (Atk / Def)) / 50 + 2) * STAB * TypeMult * Crit * Random(0.85..1.00)
		int level = attacker.getLevel();
		double power = move.getPower();
		boolean isPhysical = move.getCategory() == MoveCategory.PHYSICAL;

		double atkStat = attacker.getStat(atkSpecies, isPhysical ? StatType.ATK : StatType.MAG_ATK);
		double defStat = Math.max(1.0, defender.getStat(defSpecies, isPhysical ? StatType.DEF : StatType.MAG_DEF));

		atkStat *= heldPower(attacker, move);
		defStat *= heldBonus(defender, isPhysical ? HeldEffect.DEFENCE : HeldEffect.MAGIC_DEFENCE);

		double stab = (move.getType() == atkSpecies.getPrimaryType() || move.getType() == atkSpecies.getSecondaryType()) ? 1.5 : 1.0;
		double typeMult = RuneType.getEffectiveness(move.getType(), defSpecies.getPrimaryType(), defSpecies.getSecondaryType());

		if (typeMult == 0.0)
		{
			addLog("It has no effect on " + defender.getDisplayName(defSpecies) + "!");
			return;
		}

		// Critical hit: base 1/16 (6.25%), boosted to 1/4 (25%) with a high-crit move or crit item
		int critItem = heldStrength(attacker, HeldEffect.CRIT);
		boolean crit = rng.nextInt(move.isHighCrit() ? 4 : critItem > 0 ? critItem : 16) == 0;
		double critMult = crit ? 1.5 : 1.0;

		double randFactor = 0.85 + (rng.nextDouble() * 0.15);

		double rawDamage = (((2.0 * level / 5.0 + 2.0) * power * (atkStat / defStat)) / 50.0 + 2.0)
			* stab * typeMult * critMult * randFactor;

		// Passive Abilities (Defender)
		PassiveAbility defAbility = defender.getAbility();
		if (defAbility == PassiveAbility.PROTECT_MELEE && isPhysical)
		{
			rawDamage *= 0.75;
		}
		else if (defAbility == PassiveAbility.PROTECT_MAGIC && !isPhysical)
		{
			rawDamage *= 0.75;
		}
		if (defAbility == PassiveAbility.DRAGONHIDE && (move.getType() == RuneType.FIRE || move.getType() == RuneType.WATER))
		{
			rawDamage *= 0.5;
		}

		int damage = Math.max(1, (int) Math.floor(rawDamage));
		boolean savedByItem = damage >= defender.getCurrentHp() && heldStrength(defender, HeldEffect.ENDURE) > 0 && endured.add(defender);
		if (savedByItem)
		{
			damage = defender.getCurrentHp() - 1;
		}
		attackLanded = true;
		defender.setCurrentHp(Math.max(0, defender.getCurrentHp() - damage));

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
			msg.append(" — Super Effective!");
		}
		else if (typeMult <= 0.5)
		{
			msg.append(" — Not very effective...");
		}
		addLog(msg.toString());
		applyHeldHitEffects(attacker, atkSpecies, defender, defSpecies, damage, savedByItem);

		// Passive Ability: Smite (drains 1 PP from opponent's last-used move)
		if (attacker.getAbility() == PassiveAbility.SMITE && defender.getLastMoveUsedId() != null)
		{
			for (MoveSlot defSlot : defender.getMoves())
			{
				if (defSlot.getMoveId().equals(defender.getLastMoveUsedId()) && defSlot.getCurrentPp() > 0)
				{
					defSlot.drain(1);
					addLog("Smite drained 1 PP from " + defender.getDisplayName(defSpecies) + "'s " + MoveRegistry.get(defSlot.getMoveId()).getName() + "!");
					break;
				}
			}
		}

		// Passive Ability: Vengeance (reflects 25% damage once per battle)
		if (defAbility == PassiveAbility.VENGEANCE && !defender.isVengeanceUsed() && damage > 0)
		{
			defender.setVengeanceUsed(true);
			int reflect = Math.max(1, (int) Math.floor(damage * 0.25));
			attacker.setCurrentHp(Math.max(0, attacker.getCurrentHp() - reflect));
			addLog("Taste Vengeance! Reflected " + reflect + " damage back!");
		}

		// Passive Ability: Venomous (20% chance on contact moves to inflict Poison)
		if (attacker.getAbility() == PassiveAbility.VENOMOUS && move.isContact()
			&& canInflictStatus(defender) && !defender.isFainted()
			&& rng.nextInt(100) < 20)
		{
			defender.setStatus(StatusCondition.POISON);
			addLog("Venomous poisoned " + defender.getDisplayName(defSpecies) + "!");
		}

		// Secondary move status chance
		if (move.getInflictsStatus() != StatusCondition.NONE && canInflictStatus(defender)
			&& !defender.isFainted() && move.getStatusChance() > 0
			&& rng.nextInt(100) < move.getStatusChance())
		{
			defender.setStatus(move.getInflictsStatus());
			addLog(defender.getDisplayName(defSpecies) + " became " + move.getInflictsStatus().getDisplayName() + "!");
		}
	}

	private void applyHeldHitEffects(MonsterInstance attacker, MonsterSpecies atkSpecies,
		MonsterInstance defender, MonsterSpecies defSpecies, int damage, boolean savedByItem)
	{
		if (savedByItem)
		{
			addLog(defender.getDisplayName(defSpecies) + " held on with its " + ItemRegistry.get(defender.getHeldItemId()).getName() + "!");
		}
		int recoil = damage * heldStrength(defender, HeldEffect.RECOIL) / 100;
		if (recoil > 0)
		{
			attacker.setCurrentHp(Math.max(0, attacker.getCurrentHp() - recoil));
			addLog(attacker.getDisplayName(atkSpecies) + " took " + recoil + " recoil damage!");
		}
		healFromItem(attacker, atkSpecies, damage * heldStrength(attacker, HeldEffect.LIFESTEAL) / 100);
	}

	private void healFromItem(MonsterInstance mon, MonsterSpecies species, int amount)
	{
		int healed = mon.isFainted() ? 0 : Math.min(amount, mon.getMaxHp(species) - mon.getCurrentHp());
		if (healed > 0)
		{
			mon.setCurrentHp(mon.getCurrentHp() + healed);
			addLog(mon.getDisplayName(species) + " restored " + healed + " HP with its " + ItemRegistry.get(mon.getHeldItemId()).getName() + ".");
		}
	}

	private void applyEndOfTurnStatus(MonsterInstance mon, MonsterSpecies species, boolean isPlayer)
	{
		if (mon == null || mon.isFainted())
		{
			return;
		}
		healFromItem(mon, species, mon.getMaxHp(species) * heldStrength(mon, HeldEffect.REGEN) / 100);
		StatusCondition status = mon.getStatus();
		if (status == StatusCondition.POISON || status == StatusCondition.BURN)
		{
			int dmg = Math.max(1, mon.getMaxHp(species) / 8);
			mon.setCurrentHp(Math.max(0, mon.getCurrentHp() - dmg));
			addLog(mon.getDisplayName(species) + " took " + dmg + " " + status.getDisplayName().toLowerCase() + " damage!");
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

		addLog(enemy.getDisplayName(enemySpecies) + " fainted!");
		grantVictoryRewards(enemy, enemySpecies, false);

		if (trainerBattle && enemyIndex + 1 < enemyTeam.size())
		{
			enemyIndex++;
			MonsterInstance next = getEnemyMon();
			markSeen(next);
			addLog(trainer.getName() + " sent out " + next.getDisplayName(getEnemySpecies()) + " (Lv." + next.getLevel() + ")!");
			// Reflected damage can take down both monsters at once
			checkPlayerFainted();
			return true;
		}

		outcome = Outcome.VICTORY;
		save.incrementTotalBattlesWon();

		if (trainerBattle && trainer != null)
		{
			save.addCoins(trainer.getCoinReward());
			addLog("Defeated " + trainer.getName() + "! Earned " + trainer.getCoinReward() + " coins.");
			if (!trainer.isEliteFour() && trainer.getBadgeName() != null && !save.getBadges().contains(trainer.getBadgeName()))
			{
				save.getBadges().add(trainer.getBadgeName());
				addLog("You earned the " + trainer.getBadgeName() + "!");
			}
			else if (trainer.isEliteFour() && !save.getEliteFourDefeated().contains(trainer.getId()))
			{
				save.getEliteFourDefeated().add(trainer.getId());
				addLog("You conquered " + trainer.getTitle() + "!");
			}
		}
		return true;
	}

	private boolean checkPlayerFainted()
	{
		if (playerMon == null || !playerMon.isFainted())
		{
			return false;
		}
		addLog(playerMon.getDisplayName(getPlayerSpecies()) + " fainted!");

		MonsterInstance next = findFirstAlivePlayerMon();
		if (next == null || next.isFainted())
		{
			outcome = Outcome.DEFEAT;
			addLog("All your monsters fainted! Heal them at an altar, priest or nurse to try again.");
			return true;
		}
		playerMon = next;
		addLog("You sent out " + playerMon.getDisplayName(getPlayerSpecies()) + "!");
		return true;
	}

	private void grantVictoryRewards(MonsterInstance enemy, MonsterSpecies enemySpecies, boolean captured)
	{
		// Coins (trainers pay out much more)
		int coinSpan = Math.max(1, enemySpecies.getCoinDropMax() - enemySpecies.getCoinDropMin() + 1);
		int coins = enemySpecies.getCoinDropMin() + rng.nextInt(coinSpan);
		if (enemy.isElite())
		{
			coins = (int) (coins * 2.5);
		}
		if (trainerBattle)
		{
			coins = (int) (coins * 1.5);
		}
		save.addCoins(coins);
		addLog("Found " + coins + " coins.");

		// Exclusive Elite drops
		if (enemy.isElite() && !captured)
		{
			save.addItem("gilded_shard", 1);
			addLog("Elite drop! Obtained 1 Gilded Shard!");
			// Trainers can be fought again and again, so only wild elites drop held items
			if (!trainerBattle && rng.nextDouble() < ELITE_HELD_ITEM_CHANCE)
			{
				ItemDefinition held = ItemRegistry.rollEliteHeldItem(enemySpecies.getPrimaryType(), enemySpecies.getSecondaryType(), rng);
				save.addItem(held.getId(), 1);
				addLog("Elite drop! Obtained " + held.getName() + "!");
			}
		}

		// Pokémon-style scaled XP & EVs for active player monster
		if (playerMon != null && !playerMon.isFainted())
		{
			int xpGain = calculateScaledXp(enemy, enemySpecies, playerMon, trainerBattle, captured);
			grantXpAndCheckLevelUp(playerMon, xpGain);
			// Training points / EV gain
			StatType[] stats = StatType.values();
			StatType evStat = stats[rng.nextInt(stats.length)];
			playerMon.addEv(evStat, enemy.isElite() ? 4 : 2);
		}
	}

	/**
	 * Pokémon-style scaled XP formula:
	 * XP = floor((BaseXP * Le / 5) * ((2 * Le + 10) / (Le + Lp + 10))^2.5 + 1) * TrainerBonus * CaptureMod
	 */
	private int calculateScaledXp(
		MonsterInstance enemy,
		MonsterSpecies enemySpecies,
		MonsterInstance player,
		boolean isTrainer,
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

		if (isTrainer)
		{
			scaled *= 1.5;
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
		addLog(mon.getDisplayName(species) + " gained " + xpGain + " XP.");

		int cap = save.isChallengeModeLevelCap() ? save.getCurrentLevelCap() : MonsterInstance.MAX_LEVEL;
		while (mon.getLevel() < cap && mon.getXp() >= MonsterInstance.xpForLevel(mon.getLevel() + 1))
		{
			mon.setLevel(mon.getLevel() + 1);
			addLog(mon.getDisplayName(species) + " leveled up to Lv." + mon.getLevel() + "!");

			// Learnset check
			String newMoveId = species.getLearnset().get(mon.getLevel());
			if (newMoveId != null && !hasMove(mon, newMoveId))
			{
				Move move = MoveRegistry.get(newMoveId);
				if (mon.getMoves().size() < 4)
				{
					mon.getMoves().add(new MoveSlot(move.getId(), move.getMaxPp()));
					addLog(mon.getDisplayName(species) + " learned " + move.getName() + "!");
				}
				else
				{
					addLog(mon.getDisplayName(species) + " can learn " + move.getName() + " (inspect it in the Party tab to change its moves).");
				}
			}

			// Level-based evolution check
			Evolution evolution = EvolutionRegistry.getLevelEvolution(species.getId());
			if (evolution != null && mon.getLevel() >= evolution.getLevel() && !mon.isEvolutionStopped())
			{
				MonsterSpecies evo = SpeciesRegistry.get(evolution.getToId());
				addLog("What? " + species.getName() + " evolved into " + evo.getName() + "!");
				mon.setSpeciesId(evo.getId());
				save.recordCaught(evo.getId(), mon.isShiny());
				species = evo;
				mon.healFull(evo);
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
				if (canInflictStatus(playerMon) && rng.nextInt(100) < LEADER_STATUS_MOVE_PERCENT)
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
	 * A number to compare moves by. It leaves out everything that is the same for all moves of a monster.
	 */
	private static double estimateDamage(MonsterInstance attacker, MonsterSpecies atkSpecies, Move move,
		MonsterInstance defender, MonsterSpecies defSpecies)
	{
		boolean physical = move.getCategory() == MoveCategory.PHYSICAL;
		double attack = attacker.getStat(atkSpecies, physical ? StatType.ATK : StatType.MAG_ATK) * heldPower(attacker, move);
		double defence = Math.max(1.0, defender.getStat(defSpecies, physical ? StatType.DEF : StatType.MAG_DEF))
			* heldBonus(defender, physical ? HeldEffect.DEFENCE : HeldEffect.MAGIC_DEFENCE);
		boolean sameType = move.getType() == atkSpecies.getPrimaryType() || move.getType() == atkSpecies.getSecondaryType();
		return move.getPower() * move.getAccuracy() * attack / defence * (sameType ? 1.5 : 1.0)
			* RuneType.getEffectiveness(move.getType(), defSpecies.getPrimaryType(), defSpecies.getSecondaryType());
	}

	private void clearFlashes()
	{
		playerHitFlash = false;
		enemyHitFlash = false;
		attackLanded = false;
	}

	private void addLog(String message)
	{
		log.add(message);
		if (log.size() > 80)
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
		return log;
	}

	/**
	 * Whether an attack dealt damage during the latest action.
	 */
	public boolean isAttackLanded()
	{
		return attackLanded;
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
