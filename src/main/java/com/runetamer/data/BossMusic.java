package com.runetamer.data;

import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.DBTableID.Music.Row;

/**
 * The OSRS music track of each boss: the one of its own battle, or else the one that plays where it lives.
 */
public final class BossMusic
{
	private static final Map<String, Integer> TRACKS = new HashMap<>();

	static
	{
		track(Row.MUSIC_HESPORI, "hespori");
		track(Row.MUSIC_TROUBLED_WATERS, "kraken");
		track(Row.MUSIC_COIL, "zulrah");
		track(Row.MUSIC_ZOMBIEDRAGON, "vorkath");
		track(Row.MUSIC_GALVICBOSSFIGHT, "galvek");
		track(Row.MUSIC_BRUTUS_COW_BOSS, "brutus", "demonic_brutus");
		track(Row.MUSIC_CAVERN, "salarin_the_twisted");
		track(Row.MUSIC_WATERFALL, "moss_guardian");
		track(Row.MUSIC_DANGEROUS_WAY, "ahrim_the_blighted", "karil_the_tainted", "dharok_the_wretched", "guthan_the_infested",
			"torag_the_corrupted", "verac_the_defiled");
		track(Row.MUSIC_ATTACK3, "obor");
		track(Row.MUSIC_ROOTS_AND_FLUTES, "bryophyta");
		track(Row.MUSIC_BOXOFDELIGHTS, "the_mimic");
		track(Row.MUSIC_RAT_BOSS, "scurrius");
		track(Row.MUSIC_FOSSIL_OVERGROUND_1, "deranged_archaeologist");
		track(Row.MUSIC_PIRATES_OF_PENANCE, "penance_queen");
		track(Row.MUSIC_AMOXLIATL, "amoxliatl");
		track(Row.MUSIC_HUEYCOATL, "the_hueycoatl");
		track(Row.MUSIC_PERILOUS_MOONS, "blood_moon", "blue_moon", "eclipse_moon");
		track(Row.MUSIC_GARGOYLEBOSS, "dawn", "dusk");
		track(Row.MUSIC_THE_MAD_MOLE, "giant_mole");
		track(Row.MUSIC_GRYPHON_BOSS, "shellbane_gryphon");
		track(Row.MUSIC_MAD_ANGEL_BOSS, "mad_angel");
		track(Row.MUSIC_ATTACK5, "king_black_dragon");
		track(Row.MUSIC_DEVILS_MAY_CARE, "thermonuclear_smoke_devil");
		track(Row.MUSIC_XENOPHOBE, "dagannoth_prime", "dagannoth_rex", "dagannoth_supreme");
		track(Row.MUSIC_MAWSJAWSCLAWS, "cerberus");
		track(Row.MUSIC_SARACHNIS_LAIR, "sarachnis");
		track(Row.MUSIC_DARKLYALTARED, "skotizo");
		track(Row.MUSIC_INSECT_QUEEN, "kalphite_queen");
		track(Row.MUSIC_ZALCANO_COMBAT, "zalcano");
		track(Row.MUSIC_SIRE, "abyssal_sire");
		track(Row.MUSIC_IN_THE_PITS, "branda_the_fire_queen", "eldric_the_ice_king");
		track(Row.MUSIC_ALCHEMICAL_HYDRA, "alchemical_hydra");
		track(Row.MUSIC_GAUNTLET_MINIGAME, "crystalline_hunllef", "corrupted_hunllef");
		track(Row.MUSIC_MAGGOT_BOSS, "maggot_king");
		track(Row.MUSIC_MUSPAH_BOSS, "phantom_muspah");
		track(Row.MUSIC_DOOM_BOSS, "doom_of_mokhaiotl");
		track(Row.MUSIC_CORPOREALBEAST, "corporeal_beast");
		track(Row.MUSIC_NIGHTMARE_COMBAT, "the_nightmare", "phosani_s_nightmare");
		track(Row.MUSIC_ARAXXOR, "araxxor");
		track(Row.MUSIC_YAMA_COMBAT, "yama");
		track(Row.MUSIC_TZHAAR, "tztok_jad");
		track(Row.MUSIC_INFERNO, "tzkal_zuk");
		track(Row.MUSIC_FORTIS_COLOSSEUM, "sol_heredit");
		// The Wilderness
		track(Row.MUSIC_REGAL, "chaos_elemental");
		track(Row.MUSIC_WILD_SIDE, "chaos_fanatic");
		track(Row.MUSIC_WILDERNESS, "crazy_archaeologist");
		track(Row.MUSIC_SCORPIA_DANCES, "scorpia");
		track(Row.MUSIC_REVENANT_SLAYER_CAVE, "artio", "callisto", "spindel", "venenatis", "calvar_ion", "vet_ion");
		track(Row.MUSIC_WILDERNESS_CAVE, "revenant_maledictus");
		// The God Wars Dungeon
		track(Row.MUSIC_ARMADYL_ALLIANCE, "kree_arra");
		track(Row.MUSIC_STRENGTH_OF_SARADOMIN, "commander_zilyana");
		track(Row.MUSIC_BANDOS_BATTALION, "general_graardor");
		track(Row.MUSIC_ZAMORAK_ZOO, "k_ril_tsutsaroth");
		track(Row.MUSIC_THE_ANGELS_FURY, "nex");
		// The Forgotten Four
		track(Row.MUSIC_DT2_SUCELLUS, "duke_sucellus");
		track(Row.MUSIC_DT2_VARDORVIS, "vardorvis");
		track(Row.MUSIC_DT2_WHISPERER, "the_whisperer");
		track(Row.MUSIC_DT2_LEVIATHAN, "the_leviathan");
		// The Chambers of Xeric
		track(Row.MUSIC_UPPERDEPTHS, "ice_demon", "tekton", "vasa_nistirio");
		track(Row.MUSIC_LOWERDEPTHS, "muttadile", "vanguard", "vespula");
		track(Row.MUSIC_OLMBATTLE, "great_olm");
		// The Theatre of Blood
		track(Row.MUSIC_MAIDEN_COMBAT, "the_maiden_of_sugadinti");
		track(Row.MUSIC_PESTILENT_BLOAT_COMBAT, "pestilent_bloat");
		track(Row.MUSIC_NYLOCAS_COMBAT, "nylocas_vasilias");
		track(Row.MUSIC_SOTETSEG_COMBAT, "sotetseg");
		track(Row.MUSIC_XARPUS_COMBAT, "xarpus");
		track(Row.MUSIC_VERZIK_COMBAT, "verzik_vitur");
		// The Tombs of Amascut
		track(Row.MUSIC_TOA_BOSS_AKKHA, "akkha");
		track(Row.MUSIC_TOA_BOSS_BABA, "ba_ba");
		track(Row.MUSIC_TOA_BOSS_KEPHRI, "kephri");
		track(Row.MUSIC_TOA_BOSS_ZEBAK, "zebak");
		track(Row.MUSIC_TOA_BOSS_WARDENS, "elidinis_warden", "tumekens_warden");
		// The Fractured Archive
		track(Row.MUSIC_TFA_BOSS_ARCHIVE_GUARDIAN, "archive_guardian");
		track(Row.MUSIC_TFA_BOSS_EZEKIEL, "ezekiel");
		track(Row.MUSIC_TFA_BOSS_BORK, "bork", "the_smorks");
		track(Row.MUSIC_TFA_BOSS_DAGONHAI, "dagon_hai_elder");
		track(Row.MUSIC_TFA_BOSS_JELLY, "dreadnoth_the_jellied");
		track(Row.MUSIC_TFA_BOSS_MOIA, "moia");
		track(Row.MUSIC_TFA_BOSS_XARTH, "xarth");
		track(Row.MUSIC_TFA_BOSS_OCELLUS, "ocellus");
	}

	private BossMusic()
	{
	}

	private static void track(int musicRow, String... speciesIds)
	{
		for (String speciesId : speciesIds)
		{
			TRACKS.put(speciesId, musicRow);
		}
	}

	/**
	 * The row of the track in the music table of the game, or null for species that are no boss.
	 */
	public static Integer get(String speciesId)
	{
		return TRACKS.get(speciesId);
	}
}
