package com.runetamer.data;

import com.runetamer.model.GameSound;
import com.runetamer.model.MonsterSpecies;
import java.util.LinkedHashMap;
import java.util.Map;
import net.runelite.api.gameval.SoundEffectID;

/**
 * The sound that each species makes when it dies in OSRS, or that of its closest relative.
 */
public final class DeathSounds
{
	/** The start of a word in species ids, the most specific ones first. A trailing _ ends the word. */
	private static final Map<String, Integer> BY_WORD = new LinkedHashMap<>();
	private static final Map<String, Integer> BY_FAMILY = new LinkedHashMap<>();

	static
	{
		words(SoundEffectID.VORKATH_DEATH, "vorkath");
		words(SoundEffectID.CHAOS_ELEMENTAL_DEATH, "chaos_elemental");
		words(SoundEffectID.TOB_VERZIK_VAMPIRE_DEATH, "verzik");
		words(SoundEffectID.TOB_MAIDEN_DEATH, "maiden");
		words(SoundEffectID.TOB_SOTETSEG_DEATH, "sotetseg");
		words(SoundEffectID.TOB_BLOAT_DEATH, "bloat");
		words(SoundEffectID.SOTE_ZALCANO_DEATH, "zalcano");
		words(SoundEffectID.SOTE_HUNLEFF_DEATH, "hunllef");
		words(SoundEffectID.NEX2021_BLOOD_REAVER_DEATH, "blood_reaver");
		words(SoundEffectID.NEX2021_DEATH, "nex_");
		words(SoundEffectID.GODWARS_ARMADYL_AVATAR_DEATH, "kree_arra");
		words(SoundEffectID.GODWARS_BANDOS_AVATAR_DEATH, "graardor");
		words(SoundEffectID.GODWARS_SARADOMIN_AVATAR_DEATH, "zilyana");
		words(SoundEffectID.GODWARS_ZAMORAK_AVATAR_DEATH, "k_ril");
		words(SoundEffectID.GODWARS_ARMADYL_DEATH, "aviancie", "kilisa", "geerin", "skree");
		words(SoundEffectID.PENANCE_QUEEN_DEATH, "penance_queen");
		words(SoundEffectID.PENANCE_RANGER_DEATH, "penance_ranger");
		words(SoundEffectID.PENANCE_FIGHTER_DEATH, "penance");
		words(SoundEffectID.KALTHITE_QUEEN_DEATH, "kalphite_queen");
		words(SoundEffectID.KALTHITE_LORD_DEATH, "kalphite_guardian");
		words(SoundEffectID.KALTHITE_SOLDIER_DEATH, "kalphite_soldier");
		words(SoundEffectID.KALTHITE_WORKER_DEATH, "kalphite");
		words(SoundEffectID.DAGGANOTH_CRITTER_DEATH, "dagannoth_spawn", "dagannoth_fledgeling");
		words(SoundEffectID.DAGGANOTH_DEATH, "dagannoth");
		words(SoundEffectID.WALLASALKI_DEATH, "wallasalki");
		words(SoundEffectID.SKELETAL_HELLHOUND_DEATH, "skeleton_hellhound");
		words(SoundEffectID.SKELETON_DEATH, "skelet", "calvar", "vet_ion");
		words(SoundEffectID.ZOMBIE_PIRATE_DEATH, "zombie_pirate", "zombie_swab");
		words(SoundEffectID.ZOMBIE_MONKEY_DEATH, "monkey_zombie");
		words(SoundEffectID.ZOGRE_DEATH, "zogre", "skogre");
		words(SoundEffectID.ZOMBIE_DEATH, "zombie", "undead", "ankou");
		words(SoundEffectID.MUMMY_DEATH, "mummy");
		words(SoundEffectID.GHOUL_DEATH, "ghoul");
		words(SoundEffectID.GHAST_DEATH, "ghast");
		words(SoundEffectID.SHADE_DEATH, "shade");
		words(SoundEffectID.GHOST_DEATH, "ghost", "revenant");
		words(SoundEffectID.BABYDRAGON_DEATH, "baby_black", "baby_blue", "baby_green", "baby_red", "wyrmling");
		words(SoundEffectID.HYDRA_BOSS_STAGE_1_DEATH, "hydra");
		words(SoundEffectID.STRYKEWYRMS_DEATH, "strykewyrm");
		words(SoundEffectID.WYRM_DEATH, "wyrm");
		words(SoundEffectID.DRAKE_DEATH, "drake");
		words(SoundEffectID.DRAGON_DEATH, "dragon", "wyvern", "galvek");
		words(SoundEffectID.STRANGLED_LYNX_DEATH, "lynx", "ocelot");
		words(SoundEffectID.CAVE_GOBLIN_DEATH, "cave_goblin");
		words(SoundEffectID.GOBLIN_DEATH, "goblin");
		words(SoundEffectID.IMP_DEATH, "imp_");
		words(SoundEffectID.ICEFIEND_DEATH, "icefiend");
		words(SoundEffectID.WATERFIEND_DEATH, "waterfiend");
		words(SoundEffectID.PYREFIEND_DEATH, "pyre");
		words(SoundEffectID.NECHRAYEL_DEATH, "nechry", "death_spawn");
		words(SoundEffectID.ABYSSAL_LEECH_DEATH, "abyssal_leech");
		words(SoundEffectID.ABYSSAL_WALKER_DEATH, "abyssal_walker", "abyssal_guardian");
		words(SoundEffectID.ABYSSAL_DEATH, "abyssal");
		words(SoundEffectID.BLACK_DEMON_DEATH, "black_demon", "skotizo", "yama");
		words(SoundEffectID.GORAK_DEATH, "gorak");
		words(SoundEffectID.GORILLA_DEATH, "gorilla");
		words(SoundEffectID.DARK_BEAST_DEATH, "dark_beast", "night_beast");
		words(SoundEffectID.BLOODVELD_DEATH, "bloodveld");
		words(SoundEffectID.LEECH_DEATH, "leech");
		words(SoundEffectID.VYREWATCH_VAMPIRE_DEATH, "vyre", "venator");
		words(SoundEffectID.VAMPIRE_DEATH, "vampyre_juv", "feral_vampyre");
		words(SoundEffectID.HALF_WEREWOLF_DEATH, "werewolf", "wolfman", "wolfwoman");
		words(SoundEffectID.WOLF_DEATH, "wolf");
		words(SoundEffectID.LOTR_TERRORDOG_DEATH, "terror_dog");
		words(SoundEffectID.JACKAL_DEATH, "jackal");
		words(SoundEffectID.DOG_DEATH, "dog", "hound", "cerberus");
		words(SoundEffectID.BASILISK_DEATH, "basilisk");
		words(SoundEffectID.CATABLEPON_DEATH, "catablepon");
		words(SoundEffectID.COCKATRICE_DEATH, "cockat");
		words(SoundEffectID.BANSHEE_DEATH, "banshee");
		words(SoundEffectID.SPECTRE_DEATH, "spectre");
		words(SoundEffectID.TROLL_DEATH, "troll");
		words(SoundEffectID.JELLY_DEATH, "jelly", "mokhaiotl", "dreadnoth");
		words(SoundEffectID.SLIME_DEATH, "slime", "tar_monster");
		words(SoundEffectID.GARGOYLE_DEATH, "gargoyle", "dusk", "dawn");
		words(SoundEffectID.GOLEM_DEATH, "golem", "stone_guardian", "colossus", "tekton", "guardian_of");
		words(SoundEffectID.ANIMATED_DEATH, "animated", "suit_of_armour", "magic_axe", "pickaxe");
		words(SoundEffectID.TUROTH_DEATH, "turoth");
		words(SoundEffectID.KURASK_DEATH, "kurask");
		words(SoundEffectID.DUST_DEVIL_DEATH, "devil");
		words(SoundEffectID.CAVE_CRAWLER_DEATH, "crawler");
		words(SoundEffectID.CAVE_BUG_DEATH, "cave_bug");
		words(SoundEffectID.HAND_DEATH, "hand_");
		words(SoundEffectID.WALL_BEAST_DEATH, "wall_beast");
		words(SoundEffectID.ROCKSLUG_DEATH, "rockslug");
		words(SoundEffectID.ROCK_LOBSTER_DEATH, "lobst");
		words(SoundEffectID.ROCK_CRAB_DEATH, "crab");
		words(SoundEffectID.SCORPION_DEATH, "scorpi");
		words(SoundEffectID.BIG_SPIDER_DEATH, "giant_spider", "huge_spider", "arax", "sarachnis", "venenatis", "spindel", "temple_spider");
		words(SoundEffectID.SMALL_SPIDER_DEATH, "spider", "nylocas", "spidine");
		words(SoundEffectID.LOCUST_DEATH, "locust");
		words(SoundEffectID.SCARABS_DEATH, "scarab", "kephri");
		words(SoundEffectID.INSECT_DEATH, "mosquito", "wasp", "ant_", "giant_ant", "mantis", "bug_swarm", "vespula", "gryph", "maggot");
		words(SoundEffectID.SNAIL_DEATH, "snail");
		words(SoundEffectID.POG_MUTATED_TORTOISE_DEATH, "tortoise");
		words(SoundEffectID.TOAD_DEATH, "frog", "toad");
		words(SoundEffectID.SNAKE_DEATH, "snake", "zulrah");
		words(SoundEffectID.VEILIED_KRAKEN_DEATH, "kraken", "tentacle", "leviathan");
		words(SoundEffectID.SHARK_DEATH, "shark", "orca", "dolphin", "narwhal", "ray_");
		words(SoundEffectID.RAG2_AQUANITE_DEATH, "aquanite");
		words(SoundEffectID.MUDSKIPPER_DEATH, "mudskipper");
		words(SoundEffectID.CROCODILE_DEATH, "crocodile", "muttadile", "zebak");
		words(SoundEffectID.PENGUIN_DEATH, "penguin");
		words(SoundEffectID.ICELORD_DEATH, "icelord");
		words(SoundEffectID.ICE_WARRIOR_DEATH, "ice_warrior", "ice_queen");
		words(SoundEffectID.AIR_ELEMENTAL_DEATH, "air_elemental");
		words(SoundEffectID.EARTH_ELEMENTAL_DEATH, "earth_elemental");
		words(SoundEffectID.FIRE_ELEMENTAL_DEATH, "fire_elemental");
		words(SoundEffectID.WATER_ELEMENTAL_DEATH, "elemental");
		words(SoundEffectID.LIZARDMAN_DEATH, "lizardman");
		words(SoundEffectID.LIZARD_DEATH, "lizard");
		words(SoundEffectID.BAT_DEATH, "bat_");
		words(SoundEffectID.DUCK_DEATH, "duck");
		words(SoundEffectID.CHOMPY_BIRD_DEATH, "chompy", "jubbly");
		words(SoundEffectID.CHICKEN_DEATH, "chicken", "rooster");
		words(SoundEffectID.PHEASANT_DEATH, "pheasant");
		words(SoundEffectID.SEAGULL_DEATH, "seagull", "tern", "albatross", "osprey", "sea_hawk", "frigate");
		words(SoundEffectID.VULTURE_DEATH, "vulture");
		words(SoundEffectID.TERRORBIRD_DEATH, "terrorbird");
		words(SoundEffectID.BIRD_DEATH, "bird");
		words(SoundEffectID.GIANT_DEATH, "giant_champion", "cyclops", "fire_giant", "ice_giant", "hill_giant", "moss_giant", "obor", "bryophyta", "branda", "eldric");
		words(SoundEffectID.MUGRE_DEATH, "mogre");
		words(SoundEffectID.ORC_DEATH, "ork");
		words(SoundEffectID.CALF_DEATH, "calf");
		words(SoundEffectID.COW_DEATH, "cow", "brutus", "buffalo");
		words(SoundEffectID.YAK_DEATH, "yak");
		words(SoundEffectID.MOLE_DEATH, "mole");
		words(SoundEffectID.RAT_DEATH, "rat_", "scurrius", "jerboa", "mouse");
		words(SoundEffectID.BEAR_DEATH, "bear", "artio", "callisto");
		words(SoundEffectID.GODWARS_UNICORN_DEATH, "unicorn");
		words(SoundEffectID.MINOTAUR_DEATH, "minotaur");
		words(SoundEffectID.MONKEY_DEATH, "monkey", "baboon", "ba_ba");
		words(SoundEffectID.PIG_DEATH, "boar", "sourhog", "porcupine");
		words(SoundEffectID.MAMMOTH_DEATH, "mammoth");
		words(SoundEffectID.PANTHER_DEATH, "jaguar", "manticore");
		words(SoundEffectID.CAT_DEATH, "cat_");
		words(SoundEffectID.RABBIT_DEATH, "rabbit", "bunny", "chinchompa");
		words(SoundEffectID.STAG_DEATH, "stag", "deer");
		words(SoundEffectID.RAM_DEATH, "ram_", "goat");
		words(SoundEffectID.FOX_DEATH, "fox");
		words(SoundEffectID.ADOLESCENT_ZYGOMITE_DEATH, "zygomite", "growthling");
		words(SoundEffectID.TANGLEWOOD_LARGE_DEATH, "ent_", "hespori", "tangle");
		words(SoundEffectID.HARPIEBUGSWARM_DEATH, "harpie", "swarm");
		words(SoundEffectID.SPINNER_DEATH, "spinner");
		words(SoundEffectID.TORCHER_DEATH, "torcher");
		words(SoundEffectID.SPLATTER_DEATH, "splatter");
		words(SoundEffectID.SHIFTER_DEATH, "shifter");
		words(SoundEffectID.RAVAGER_DEATH, "ravager");
		words(SoundEffectID.DEFILER_DEATH, "defiler");
		words(SoundEffectID.BRAWLER_DEATH, "brawler");
		words(SoundEffectID.JUNGLE_HORROR_DEATH, "horror");
		words(SoundEffectID.GNOME_DEATH, "gnome");
		words(SoundEffectID.DWARF_DEATH, "dwarf", "black_guard");
		words(SoundEffectID.ELF_DEATH, "elf_", "iorwerth");
		words(SoundEffectID.KILLERWATT_DEATH, "killerwatt");
		words(SoundEffectID.TZHAAR_HUR_DEATH, "tzhaar_hur");
		words(SoundEffectID.TZHAAR_MEJ_DEATH, "tzhaar_mej");
		words(SoundEffectID.TZHAAR_XIL_DEATH, "tzhaar_xil");

		BY_FAMILY.put("TzHaar", SoundEffectID.TZHAAR_KET_DEATH);
		BY_FAMILY.put("Demons", SoundEffectID.DEMON_DEATH);
		BY_FAMILY.put("Dragons", SoundEffectID.DRAGON_DEATH);
		BY_FAMILY.put("Spiders", SoundEffectID.SMALL_SPIDER_DEATH);
		BY_FAMILY.put("Vampyres", SoundEffectID.VAMPIRE_DEATH);
		BY_FAMILY.put("The undead", SoundEffectID.GHOST_DEATH);
		BY_FAMILY.put("Giants and ogres", SoundEffectID.GIANT_DEATH);
		BY_FAMILY.put("Shellbacks and insects", SoundEffectID.INSECT_DEATH);
		BY_FAMILY.put("Crystal and stone", SoundEffectID.GOLEM_DEATH);
		BY_FAMILY.put("Sea creatures", SoundEffectID.WATER_CREATURE_DEATH);
		BY_FAMILY.put("Winged creatures", SoundEffectID.BIRD_DEATH);
		BY_FAMILY.put("Barbarians", SoundEffectID.BARBARIAN_DEATH);
		BY_FAMILY.put("Beasts", SoundEffectID.BEAST_DEATH);
		BY_FAMILY.put("Bosses", SoundEffectID.DEMON_CHAMPION_DEATH);
		BY_FAMILY.put("Chambers of Xeric", SoundEffectID.DEMON_CHAMPION_DEATH);
		BY_FAMILY.put("Tombs of Amascut", SoundEffectID.DEMON_CHAMPION_DEATH);
		BY_FAMILY.put("The Fractured Archive", SoundEffectID.DEMON_CHAMPION_DEATH);
		BY_FAMILY.put("The Nightmare", SoundEffectID.GHOST_DEATH);
	}

	private DeathSounds()
	{
	}

	private static void words(int soundId, String... words)
	{
		for (String word : words)
		{
			BY_WORD.put(word, soundId);
		}
	}

	/**
	 * Species without a sound of their own are people, so they sound human.
	 */
	public static GameSound get(MonsterSpecies species)
	{
		String id = species.getId();
		String padded = "_" + id + "_";
		for (Map.Entry<String, Integer> entry : BY_WORD.entrySet())
		{
			if (padded.contains("_" + entry.getKey()))
			{
				return GameSound.forDeath(entry.getValue());
			}
		}
		return GameSound.forDeath(BY_FAMILY.getOrDefault(SpeciesRegistry.getFamily(id), SoundEffectID.HUMAN_DEATH));
	}
}
