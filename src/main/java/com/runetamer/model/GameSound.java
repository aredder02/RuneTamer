package com.runetamer.model;

import net.runelite.api.gameval.SoundEffectID;

/**
 * The OSRS sound effects that the plugin plays.
 */
public enum GameSound
{
	WEAK_HIT(SoundEffectID.WOOD_SWORD_CRUSH, false),
	HIT(SoundEffectID.UNARMED_PUNCH, false),
	STRONG_HIT(SoundEffectID.GRANITE_MAUL, false),
	EVOLUTION_START(SoundEffectID.SPIRIT_TRANSFORM_START, true),
	EVOLUTION_END(SoundEffectID.FANFARE, true);

	private final int soundId;
	private final boolean evolution;

	GameSound(int soundId, boolean evolution)
	{
		this.soundId = soundId;
		this.evolution = evolution;
	}

	/**
	 * The sound of a hit whose damage was multiplied by the given type effectiveness.
	 */
	public static GameSound forHit(double effectiveness)
	{
		return effectiveness > 1.0 ? STRONG_HIT : effectiveness < 1.0 ? WEAK_HIT : HIT;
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
}
