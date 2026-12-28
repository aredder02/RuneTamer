package com.runetamer.service;

import com.runetamer.RuneTamerConfig;
import com.runetamer.data.BossMusic;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MidiRequest;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.callback.ClientThread;

/**
 * Plays the music of a boss with the game's own music player, also while the player walks to other areas. After the battle it goes
 * back to the music of the area.
 */
@Singleton
public class BossMusicPlayer
{
	/**
	 * The game script [proc,music_playsong_core]. It takes a row of the music table, whether to play it even if the player chose
	 * their own music, and then the delay and the speed with which the old track fades out and the new one fades in.
	 */
	private static final int PLAY_SONG_SCRIPT = 9630;
	private static final int FADE_SPEED = 30;

	private final Client client;
	private final ClientThread clientThread;
	private final RuneTamerConfig config;
	/** The track of the boss in battle, or null. This and everything below is only used on the client thread. */
	private Integer wantedTrack;
	/** The track of the boss that was started, or null if none plays. */
	private Integer bossTrack;
	/** What the game said to play right after that. This is another track if the player chose one that nothing may replace. */
	private int startedTrack;
	/** What plays after the battle. */
	private int areaTrack;
	/** Whether the music of the boss was heard since it was last started. */
	private boolean heard;
	/** The volume to go back to once the music is no longer cut, or null while it isn't. */
	private Integer volumeBeforeCut;

	@Inject
	public BossMusicPlayer(Client client, ClientThread clientThread, RuneTamerConfig config)
	{
		this.client = client;
		this.clientThread = clientThread;
		this.config = config;
	}

	/**
	 * Must be called when the enemy changes, with null if there is no battle. Only bosses have music.
	 */
	public void setEnemy(String speciesId)
	{
		Integer track = speciesId == null || !config.bossMusic() ? null : BossMusic.get(speciesId);
		clientThread.invokeLater(() ->
		{
			wantedTrack = track;
			update();
		});
	}

	/**
	 * Silences all music of the game, or lets it go on.
	 */
	public void setCut(boolean cut)
	{
		clientThread.invokeLater(() ->
		{
			if (cut && volumeBeforeCut == null)
			{
				volumeBeforeCut = client.getMusicVolume();
				client.setMusicVolume(0);
			}
			else if (!cut)
			{
				restoreVolume();
			}
		});
	}

	/**
	 * Must be called on the client thread.
	 */
	public void restoreVolume()
	{
		// The player may have turned the music up in the meantime
		if (volumeBeforeCut != null && client.getMusicVolume() == 0)
		{
			client.setMusicVolume(volumeBeforeCut);
		}
		volumeBeforeCut = null;
	}

	/**
	 * Must be called on the client thread when the player leaves the world, as the game picks its music anew then.
	 */
	public void reset()
	{
		bossTrack = null;
		heard = false;
	}

	/**
	 * Must be called on the client thread every game tick, as the game plays the music of each area the player walks into.
	 */
	public void update()
	{
		if (volumeBeforeCut != null || wantedTrack == null && bossTrack == null || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		int current = client.getVarpValue(VarPlayerID.MUSIC_CURRENT_TRACK);
		boolean replaced = bossTrack != null && current != startedTrack;
		if (bossTrack == null || replaced)
		{
			areaTrack = current;
		}
		if (wantedTrack == null)
		{
			bossTrack = null;
			if (!replaced)
			{
				play(areaTrack, current);
			}
		}
		else if (!wantedTrack.equals(bossTrack) || replaced)
		{
			bossTrack = wantedTrack;
			play(bossTrack, current);
		}
		else if (isSilenced())
		{
			play(bossTrack, -1);
		}
	}

	private void play(int track, int current)
	{
		heard = false;
		if (track > 0 && track != current)
		{
			client.runScript(PLAY_SONG_SCRIPT, track, 1, 0, FADE_SPEED, 0, FADE_SPEED);
		}
		startedTrack = client.getVarpValue(VarPlayerID.MUSIC_CURRENT_TRACK);
	}

	/**
	 * Whether the music of the boss has ended or was replaced without a word. Each start is only checked once it was heard,
	 * so that this doesn't start the music over and over while the game's own is muted.
	 */
	private boolean isSilenced()
	{
		List<MidiRequest> playing = client.getActiveMidiRequests();
		if (playing.stream().anyMatch(MidiRequest::isJingle))
		{
			// The game goes on with the music after it
			return false;
		}
		Object[] midi = client.getDBTableField(bossTrack, DBTableID.Music.COL_MIDI, 0);
		boolean audible = midi.length > 0 && playing.stream().anyMatch(request -> midi[0].equals(request.getArchiveId()));
		boolean silenced = heard && !audible;
		heard = audible;
		return silenced;
	}
}
