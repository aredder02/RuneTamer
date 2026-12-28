package com.runetamer.ui;

import com.runetamer.model.GameSound;

/**
 * Plays the sounds of the plugin.
 */
@FunctionalInterface
public interface GameAudio
{
	void play(GameSound sound);

	/**
	 * Silences the music of the game, or lets it go on.
	 */
	default void setMusicCut(boolean cut)
	{
	}
}
