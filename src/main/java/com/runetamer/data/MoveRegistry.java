package com.runetamer.data;

import com.runetamer.model.*;
import java.util.*;

public final class MoveRegistry
{
	private static final Map<String, Move> MOVES = new LinkedHashMap<>();
	/** Only moves with a field effect or combo have these columns. */
	private static final int FIELD_EFFECT_COLUMN = 12;
	private static final int COMBO_COLUMN = 13;
	private static final int GUARD_PRIORITY = 4;
	private static final Map<Character, MoveTrait> TRAIT_FLAGS = new HashMap<>();

	static
	{
		TRAIT_FLAGS.put('D', MoveTrait.DRAINING);
		TRAIT_FLAGS.put('R', MoveTrait.RECOIL);
		TRAIT_FLAGS.put('W', MoveTrait.CHARGING);
		TRAIT_FLAGS.put('2', MoveTrait.DOUBLE_HIT);
		TRAIT_FLAGS.put('M', MoveTrait.MULTI_HIT);
		TRAIT_FLAGS.put('H', MoveTrait.HEALING);
		TRAIT_FLAGS.put('L', MoveTrait.CLEANSING);
		TRAIT_FLAGS.put('G', MoveTrait.GUARDING);
		TRAIT_FLAGS.put('I', MoveTrait.PIERCING);
		TRAIT_FLAGS.put('K', MoveTrait.FOCUSING);
		TRAIT_FLAGS.put('X', MoveTrait.CLEARING);

		for (String[] row : TsvResource.read("moves.tsv"))
		{
			registerRow(row[0], row, row[10], row[11]);
		}
		for (String[] row : TsvResource.read("boss_moves.tsv"))
		{
			registerRow(getBossMoveId(row[0]), row, row[11], row[10]);
		}
	}

	private static void registerRow(String id, String[] row, String statChanges, String description)
	{
		MoveCategory category = "P".equals(row[3]) ? MoveCategory.PHYSICAL
			: "M".equals(row[3]) ? MoveCategory.MAGIC : MoveCategory.STATUS;
		StatusCondition status = row[8].isEmpty() ? StatusCondition.NONE : StatusCondition.valueOf(row[8]);
		reg(new Move(id, row[1], RuneType.valueOf(row[2]), category,
			Integer.parseInt(row[4]), Integer.parseInt(row[5]), Integer.parseInt(row[6]),
			getPriority(row[7]), row[7].contains("C"), category == MoveCategory.PHYSICAL && !row[7].contains("N"),
			status, row[9].isEmpty() ? 0 : Integer.parseInt(row[9]), description,
			parseTraits(row[7]), hasColumn(row, FIELD_EFFECT_COLUMN) ? FieldEffect.valueOf(row[FIELD_EFFECT_COLUMN]) : null,
			StatChange.parse(statChanges), hasColumn(row, COMBO_COLUMN) ? Combo.parse(row[COMBO_COLUMN]) : null));
	}

	private static boolean hasColumn(String[] row, int column)
	{
		return row.length > column && !row[column].isEmpty();
	}

	private static int getPriority(String flags)
	{
		return flags.contains("G") ? GUARD_PRIORITY : flags.contains("+") ? 1 : flags.contains("-") ? -1 : 0;
	}

	private static Set<MoveTrait> parseTraits(String flags)
	{
		Set<MoveTrait> traits = EnumSet.noneOf(MoveTrait.class);
		TRAIT_FLAGS.forEach((flag, trait) ->
		{
			if (flags.indexOf(flag) >= 0)
			{
				traits.add(trait);
			}
		});
		return traits;
	}

	private static void reg(Move move)
	{
		MOVES.put(move.getId(), move);
	}

	/** What a monster without RP is left with. No monster can learn it, so it is not one of the listed moves. */
	public static final Move LAST_EFFORT = new Move("last_effort", "Desperate Bash", RuneType.NORMAL, MoveCategory.PHYSICAL, 50, 100, 1, 0,
		false, true, StatusCondition.NONE, 0, "All that a monster without Rune Points can still do.",
		EnumSet.of(MoveTrait.LAST_EFFORT), null, Collections.emptyList(), null);

	private MoveRegistry()
	{
	}

	/**
	 * The id of the move that only the given boss can learn.
	 */
	public static String getBossMoveId(String speciesId)
	{
		return "boss_" + speciesId;
	}

	public static Move get(String id)
	{
		return LAST_EFFORT.getId().equals(id) ? LAST_EFFORT : MOVES.getOrDefault(id, MOVES.get("slash"));
	}

	public static Collection<Move> all()
	{
		return MOVES.values();
	}

	public static List<Move> list()
	{
		return new ArrayList<>(MOVES.values());
	}
}
