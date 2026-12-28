package com.runetamer.battle;

import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.Combo;
import com.runetamer.model.ComboCondition;
import com.runetamer.model.FieldEffect;
import com.runetamer.model.HeldEffect;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.MoveTrait;
import com.runetamer.model.StatChange;
import com.runetamer.model.StatType;
import com.runetamer.model.StatusCondition;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * How leaders choose their moves. For every move it plays the next turns through with average numbers, and compares how much
 * damage their monster deals before it falls. That tells when raising a stat, a field effect, a combo or healing is worth a turn.
 */
final class LeaderStrategy
{
	/** How many turns ahead leaders think. */
	private static final int HORIZON = 9;
	private static final double AVERAGE_ROLL = 0.925;
	/** What the HP that is left counts for, compared to dealing damage. */
	private static final double HP_WORTH = 0.35;
	/** How much better than another move healing has to be, as leaders can only do it a few times. */
	private static final double HEAL_MARGIN = 0.25;
	/** Scores vary by this share, so leaders are not fully predictable. */
	private static final double VARIATION = 0.05;

	private final BattleEngine engine;
	private final Random rng;

	LeaderStrategy(BattleEngine engine, Random rng)
	{
		this.engine = engine;
		this.rng = rng;
	}

	/**
	 * An attack with the damage it deals on average if nothing about the battle changes.
	 */
	private static final class Attack
	{
		private Move move;
		private double damage;
		private boolean physical;
	}

	/**
	 * The state of the battle in the turns that are played through.
	 */
	private static final class Duel
	{
		private double hp;
		private double maxHp;
		private double foeHp;
		private double foeMaxHp;
		private int foeReserve;
		private double speed;
		private double foeSpeed;
		/** What the damage of physical and magic moves is multiplied by because of changes in these turns. */
		private double physical = 1.0;
		private double magic = 1.0;
		private double foePhysical = 1.0;
		private double foeMagic = 1.0;
		private double foePhysicalDamage;
		private double foeMagicDamage;
		private StatusCondition foeStatus = StatusCondition.NONE;
		/** How likely it is that the foe has its status condition. */
		private double foeStatusChance;
		private int foeStatusTurns;
		private boolean foeLowered;
		private boolean seeds;
		private int burningTurns;
		private int poolTurns;
		private int wardTurns;
		private double wardFactor = 1.0;
		private int bannerTurns;
		private boolean caltrops;
		private boolean spores;
		private double regeneration;
		private double selfDamage;
		private boolean guarded;
		private boolean hurt;
		private boolean charged;
		private double dealt;
	}

	/**
	 * Picks a move. The less skill a leader has, the more often it just picks its strongest attack.
	 */
	MoveSlot chooseMove(MonsterInstance mon, MonsterInstance foe, List<MoveSlot> usable, int foeReserve, double skill)
	{
		boolean plans = rng.nextDouble() < skill;
		List<Attack> attacks = getAttacks(mon, foe, usable);
		Duel start = createDuel(mon, foe, foeReserve);
		MoveSlot best = usable.get(0);
		double bestScore = Double.NEGATIVE_INFINITY;
		for (MoveSlot slot : usable)
		{
			Move move = MoveRegistry.get(slot.getMoveId());
			double score = plans
				? play(copy(start), attacks, move, mon, foe) * (1.0 + (rng.nextDouble() - 0.5) * 2 * VARIATION)
				: attacks.stream().filter(attack -> attack.move == move)
					.mapToDouble(attack -> attack.damage * getComboFactor(start, move) * (move.has(MoveTrait.CHARGING) ? 0.5 : 1.0)).findFirst().orElse(-1);
			if (score > bestScore)
			{
				bestScore = score;
				best = slot;
			}
		}
		return best;
	}

	/**
	 * How well a monster would do against the foe.
	 */
	double rateMatchup(MonsterInstance mon, MonsterInstance foe, int foeReserve)
	{
		if (foe == null)
		{
			return 0.0;
		}
		List<Attack> attacks = getAttacks(mon, foe, mon.getMoves());
		Duel start = createDuel(mon, foe, foeReserve);
		return mon.getMoves().stream()
			.mapToDouble(slot -> play(copy(start), attacks, MoveRegistry.get(slot.getMoveId()), mon, foe)).max().orElse(0.0);
	}

	/**
	 * Whether healing helps more than the move that the monster wanted to use.
	 */
	boolean shouldHeal(MonsterInstance mon, MonsterInstance foe, MoveSlot chosen, int amount, int foeReserve)
	{
		List<Attack> attacks = getAttacks(mon, foe, mon.getMoves());
		Duel attacking = createDuel(mon, foe, foeReserve);
		Duel healing = copy(attacking);
		// The foe has moved already
		act(attacking, attacks, MoveRegistry.get(chosen == null ? "slash" : chosen.getMoveId()), mon, foe);
		endTurn(attacking);
		healing.hp = Math.min(healing.maxHp, healing.hp + amount);
		endTurn(healing);
		return playOn(healing, attacks) > playOn(attacking, attacks) + HEAL_MARGIN;
	}

	private List<Attack> getAttacks(MonsterInstance mon, MonsterInstance foe, List<MoveSlot> slots)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		MonsterSpecies foeSpecies = SpeciesRegistry.get(foe.getSpeciesId());
		List<Attack> attacks = new ArrayList<>();
		for (MoveSlot slot : slots)
		{
			Move move = MoveRegistry.get(slot.getMoveId());
			if (move.getCategory() == MoveCategory.STATUS || slot.getCurrentPp() <= 0)
			{
				continue;
			}
			Attack attack = new Attack();
			attack.move = move;
			attack.physical = move.getCategory() == MoveCategory.PHYSICAL;
			double crits = engine.getCritChance(mon, move, foe) * (BattleEngine.getCritMultiplier(mon) - 1.0);
			attack.damage = engine.calculateDamage(mon, species, move, foe, foeSpecies, false) * move.getAverageHits() * AVERAGE_ROLL
				* (1.0 + crits) * engine.getHitChance(mon, move) / 100.0 * (1.0 - engine.getDodgeChance(foe) / 100.0);
			attacks.add(attack);
		}
		return attacks;
	}

	private Duel createDuel(MonsterInstance mon, MonsterInstance foe, int foeReserve)
	{
		MonsterSpecies species = SpeciesRegistry.get(mon.getSpeciesId());
		MonsterSpecies foeSpecies = SpeciesRegistry.get(foe.getSpeciesId());
		Duel duel = new Duel();
		duel.hp = mon.getCurrentHp();
		duel.maxHp = mon.getMaxHp(species);
		duel.foeHp = foe.getCurrentHp();
		duel.foeMaxHp = foe.getMaxHp(foeSpecies);
		duel.foeReserve = foeReserve;
		duel.speed = engine.effectiveSpeed(mon, species);
		duel.foeSpeed = engine.effectiveSpeed(foe, foeSpecies);
		for (Attack attack : getAttacks(foe, mon, foe.getMoves()))
		{
			double damage = attack.move.has(MoveTrait.CHARGING) ? attack.damage / 2 : attack.damage;
			if (attack.physical)
			{
				duel.foePhysicalDamage = Math.max(duel.foePhysicalDamage, damage);
			}
			else
			{
				duel.foeMagicDamage = Math.max(duel.foeMagicDamage, damage);
			}
		}
		duel.foeStatus = foe.getStatus();
		duel.foeStatusChance = duel.foeStatus == StatusCondition.NONE ? 0.0 : 1.0;
		duel.foeLowered = engine.getStatStages(foe).values().stream().anyMatch(stage -> stage < 0);
		duel.seeds = engine.getFieldEffects(foe).containsKey(FieldEffect.SEEDS);
		duel.burningTurns = engine.getFieldEffects(foe).getOrDefault(FieldEffect.BURNING_GROUND, 0);
		duel.caltrops = engine.getFieldEffects(foe).containsKey(FieldEffect.CALTROPS);
		duel.spores = engine.getFieldEffects(foe).containsKey(FieldEffect.TOXIC_SPORES);
		duel.poolTurns = engine.getFieldEffects(mon).getOrDefault(FieldEffect.HEALING_POOL, 0);
		duel.regeneration = duel.maxHp * HeldItemRules.getStrength(mon, HeldEffect.REGEN) / 100.0
			+ AbilityRules.getRegeneration(mon, (int) duel.maxHp);
		duel.selfDamage = mon.getStatus().isDamaging() ? duel.maxHp / 8 : 0;
		return duel;
	}

	private static Duel copy(Duel from)
	{
		Duel to = new Duel();
		to.hp = from.hp;
		to.maxHp = from.maxHp;
		to.foeHp = from.foeHp;
		to.foeMaxHp = from.foeMaxHp;
		to.foeReserve = from.foeReserve;
		to.speed = from.speed;
		to.foeSpeed = from.foeSpeed;
		to.foePhysicalDamage = from.foePhysicalDamage;
		to.foeMagicDamage = from.foeMagicDamage;
		to.foeStatus = from.foeStatus;
		to.foeStatusChance = from.foeStatusChance;
		to.foeLowered = from.foeLowered;
		to.seeds = from.seeds;
		to.burningTurns = from.burningTurns;
		to.caltrops = from.caltrops;
		to.spores = from.spores;
		to.poolTurns = from.poolTurns;
		to.regeneration = from.regeneration;
		to.selfDamage = from.selfDamage;
		return to;
	}

	/**
	 * Plays a turn with the given move and the following ones with the best attacks. Returns how well that goes.
	 */
	private double play(Duel duel, List<Attack> attacks, Move move, MonsterInstance mon, MonsterInstance foe)
	{
		boolean first = move.getPriority() != 0 ? move.getPriority() > 0 : duel.speed >= duel.foeSpeed;
		if (!first)
		{
			foeActs(duel);
		}
		if (duel.hp > 0)
		{
			act(duel, attacks, move, mon, foe);
			if (first && duel.foeHp > 0)
			{
				foeActs(duel);
			}
		}
		endTurn(duel);
		return playOn(duel, attacks);
	}

	private double playOn(Duel duel, List<Attack> attacks)
	{
		for (int turn = 1; turn < HORIZON && duel.hp > 0 && duel.foeHp > 0; turn++)
		{
			boolean first = duel.speed >= duel.foeSpeed;
			if (!first)
			{
				foeActs(duel);
			}
			if (duel.hp > 0)
			{
				attackBest(duel, attacks);
				if (first && duel.foeHp > 0)
				{
					foeActs(duel);
				}
			}
			endTurn(duel);
		}
		return duel.dealt / duel.foeMaxHp + HP_WORTH * Math.max(0.0, duel.hp) / duel.maxHp;
	}

	private void attackBest(Duel duel, List<Attack> attacks)
	{
		Attack best = null;
		double bestDamage = 0.0;
		for (Attack attack : attacks)
		{
			double damage = getDamage(duel, attack) * (attack.move.has(MoveTrait.CHARGING) && !duel.charged ? 0.5 : 1.0);
			if (damage > bestDamage)
			{
				bestDamage = damage;
				best = attack;
			}
		}
		if (best != null)
		{
			hit(duel, best, bestDamage);
		}
	}

	private static double getDamage(Duel duel, Attack attack)
	{
		return attack.damage * (attack.physical ? duel.physical : duel.magic) * getComboFactor(duel, attack.move)
			* (duel.bannerTurns > 0 ? 1.2 : 1.0);
	}

	private static double getComboFactor(Duel duel, Move move)
	{
		Combo combo = move.getCombo();
		if (combo == null || combo.getCondition() == ComboCondition.CRIT)
		{
			return 1.0;
		}
		double chance;
		switch (combo.getCondition())
		{
			case LOWERED:
				chance = duel.foeLowered ? 1.0 : 0.0;
				break;
			case WOUNDED:
				chance = duel.foeHp * 2 < duel.foeMaxHp ? 1.0 : 0.0;
				break;
			case DESPERATE:
				chance = duel.hp * 3 < duel.maxHp ? 1.0 : 0.0;
				break;
			case HURT:
				chance = duel.hurt ? 1.0 : 0.0;
				break;
			default:
				chance = combo.getCondition().getStatus() == duel.foeStatus ? duel.foeStatusChance : 0.0;
				break;
		}
		return 1.0 + (combo.getPowerFactor() - 1.0) * chance;
	}

	private static void hit(Duel duel, Attack attack, double damage)
	{
		double lost = Math.min(duel.foeHp, damage);
		Move move = attack.move;
		if (move.getCombo() != null && move.getCombo().isEndingStatus() && move.getCombo().getCondition().getStatus() == duel.foeStatus)
		{
			duel.foeStatus = StatusCondition.NONE;
			duel.foeStatusChance = 0.0;
		}
		loseHp(duel, lost);
		if (move.has(MoveTrait.DRAINING))
		{
			duel.hp = Math.min(duel.maxHp, duel.hp + lost / 2);
		}
		if (move.has(MoveTrait.RECOIL))
		{
			duel.hp -= lost / 4;
		}
	}

	private static void loseHp(Duel duel, double amount)
	{
		double lost = Math.min(duel.foeHp, amount);
		duel.foeHp -= lost;
		duel.dealt += lost;
	}

	private static void foeActs(Duel duel)
	{
		if (duel.guarded)
		{
			return;
		}
		double acting = 1.0;
		switch (duel.foeStatus)
		{
			case STUN:
				acting = 1.0 - 0.3 * duel.foeStatusChance;
				break;
			case SLEEP:
				acting = 1.0 - Math.pow(0.65, duel.foeStatusTurns + 1) * duel.foeStatusChance;
				break;
			case FREEZE:
				acting = 1.0 - Math.pow(0.75, duel.foeStatusTurns + 1) * duel.foeStatusChance;
				break;
			default:
				break;
		}
		duel.foeStatusTurns++;
		double damage = Math.max(duel.foePhysicalDamage * duel.foePhysical, duel.foeMagicDamage * duel.foeMagic) * acting
			* (duel.wardTurns > 0 ? duel.wardFactor : 1.0);
		duel.hp -= damage;
		duel.hurt = damage > 0;
	}

	private static void endTurn(Duel duel)
	{
		duel.guarded = false;
		duel.hurt = false;
		if (duel.hp > 0)
		{
			duel.hp = Math.min(duel.maxHp, duel.hp + duel.regeneration + (duel.poolTurns > 0 ? duel.maxHp / 12 : 0)) - duel.selfDamage;
		}
		if (duel.foeStatus.isDamaging())
		{
			loseHp(duel, duel.foeMaxHp / 8 * duel.foeStatusChance);
		}
		if (duel.seeds)
		{
			loseHp(duel, duel.foeMaxHp / 12);
			duel.hp = duel.hp > 0 ? Math.min(duel.maxHp, duel.hp + duel.foeMaxHp / 12) : duel.hp;
		}
		if (duel.burningTurns > 0)
		{
			loseHp(duel, duel.foeMaxHp / 10);
		}
		duel.burningTurns--;
		duel.poolTurns--;
		duel.wardTurns--;
		duel.bannerTurns--;
		if (duel.foeHp <= 0 && duel.foeReserve > 0)
		{
			// The next one is about as strong, without the changes that the last one had
			duel.foeReserve--;
			duel.foeHp = duel.foeMaxHp;
			duel.foePhysical = 1.0;
			duel.foeMagic = 1.0;
			duel.foeLowered = false;
			duel.seeds = false;
			duel.foeStatus = duel.spores ? StatusCondition.POISON : StatusCondition.NONE;
			duel.foeStatusChance = duel.spores ? 1.0 : 0.0;
			duel.foeStatusTurns = 0;
			if (duel.caltrops)
			{
				loseHp(duel, duel.foeMaxHp / 6);
			}
		}
	}

	/**
	 * Applies the first move, including everything it does besides damage.
	 */
	private void act(Duel duel, List<Attack> attacks, Move move, MonsterInstance mon, MonsterInstance foe)
	{
		for (Attack attack : attacks)
		{
			if (attack.move == move)
			{
				if (move.has(MoveTrait.CHARGING) && engine.getChargingMove(mon) == null)
				{
					duel.charged = true;
				}
				else
				{
					hit(duel, attack, getDamage(duel, attack));
				}
			}
		}
		double accuracy = engine.getHitChance(mon, move) / 100.0;
		if (move.getInflictsStatus() != StatusCondition.NONE && engine.canInflictStatus(foe, move.getInflictsStatus()))
		{
			duel.foeStatus = move.getInflictsStatus();
			duel.foeStatusChance = accuracy * move.getStatusChance() / 100.0;
			duel.foeStatusTurns = 0;
		}
		for (StatChange change : move.getStatChanges())
		{
			applyStatChange(duel, change, mon, foe, accuracy * change.getChance() / 100.0);
		}
		if (move.getFieldEffect() != null)
		{
			applyField(duel, move.getFieldEffect(), mon, foe);
		}
		if (move.has(MoveTrait.HEALING))
		{
			duel.hp = Math.min(duel.maxHp, duel.hp + duel.maxHp / 2);
		}
		if (move.has(MoveTrait.CLEANSING))
		{
			duel.selfDamage = 0;
		}
		if (move.has(MoveTrait.GUARDING))
		{
			duel.guarded = mon.getLastMoveUsedId() == null || !mon.getLastMoveUsedId().equals(move.getId());
		}
		if (move.has(MoveTrait.FOCUSING))
		{
			boolean helps = attacks.stream().anyMatch(attack -> engine.getCritChance(mon, attack.move, foe) < 0.3
				&& engine.getCritChance(mon, attack.move, foe) > 0);
			duel.physical *= helps ? 1.12 : 1.0;
			duel.magic *= helps ? 1.12 : 1.0;
		}
	}

	private void applyStatChange(Duel duel, StatChange change, MonsterInstance mon, MonsterInstance foe, double chance)
	{
		MonsterInstance target = change.isSelf() ? mon : foe;
		if (!change.isSelf() && change.getStages() < 0 && BattleEngine.preventsStatLoss(foe))
		{
			return;
		}
		int before = engine.getStage(target, change.getStat());
		int after = Math.max(-StatChange.MAX_STAGE, Math.min(StatChange.MAX_STAGE, before + change.getStages()));
		double factor = 1.0 + (StatChange.getMultiplier(after) / StatChange.getMultiplier(before) - 1.0) * chance;
		boolean self = change.isSelf();
		duel.foeLowered |= !self && after < before && chance > 0.5;
		StatType stat = change.getStat();
		switch (stat)
		{
			case ATK:
				duel.physical *= self ? factor : 1.0;
				duel.foePhysical *= self ? 1.0 : factor;
				break;
			case MAG_ATK:
				duel.magic *= self ? factor : 1.0;
				duel.foeMagic *= self ? 1.0 : factor;
				break;
			case DEF:
				duel.foePhysical /= self ? factor : 1.0;
				duel.physical /= self ? 1.0 : factor;
				break;
			case MAG_DEF:
				duel.foeMagic /= self ? factor : 1.0;
				duel.magic /= self ? 1.0 : factor;
				break;
			case SPEED:
				duel.speed *= self ? factor : 1.0;
				duel.foeSpeed *= self ? 1.0 : factor;
				break;
			default:
				break;
		}
	}

	private void applyField(Duel duel, FieldEffect effect, MonsterInstance mon, MonsterInstance foe)
	{
		if (engine.getFieldEffects(effect.isOnFoe() ? foe : mon).containsKey(effect)
			|| effect.isOnFoe() && HeldItemRules.has(foe, HeldEffect.FIELD_GUARD))
		{
			return;
		}
		int turns = effect.getTurns() + HeldItemRules.getStrength(mon, HeldEffect.FIELD_DURATION);
		switch (effect)
		{
			case SEEDS:
				duel.seeds = true;
				break;
			case BURNING_GROUND:
				duel.burningTurns = turns;
				break;
			case CALTROPS:
				duel.caltrops = true;
				break;
			case TOXIC_SPORES:
				duel.spores = true;
				break;
			case HEALING_POOL:
				duel.poolTurns = turns;
				break;
			case ARCANE_WARD:
				ward(duel, turns, 0.75);
				break;
			case SHADOW_VEIL:
				ward(duel, turns, 0.82);
				break;
			case SHROUD:
			case GRASPING_VINES:
				ward(duel, turns, 0.85);
				break;
			case BATTLE_BANNER:
				duel.bannerTurns = turns;
				break;
			case SWIFT_WIND:
				duel.speed *= 1.5;
				break;
			case SLIPPERY_ICE:
				duel.foeSpeed *= 0.67;
				break;
			default:
				break;
		}
	}

	private static void ward(Duel duel, int turns, double factor)
	{
		duel.wardTurns = turns;
		duel.wardFactor = factor;
	}
}
