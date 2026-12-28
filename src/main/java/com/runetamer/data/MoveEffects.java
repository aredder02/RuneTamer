package com.runetamer.data;

import com.runetamer.model.*;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.SoundEffectID;

/**
 * Which moves have an animation or sounds of their own, rather than those of their type.
 */
public final class MoveEffects
{
	private static final Map<String, MoveEffect> EFFECTS = new HashMap<>();
	/** The sounds of spells that look like others of their type: when they are cast, and when they hit. */
	private static final Map<String, int[]> SPELL_SOUNDS = new HashMap<>();

	static
	{
		for (String[] row : TsvResource.read("move_effects.tsv"))
		{
			MoveEffect effect = MoveEffect.valueOf(row[0]);
			TsvResource.list(row[1]).forEach(id -> EFFECTS.put(id, effect));
			TsvResource.list(row[2]).forEach(bossId -> EFFECTS.put(MoveRegistry.getBossMoveId(bossId), effect));
		}

		// The spells of the spellbooks sound like themselves
		spell("wind_strike", SoundEffectID.WINDSTRIKE_CAST_AND_FIRE, SoundEffectID.WINDSTRIKE_HIT);
		spell("wind_bolt", SoundEffectID.WINDBOLT_CAST_AND_FIRE, SoundEffectID.WINDBOLT_HIT);
		spell("wind_blast", SoundEffectID.WINDBLAST_CAST_AND_FIRE, SoundEffectID.WINDBLAST_HIT);
		spell("wind_surge", SoundEffectID.WINDSURGE_CAST_AND_FIRE, SoundEffectID.WINDSURGE_HIT);
		spell("water_strike", SoundEffectID.WATERSTRIKE_CAST_AND_FIRE, SoundEffectID.WATERSTRIKE_HIT);
		spell("water_bolt", SoundEffectID.WATERBOLT_CAST_AND_FIRE, SoundEffectID.WATERBOLT_HIT);
		spell("water_blast", SoundEffectID.WATERBLAST_CAST_AND_FIRE, SoundEffectID.WATERBLAST_HIT);
		spell("water_surge", SoundEffectID.WATERSURGE_CAST_AND_FIRE, SoundEffectID.WATERSURGE_HIT);
		spell("earth_strike", SoundEffectID.EARTHSTRIKE_CAST_AND_FIRE, SoundEffectID.EARTHSTRIKE_HIT);
		spell("earth_bolt", SoundEffectID.EARTHBOLT_CAST_AND_FIRE, SoundEffectID.EARTHBOLT_HIT);
		spell("earth_blast", SoundEffectID.EARTHBLAST_CAST_AND_FIRE, SoundEffectID.EARTHBLAST_HIT);
		spell("earth_surge", SoundEffectID.EARTHSURGE_CAST_AND_FIRE, SoundEffectID.EARTHSURGE_HIT);
		spell("fire_strike", SoundEffectID.FIRESTRIKE_CAST_AND_FIRE, SoundEffectID.FIRESTRIKE_HIT);
		spell("fire_bolt", SoundEffectID.FIREBOLT_CAST_AND_FIRE, SoundEffectID.FIREBOLT_HIT);
		spell("fire_blast", SoundEffectID.FIREBLAST_CAST_AND_FIRE, SoundEffectID.FIREBLAST_HIT);
		spell("fire_surge", SoundEffectID.FIRESURGE_CAST_AND_FIRE, SoundEffectID.FIRESURGE_HIT);
		spell("ice_rush", SoundEffectID.ICE_CAST, SoundEffectID.ICE_RUSH_IMPACT);
		spell("ice_burst", SoundEffectID.ICE_CAST, SoundEffectID.ICE_BURST_IMPACT);
		spell("ice_blitz", SoundEffectID.ICE_CAST, SoundEffectID.ICE_BLITZ_IMPACT);
		spell("smoke_rush", SoundEffectID.SMOKE_CAST, SoundEffectID.SMOKE_RUSH_IMPACT);
		spell("shadow_rush", SoundEffectID.SHADOW_CAST, SoundEffectID.SHADOW_RUSH_IMPACT);
		spell("shadow_barrage", SoundEffectID.SHADOW_CAST, SoundEffectID.SHADOW_BARRAGE_IMPACT);
		spell("blood_rush", SoundEffectID.BLOOD_CAST, SoundEffectID.BLOOD_RUSH_IMPACT);
		spell("blood_burst", SoundEffectID.BLOOD_CAST, SoundEffectID.BLOOD_BURST_IMPACT);
		spell("blood_barrage", SoundEffectID.BLOOD_CAST, SoundEffectID.BLOOD_BARRAGE_IMPACT);
		spell("crumble_undead", SoundEffectID.CRUMBLE_CAST_AND_FIRE, SoundEffectID.CRUMBLE_HIT);
		spell("boss_nex", SoundEffectID.BLOOD_SACRIFICE, SoundEffectID.BLOOD_BARRAGE_IMPACT);
		spell("boss_kree_arra", SoundEffectID.GODWARS_ARMADYL_MAGIC_WHIRLWIND, SoundEffectID.WINDSURGE_HIT);
	}

	private MoveEffects()
	{
	}

	private static void spell(String moveId, int castSound, int hitSound)
	{
		SPELL_SOUNDS.put(moveId, new int[]{castSound, hitSound});
	}

	/**
	 * The animation of a move, or null if it uses the one of its type.
	 */
	public static MoveEffect get(Move move)
	{
		return EFFECTS.get(move.getId());
	}

	/**
	 * The sound of a monster that starts to use a move.
	 */
	public static GameSound getStartSound(Move move)
	{
		int[] spell = SPELL_SOUNDS.get(move.getId());
		MoveEffect effect = get(move);
		return spell != null ? GameSound.forMove(move, spell[0])
			: effect != null ? GameSound.forMove(move, effect.getStartSound())
			: GameSound.forMove(move);
	}

	/**
	 * The sound of a move that hits.
	 */
	public static GameSound getHitSound(Move move, double effectiveness)
	{
		int[] spell = SPELL_SOUNDS.get(move.getId());
		MoveEffect effect = get(move);
		return spell != null ? GameSound.forHit(move, effectiveness, spell[1])
			: effect != null ? GameSound.forHit(move, effectiveness, effect.getHitSound())
			: GameSound.forHit(move, effectiveness);
	}
}
