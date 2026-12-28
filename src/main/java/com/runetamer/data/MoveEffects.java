package com.runetamer.data;

import com.runetamer.model.GameSound;
import com.runetamer.model.Move;
import com.runetamer.model.MoveEffect;
import java.util.HashMap;
import java.util.Map;
import net.runelite.api.gameval.SoundEffectID;

/**
 * Which moves have an animation or sounds of their own, rather than those of their type.
 */
public final class MoveEffects
{
	private static final Map<String, MoveEffect> EFFECTS = new HashMap<>();
	/** The sounds of spells that look like others of their type: when they are cast, and when they hit. */
	private static final Map<String, int[]> SPELL_SOUNDS = new HashMap<>();

	static
	{
		// Physical moves
		set(MoveEffect.PUNCH, "lava_fist", "mental_jab", "ember_jab", "rude_awakening", "flurry_of_blows", "stone_slam", "brain_smash",
			"mind_over_matter", "opportunist", "gale_kick");
		boss(MoveEffect.PUNCH, "moss_guardian");
		set(MoveEffect.BITE, "aqua_fang", "lamprey_bite", "venom_fang", "savage_bite", "go_for_the_throat", "liquefy", "fang_barrage",
			"feeding_frenzy", "pack_assault");
		boss(MoveEffect.BITE, "muttadile", "blood_moon");
		set(MoveEffect.THRUST, "quick_attack", "piercing_thrust", "thorn_jab", "poison_sting", "tail_sting", "spine_shot", "peck", "fester");
		boss(MoveEffect.THRUST, "guthan_the_infested", "sol_heredit", "vespula", "scorpia");
		set(MoveEffect.VOLLEY, "ice_shard", "icicle_volley", "needle_spray", "rain_of_arrows", "crystal_arrow", "razor_feathers",
			"thorn_barrage", "feather_blade");
		boss(MoveEffect.VOLLEY, "karil_the_tainted", "dagannoth_supreme", "kalphite_queen");
		set(MoveEffect.HAMMER, "crush_slam", "granite_maul", "heavy_swing", "titans_swing", "obsidian_maul", "club_smash", "frost_club",
			"titanic_blow", "pommel_strike", "petrified_crush", "pulverise", "rock_smash", "shatter", "sunder_armour", "bone_crush");
		boss(MoveEffect.HAMMER, "tekton", "torag_the_corrupted", "obor", "dagannoth_rex", "archive_guardian");
		set(MoveEffect.GREATSWORD, "executioners_swing", "godswords_judgement", "final_stand", "mindblade", "crusaders_strike",
			"khopesh_sweep", "soul_reaver", "fractured_blade", "raiders_bane", "eclipse_strike", "ancient_retribution");
		boss(MoveEffect.GREATSWORD, "calvar_ion", "eclipse_moon", "nylocas_vasilias");
		set(MoveEffect.AXE, "blazing_axe", "cleave", "drunken_swing", "barbarian_assault", "desperate_strength", "timber_crash", "obsidian_rings");
		boss(MoveEffect.AXE, "dharok_the_wretched", "vardorvis");
		set(MoveEffect.LASH, "whip_lash", "infernal_whip", "tentacle_lash", "tail_whip", "tail_splash", "sweep_aside", "defilers_flail");
		boss(MoveEffect.LASH, "the_hueycoatl", "verac_the_defiled");
		set(MoveEffect.STOMP, "earthshaker", "giants_stomp", "tectonic_slam", "shamans_leap", "chaos_slam", "mind_crush", "rexs_rage");
		boss(MoveEffect.STOMP, "tztok_jad", "general_graardor", "bork", "k_ril_tsutsaroth", "dreadnoth_the_jellied");
		set(MoveEffect.CHARGE, "reckless_charge", "berserk_blow", "burning_rush", "bramble_charge", "gore", "run_down", "abyssal_onslaught");
		boss(MoveEffect.CHARGE, "brutus", "demonic_brutus", "the_smorks", "callisto");
		set(MoveEffect.DIVE, "talon_dive", "meteor_dive", "skyfall", "dive_bomb");
		boss(MoveEffect.DIVE, "shellbane_gryphon");
		set(MoveEffect.BATS, "swarm_of_bats");
		boss(MoveEffect.SWARM, "maggot_king", "doom_of_mokhaiotl", "bryophyta", "verzik_vitur");
		set(MoveEffect.TENTACLES, "undertow", "abyssal_dive", "riptide", "zombie_grasp");
		boss(MoveEffect.TENTACLES, "kraken");
		set(MoveEffect.SHIELD_BASH, "shield_bash", "shield_rush", "riposte");
		boss(MoveEffect.SHIELD_BASH, "vanguard", "vet_ion");
		set(MoveEffect.BURROW, "burrow");
		boss(MoveEffect.BURROW, "giant_mole");
		set(MoveEffect.ROCK_THROW, "stone_throw", "rock_toss", "boulder_hurl", "gravel_storm", "bone_throw");
		boss(MoveEffect.ROCK_THROW, "ba_ba", "the_leviathan", "penance_queen", "ice_demon");
		set(MoveEffect.ROCKFALL, "rock_slide", "cinder_flurry");
		boss(MoveEffect.ROCKFALL, "scurrius", "zalcano", "pestilent_bloat");

		// Magic moves
		set(MoveEffect.MISSILES, "arcane_missiles", "mayhem_missiles", "chaos_spark", "chaos_blast", "mind_spike");
		boss(MoveEffect.MISSILES, "chaos_elemental", "salarin_the_twisted", "moia", "corporeal_beast");
		set(MoveEffect.BEAM, "spirit_beam", "xerics_light", "prismatic_beam", "thought_lance", "essence_flare");
		boss(MoveEffect.BEAM, "ocellus", "tumekens_warden", "elidinis_warden", "mad_angel");
		set(MoveEffect.ICE, "ice_rush", "ice_burst", "ice_blitz", "ice_barrage", "deep_chill", "moonfall");
		boss(MoveEffect.ICE, "amoxliatl", "blue_moon", "eldric_the_ice_king");
		set(MoveEffect.CLOUD, "smoke_rush", "smoke_barrage", "toxic_blow", "barrow_blight", "spore_cloud", "blood_boil");
		boss(MoveEffect.CLOUD, "zulrah", "thermonuclear_smoke_devil", "abyssal_sire", "hespori");
		set(MoveEffect.FIRE_BREATH, "dragonfire", "hellfire", "scorched_armour");
		boss(MoveEffect.FIRE_BREATH, "king_black_dragon", "galvek", "vorkath");
		set(MoveEffect.ICE_BREATH, "icy_breath", "frost_wave");
		set(MoveEffect.TOXIC_BREATH, "noxious_breath");
		set(MoveEffect.ERUPTION, "volcanic_eruption", "detonate");
		boss(MoveEffect.ERUPTION, "tzkal_zuk");
		set(MoveEffect.METEOR, "jad_inferno", "meteor_fist");
		boss(MoveEffect.METEOR, "kephri", "sotetseg", "dawn");
		set(MoveEffect.RIFT, "wild_rift", "rift_collapse", "entropy", "cataclysm", "devourers_wrath", "unravel", "life_siphon");
		boss(MoveEffect.RIFT, "xarth", "vasa_nistirio", "skotizo");
		set(MoveEffect.GHOSTS, "haunt", "harvest_souls", "soul_drain", "soul_sacrifice", "wail_of_the_dead", "whispers_of_zaros");
		boss(MoveEffect.GHOSTS, "cerberus", "revenant_maledictus", "ahrim_the_blighted", "the_maiden_of_sugadinti");
		set(MoveEffect.SKY_BOLT, "thunderclap", "static_charge", "saradomin_strike", "gathering_storm", "divine_storm");
		boss(MoveEffect.SKY_BOLT, "commander_zilyana");
		set(MoveEffect.WAVE, "tidal_surge", "waterbirth_surge", "sanguine_burst");
		boss(MoveEffect.WAVE, "zebak");
		set(MoveEffect.GAZE, "stone_stare", "nightmare_feast", "feedback");
		boss(MoveEffect.GAZE, "duke_sucellus", "xarpus", "akkha");
		set(MoveEffect.ROOTS, "entangle", "leech_seed", "natures_wrath", "quicksand");
		boss(MoveEffect.ROOTS, "artio");
		boss(MoveEffect.WEB, "spindel", "venenatis", "sarachnis");
		set(MoveEffect.CRYSTALS, "crystal_splinters", "fossil_shard");
		boss(MoveEffect.CRYSTALS, "great_olm", "crystalline_hunllef", "phantom_muspah", "dagannoth_prime");
		set(MoveEffect.ACID, "acid_spit", "magma_spit", "ink_spray", "mud_blast", "virulence");
		boss(MoveEffect.ACID, "araxxor", "alchemical_hydra");
		set(MoveEffect.SCREAM, "piercing_shriek");
		boss(MoveEffect.SCREAM, "the_whisperer", "chaos_fanatic");
		set(MoveEffect.PAGES, "forbidden_page");
		boss(MoveEffect.PAGES, "crazy_archaeologist", "deranged_archaeologist", "ezekiel");
		set(MoveEffect.SPECTRAL_CLAWS, "claws_of_guthix", "claws_of_the_dream");
		boss(MoveEffect.SPECTRAL_CLAWS, "the_nightmare", "phosani_s_nightmare");
		set(MoveEffect.FIRE_PILLAR, "flames_of_zamorak");
		boss(MoveEffect.FIRE_PILLAR, "branda_the_fire_queen", "yama");
		set(MoveEffect.BELL, "death_knell");

		// Moves that don't deal damage
		set(MoveEffect.HEAL, "second_wind", "regrowth", "transfusion", "moonlight", "reassemble", "troll_blood", "roost", "song_of_seren",
			"healing_pool");
		set(MoveEffect.CLEANSE, "soothing_rain", "shed_skin");
		set(MoveEffect.ARMOUR, "stone_skin", "barkskin", "ice_armour", "shell_up", "bulwark", "crystal_lattice", "sword_oath");
		set(MoveEffect.PRAYER, "overhead_prayer");
		set(MoveEffect.ROAR, "war_cry", "dragon_roar", "feral_roar", "howl", "rallying_cry", "mocking_jeer", "psychic_scream");
		set(MoveEffect.SLEEP, "confuse_hex", "husk_dream", "mesmerise");
		set(MoveEffect.CURSE, "blood_curse", "enfeeble", "vulnerability", "mark_of_darkness", "unnerve", "grave_chill", "overwhelm", "mind_fog");
		set(MoveEffect.FOCUS, "deadeye", "foresight", "clarity", "calm_mind", "eagle_stance");
		set(MoveEffect.EMPOWER, "frenzy", "blood_rage", "kindle", "molten_core", "overload", "battle_trance", "abyssal_might", "blood_spectacle");
		set(MoveEffect.SHARPEN, "sharpen");
		set(MoveEffect.RITUAL, "bone_ritual", "sanguine_ritual", "dark_bargain", "demonic_pact", "path_of_het", "war_council", "charge");
		set(MoveEffect.GALE, "tailwind", "swift_wind", "clear_skies", "feather_dance");
		set(MoveEffect.IGNITE, "ignite");
		set(MoveEffect.SNARE, "silk_snare", "crystal_cage");
		set(MoveEffect.FIRE_FIELD, "burning_ground");
		set(MoveEffect.SPIKE_FIELD, "caltrops");
		set(MoveEffect.DOME, "arcane_ward", "sanctuary");
		set(MoveEffect.BANNER, "battle_banner");
		set(MoveEffect.MIST, "heat_haze", "shadow_veil", "toxic_spores");
		set(MoveEffect.VINE_FIELD, "grasping_vines", "parasitic_seeds");
		set(MoveEffect.ICE_FIELD, "thin_ice");
		set(MoveEffect.GRAVES, "cursed_ground");

		// The spells of the spellbooks sound like themselves
		spell("wind_strike", SoundEffectID.WINDSTRIKE_CAST_AND_FIRE, SoundEffectID.WINDSTRIKE_HIT);
		spell("wind_bolt", SoundEffectID.WINDBOLT_CAST_AND_FIRE, SoundEffectID.WINDBOLT_HIT);
		spell("wind_blast", SoundEffectID.WINDBLAST_CAST_AND_FIRE, SoundEffectID.WINDBLAST_HIT);
		spell("wind_surge", SoundEffectID.WINDSURGE_CAST_AND_FIRE, SoundEffectID.WINDSURGE_HIT);
		spell("water_strike", SoundEffectID.WATERSTRIKE_CAST_AND_FIRE, SoundEffectID.WATERSTRIKE_HIT);
		spell("water_bolt", SoundEffectID.WATERBOLT_CAST_AND_FIRE, SoundEffectID.WATERBOLT_HIT);
		spell("water_blast", SoundEffectID.WATERBLAST_CAST_AND_FIRE, SoundEffectID.WATERBLAST_HIT);
		spell("water_surge", SoundEffectID.WATERSURGE_CAST_AND_FIRE, SoundEffectID.WATERSURGE_HIT);
		spell("earth_strike", SoundEffectID.EARTHSTRIKE_CAST_AND_FIRE, SoundEffectID.EARTHSTRIKE_HIT);
		spell("earth_bolt", SoundEffectID.EARTHBOLT_CAST_AND_FIRE, SoundEffectID.EARTHBOLT_HIT);
		spell("earth_blast", SoundEffectID.EARTHBLAST_CAST_AND_FIRE, SoundEffectID.EARTHBLAST_HIT);
		spell("earth_surge", SoundEffectID.EARTHSURGE_CAST_AND_FIRE, SoundEffectID.EARTHSURGE_HIT);
		spell("fire_strike", SoundEffectID.FIRESTRIKE_CAST_AND_FIRE, SoundEffectID.FIRESTRIKE_HIT);
		spell("fire_bolt", SoundEffectID.FIREBOLT_CAST_AND_FIRE, SoundEffectID.FIREBOLT_HIT);
		spell("fire_blast", SoundEffectID.FIREBLAST_CAST_AND_FIRE, SoundEffectID.FIREBLAST_HIT);
		spell("fire_surge", SoundEffectID.FIRESURGE_CAST_AND_FIRE, SoundEffectID.FIRESURGE_HIT);
		spell("ice_rush", SoundEffectID.ICE_CAST, SoundEffectID.ICE_RUSH_IMPACT);
		spell("ice_burst", SoundEffectID.ICE_CAST, SoundEffectID.ICE_BURST_IMPACT);
		spell("ice_blitz", SoundEffectID.ICE_CAST, SoundEffectID.ICE_BLITZ_IMPACT);
		spell("smoke_rush", SoundEffectID.SMOKE_CAST, SoundEffectID.SMOKE_RUSH_IMPACT);
		spell("shadow_rush", SoundEffectID.SHADOW_CAST, SoundEffectID.SHADOW_RUSH_IMPACT);
		spell("shadow_barrage", SoundEffectID.SHADOW_CAST, SoundEffectID.SHADOW_BARRAGE_IMPACT);
		spell("blood_rush", SoundEffectID.BLOOD_CAST, SoundEffectID.BLOOD_RUSH_IMPACT);
		spell("blood_burst", SoundEffectID.BLOOD_CAST, SoundEffectID.BLOOD_BURST_IMPACT);
		spell("blood_barrage", SoundEffectID.BLOOD_CAST, SoundEffectID.BLOOD_BARRAGE_IMPACT);
		spell("crumble_undead", SoundEffectID.CRUMBLE_CAST_AND_FIRE, SoundEffectID.CRUMBLE_HIT);
		spell("boss_nex", SoundEffectID.BLOOD_SACRIFICE, SoundEffectID.BLOOD_BARRAGE_IMPACT);
		spell("boss_kree_arra", SoundEffectID.GODWARS_ARMADYL_MAGIC_WHIRLWIND, SoundEffectID.WINDSURGE_HIT);
	}

	private MoveEffects()
	{
	}

	private static void set(MoveEffect effect, String... moveIds)
	{
		for (String id : moveIds)
		{
			EFFECTS.put(id, effect);
		}
	}

	private static void boss(MoveEffect effect, String... speciesIds)
	{
		for (String id : speciesIds)
		{
			EFFECTS.put(MoveRegistry.getBossMoveId(id), effect);
		}
	}

	private static void spell(String moveId, int castSound, int hitSound)
	{
		SPELL_SOUNDS.put(moveId, new int[]{castSound, hitSound});
	}

	/**
	 * The animation of a move, or null if it uses the one of its type.
	 */
	public static MoveEffect get(Move move)
	{
		return EFFECTS.get(move.getId());
	}

	/**
	 * The sound of a monster that starts to use a move.
	 */
	public static GameSound getStartSound(Move move)
	{
		int[] spell = SPELL_SOUNDS.get(move.getId());
		MoveEffect effect = get(move);
		return spell != null ? GameSound.forMove(move, spell[0])
			: effect != null ? GameSound.forMove(move, effect.getStartSound())
			: GameSound.forMove(move);
	}

	/**
	 * The sound of a move that hits.
	 */
	public static GameSound getHitSound(Move move, double effectiveness)
	{
		int[] spell = SPELL_SOUNDS.get(move.getId());
		MoveEffect effect = get(move);
		return spell != null ? GameSound.forHit(move, effectiveness, spell[1])
			: effect != null ? GameSound.forHit(move, effectiveness, effect.getHitSound())
			: GameSound.forHit(move, effectiveness);
	}
}
