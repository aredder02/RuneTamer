package com.runetamer.data;

import com.runetamer.model.Combo;
import com.runetamer.model.FieldEffect;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveTrait;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatChange;
import com.runetamer.model.StatusCondition;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

		// Normal
		reg(new Move("slash", "Slash", RuneType.NORMAL, MoveCategory.PHYSICAL, 45, 100, 30, 0, false, true, StatusCondition.NONE, 0, "A swift melee slash."));
		reg(new Move("quick_attack", "Swift Jab", RuneType.NORMAL, MoveCategory.PHYSICAL, 40, 100, 30, 1, false, true, StatusCondition.NONE, 0, "Always strikes first (Priority +1)."));
		reg(new Move("whip_lash", "Whip Lash", RuneType.NORMAL, MoveCategory.PHYSICAL, 75, 100, 15, 0, true, true, StatusCondition.NONE, 0, "High critical-hit ratio strike."));
		reg(new Move("crush_slam", "Crush Slam", RuneType.NORMAL, MoveCategory.PHYSICAL, 85, 95, 10, 0, false, true, StatusCondition.STUN, 20, "Heavy blow that may stun the foe."));

		// Air
		reg(new Move("wind_strike", "Wind Strike", RuneType.AIR, MoveCategory.MAGIC, 40, 100, 30, 0, false, false, StatusCondition.NONE, 0, "A basic gust of Air rune magic."));
		reg(new Move("gust_wing", "Gust Wing", RuneType.AIR, MoveCategory.PHYSICAL, 55, 100, 25, 0, false, true, StatusCondition.NONE, 0, "Strikes with buffeting wings."));
		reg(new Move("wind_wave", "Wind Wave", RuneType.AIR, MoveCategory.MAGIC, 80, 95, 15, 0, false, false, StatusCondition.NONE, 0, "High-tier Air rune surge."));

		// Water
		reg(new Move("water_strike", "Water Strike", RuneType.WATER, MoveCategory.MAGIC, 40, 100, 30, 0, false, false, StatusCondition.NONE, 0, "A splash of Water rune magic."));
		reg(new Move("ice_shard", "Frost Splinter", RuneType.WATER, MoveCategory.PHYSICAL, 40, 100, 25, 1, false, false, StatusCondition.FREEZE, 10, "Priority +1 ice splinter; may freeze."));
		reg(new Move("ice_burst", "Ice Burst", RuneType.WATER, MoveCategory.MAGIC, 75, 95, 15, 0, false, false, StatusCondition.FREEZE, 20, "Chilling blast that may freeze the foe."));
		reg(new Move("tidal_surge", "Tidal Surge", RuneType.WATER, MoveCategory.MAGIC, 95, 90, 10, 0, false, false, StatusCondition.NONE, 0, "Massive wave of ocean energy."));

		// Earth
		reg(new Move("earth_strike", "Earth Strike", RuneType.EARTH, MoveCategory.MAGIC, 40, 100, 30, 0, false, false, StatusCondition.NONE, 0, "Hurls a chunk of jagged rock."));
		reg(new Move("rock_smash", "Rubble Smash", RuneType.EARTH, MoveCategory.PHYSICAL, 55, 100, 20, 0, false, true, StatusCondition.STUN, 15, "Staggering strike; may stun."));
		reg(new Move("granite_maul", "Granite Maul", RuneType.EARTH, MoveCategory.PHYSICAL, 90, 85, 10, 0, true, true, StatusCondition.NONE, 0, "High-crit crushing boulder blow."));
		reg(new Move("earth_surge", "Earth Surge", RuneType.EARTH, MoveCategory.MAGIC, 95, 90, 10, 0, false, false, StatusCondition.NONE, 0, "Unleashes a violent seismic spike."));

		// Fire
		reg(new Move("fire_strike", "Fire Strike", RuneType.FIRE, MoveCategory.MAGIC, 40, 100, 30, 0, false, false, StatusCondition.BURN, 10, "Basic Fire rune bolt; may burn."));
		reg(new Move("flame_claw", "Flame Claw", RuneType.FIRE, MoveCategory.PHYSICAL, 60, 100, 20, 0, false, true, StatusCondition.BURN, 15, "Scorching contact slash."));
		reg(new Move("fire_wave", "Fire Wave", RuneType.FIRE, MoveCategory.MAGIC, 85, 95, 12, 0, false, false, StatusCondition.BURN, 20, "Searing blast; 20% burn chance."));
		reg(new Move("jad_inferno", "Jad Inferno", RuneType.FIRE, MoveCategory.MAGIC, 105, 85, 5, 0, false, false, StatusCondition.BURN, 30, "TzTok-Jad's devastating magma blast."));

		// Nature
		reg(new Move("vine_lash", "Bramble Lash", RuneType.NATURE, MoveCategory.PHYSICAL, 45, 100, 25, 0, false, true, StatusCondition.NONE, 0, "Whips the target with thorny vines."));
		reg(new Move("poison_sting", "Venom Sting", RuneType.NATURE, MoveCategory.PHYSICAL, 35, 100, 30, 0, false, true, StatusCondition.POISON, 35, "Venomous strike; 35% poison chance."));
		reg(new Move("entangle", "Entangle", RuneType.NATURE, MoveCategory.MAGIC, 60, 95, 15, 0, false, false, StatusCondition.STUN, 30, "Binds the foe in magical roots."));
		reg(new Move("toxic_blow", "Toxic Blow", RuneType.NATURE, MoveCategory.MAGIC, 85, 95, 10, 0, false, false, StatusCondition.POISON, 40, "Deadly venom cloud; 40% poison chance."));

		// Mind
		reg(new Move("mind_spike", "Mind Spike", RuneType.MIND, MoveCategory.MAGIC, 45, 100, 25, 0, false, false, StatusCondition.NONE, 0, "Sharp mental pulse."));
		reg(new Move("confuse_hex", "Confuse Hex", RuneType.MIND, MoveCategory.STATUS, 0, 95, 20, 0, false, false, StatusCondition.SLEEP, 100, "Lulls the target to sleep."));
		reg(new Move("psychic_bolt", "Psychic Bolt", RuneType.MIND, MoveCategory.MAGIC, 80, 95, 12, 0, false, false, StatusCondition.STUN, 15, "Overwhelming mental shock."));

		// Chaos
		reg(new Move("chaos_bolt", "Chaos Bolt", RuneType.CHAOS, MoveCategory.MAGIC, 55, 95, 20, 0, true, false, StatusCondition.NONE, 0, "Unstable high-crit Chaos rune bolt."));
		reg(new Move("demonic_claw", "Demonic Claw", RuneType.CHAOS, MoveCategory.PHYSICAL, 70, 95, 15, 0, true, true, StatusCondition.NONE, 0, "Ferocious demonic rend."));
		reg(new Move("wild_rift", "Wild Rift", RuneType.CHAOS, MoveCategory.MAGIC, 95, 85, 8, 0, true, false, StatusCondition.STUN, 20, "Tears reality with unstable energy."));

		// Death
		reg(new Move("shadow_strike", "Shadow Strike", RuneType.DEATH, MoveCategory.PHYSICAL, 50, 100, 25, 0, false, true, StatusCondition.NONE, 0, "Chilling strike from the shadows."));
		reg(new Move("death_bolt", "Death Bolt", RuneType.DEATH, MoveCategory.MAGIC, 75, 95, 15, 0, false, false, StatusCondition.NONE, 0, "Draining bolt of Death rune energy."));
		reg(new Move("shadow_barrage", "Shadow Barrage", RuneType.DEATH, MoveCategory.MAGIC, 90, 90, 10, 0, false, false, StatusCondition.SLEEP, 20, "Ancient spell of darkness."));

		// Blood
		reg(new Move("blood_bite", "Blood Bite", RuneType.BLOOD, MoveCategory.PHYSICAL, 50, 100, 25, 0, false, true, StatusCondition.NONE, 0, "Vampiric bite; contact move."));
		reg(new Move("blood_burst", "Blood Burst", RuneType.BLOOD, MoveCategory.MAGIC, 75, 95, 15, 0, false, false, StatusCondition.NONE, 0, "Crimson wave of Blood magic."));
		reg(new Move("blood_barrage", "Blood Barrage", RuneType.BLOOD, MoveCategory.MAGIC, 95, 90, 8, 0, false, false, StatusCondition.POISON, 20, "Ancient sanguinary torrent."));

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
			getPriority(row[7]), row[7].contains("C"), category == MoveCategory.PHYSICAL,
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
