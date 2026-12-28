package com.runetamer.model;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.runelite.api.gameval.SoundEffectID;

/**
 * An OSRS sound effect that the plugin plays.
 */
public final class GameSound
{
	/**
	 * What a sound belongs to. Each can be turned off in the settings.
	 */
	public enum Kind
	{
		MOVES,
		DEATHS,
		ORBS,
		REWARDS,
		EVOLUTION,
		ALERTS
	}

	/** Sounds that players found annoying. They are never played, whatever asks for them. */
	private static final Set<Integer> BLACKLIST = Set.of(SoundEffectID.BANK_BELL);

	private static final GameSound WEAK_HIT = new GameSound(Kind.MOVES, "WEAK_HIT", SoundEffectID.WOOD_SWORD_CRUSH);
	private static final GameSound HIT = new GameSound(Kind.MOVES, "HIT", SoundEffectID.UNARMED_PUNCH);
	private static final GameSound STRONG_HIT = new GameSound(Kind.MOVES, "STRONG_HIT", SoundEffectID.GRANITE_MAUL);
	public static final GameSound RAISE_STATS = new GameSound(Kind.MOVES, "RAISE_STATS", SoundEffectID.PRAYER_BOOST);
	private static final GameSound LOWER_STATS = new GameSound(Kind.MOVES, "LOWER_STATS", SoundEffectID.CURSE_ALL);
	private static final GameSound AFFLICT = new GameSound(Kind.MOVES, "AFFLICT", SoundEffectID.CONFUSE_ALL);

	public static final GameSound THROW_BALL = new GameSound(Kind.ORBS, "THROW_BALL", SoundEffectID.THROW);
	public static final GameSound BALL_CLOSE = new GameSound(Kind.ORBS, "BALL_CLOSE", SoundEffectID.HUNTING_BOXTRAP);
	public static final GameSound BALL_SHAKE = new GameSound(Kind.ORBS, "BALL_SHAKE", SoundEffectID.HUNTING_LAYBOXTRAP);
	public static final GameSound BROKE_FREE = new GameSound(Kind.ORBS, "BROKE_FREE", SoundEffectID.HUNTING_SMOKEPUFF_ESCAPE);
	public static final GameSound CAUGHT = new GameSound(Kind.ORBS, "CAUGHT", SoundEffectID.FOUND_GEM);
	public static final GameSound FLEE = new GameSound(Kind.MOVES, "FLEE", SoundEffectID.RUNONSPOT);
	public static final GameSound LOOT = new GameSound(Kind.REWARDS, "LOOT", SoundEffectID.COINS_JINGLE_1);
	/** The fireworks of a new skill level. The tune that goes with them is music, which can't be played as a sound. */
	public static final GameSound LEVEL_UP = new GameSound(Kind.REWARDS, "LEVEL_UP", SoundEffectID.FIREWORK);

	/** The banners over the game. */
	public static final GameSound TOKEN_ALERT = new GameSound(Kind.ALERTS, "TOKEN_ALERT", SoundEffectID.DRAGON_ATTACK);
	public static final GameSound ELITE_ALERT = new GameSound(Kind.ALERTS, "ELITE_ALERT", SoundEffectID.GODWARS_GONG);
	public static final GameSound RADIANT_ALERT = new GameSound(Kind.ALERTS, "RADIANT_ALERT", SoundEffectID.PRAYER_RECHARGE);
	public static final GameSound RARE_ORB_ALERT = new GameSound(Kind.ALERTS, "RARE_ORB_ALERT", SoundEffectID.FOUND_GEM);
	public static final GameSound FALLEN_ALERT = new GameSound(Kind.ALERTS, "FALLEN_ALERT", SoundEffectID.BELL_PEAL);
	public static final GameSound ROAMER_ALERT = new GameSound(Kind.ALERTS, "ROAMER_ALERT", SoundEffectID.HOWL1);

	public static final GameSound EVOLUTION_END = new GameSound(Kind.EVOLUTION, "EVOLUTION_END", SoundEffectID.FANFARE);
	/** A rising scale for while a monster changes its shape. */
	public static final List<GameSound> EVOLUTION_NOTES = Arrays.asList(
		new GameSound(Kind.EVOLUTION, "NOTE_1", SoundEffectID.CHARMFLUTE_LOW_C),
		new GameSound(Kind.EVOLUTION, "NOTE_2", SoundEffectID.CHARMFLUTE_LOW_E),
		new GameSound(Kind.EVOLUTION, "NOTE_3", SoundEffectID.CHARMFLUTE_LOW_G),
		new GameSound(Kind.EVOLUTION, "NOTE_4", SoundEffectID.CHARMFLUTE_LOW_A),
		new GameSound(Kind.EVOLUTION, "NOTE_5", SoundEffectID.CHARMFLUTE_C),
		new GameSound(Kind.EVOLUTION, "NOTE_6", SoundEffectID.CHARMFLUTE_D),
		new GameSound(Kind.EVOLUTION, "NOTE_7", SoundEffectID.CHARMFLUTE_E),
		new GameSound(Kind.EVOLUTION, "NOTE_8", SoundEffectID.CHARMFLUTE_G),
		new GameSound(Kind.EVOLUTION, "NOTE_9", SoundEffectID.CHARMFLUTE_A));

	private final Kind kind;
	private final String name;
	private final int soundId;

	private GameSound(Kind kind, String name, int soundId)
	{
		this.kind = kind;
		this.name = name;
		this.soundId = soundId;
	}

	/**
	 * The sound of a dying monster.
	 */
	public static GameSound forDeath(int soundId)
	{
		return new GameSound(Kind.DEATHS, "DEATH", soundId);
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
		return new GameSound(Kind.MOVES, "MOVE_" + move.getType(),
			move.getCategory() == MoveCategory.PHYSICAL ? getSwingSound(move.getType()) : getCastSound(move.getType()));
	}

	/**
	 * The sound of a move that doesn't sound like others of its type.
	 */
	public static GameSound forMove(Move move, int soundId)
	{
		return new GameSound(Kind.MOVES, "MOVE_" + move.getId(), soundId);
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
			? new GameSound(Kind.MOVES, "MAGIC_HIT_" + move.getType(), getMagicHitSound(move.getType()))
			: effectiveness < 1.0 ? WEAK_HIT : HIT;
	}

	/**
	 * The sound of a move that hits and has a sound of its own for that. Hits that are strong or weak still sound like others.
	 */
	public static GameSound forHit(Move move, double effectiveness, int soundId)
	{
		return effectiveness > 1.0 || effectiveness < 1.0 && move.getCategory() == MoveCategory.PHYSICAL
			? forHit(move, effectiveness)
			: new GameSound(Kind.MOVES, "HIT_" + move.getId(), soundId);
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

	/**
	 * A sound to try out with the debug commands.
	 */
	public static GameSound forTest(int soundId)
	{
		return new GameSound(Kind.ALERTS, "TEST", soundId);
	}

	public boolean isBlacklisted()
	{
		return BLACKLIST.contains(soundId);
	}

	public int getSoundId()
	{
		return soundId;
	}

	public Kind getKind()
	{
		return kind;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
