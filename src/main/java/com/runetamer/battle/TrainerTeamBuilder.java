package com.runetamer.battle;

import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.MoveTrait;
import com.runetamer.model.Nature;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.StatType;
import com.runetamer.model.TrainerData;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Creates the teams of trainers. Those of leaders, Slayer masters and the Grandmasters are trained: they have good IVs and EVs,
 * a fitting nature, their best moves and held items, all improving with their level.
 */
public final class TrainerTeamBuilder
{
	private static final int MAX_MOVES = 4;
	private static final int UNTRAINED_LEVEL = 10;
	private static final int FULLY_TRAINED_LEVEL = 65;
	/** Even the first Slayer masters train their monsters this well, from 0 to 1. */
	private static final double SLAYER_MASTER_TRAINING = 0.5;
	private static final int MIN_IV = 16;
	private static final int MAX_IV = MonsterInstance.MAX_IV;
	private static final int MIN_EV = 10;
	private static final int MAX_EV = 100;
	/** Below this level only the last monster holds an item. */
	private static final int TEAM_ITEM_LEVEL = 30;
	private static final int STRONG_ITEM_LEVEL = 60;
	/** How good a status move is, compared to the power of other moves. */
	private static final int STATUS_MOVE_RATING = 60;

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
		double training = trainer.isEliteFour()
			? 1.0
			: Math.max(trainer.isSlayerMaster() ? SLAYER_MASTER_TRAINING : 0.0,
				Math.min(1.0, (double) (level - UNTRAINED_LEVEL) / (FULLY_TRAINED_LEVEL - UNTRAINED_LEVEL)));
		boolean physical = species.getBaseStat(StatType.ATK) >= species.getBaseStat(StatType.MAG_ATK);

		int[] ivs = new int[StatType.values().length];
		Arrays.fill(ivs, MIN_IV + (int) Math.round(training * (MAX_IV - MIN_IV)));
		List<PassiveAbility> abilities = species.getPossibleAbilities();
		MonsterInstance monster = new MonsterInstance(species.getId(), level, false, entry.isElite(),
			physical ? Nature.AGGRESSIVE : Nature.MYSTIC, abilities.get(index % abilities.size()), ivs,
			pickBestMoves(species, level, physical));
		Arrays.fill(monster.getEvs(), MIN_EV + (int) Math.round(training * (MAX_EV - MIN_EV)));
		if (last || level >= TEAM_ITEM_LEVEL)
		{
			monster.setHeldItemId(pickHeldItem(species, level, index, last, physical));
		}
		monster.healFull(species);
		return monster;
	}

	private static List<MoveSlot> pickBestMoves(MonsterSpecies species, int level, boolean physical)
	{
		List<Move> moves = new ArrayList<>();
		for (Map.Entry<Integer, String> learned : species.getLearnset().entrySet())
		{
			if (learned.getKey() <= level)
			{
				moves.add(MoveRegistry.get(learned.getValue()));
			}
		}
		moves.sort(Comparator.comparingDouble(move -> -rate(move, species, physical)));
		List<MoveSlot> slots = new ArrayList<>();
		boolean hasStatusMove = false;
		for (Move move : moves)
		{
			boolean statusMove = move.getCategory() == MoveCategory.STATUS;
			if (slots.size() < MAX_MOVES && !(statusMove && hasStatusMove))
			{
				slots.add(new MoveSlot(move.getId(), move.getMaxPp()));
				hasStatusMove |= statusMove;
			}
		}
		return slots;
	}

	private static double rate(Move move, MonsterSpecies species, boolean physical)
	{
		StatType best = physical ? StatType.ATK : StatType.MAG_ATK;
		StatType other = physical ? StatType.MAG_ATK : StatType.ATK;
		if (move.getCategory() == MoveCategory.STATUS)
		{
			// Raising the attack it does not use is a wasted turn
			return move.getStatChanges().stream().anyMatch(change -> change.isSelf() && change.getStages() > 0 && change.getStat() == other)
				? 0 : STATUS_MOVE_RATING;
		}
		StatType stat = move.getCategory() == MoveCategory.PHYSICAL ? StatType.ATK : StatType.MAG_ATK;
		boolean sameType = move.getType() == species.getPrimaryType() || move.getType() == species.getSecondaryType();
		double worth = move.has(MoveTrait.CHARGING) ? 0.5 : move.has(MoveTrait.RECOIL) ? 0.8 : 1.0;
		return worth * move.getPower() * move.getAccuracy() / 100.0 * (sameType ? 1.5 : 1.0)
			* species.getBaseStat(stat) / species.getBaseStat(best);
	}

	private static String pickHeldItem(MonsterSpecies species, int level, int index, boolean last, boolean physical)
	{
		if (level >= STRONG_ITEM_LEVEL)
		{
			if (last)
			{
				return ItemRegistry.getTypeHeldItem(species.getPrimaryType()).getId();
			}
			String[] items = {physical ? "berserker_ring" : "seers_ring", "hydra_heart", "amulet_of_fury", "phoenix_necklace", "blood_fury"};
			return items[index % items.length];
		}
		String power = physical ? "amulet_of_strength" : "amulet_of_magic";
		String[] items = {"ring_of_recoil", power, "regen_bracelet", "phoenix_necklace"};
		return last ? power : items[index % items.length];
	}
}
