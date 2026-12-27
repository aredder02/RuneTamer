package com.runetamer.data;

import com.runetamer.model.TrainerData;
import com.runetamer.model.TrainerData.Kind;
import com.runetamer.model.TrainerData.TeamEntry;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GymRegistry
{
	private static final Map<String, TrainerData> TRAINERS = new LinkedHashMap<>();

	static
	{
		// City gyms, in order of difficulty. Badge names are stored in saves, so they must not change.
		city("gym_lumbridge", "Lumbridge Gym", "Normal Badge", 350, "Duke Horacio",
			"goblin", 10, "cow", 11, "giant_rat", 11, "guard", 13);
		city("gym_al_kharid", "Al Kharid Gym", "Desert Badge", 450, "Chancellor Hassan",
			"desert_lizard", 13, "jackal", 14, "al_kharid_warrior", 15, "kalphite_worker", 16);
		city("gym_varrock", "Varrock Gym", "Mind Badge", 600, "Aubury",
			"dark_wizard", 18, "fire_wizard", 19, "chaos_druid", 20, "banshee", 22);
		city("gym_falador", "Falador Gym", "Justice Badge", 750, "Sir Tiffy Cashien",
			"black_knight", 22, "animated_steel_armour", 23, "renegade_knight", 23, "white_knight", 25);
		city("gym_burthorpe", "Burthorpe Gym", "Valour Badge", 850, "Denulth",
			"thrower_troll", 25, "river_troll", 26, "rock_golem", 26, "mountain_troll", 28);
		city("gym_karamja", "Karamja Gym", "Fire Badge", 950, "Luthas",
			"pyrefiend", 27, "tribesman", 28, "hellhound", 30, "fire_giant", 32);
		city("gym_camelot", "Camelot Gym", "Camelot Badge", 1150, "King Arthur",
			"renegade_knight", 32, "unicorn", 33, "sir_lucan", 34, "white_knight", 34, "knight_of_saradomin", 36);
		city("gym_morytania", "Canifis Gym", "Blood Badge", 1400, "Roavar",
			"werewolf", 34, "ghast", 35, "vampyre_juvinate", 36, "bloodveld", 36, "vyrewatch", 38);
		city("gym_ardougne", "Ardougne Gym", "Paladin Badge", 1550, "King Lathas|King Thoros",
			"guard_dog", 37, "knight_of_ardougne", 38, "mourner", 39, "paladin", 40, "hero", 41);
		city("gym_gnome_stronghold", "Gnome Stronghold Gym", "Grand Tree Badge", 1700, "King Narnode Shareen",
			"gnome_guard", 41, "mounted_terrorbird_gnome", 42, "ent", 42, "warped_terrorbird", 43, "tortured_gorilla", 45);
		city("gym_yanille", "Yanille Gym", "Ogre Badge", 1850, "Colonel Radick",
			"ogre", 44, "ogress_warrior", 45, "ogress_shaman", 46, "battle_mage", 46, "ogre_shaman", 48);
		city("gym_rellekka", "Rellekka Gym", "Fremennik Badge", 2000, "Brundt the Chieftain",
			"dagannoth", 48, "wallasalki", 49, "ice_troll", 50, "fremennik_warband_seer", 50, "fremennik_warband_berserker", 52);
		city("gym_keldagrim", "Keldagrim Gym", "Black Guard Badge", 2150, "Commander Veldaban",
			"black_guard", 51, "chaos_dwarf", 52, "black_guard_berserker", 53, "animated_rune_armour", 53, "stone_guardian", 55);
		city("gym_kourend", "Kourend Gym", "Kourend Badge", 2350, "Commander Fullore",
			"lizardman_brute", 55, "wyrm", 56, "sulphur_nagua", 56, "drake", 57, "lizardman_shaman", 59);
		city("gym_varlamore", "Civitas illa Fortis Gym", "Sunfire Badge", 2600, "Regulus Cento",
			"knight_of_varlamore", 58, "frost_nagua", 59, "javelin_colossus", 59, "jaguar_warrior", 60, "manticore", 61, "venator", 62);
		city("gym_mor_ul_rek", "Mor Ul Rek Gym", "Obsidian Badge", 2900, "TzHaar-Mej-Jal",
			"tok_xil", 61, "tzhaar_xil", 62, "tzhaar_mej", 63, "yt_mejkot", 64, "lava_strykewyrm", 64, "tzhaar_ket", 66);
		city("gym_prifddinas", "Prifddinas Gym", "Crystal Badge", 3300, "Lord Baxtorian Cadarn|Arianwyn",
			"elf_archer", 65, "elf_warrior", 66, "crystalline_bear", 67, "crystalline_unicorn", 67, "crystalline_dark_beast", 68, "crystalline_dragon", 70);

		// Slayer masters, with the OSRS levels needed to get a task from them. Some are replaced during quests.
		slayer("slayer_turael", "Burthorpe Slayer Master", "Turael Badge", 400, "Turael|Aya", 0, 0,
			"crawling_hand", 11, "cave_bug", 12, "cave_crawler", 13, "banshee", 14);
		slayer("slayer_spria", "Draynor Slayer Master", "Spria Badge", 420, "Spria", 0, 0,
			"cave_slime", 12, "wall_beast", 13, "desert_lizard", 14, "sourhog", 15);
		slayer("slayer_mazchna", "Canifis Slayer Master", "Mazchna Badge", 800, "Mazchna|Achtryn", 20, 0,
			"rockslug", 23, "cockatrice", 24, "mogre", 25, "pyrefiend", 26);
		slayer("slayer_krystilia", "Wilderness Slayer Master", "Krystilia Badge", 900, "Krystilia", 0, 0,
			"revenant_imp", 26, "revenant_goblin", 27, "revenant_pyrefiend", 28, "revenant_hobgoblin", 30);
		slayer("slayer_vannaka", "Edgeville Slayer Master", "Vannaka Badge", 1500, "Vannaka", 40, 0,
			"basilisk", 36, "infernal_mage", 37, "crocodile", 38, "jelly", 38, "bloodveld", 40);
		slayer("slayer_chaeldar", "Zanaris Slayer Master", "Chaeldar Badge", 2000, "Chaeldar", 70, 0,
			"cave_horror", 48, "dust_devil", 49, "zygomite", 50, "aberrant_spectre", 50, "turoth", 52);
		slayer("slayer_konar", "Karuulm Slayer Master", "Konar Badge", 2350, "Konar quo Maten", 75, 0,
			"wyrm", 54, "kurask", 55, "cave_kraken", 56, "drake", 56, "hydra", 58);
		slayer("slayer_nieve", "Gnome Stronghold Slayer Master", "Nieve Badge", 2700, "Nieve|Steve", 85, 0,
			"gargoyle", 61, "nechryael", 62, "black_demon", 62, "skeletal_wyvern", 63, "cave_kraken", 63, "abyssal_demon", 64);
		slayer("slayer_duradel", "Shilo Village Slayer Master", "Duradel Badge", 3500, "Duradel|Kuradal", 100, 50,
			"basilisk_knight", 68, "smoke_devil", 69, "abyssal_demon", 69, "greater_nechryael", 70, "steel_dragon", 71, "dark_beast", 72);
		slayer("slayer_mortimer", "Wyrmscraig Slayer Master", "Mortimer Badge", 4000, "Mortimer", 100, 70,
			"aquanite", 74, "hydra", 75, "spiked_turoth", 76, "night_beast", 76, "venator", 77, "nuclear_smoke_devil", 78);

		// The Elite Four, who have to be beaten in this order
		eliteFour("e4_harrallak", "Elite Four #1 (Melee)", 4000, "Harrallak Menarous",
			"cyclops", 82, "elite_black_knight", 83, "animated_rune_armour", 83, "sir_lancelot", 84, "basilisk_knight", 85, "dagannoth_rex", 86);
		eliteFour("e4_sedridor", "Elite Four #2 (Magic)", 4800, "Archmage Sedridor",
			"elder_chaos_druid", 84, "malevolent_mage", 85, "brassican_mage", 85, "infernal_mage", 86, "dagon_hai_monk", 87, "dagannoth_prime", 88);
		eliteFour("e4_oziach", "Elite Four #3 (Dragons)", 5600, "Oziach",
			"brutal_blue_dragon", 88, "skeletal_wyvern", 89, "steel_dragon", 89, "mithril_dragon", 90, "rune_dragon", 91, "king_black_dragon", 92);
		eliteFour("e4_wise_old_man", "Champion of Gielinor", 9000, "Wise Old Man",
			"kalphite_queen", 88, "corporeal_beast", 90, "zulrah", 91, "vorkath", 92, "tztok_jad", 93, "nex", 95);
	}

	private static void city(String id, String title, String badge, int coins, String npcNames, Object... team)
	{
		reg(id, title, badge, Kind.CITY_GYM, coins, npcNames, 0, 0, team);
	}

	private static void slayer(String id, String title, String badge, int coins, String npcNames, int combat, int slayer, Object... team)
	{
		reg(id, title, badge, Kind.SLAYER_GYM, coins, npcNames, combat, slayer, team);
	}

	private static void eliteFour(String id, String title, int coins, String npcNames, Object... team)
	{
		reg(id, title, null, Kind.ELITE_FOUR, coins, npcNames, 0, 0, team);
	}

	/**
	 * The team lists species ids and levels in turn. Its last monster is an elite from level 30 on.
	 */
	private static void reg(String id, String title, String badge, Kind kind, int coins, String npcNames, int combat, int slayer, Object... team)
	{
		List<TeamEntry> entries = new ArrayList<>();
		for (int i = 0; i < team.length; i += 2)
		{
			int level = (Integer) team[i + 1];
			entries.add(new TeamEntry((String) team[i], level, i == team.length - 2 && level >= 30));
		}
		List<String> names = List.of(npcNames.split("\\|"));
		TRAINERS.put(id, new TrainerData(id, names.get(0), title, badge, kind, coins, entries, names, combat, slayer));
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
	 * The closest member of the Elite Four before the given one that is not in the set of beaten ids, or null.
	 */
	public static TrainerData getEliteFourToBeatFirst(TrainerData trainer, Collection<String> beatenIds)
	{
		if (!trainer.isEliteFour())
		{
			return null;
		}
		TrainerData closest = null;
		for (TrainerData member : getByKind(Kind.ELITE_FOUR))
		{
			if (member.getId().equals(trainer.getId()))
			{
				break;
			}
			if (!beatenIds.contains(member.getId()))
			{
				closest = member;
			}
		}
		return closest;
	}

	public static int getBadgeCount()
	{
		return getByKind(Kind.CITY_GYM).size() + getByKind(Kind.SLAYER_GYM).size();
	}
}
