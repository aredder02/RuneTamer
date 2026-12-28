package com.runetamer.battle;

import com.runetamer.data.HeldItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.Combo;
import com.runetamer.model.ComboCondition;
import com.runetamer.model.FieldEffect;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.MoveTrait;
import com.runetamer.model.Nature;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.StatChange;
import com.runetamer.model.StatType;
import com.runetamer.model.StatusCondition;
import com.runetamer.model.TrainerData;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Creates the teams of trainers. Those of leaders have good IVs and EVs, a fitting nature, held items and moves that work together.
 * Slayer masters train theirs less than gym leaders, and the Grandmasters more.
 */
public final class TrainerTeamBuilder
{
	private static final int MAX_MOVES = 4;
	private static final int MIN_IV = 8;
	/** The EVs in every stat of a fully trained monster. Some leaders train theirs even further. */
	private static final int FULL_EV = 50;
	private static final int POWER_ITEM_LEVEL = 20;
	private static final int STRONG_ITEM_LEVEL = 60;
	private static final double STAT_LOSS_WORTH = 0.6;
	/** What a combo that another move prepares is worth, compared to a move that always has that power. */
	private static final double COMBO_WORTH = 0.6;

	private TrainerTeamBuilder()
	{
	}

	public static List<MonsterInstance> build(TrainerData trainer)
	{
		List<MonsterInstance> team = new ArrayList<>();
		List<TeamEntry> entries = trainer.getTeam();
		for (int i = 0; i < entries.size(); i++)
		{
			TeamEntry entry = entries.get(i);
			team.add(trainer.isLeader()
				? createTrained(trainer, entry, i, i == entries.size() - 1)
				: MonsterFactory.create(entry.getSpeciesId(), entry.getLevel(), false, entry.isElite()));
		}
		return team;
	}

	private static MonsterInstance createTrained(TrainerData trainer, TeamEntry entry, int index, boolean last)
	{
		MonsterSpecies species = SpeciesRegistry.get(entry.getSpeciesId());
		int level = entry.getLevel();
		boolean physical = isPhysical(species);

		int[] ivs = new int[StatType.values().length];
		Arrays.fill(ivs, Math.min(MonsterInstance.MAX_IV, MIN_IV + (int) Math.round(trainer.getTraining() * (MonsterInstance.MAX_IV - MIN_IV))));
		List<PassiveAbility> abilities = species.getPossibleAbilities();
		MonsterInstance monster = new MonsterInstance(species.getId(), level, false, entry.isElite(),
			physical ? Nature.AGGRESSIVE : Nature.MYSTIC, abilities.get(index % abilities.size()), ivs,
			pickMoves(species, level, trainer.isEliteFour() ? 2 : 1, index == 0));
		Arrays.fill(monster.getEvs(), Math.min(MonsterInstance.MAX_EV, (int) Math.round(trainer.getTraining() * FULL_EV)));
		if (last || !trainer.isSlayerMaster())
		{
			monster.setHeldItemId(trainer.isEliteFour()
				? pickGrandmasterItem(species, index, last, physical)
				: pickHeldItem(species, level, index, last, physical));
		}
		monster.healFull(species);
		return monster;
	}

	private static boolean isPhysical(MonsterSpecies species)
	{
		return species.getBaseStat(StatType.ATK) >= species.getBaseStat(StatType.MAG_ATK);
	}

	/**
	 * Picks moves that a species knows at a level: its best attack, one of another type, status moves, and a combo
	 * if one of the others prepares it. The monster that comes first prefers to prepare the field for the rest.
	 */
	static List<MoveSlot> pickMoves(MonsterSpecies species, int level, int statusMoves, boolean first)
	{
		boolean physical = isPhysical(species);
		List<Move> known = new ArrayList<>();
		for (Map.Entry<Integer, String> learned : species.getLearnset().entrySet())
		{
			if (learned.getKey() <= level)
			{
				known.add(MoveRegistry.get(learned.getValue()));
			}
		}
		List<Move> attacks = new ArrayList<>();
		List<Move> others = new ArrayList<>();
		known.forEach(move -> (move.getCategory() == MoveCategory.STATUS ? others : attacks).add(move));
		attacks.sort(Comparator.comparingDouble(move -> -rateAttack(move, species, physical)));
		others.sort(Comparator.comparingDouble(move -> -rateStatusMove(move, physical, first)));

		List<Move> picked = new ArrayList<>();
		if (!attacks.isEmpty())
		{
			picked.add(attacks.get(0));
			attacks.stream().filter(move -> move.getType() != picked.get(0).getType()).findFirst().ifPresent(picked::add);
		}
		others.stream().filter(move -> rateStatusMove(move, physical, first) > 0)
			.limit(Math.min(statusMoves, MAX_MOVES - picked.size())).forEach(picked::add);
		attacks.sort(Comparator.comparingDouble(move -> -rateAttack(move, species, physical) * getComboWorth(move, picked)));
		for (Move move : attacks)
		{
			if (picked.size() < MAX_MOVES && !picked.contains(move))
			{
				picked.add(move);
			}
		}
		List<MoveSlot> slots = new ArrayList<>();
		picked.forEach(move -> slots.add(new MoveSlot(move.getId(), move.getMaxPp())));
		return slots;
	}

	private static double getComboWorth(Move move, Collection<Move> others)
	{
		Combo combo = move.getCombo();
		return combo != null && isPrepared(combo.getCondition(), others) ? Math.max(1.0, combo.getPowerFactor() * COMBO_WORTH) : 1.0;
	}

	/**
	 * Whether one of the moves can make the condition of a combo come true.
	 */
	private static boolean isPrepared(ComboCondition condition, Collection<Move> moves)
	{
		return moves.stream().anyMatch(move -> condition.getStatus() != null
			? move.getInflictsStatus() == condition.getStatus() && move.getStatusChance() >= 30
				|| condition == ComboCondition.POISONED && move.getFieldEffect() == FieldEffect.TOXIC_SPORES
			: condition == ComboCondition.LOWERED && move.getStatChanges().stream().anyMatch(change -> !change.isSelf() && change.getChance() >= 50));
	}

	private static double rateAttack(Move move, MonsterSpecies species, boolean physical)
	{
		StatType best = physical ? StatType.ATK : StatType.MAG_ATK;
		StatType stat = move.getCategory() == MoveCategory.PHYSICAL ? StatType.ATK : StatType.MAG_ATK;
		double worth = move.has(MoveTrait.CHARGING) ? 0.5 : move.has(MoveTrait.RECOIL) ? 0.8 : 1.0;
		return worth * move.getPower() * move.getAverageHits() * move.getAccuracy() / 100.0 * (AbilityRules.isOwnType(move, species) ? 1.5 : 1.0)
			* species.getBaseStat(stat) / species.getBaseStat(best);
	}

	/**
	 * How much a status move helps, or 0 if it would be a wasted turn.
	 */
	private static double rateStatusMove(Move move, boolean physical, boolean first)
	{
		if (move.getFieldEffect() != null)
		{
			switch (move.getFieldEffect())
			{
				case CALTROPS:
				case TOXIC_SPORES:
					return first ? 100 : 40;
				case SEEDS:
				case BURNING_GROUND:
					return 85;
				case ARCANE_WARD:
				case SHADOW_VEIL:
				case BATTLE_BANNER:
					return first ? 90 : 72;
				default:
					return 50;
			}
		}
		if (move.has(MoveTrait.HEALING))
		{
			return 75;
		}
		if (move.getInflictsStatus() != StatusCondition.NONE)
		{
			return move.getInflictsStatus() == StatusCondition.SLEEP ? 88 : 70;
		}
		StatType best = physical ? StatType.ATK : StatType.MAG_ATK;
		StatType other = physical ? StatType.MAG_ATK : StatType.ATK;
		double rating = 0.0;
		for (StatChange change : move.getStatChanges())
		{
			// Raising the attack it does not use is wasted
			double stages = change.isSelf() && change.getStat() == other ? 0.0 : change.getStages();
			rating += change.isSelf() ? stages * (change.getStat() == best ? 40 : 25) : -stages * 40 * STAT_LOSS_WORTH;
		}
		return rating;
	}

	private static String pickHeldItem(MonsterSpecies species, int level, int index, boolean last, boolean physical)
	{
		if (level >= STRONG_ITEM_LEVEL)
		{
			if (last)
			{
				return HeldItemRegistry.getTypeItem(species.getPrimaryType()).getId();
			}
			String[] items = {"mirror_shield", physical ? "rune_defender" : "mystic_boots", "ring_of_life", "amulet_of_glory", "regen_bracelet"};
			return items[index % items.length];
		}
		String power = level >= POWER_ITEM_LEVEL ? physical ? "amulet_of_strength" : "amulet_of_magic" : physical ? "iron_dagger" : "wizards_staff";
		String[] items = {"purple_sweets", power, level >= POWER_ITEM_LEVEL ? "amulet_of_defence" : "leather_body", power};
		return last ? power : items[index % items.length];
	}

	private static String pickGrandmasterItem(MonsterSpecies species, int index, boolean last, boolean physical)
	{
		String[] items = {"justiciar_chestguard", physical ? "amulet_of_torture" : "imbued_heart", "blood_fury", physical ? "berserker_ring" : "seers_ring", "holy_book"};
		return last ? HeldItemRegistry.getTypeItem(species.getPrimaryType()).getId() : items[index % items.length];
	}
}
