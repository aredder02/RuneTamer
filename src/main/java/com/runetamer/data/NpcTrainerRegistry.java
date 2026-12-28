package com.runetamer.data;

import com.runetamer.model.TrainerData;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Finds the trainer that belongs to an NPC. Townsfolk come from trainers.tsv, the others from {@link GymRegistry}.
 */
public final class NpcTrainerRegistry
{
	private static final List<TrainerData> TOWNSFOLK = new ArrayList<>();
	private static final Map<String, TrainerData> TRAINERS_BY_NAME = new HashMap<>();
	/** The trainers that also match other NPCs with their name as a word in it, the longest names first. */
	private static final Map<Pattern, TrainerData> TRAINERS_BY_WORD = new LinkedHashMap<>();

	static
	{
		Map<String, TrainerData> words = new HashMap<>();
		for (String[] row : TsvResource.read("trainers.tsv"))
		{
			loadTownsfolk(row, words);
		}
		words.keySet().stream()
			.sorted(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()))
			.forEach(word -> TRAINERS_BY_WORD.put(
				Pattern.compile("(?<![\\p{L}'-])" + Pattern.quote(word) + "(?![\\p{L}'-])"), words.get(word)));

		for (TrainerData trainer : GymRegistry.all())
		{
			for (String npcName : trainer.getNpcNames())
			{
				TRAINERS_BY_NAME.put(npcName.toLowerCase(Locale.ROOT), trainer.withName(npcName));
			}
		}
	}

	private NpcTrainerRegistry()
	{
	}

	private static void loadTownsfolk(String[] row, Map<String, TrainerData> words)
	{
		List<String> names = new ArrayList<>();
		for (String name : row[0].split("\\|"))
		{
			names.add(name.startsWith("*") ? name.substring(1) : name);
		}
		List<TeamEntry> team = new ArrayList<>();
		for (String entry : row[2].split(", "))
		{
			String[] speciesAndLevel = entry.split(":");
			team.add(new TeamEntry(speciesAndLevel[0], Integer.parseInt(speciesAndLevel[1]), false));
		}
		TrainerData trainer = TrainerData.builder()
			.id("npc_" + names.get(0).toLowerCase(Locale.ROOT).replace(' ', '_'))
			.name(names.get(0))
			.title(row[1])
			.location(row[3])
			.kind(TrainerData.Kind.TOWNSFOLK)
			.team(team)
			.npcNames(names)
			.build();
		trainer = trainer.toBuilder().coinReward(getCoinReward(trainer.getAverageLevel())).build();
		TOWNSFOLK.add(trainer);
		for (String name : row[0].split("\\|"))
		{
			boolean word = name.startsWith("*");
			String lower = (word ? name.substring(1) : name).toLowerCase(Locale.ROOT);
			TRAINERS_BY_NAME.put(lower, trainer.withName(word ? name.substring(1) : name));
			if (word)
			{
				words.put(lower, trainer);
			}
		}
	}

	/**
	 * What townsfolk pay: about 45 coins at level 5, 250 at level 30 and 600 at level 55.
	 */
	private static int getCoinReward(int level)
	{
		return 20 + 4 * level + level * level / 8;
	}

	public static TrainerData matchNpc(String npcName)
	{
		if (npcName == null)
		{
			return null;
		}
		String lower = npcName.trim().toLowerCase(Locale.ROOT);
		TrainerData exact = TRAINERS_BY_NAME.get(lower);
		if (exact != null)
		{
			return exact;
		}
		for (Map.Entry<Pattern, TrainerData> entry : TRAINERS_BY_WORD.entrySet())
		{
			if (entry.getKey().matcher(lower).find())
			{
				return entry.getValue();
			}
		}
		return null;
	}

	/**
	 * The townsfolk that can be challenged, without gym leaders.
	 */
	public static List<TrainerData> getTownsfolk()
	{
		return Collections.unmodifiableList(TOWNSFOLK);
	}
}
