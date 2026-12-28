package com.runetamer.data;

import com.runetamer.model.MonsterInstance;
import com.runetamer.model.PlayerSave;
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
		// The number after the coins or points is how well the team is trained, chosen so that the battle has the right difficulty.
		// City gyms, in order of difficulty. Badge names are stored in saves, so they must not change.
		city("gym_lumbridge", "Lumbridge Arena", "Lumbridge Castle, upstairs", "Normal Badge", 350, 1.0, "ring_of_recoil", "Duke Horacio",
			"goblin", 10, "cow", 11, "giant_rat", 11, "guard", 13);
		city("gym_al_kharid", "Al Kharid Palace", "The southern room on the ground floor", "Desert Badge", 450, 1.4, "scroll_rock_smash", "Chancellor Hassan",
			"desert_lizard", 13, "jackal", 14, "al_kharid_warrior", 15, "kalphite_worker", 16);
		city("gym_varrock", "Varrock Arena", "Aubury's Rune Shop in Varrock", "Mind Badge", 600, 1.525, "tome_psychic_bolt", "Aubury",
			"dark_wizard", 18, "fire_wizard", 19, "chaos_druid", 20, "banshee", 22);
		city("gym_falador", "Falador Arena", "Falador Park", "Justice Badge", 750, 1.325, "steel_kiteshield", "Sir Tiffy Cashien",
			"black_knight", 22, "animated_steel_armour", 23, "renegade_knight", 23, "white_knight", 25);
		city("gym_burthorpe", "Burthorpe Arena", "The training grounds of Burthorpe", "Valour Badge", 850, 1.925, "amulet_of_strength", "Denulth",
			"thrower_troll", 25, "river_troll", 26, "rock_golem", 26, "ice_troll", 27, "mountain_troll", 28);
		city("gym_karamja", "Karamja Arena", "The banana plantation on Musa Point", "Fire Badge", 950, 0.95, "tome_fire_wave", "Luthas",
			"pyrefiend", 27, "tribesman", 28, "hellhound", 30, "fire_giant", 32);
		city("gym_camelot", "Camelot Arena", "Camelot Castle", "Camelot Badge", 1150, 1.6, "amulet_of_power", "King Arthur",
			"renegade_knight", 32, "unicorn", 33, "sir_lucan", 34, "white_knight", 34, "knight_of_saradomin", 36);
		city("gym_morytania", "Canifis Arena", "The Hair of the Dog, Canifis", "Blood Badge", 1400, 0.2, "tome_blood_burst", "Roavar",
			"werewolf", 34, "ghast", 35, "vampyre_juvinate", 36, "bloodveld", 36, "vyrewatch", 38);
		city("gym_ardougne", "Ardougne Arena", "Ardougne Castle, upstairs", "Paladin Badge", 1550, 1.975, "ring_of_wealth", "King Lathas|King Thoros",
			"guard_dog", 37, "knight_of_ardougne", 38, "mourner", 39, "paladin", 40, "hero", 41);
		city("gym_gnome_stronghold", "Gnome Stronghold Arena", "The Grand Tree, ground floor", "Grand Tree Badge", 1700, 1.675, "tome_toxic_blow", "King Narnode Shareen",
			"gnome_guard", 41, "mounted_terrorbird_gnome", 42, "ent", 42, "warped_terrorbird", 43, "tortured_gorilla", 45);
		city("gym_yanille", "Yanille Arena", "The west gate of Yanille", "Ogre Badge", 1850, 1.9, "scroll_crush_slam", "Colonel Radick",
			"ogre", 44, "ogress_warrior", 45, "ogress_shaman", 46, "battle_mage", 46, "cyclops", 47, "ogre_shaman", 48);
		city("gym_rellekka", "Rellekka Arena", "The longhall of Rellekka", "Fremennik Badge", 2000, 0.7, "berserker_ring", "Brundt the Chieftain",
			"dagannoth", 48, "wallasalki", 49, "ice_troll", 50, "fremennik_warband_seer", 50, "fremennik_warband_berserker", 52);
		city("gym_keldagrim", "Keldagrim Arena", "The Black Guard headquarters, west of the bank", "Black Guard Badge", 2150, 1.3, "regen_bracelet", "Commander Veldaban",
			"black_guard", 51, "chaos_dwarf", 52, "black_guard_berserker", 53, "animated_rune_armour", 53, "stone_guardian", 55);
		city("gym_kourend", "Kourend Arena", "Kourend Castle, ground floor", "Kourend Badge", 2350, 1.725, "trident_of_the_seas", "Commander Fullore",
			"lizardman_brute", 55, "wyrm", 56, "sulphur_nagua", 56, "drake", 57, "lizardman_shaman", 59);
		city("gym_varlamore", "Civitas illa Fortis Arena", "South-east of the Sunrise Palace, or outside the east gate of Varrock", "Sunfire Badge", 2600, 0.525, "pegasian_boots", "Regulus Cento",
			"knight_of_varlamore", 58, "frost_nagua", 59, "javelin_colossus", 59, "jaguar_warrior", 60, "manticore", 61, "venator", 62);
		city("gym_mor_ul_rek", "Mor Ul Rek Arena", "The entrance of the Fight Cave", "Obsidian Badge", 2900, 1.275, "infernal_cape", "TzHaar-Mej-Jal",
			"tok_xil", 61, "tzhaar_xil", 62, "tzhaar_mej", 63, "yt_mejkot", 64, "lava_strykewyrm", 64, "tzhaar_ket", 66);
		city("gym_prifddinas", "Prifddinas Arena", "Prifddinas, or Arianwyn in Lletya", "Crystal Badge", 3300, 1.975, "hydra_heart", "Lord Baxtorian Cadarn|Arianwyn",
			"elf_archer", 67, "elf_warrior", 68, "crystalline_bear", 68, "crystalline_unicorn", 69, "crystalline_dark_beast", 70, "crystalline_dragon", 72);
		city("gym_darkmeyer", "Darkmeyer Arena", "The south-west of Darkmeyer", "Vyre Badge", 3700, 0.825, "sanguinesti_staff", "Lord Mischa Myrmel",
			"ancient_feral_vyre", 69, "vampyre_snail", 70, "blood_reaver", 71, "vyrewatch", 71, "vampyre_kraken", 72, "vyrewatch_sentinel", 74);

		// Slayer masters, with the Slayer points they give and the OSRS levels needed to get a task from them. Some are replaced during quests.
		slayer("slayer_turael", "Burthorpe Slayer Master", "Burthorpe, south of the general store", 2, 1.3, "Turael|Aya", 0, 0,
			"crawling_hand", 14, "cave_bug", 15, "cave_crawler", 16, "banshee", 17);
		slayer("slayer_spria", "Draynor Slayer Master", "A house in Draynor Village", 2, 1.7, "Spria", 0, 0,
			"cave_slime", 15, "wall_beast", 16, "desert_lizard", 17, "sourhog", 18);
		slayer("slayer_mazchna", "Canifis Slayer Master", "The north-east of Canifis", 4, 1.575, "Mazchna|Achtryn", 20, 0,
			"rockslug", 26, "cockatrice", 27, "mogre", 28, "pyrefiend", 29);
		slayer("slayer_krystilia", "Wilderness Slayer Master", "The jail of Edgeville", 5, 1.45, "Krystilia", 0, 0,
			"revenant_imp", 29, "revenant_goblin", 30, "revenant_pyrefiend", 31, "revenant_hobgoblin", 33);
		slayer("slayer_vannaka", "Edgeville Slayer Master", "Edgeville Dungeon", 6, 1.4, "Vannaka", 40, 0,
			"basilisk", 39, "infernal_mage", 40, "crocodile", 41, "jelly", 41, "bloodveld", 43);
		slayer("slayer_chaeldar", "Zanaris Slayer Master", "The throne room of Zanaris", 8, 0.7, "Chaeldar", 70, 0,
			"cave_horror", 51, "dust_devil", 52, "zygomite", 53, "aberrant_spectre", 53, "turoth", 55);
		slayer("slayer_konar", "Karuulm Slayer Master", "The summit of Mount Karuulm", 10, 1.075, "Konar quo Maten", 75, 0,
			"wyrm", 57, "kurask", 58, "cave_kraken", 59, "drake", 59, "hydra", 61);
		slayer("slayer_nieve", "Gnome Stronghold Slayer Master", "The Tree Gnome Stronghold, near the Slayer cave", 12, 0.525, "Nieve|Steve", 85, 0,
			"gargoyle", 64, "nechryael", 65, "black_demon", 65, "skeletal_wyvern", 66, "cave_kraken", 66, "abyssal_demon", 67);
		slayer("slayer_duradel", "Shilo Village Slayer Master", "Shilo Village, above the fishing shop", 15, 0.275, "Duradel|Kuradal", 100, 50,
			"basilisk_knight", 71, "smoke_devil", 72, "abyssal_demon", 72, "greater_nechryael", 73, "steel_dragon", 74, "dark_beast", 75);
		slayer("slayer_mortimer", "Wyrmscraig Slayer Master", "Wyrmscraig Cavern", 18, 0.525, "Mortimer", 100, 70,
			"aquanite", 77, "hydra", 78, "spiked_turoth", 79, "night_beast", 79, "venator", 80, "nuclear_smoke_devil", 81);

		// The Grandmasters and their champion, who have to be beaten in this order
		eliteFour("e4_harrallak", "Grandmaster #1 (Melee)", "The Warriors' Guild", 4000, 1.975, "dragon_defender", "Harrallak Menarous",
			"cyclops", 82, "elite_black_knight", 83, "animated_rune_armour", 83, "sir_lancelot", 84, "basilisk_knight", 85, "dagannoth_rex", 86);
		eliteFour("e4_sedridor", "Grandmaster #2 (Magic)", "The basement of the Wizards' Tower", 4800, 1.75, "ancestral_hat", "Archmage Sedridor",
			"aberrant_spectre", 84, "ahrim_the_blighted", 85, "malevolent_mage", 86, "brassican_mage", 86, "aquanite", 87, "dagannoth_prime", 88);
		eliteFour("e4_oziach", "Grandmaster #3 (Dragons)", "North-west of Edgeville", 5600, 1.6, "oziachs_platebody", "Oziach",
			"brutal_blue_dragon", 88, "skeletal_wyvern", 89, "steel_dragon", 89, "mithril_dragon", 90, "rune_dragon", 91, "king_black_dragon", 92);
		eliteFour("e4_wise_old_man", "Grandmaster #4 (Legends)", "Draynor Village", 7000, 0.95, "blue_partyhat", "Wise Old Man",
			"giant_mole", 88, "kalphite_queen", 89, "dagannoth_supreme", 90, "skotizo", 91, "chaos_elemental", 92, "tztok_jad", 94);
		eliteFour("e4_death", "Champion of Gielinor", "Death's Office", 10000, 1.35, "grim_reaper_hood", "Death",
			"night_beast", 95, "revenant_maledictus", 96, "vet_ion", 97, "the_nightmare", 98, "corporeal_beast", 98, "vardorvis", 100);
	}

	private static void city(String id, String title, String location, String badge, int coins, double training, String firstWinItemId, String npcNames, Object... team)
	{
		reg(TrainerData.builder().id(id).title(title).location(location).kind(Kind.CITY_GYM).badgeName(badge).coinReward(coins).training(training)
			.firstWinItemId(firstWinItemId), npcNames, team);
	}

	private static void slayer(String id, String title, String location, int points, double training, String npcNames, int combat, int slayer, Object... team)
	{
		reg(TrainerData.builder().id(id).title(title).location(location).kind(Kind.SLAYER_GYM).slayerPoints(points).training(training)
			.requiredCombatLevel(combat).requiredSlayerLevel(slayer), npcNames, team);
	}

	private static void eliteFour(String id, String title, String location, int coins, double training, String firstWinItemId, String npcNames, Object... team)
	{
		reg(TrainerData.builder().id(id).title(title).location(location).kind(Kind.ELITE_FOUR).coinReward(coins).training(training)
			.firstWinItemId(firstWinItemId), npcNames, team);
	}

	/**
	 * The team lists species ids and levels in turn. Its last monster is an elite from level 30 on.
	 */
	private static void reg(TrainerData.TrainerDataBuilder trainer, String npcNames, Object... team)
	{
		List<TeamEntry> entries = new ArrayList<>();
		for (int i = 0; i < team.length; i += 2)
		{
			int level = (Integer) team[i + 1];
			entries.add(new TeamEntry((String) team[i], level, i == team.length - 2 && level >= 30));
		}
		List<String> names = List.of(npcNames.split("\\|"));
		TrainerData built = trainer.name(names.get(0)).npcNames(names).team(entries).build();
		TRAINERS.put(built.getId(), built);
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
