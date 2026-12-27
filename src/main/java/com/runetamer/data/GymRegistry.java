package com.runetamer.data;

import com.runetamer.model.TrainerData;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GymRegistry
{
	private static final Map<String, TrainerData> TRAINERS = new LinkedHashMap<>();

	static
	{
		// Progressive Gyms
		reg(new TrainerData("gym_lumbridge", "Duke Horacio", "Lumbridge Gym", "Normal Badge", false, 0, 350,
			Arrays.asList(
				new TeamEntry("goblin", 10, false),
				new TeamEntry("cow", 11, false),
				new TeamEntry("guard", 13, false))));

		reg(new TrainerData("gym_varrock", "Aubury", "Varrock Gym", "Mind Badge", false, 1, 600,
			Arrays.asList(
				new TeamEntry("dark_wizard", 18, false),
				new TeamEntry("chaos_druid", 20, false),
				new TeamEntry("banshee", 22, false))));

		reg(new TrainerData("gym_karamja", "Vannaka", "Karamja Gym", "Fire Badge", false, 2, 950,
			Arrays.asList(
				new TeamEntry("pyrefiend", 27, false),
				new TeamEntry("hellhound", 29, false),
				new TeamEntry("fire_giant", 32, true))));

		reg(new TrainerData("gym_morytania", "Mazchna", "Morytania Gym", "Blood Badge", false, 3, 1400,
			Arrays.asList(
				new TeamEntry("werewolf", 34, false),
				new TeamEntry("bloodveld", 36, false),
				new TeamEntry("vyrewatch", 38, true))));

		// Elite Four Gauntlet
		reg(new TrainerData("e4_earth", "Sigmund", "Elite Four #1 (Earth)", null, true, 4, 2000,
			Arrays.asList(
				new TeamEntry("moss_giant", 42, false),
				new TeamEntry("gargoyle", 44, false),
				new TeamEntry("tzhaar_ket", 46, true))));

		reg(new TrainerData("e4_death", "Ahrim", "Elite Four #2 (Death)", null, true, 4, 2200,
			Arrays.asList(
				new TeamEntry("skeleton", 44, false),
				new TeamEntry("ankou", 46, false),
				new TeamEntry("vyrewatch", 48, true))));

		reg(new TrainerData("e4_chaos", "Zamorakian Mage", "Elite Four #3 (Chaos)", null, true, 4, 2500,
			Arrays.asList(
				new TeamEntry("lesser_demon", 46, false),
				new TeamEntry("greater_demon", 48, false),
				new TeamEntry("chaos_elemental", 50, true))));

		reg(new TrainerData("e4_champ", "Wise Old Man", "Champion of Gielinor", null, true, 4, 4000,
			Arrays.asList(
				new TeamEntry("ice_warrior", 50, false),
				new TeamEntry("hespori", 52, false),
				new TeamEntry("black_dragon", 54, true),
				new TeamEntry("tztok_jad", 56, true))));
	}

	private static void reg(TrainerData t)
	{
		TRAINERS.put(t.getId(), t);
	}

	private GymRegistry()
	{
	}

	public static TrainerData get(String id)
	{
		return TRAINERS.get(id);
	}

	public static List<TrainerData> getGyms()
	{
		List<TrainerData> list = new ArrayList<>();
		for (TrainerData t : TRAINERS.values())
		{
			if (!t.isEliteFour())
			{
				list.add(t);
			}
		}
		return list;
	}

	public static List<TrainerData> getEliteFour()
	{
		List<TrainerData> list = new ArrayList<>();
		for (TrainerData t : TRAINERS.values())
		{
			if (t.isEliteFour())
			{
				list.add(t);
			}
		}
		return list;
	}
}
