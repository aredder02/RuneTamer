package com.runetamer.service;

import com.google.gson.Gson;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.SaveSlot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;

/**
 * Keeps the saves of the player, and the list of them, in the configuration of the plugin.
 */
@Slf4j
@RequiredArgsConstructor
class SaveStore
{
	private static final String CONFIG_GROUP = "runetamer";
	/** The key of the main save. Those of the others end in an underscore and their id. */
	private static final String SAVE_KEY = "playerSaveJson";
	private static final String INDEX_KEY = "saveSlots";
	private static final String ACTIVE_KEY = "activeSaveSlot";
	/** Keeps a save that could not be read, as a new one takes its place. */
	private static final String BROKEN_KEY = "unreadableSave";

	private final ConfigManager configManager;
	private final Gson gson;

	private static String getKey(String id)
	{
		return SaveSlot.MAIN_ID.equals(id) ? SAVE_KEY : SAVE_KEY + "_" + id;
	}

	/**
	 * Reads the list of saves. Saves that are missing from it are added, so none of them can get lost.
	 */
	List<SaveSlot> readSlots()
	{
		List<SaveSlot> slots = new ArrayList<>();
		try
		{
			SaveSlot[] stored = gson.fromJson(configManager.getConfiguration(CONFIG_GROUP, INDEX_KEY), SaveSlot[].class);
			if (stored != null)
			{
				Arrays.stream(stored).filter(slot -> slot != null && slot.getId() != null).forEach(slots::add);
			}
		}
		catch (Exception e)
		{
			log.debug("Failed to read the list of saves: {}", e.getMessage());
		}
		try
		{
			String prefix = SAVE_KEY + "_";
			for (String wholeKey : configManager.getConfigurationKeys(CONFIG_GROUP + "." + prefix))
			{
				String id = wholeKey.substring(wholeKey.indexOf(prefix) + prefix.length());
				if (slots.stream().noneMatch(slot -> slot.getId().equals(id)))
				{
					slots.add(new SaveSlot(id, "Save " + id));
				}
			}
			if ((slots.isEmpty() || configManager.getConfiguration(CONFIG_GROUP, SAVE_KEY) != null)
				&& slots.stream().noneMatch(slot -> SaveSlot.MAIN_ID.equals(slot.getId())))
			{
				slots.add(0, new SaveSlot(SaveSlot.MAIN_ID, "Main save"));
			}
		}
		catch (Exception e)
		{
			log.debug("Failed to look for saves: {}", e.getMessage());
		}
		if (slots.isEmpty())
		{
			slots.add(new SaveSlot(SaveSlot.MAIN_ID, "Main save"));
		}
		return slots;
	}

	void writeSlots(List<SaveSlot> slots)
	{
		write(INDEX_KEY, gson.toJson(slots));
	}

	/**
	 * The id of the save that was played last, or null.
	 */
	String readActiveId()
	{
		try
		{
			return configManager.getConfiguration(CONFIG_GROUP, ACTIVE_KEY);
		}
		catch (Exception e)
		{
			log.debug("Failed to read which save is active: {}", e.getMessage());
			return null;
		}
	}

	void writeActiveId(String id)
	{
		if (!Objects.equals(id, readActiveId()))
		{
			write(ACTIVE_KEY, id);
		}
	}

	/**
	 * Reads a save, or returns null if there is none that can be read.
	 */
	PlayerSave read(String id)
	{
		String json = null;
		try
		{
			json = configManager.getConfiguration(CONFIG_GROUP, getKey(id));
			if (json == null || json.isEmpty())
			{
				return null;
			}
			PlayerSave save = gson.fromJson(json, PlayerSave.class);
			save.ensureDefaults();
			return save;
		}
		catch (Exception e)
		{
			log.debug("Failed to load RuneTamer save: {}", e.getMessage());
			if (json != null)
			{
				write(BROKEN_KEY, json);
			}
			return null;
		}
	}

	void write(String id, PlayerSave save)
	{
		write(getKey(id), gson.toJson(save));
	}

	void delete(String id)
	{
		configManager.unsetConfiguration(CONFIG_GROUP, getKey(id));
	}

	private void write(String key, String value)
	{
		try
		{
			configManager.setConfiguration(CONFIG_GROUP, key, value);
		}
		catch (Exception e)
		{
			log.debug("Failed to persist RuneTamer save: {}", e.getMessage());
		}
	}
}
