package com.runetamer.model;

import java.util.Arrays;
import java.util.List;
import net.runelite.api.gameval.SoundEffectID;

/**
 * An OSRS sound effect that the plugin plays.
 */
public final class GameSound
{
	private static final GameSound WEAK_HIT = battle("WEAK_HIT", SoundEffectID.WOOD_SWORD_CRUSH);
	private static final GameSound HIT = battle("HIT", SoundEffectID.UNARMED_PUNCH);
	private static final GameSound STRONG_HIT = battle("STRONG_HIT", SoundEffectID.GRANITE_MAUL);
	public static final GameSound RAISE_STATS = battle("RAISE_STATS", SoundEffectID.PRAYER_BOOST);
	private static final GameSound LOWER_STATS = battle("LOWER_STATS", SoundEffectID.CURSE_ALL);
	private static final GameSound AFFLICT = battle("AFFLICT", SoundEffectID.CONFUSE_ALL);

	public static final GameSound THROW_BALL = battle("THROW_BALL", SoundEffectID.THROW);
	public static final GameSound BALL_CLOSE = battle("BALL_CLOSE", SoundEffectID.HUNTING_BOXTRAP);
	public static final GameSound BALL_SHAKE = battle("BALL_SHAKE", SoundEffectID.HUNTING_LAYBOXTRAP);
	public static final GameSound BROKE_FREE = battle("BROKE_FREE", SoundEffectID.HUNTING_SMOKEPUFF_ESCAPE);
	public static final GameSound CAUGHT = battle("CAUGHT", SoundEffectID.FANFARE);
	public static final GameSound FLEE = battle("FLEE", SoundEffectID.RUNONSPOT);
	public static final GameSound LOOT = battle("LOOT", SoundEffectID.COINS_JINGLE_1);
	public static final GameSound LEVEL_UP = battle("LEVEL_UP", SoundEffectID.TRAILBLAZER_UNLOCK_TWUNKLES);

	/** The encounter token of a boss. */
	public static final GameSound BOSS_TOKEN = battle("BOSS_TOKEN", SoundEffectID.TRAILBLAZER_UNLOCK_POWER);

	public static final GameSound EVOLUTION_START = evolution("EVOLUTION_START", SoundEffectID.SPIRIT_TRANSFORM_START);
	public static final GameSound EVOLUTION_END = evolution("EVOLUTION_END", SoundEffectID.FANFARE);
	public static final GameSound EVOLUTION_SPARKLE = evolution("EVOLUTION_SPARKLE", SoundEffectID.TRAILBLAZER_UNLOCK_TWUNKLES);
	/** A rising scale for while a monster changes its shape. */
	public static final List<GameSound> EVOLUTION_NOTES = Arrays.asList(
		evolution("NOTE_1", SoundEffectID.CHARMFLUTE_LOW_C),
		evolution("NOTE_2", SoundEffectID.CHARMFLUTE_LOW_E),
		evolution("NOTE_3", SoundEffectID.CHARMFLUTE_LOW_G),
		evolution("NOTE_4", SoundEffectID.CHARMFLUTE_LOW_A),
		evolution("NOTE_5", SoundEffectID.CHARMFLUTE_C),
		evolution("NOTE_6", SoundEffectID.CHARMFLUTE_D),
		evolution("NOTE_7", SoundEffectID.CHARMFLUTE_E),
		evolution("NOTE_8", SoundEffectID.CHARMFLUTE_G),
		evolution("NOTE_9", SoundEffectID.CHARMFLUTE_A));

	private final String name;
	private final int soundId;
	private final boolean evolution;

	private GameSound(String name, int soundId, boolean evolution)
	{
		this.name = name;
		this.soundId = soundId;
		this.evolution = evolution;
	}

	private static GameSound battle(String name, int soundId)
	{
		return new GameSound(name, soundId, false);
	}

	private static GameSound evolution(String name, int soundId)
	{
		return new GameSound(name, soundId, true);
	}

	/**
	 * The sound of a dying monster.
	 */
	public static GameSound forDeath(int soundId)
	{
		return battle("DEATH", soundId);
	}

	/**
	 * The sound of a monster that starts to use a move.
	 */
	public static GameSound forMove(Move move)
	{
		if (move.getCategory() == MoveCategory.STATUS)
		{
			return move.isSelfOnly() ? RAISE_STATS : move.getInflictsStatus() == StatusCondition.NONE && move.getFieldEffect() == null ? LOWER_STATS : AFFLICT;
		}
		return battle("MOVE_" + move.getType(),
			move.getCategory() == MoveCategory.PHYSICAL ? getSwingSound(move.getType()) : getCastSound(move.getType()));
	}

	private static int getSwingSound(RuneType type)
	{
		switch (type)
		{
			case AIR:
				return SoundEffectID.STABSWORD_STAB;
			case WATER:
				return SoundEffectID.CRABCLAW_STAB;
			case EARTH:
				return SoundEffectID.BAXE_CRUSH;
			case FIRE:
				return SoundEffectID.DRAGONCLAWS_NORMAL;
			case NATURE:
				return SoundEffectID.WHIP;
			case MIND:
				return SoundEffectID.STABSWORD_SLASH;
			case CHAOS:
				return SoundEffectID.BAXE_SLASH;
			case DEATH:
				return SoundEffectID.GHOST_SWORD_SLASH;
			case BLOOD:
				return SoundEffectID.BITE;
			default:
				return SoundEffectID.HACKSWORD_SLASH;
		}
	}

	private static int getCastSound(RuneType type)
	{
		switch (type)
		{
			case AIR:
				return SoundEffectID.WINDWAVE_CAST_AND_FIRE;
			case WATER:
				return SoundEffectID.WATERWAVE_CAST_AND_FIRE;
			case EARTH:
				return SoundEffectID.EARTHWAVE_CAST_AND_FIRE;
			case FIRE:
				return SoundEffectID.FIREWAVE_CAST_AND_FIRE;
			case NATURE:
				return SoundEffectID.ENTANGLE_CAST_AND_FIRE;
			case MIND:
				return SoundEffectID.VULNERABILITY_CAST_AND_FIRE;
			case CHAOS:
				return SoundEffectID.SMOKE_CAST;
			case DEATH:
				return SoundEffectID.SHADOW_CAST;
			case BLOOD:
				return SoundEffectID.BLOOD_CAST;
			default:
				return SoundEffectID.MAGIC_DART_FIRE;
		}
	}

	/**
	 * The sound of a move that hits. Weapons sound harder or softer depending on the type effectiveness of the hit,
	 * and so does magic that hits hard.
	 */
	public static GameSound forHit(Move move, double effectiveness)
	{
		if (effectiveness > 1.0)
		{
			return STRONG_HIT;
		}
		return move.getCategory() == MoveCategory.MAGIC
			? battle("MAGIC_HIT_" + move.getType(), getMagicHitSound(move.getType()))
			: effectiveness < 1.0 ? WEAK_HIT : HIT;
	}

	private static int getMagicHitSound(RuneType type)
	{
		switch (type)
		{
			case AIR:
				return SoundEffectID.WINDWAVE_HIT;
			case WATER:
				return SoundEffectID.WATERWAVE_HIT;
			case EARTH:
				return SoundEffectID.EARTHWAVE_HIT;
			case FIRE:
				return SoundEffectID.FIREWAVE_HIT;
			case NATURE:
				return SoundEffectID.ENTANGLE_HIT;
			case MIND:
				return SoundEffectID.VULNERABILITY_IMPACT;
			case CHAOS:
				return SoundEffectID.SMOKE_BLITZ_IMPACT;
			case DEATH:
				return SoundEffectID.SHADOW_BLITZ_IMPACT;
			case BLOOD:
				return SoundEffectID.BLOOD_BLITZ_IMPACT;
			default:
				return SoundEffectID.MAGIC_DART_HIT;
		}
	}

	public int getSoundId()
	{
		return soundId;
	}

	/**
	 * Whether the sound belongs to an evolution rather than to a battle.
	 */
	public boolean isEvolution()
	{
		return evolution;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
