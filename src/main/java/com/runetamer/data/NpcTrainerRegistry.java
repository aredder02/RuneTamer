package com.runetamer.data;

import com.runetamer.model.TrainerData;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class NpcTrainerRegistry
{
	private static final Map<String, TrainerData> NPC_TRAINERS = new LinkedHashMap<>();
	/** Gym leaders, slayer masters and the Elite Four, which only match on their exact name. */
	private static final Map<String, TrainerData> GYM_LEADERS = new HashMap<>();

	static
	{
		// Early-game townsfolk
		reg("man", "Townsfolk", 250, Arrays.asList(
			new TeamEntry("goblin", 5, false),
			new TeamEntry("cow", 6, false)));
		reg("woman", "Townsfolk", 250, Arrays.asList(
			new TeamEntry("giant_frog", 5, false),
			new TeamEntry("goblin", 6, false)));
		reg("hans", "Lumbridge Guide", 300, Arrays.asList(
			new TeamEntry("goblin", 6, false),
			new TeamEntry("cow", 7, false)));
		reg("cook", "Lumbridge Chef", 320, Arrays.asList(
			new TeamEntry("lobster", 7, false),
			new TeamEntry("cow", 8, false)));
		reg("farmer", "Local Farmer", 350, Arrays.asList(
			new TeamEntry("cow", 8, false),
			new TeamEntry("giant_spider", 9, false)));
		reg("shopkeeper", "Merchant", 400, Arrays.asList(
			new TeamEntry("imp", 9, false),
			new TeamEntry("terrorbird", 10, false)));
		reg("monk", "Monastery Monk", 420, Arrays.asList(
			new TeamEntry("dark_wizard", 10, false),
			new TeamEntry("giant_frog", 11, false)));

		// Mid-game guards, mages, warriors
		reg("guard", "City Guard", 550, Arrays.asList(
			new TeamEntry("guard", 13, false),
			new TeamEntry("barbarian", 14, false)));
		reg("al kharid warrior", "Desert Warrior", 580, Arrays.asList(
			new TeamEntry("guard", 14, false),
			new TeamEntry("skeleton", 15, false)));
		reg("barbarian", "Village Brawler", 620, Arrays.asList(
			new TeamEntry("barbarian", 15, false),
			new TeamEntry("rock_crab", 16, false)));
		reg("wizard", "Tower Mage", 680, Arrays.asList(
			new TeamEntry("dark_wizard", 16, false),
			new TeamEntry("pyrefiend", 18, false)));
		reg("druid", "Nature Druid", 720, Arrays.asList(
			new TeamEntry("chaos_druid", 18, false),
			new TeamEntry("zygomite", 20, false)));
		reg("bandit", "Wilderness Bandit", 780, Arrays.asList(
			new TeamEntry("lesser_demon", 20, false),
			new TeamEntry("werewolf", 21, false)));
		reg("pirate", "Karamja Pirate", 800, Arrays.asList(
			new TeamEntry("mogre", 20, false),
			new TeamEntry("lobster", 22, false)));

		// High-tier knights & heroes
		reg("knight of ardougne", "Ardougne Knight", 1100, Arrays.asList(
			new TeamEntry("guard", 25, false),
			new TeamEntry("ice_warrior", 27, false),
			new TeamEntry("moss_giant", 28, false)));
		reg("paladin", "Holy Paladin", 1350, Arrays.asList(
			new TeamEntry("ice_warrior", 30, false),
			new TeamEntry("gargoyle", 32, false),
			new TeamEntry("hellhound", 33, false)));
		reg("hero", "Master Hero", 1700, Arrays.asList(
			new TeamEntry("fire_giant", 36, false),
			new TeamEntry("ankou", 38, false),
			new TeamEntry("vyrewatch", 40, false)));

		for (TrainerData trainer : GymRegistry.all())
		{
			for (String npcName : trainer.getNpcNames())
			{
				GYM_LEADERS.put(npcName.toLowerCase(Locale.ROOT), trainer.withName(npcName));
			}
		}
	}

	private static void reg(String npcNameLower, String title, int coinReward, List<TeamEntry> team)
	{
		String display = capitalize(npcNameLower);
		NPC_TRAINERS.put(npcNameLower, new TrainerData(
			"npc_" + npcNameLower.replace(' ', '_'),
			display,
			title,
			coinReward,
			team
		));
	}

	private static String capitalize(String s)
	{
		if (s == null || s.isEmpty())
		{
			return s;
		}
		String[] parts = s.split(" ");
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < parts.length; i++)
		{
			if (i > 0)
			{
				sb.append(' ');
			}
			if (!parts[i].isEmpty())
			{
				sb.append(Character.toUpperCase(parts[i].charAt(0)));
				if (parts[i].length() > 1)
				{
					sb.append(parts[i].substring(1));
				}
			}
		}
		return sb.toString();
	}

	private NpcTrainerRegistry()
	{
	}

	public static TrainerData matchNpc(String npcName)
	{
		if (npcName == null || npcName.isEmpty())
		{
			return null;
		}
		String lower = npcName.trim().toLowerCase();
		TrainerData leader = GYM_LEADERS.get(lower);
		if (leader != null)
		{
			return leader;
		}
		TrainerData exact = NPC_TRAINERS.get(lower);
		if (exact != null)
		{
			return exact;
		}
		for (Map.Entry<String, TrainerData> entry : NPC_TRAINERS.entrySet())
		{
			if (lower.contains(entry.getKey()))
			{
				return entry.getValue();
			}
		}
		return null;
	}

	/**
	 * The townsfolk that can be challenged, without gym leaders.
	 */
	public static Collection<TrainerData> getTownsfolk()
	{
		return Collections.unmodifiableCollection(NPC_TRAINERS.values());
	}

	public static int getAverageLevel(TrainerData trainer)
	{
		if (trainer == null || trainer.getTeam().isEmpty())
		{
			return 1;
		}
		int sum = 0;
		for (TeamEntry e : trainer.getTeam())
		{
			sum += e.getLevel();
		}
		return Math.max(1, Math.round((float) sum / trainer.getTeam().size()));
	}
}
