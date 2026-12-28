package com.runetamer.data;

import com.runetamer.model.*;
import com.runetamer.model.TrainerData.Kind;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.*;

public final class GymRegistry
{
	private static final Map<String, TrainerData> TRAINERS = new LinkedHashMap<>();

	static
	{
		TsvResource.read("leaders.tsv").forEach(GymRegistry::registerRow);
	}

	/**
	 * The last monster of a team is an elite from level 30 on.
	 */
	private static void registerRow(String[] row)
	{
		Kind kind = Kind.valueOf(row[0]);
		int reward = Integer.parseInt(row[6]);
		String[] team = row[11].split(", ");
		List<TeamEntry> entries = new ArrayList<>();
		for (int i = 0; i < team.length; i++)
		{
			String[] speciesAndLevel = team[i].split(":");
			int level = Integer.parseInt(speciesAndLevel[1]);
			entries.add(new TeamEntry(speciesAndLevel[0], level, i == team.length - 1 && level >= 30));
		}
		List<String> names = List.of(row[2].split("\\|"));
		TRAINERS.put(row[1], TrainerData.builder().id(row[1]).name(names.get(0)).npcNames(names).title(row[3]).location(row[4]).kind(kind)
			.badgeName(row[5].isEmpty() ? null : row[5])
			.coinReward(kind == Kind.SLAYER_GYM ? 0 : reward).slayerPoints(kind == Kind.SLAYER_GYM ? reward : 0)
			.training(Double.parseDouble(row[7])).firstWinItemId(row[8].isEmpty() ? null : row[8])
			.requiredCombatLevel(Integer.parseInt(row[9])).requiredSlayerLevel(Integer.parseInt(row[10]))
			.team(entries).build());
	}

	private GymRegistry()
	{
	}

	public static TrainerData get(String id)
	{
		return TRAINERS.get(id);
	}

	public static Collection<TrainerData> all()
	{
		return Collections.unmodifiableCollection(TRAINERS.values());
	}

	public static List<TrainerData> getByKind(Kind kind)
	{
		List<TrainerData> list = new ArrayList<>();
		for (TrainerData t : TRAINERS.values())
		{
			if (t.getKind() == kind)
			{
				list.add(t);
			}
		}
		return list;
	}

	/**
	 * The trainers of a kind that the player has beaten, plus the next one to beat.
	 * The Grandmasters stay hidden until all city gyms are beaten.
	 */
	public static List<TrainerData> getRevealed(Kind kind, PlayerSave save)
	{
		boolean nextRevealed = kind != Kind.ELITE_FOUR || hasBeatenAllGyms(save);
		List<TrainerData> list = new ArrayList<>();
		for (TrainerData trainer : getByKind(kind))
		{
			if (save.hasBeaten(trainer))
			{
				list.add(trainer);
			}
			else if (nextRevealed)
			{
				list.add(trainer);
				nextRevealed = false;
			}
		}
		return list;
	}

	/**
	 * The trainer that has to be beaten before the given one, or null. Grandmasters only battle those who have beaten
	 * every city gym and the Grandmasters before them.
	 */
	public static TrainerData getTrainerToBeatFirst(TrainerData trainer, PlayerSave save)
	{
		if (!trainer.isEliteFour())
		{
			return null;
		}
		for (TrainerData leader : getByKind(Kind.CITY_GYM))
		{
			if (!save.hasBeaten(leader))
			{
				return leader;
			}
		}
		for (TrainerData member : getByKind(Kind.ELITE_FOUR))
		{
			if (member.getId().equals(trainer.getId()))
			{
				break;
			}
			if (!save.hasBeaten(member))
			{
				return member;
			}
		}
		return null;
	}

	public static boolean hasBeatenAllGyms(PlayerSave save)
	{
		return getByKind(Kind.CITY_GYM).stream().allMatch(save::hasBeaten);
	}

	public static int getBadgeCount()
	{
		return getByKind(Kind.CITY_GYM).size();
	}

	/**
	 * The highest level that monsters can train to with the level cap on: that of the next gym that is not beaten yet.
	 */
	public static int getLevelCap(PlayerSave save)
	{
		TrainerData next = getNextArena(save);
		return next == null ? MonsterInstance.MAX_LEVEL : next.getHighestLevel();
	}

	/**
	 * The first arena whose leader the player has not beaten yet, or null.
	 */
	public static TrainerData getNextArena(PlayerSave save)
	{
		return getByKind(Kind.CITY_GYM).stream().filter(gym -> !save.hasBeaten(gym)).findFirst().orElse(null);
	}

	/**
	 * The badge that a Slayer master gave in older versions.
	 */
	public static String getOldSlayerBadge(TrainerData slayerMaster)
	{
		return slayerMaster.getNpcNames().get(0).split(" ")[0] + " Badge";
	}
}
