package com.runetamer.data;

import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class SpeciesRegistry
{
	private static final Map<String, MonsterSpecies> SPECIES = new LinkedHashMap<>();
	/** Moves by the level they are learned at, for every species. */
	private static final Map<String, Map<Integer, String>> MOVESETS = loadMovesets();
	/** The family of a species, for those that belong to one. */
	private static final Map<String, String> FAMILIES = new HashMap<>();
	/** The abilities of each family. A family with a single one is a group of bosses that has no others. */
	private static final Map<String, List<PassiveAbility>> FAMILY_ABILITIES = loadFamilies();

	/**
	 * Species whose OSRS counterpart requires a Slayer level to harm.
	 */
	private static final Set<String> SLAYER_SPECIES = new HashSet<>(Arrays.asList(
		"banshee", "bloodveld", "gargoyle", "kraken", "mogre", "pyrefiend", "zygomite"
	));

	static
	{
		// Starters (Lv 5 choices: Fire / Water / Nature)
		reg(new MonsterSpecies("imp", 1, "Imp", RuneType.AIR, RuneType.CHAOS,
			45, 55, 45, 65, 50, 75, 190,
			MOVESETS.get("imp"),
			abilities("imp", PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			true, false, false, Collections.singletonList("imp"), 30, 65,
			"A mischievous starter creature woven from Air and Chaos runes."));

		reg(new MonsterSpecies("giant_frog", 2, "Giant Frog", RuneType.WATER, null,
			55, 50, 50, 60, 55, 55, 190,
			MOVESETS.get("giant_frog"),
			abilities("giant_frog", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			true, false, false, Collections.singletonList("giant frog"), 30, 65,
			"A sturdy Lumbridge swamp starter with reliable Water magic."));

		reg(new MonsterSpecies("giant_spider", 3, "Giant Spider", RuneType.NATURE, null,
			50, 60, 50, 45, 50, 65, 190,
			MOVESETS.get("giant_spider"),
			abilities("giant_spider", PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MELEE),
			true, false, false, Arrays.asList("giant spider", "spider"), 30, 65,
			"A quick Nature-type starter capable of poisoning foes early."));

		// Normal
		reg(new MonsterSpecies("goblin", 4, "Goblin", RuneType.NORMAL, null,
			45, 50, 42, 40, 40, 55, 220,
			MOVESETS.get("goblin"),
			abilities("goblin", PassiveAbility.PROTECT_MELEE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("goblin"), 20, 50,
			"A common Lumbridge nuisance that loves shiny coins."));

		reg(new MonsterSpecies("cow", 5, "Cow", RuneType.NORMAL, null,
			65, 48, 55, 40, 48, 40, 220,
			MOVESETS.get("cow"),
			abilities("cow", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Arrays.asList("cow", "cow calf"), 15, 40,
			"Sturdy farmyard tank with high HP for an early catch."));

		reg(new MonsterSpecies("guard", 6, "Guard", RuneType.NORMAL, null,
			68, 72, 68, 45, 55, 58, 150,
			MOVESETS.get("guard"),
			abilities("guard", PassiveAbility.PROTECT_MELEE, PassiveAbility.SMITE),
			false, false, false, Arrays.asList("guard", "varrock guard", "falador guard", "al kharid warrior"), 45, 95,
			"Disciplined city sentinel with balanced physical stats."));

		reg(new MonsterSpecies("barbarian", 7, "Barbarian", RuneType.NORMAL, null,
			75, 85, 65, 45, 50, 70, 130,
			MOVESETS.get("barbarian"),
			abilities("barbarian", PassiveAbility.VENGEANCE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Arrays.asList("barbarian", "gunthor the brave"), 60, 120,
			"Fierce warrior of Barbarian Village hitting hard up close."));

		reg(new MonsterSpecies("hill_giant", 8, "Hill Giant", RuneType.NORMAL, RuneType.EARTH,
			90, 92, 78, 45, 55, 45, 110,
			MOVESETS.get("hill_giant"),
			abilities("hill_giant", PassiveAbility.PROTECT_MELEE, PassiveAbility.DRAGONHIDE),
			false, false, false, Collections.singletonList("hill giant"), 75, 150,
			"Towering club-wielder whose looks depend on where it lives."));

		// Air
		reg(new MonsterSpecies("terrorbird", 9, "Terrorbird", RuneType.AIR, null,
			62, 68, 52, 48, 50, 92, 160,
			MOVESETS.get("terrorbird"),
			abilities("terrorbird", PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("terrorbird"), 40, 85,
			"Blazing-fast flightless bird prized by Gnome couriers."));

		reg(new MonsterSpecies("bat", 10, "Bat", RuneType.AIR, RuneType.DEATH,
			50, 58, 45, 58, 52, 85, 180,
			MOVESETS.get("bat"),
			abilities("bat", PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Arrays.asList("bat", "giant bat"), 35, 75,
			"Nocturnal cave dweller that darts between attacks."));

		reg(new MonsterSpecies("aviancie", 11, "Aviansie", RuneType.AIR, null,
			78, 84, 72, 78, 72, 95, 95,
			MOVESETS.get("aviancie"),
			abilities("aviancie", PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("aviansie"), 110, 210,
			"Ancient Armadylean warrior ruling the high skies."));

		// Water
		reg(new MonsterSpecies("lobster", 12, "Lobster", RuneType.WATER, null,
			60, 58, 78, 45, 62, 48, 175,
			MOVESETS.get("lobster"),
			abilities("lobster", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Collections.singletonList("lobster"), 40, 80,
			"Armored crustacean from Karamja with solid Defence."));

		reg(new MonsterSpecies("mogre", 13, "Mogre", RuneType.WATER, RuneType.EARTH,
			80, 75, 72, 68, 70, 55, 120,
			MOVESETS.get("mogre"),
			abilities("mogre", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Collections.singletonList("mogre"), 70, 140,
			"Amphibious brute packing surprising Water and Earth force."));

		reg(new MonsterSpecies("ice_warrior", 14, "Ice Warrior", RuneType.WATER, RuneType.NORMAL,
			88, 88, 85, 75, 80, 72, 90,
			MOVESETS.get("ice_warrior"),
			abilities("ice_warrior", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Collections.singletonList("ice warrior"), 100, 190,
			"Frozen knight of the Ice Dungeon wielding chilling strikes."));

		// Earth
		reg(new MonsterSpecies("rock_crab", 15, "Rock Crab", RuneType.EARTH, null,
			75, 55, 88, 45, 60, 40, 175,
			MOVESETS.get("rock_crab"),
			abilities("rock_crab", PassiveAbility.PROTECT_MELEE, PassiveAbility.DRAGONHIDE),
			false, false, false, Arrays.asList("rock crab", "sand crab", "ammonite crab"), 45, 90,
			"Classic training partner with ironclad Defence."));

		reg(new MonsterSpecies("moss_giant", 16, "Moss Giant", RuneType.EARTH, RuneType.NATURE,
			98, 88, 80, 62, 70, 48, 95,
			MOVESETS.get("moss_giant"),
			abilities("moss_giant", PassiveAbility.DRAGONHIDE, PassiveAbility.VENOMOUS),
			false, false, false, Collections.singletonList("moss giant"), 90, 180,
			"Ancient forest giant harnessing both Earth and Nature runes."));

		reg(new MonsterSpecies("gargoyle", 17, "Gargoyle", RuneType.EARTH, RuneType.AIR,
			85, 94, 96, 65, 75, 72, 80,
			MOVESETS.get("gargoyle"),
			abilities("gargoyle", PassiveAbility.PROTECT_MELEE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("gargoyle"), 120, 240,
			"Winged Slayer Tower stone sentinel with immense Defence."));

		reg(new MonsterSpecies("tzhaar_ket", 18, "TzHaar-Ket", RuneType.EARTH, RuneType.FIRE,
			102, 104, 98, 72, 70, 58, 65,
			MOVESETS.get("tzhaar_ket"),
			abilities("tzhaar_ket", PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("tzhaar-ket"), 150, 300,
			"Obsidian guardian forged in the heart of TzHaar City."));

		// Fire
		reg(new MonsterSpecies("pyrefiend", 19, "Pyrefiend", RuneType.FIRE, null,
			68, 74, 58, 86, 68, 82, 120,
			MOVESETS.get("pyrefiend"),
			abilities("pyrefiend", PassiveAbility.DRAGONHIDE, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("pyrefiend"), 75, 145,
			"Volatile flame elemental radiating intense Magic heat."));

		reg(new MonsterSpecies("fire_giant", 20, "Fire Giant", RuneType.FIRE, RuneType.NORMAL,
			96, 98, 78, 80, 72, 62, 85,
			MOVESETS.get("fire_giant"),
			abilities("fire_giant", PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("fire giant"), 110, 220,
			"Blazing colossus of the Brimhaven Dungeon."));

		reg(new MonsterSpecies("hellhound", 21, "Hellhound", RuneType.FIRE, RuneType.CHAOS,
			80, 92, 66, 70, 68, 96, 95,
			MOVESETS.get("hellhound"),
			abilities("hellhound", PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("hellhound"), 95, 185,
			"Relentless fiery hound known for ferocious speed."));

		// Nature
		reg(new MonsterSpecies("zygomite", 22, "Zygomite", RuneType.NATURE, null,
			76, 72, 68, 82, 74, 70, 120,
			MOVESETS.get("zygomite"),
			abilities("zygomite", PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Arrays.asList("zygomite", "mutated zygomite"), 70, 140,
			"Fungal creature spreading potent Nature spores."));

		reg(new MonsterSpecies("hespori", 23, "Hespori", RuneType.NATURE, RuneType.EARTH,
			105, 86, 90, 94, 88, 56, 65,
			MOVESETS.get("hespori"),
			abilities("hespori", PassiveAbility.VENOMOUS, PassiveAbility.DRAGONHIDE),
			false, false, false, Collections.singletonList("hespori"), 160, 320,
			"Demiboss plant of the Farming Guild armed with deadly venom."));

		// Mind
		reg(new MonsterSpecies("dark_wizard", 24, "Dark Wizard", RuneType.MIND, null,
			58, 45, 50, 82, 70, 68, 150,
			MOVESETS.get("dark_wizard"),
			abilities("dark_wizard", PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("dark wizard"), 50, 100,
			"Robe-clad mage haunting the southern entrance of Varrock."));

		reg(new MonsterSpecies("chaos_druid", 25, "Chaos Druid", RuneType.MIND, RuneType.NATURE,
			70, 58, 62, 86, 80, 74, 120,
			MOVESETS.get("chaos_druid"),
			abilities("chaos_druid", PassiveAbility.SMITE, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Collections.singletonList("chaos druid"), 80, 150,
			"Zamorakian herbalist channeling Mind and Nature energy."));

		reg(new MonsterSpecies("banshee", 26, "Banshee", RuneType.MIND, RuneType.DEATH,
			78, 62, 68, 96, 92, 88, 85,
			MOVESETS.get("banshee"),
			abilities("banshee", PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Arrays.asList("banshee", "twisted banshee"), 105, 210,
			"Shriek-wielding spirit whose wail pierces the mind."));

		// Chaos
		reg(new MonsterSpecies("lesser_demon", 27, "Lesser Demon", RuneType.CHAOS, RuneType.FIRE,
			78, 82, 66, 76, 66, 72, 110,
			MOVESETS.get("lesser_demon"),
			abilities("lesser_demon", PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("lesser demon"), 85, 170,
			"Fierce Karamja volcano demon channeling Chaos energy."));

		reg(new MonsterSpecies("greater_demon", 28, "Greater Demon", RuneType.CHAOS, RuneType.FIRE,
			96, 102, 78, 92, 74, 80, 70,
			MOVESETS.get("greater_demon"),
			abilities("greater_demon", PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("greater demon"), 140, 280,
			"Towering demon wreathed in wild Chaos flames."));

		// Death
		reg(new MonsterSpecies("skeleton", 29, "Skeleton", RuneType.DEATH, null,
			55, 62, 58, 50, 50, 62, 180,
			MOVESETS.get("skeleton"),
			abilities("skeleton", PassiveAbility.PROTECT_MELEE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("skeleton"), 35, 70,
			"Reanimated bones immune to Normal-type blows."));

		reg(new MonsterSpecies("zombie", 30, "Zombie", RuneType.DEATH, null,
			72, 68, 65, 45, 58, 42, 180,
			MOVESETS.get("zombie"),
			abilities("zombie", PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MELEE),
			false, false, false, Collections.singletonList("zombie"), 35, 75,
			"Relentless undead shambler with solid staying power."));

		reg(new MonsterSpecies("ankou", 31, "Ankou", RuneType.DEATH, RuneType.MIND,
			88, 86, 76, 94, 84, 88, 80,
			MOVESETS.get("ankou"),
			abilities("ankou", PassiveAbility.SMITE, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Collections.singletonList("ankou"), 120, 230,
			"Skeletal specter of the Stronghold of Security."));

		// Blood
		reg(new MonsterSpecies("werewolf", 32, "Werewolf", RuneType.BLOOD, RuneType.NORMAL,
			78, 88, 66, 52, 62, 86, 120,
			MOVESETS.get("werewolf"),
			abilities("werewolf", PassiveAbility.VENOMOUS, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("werewolf"), 75, 145,
			"Savage Canifis lycanthrope thriving on Blood strikes."));

		reg(new MonsterSpecies("bloodveld", 33, "Bloodveld", RuneType.BLOOD, null,
			96, 82, 70, 86, 76, 78, 95,
			MOVESETS.get("bloodveld"),
			abilities("bloodveld", PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, false, false, Arrays.asList("bloodveld", "mutated bloodveld"), 100, 195,
			"Ravenous Slayer Tower beast with massive HP."));

		reg(new MonsterSpecies("vyrewatch", 34, "Vyrewatch", RuneType.BLOOD, RuneType.DEATH,
			92, 94, 80, 98, 88, 94, 70,
			MOVESETS.get("vyrewatch"),
			abilities("vyrewatch", PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Arrays.asList("vyrewatch", "vyrewatch sentinel"), 150, 290,
			"Aristocratic vampire of Morytania mastering Blood magic."));

		// High-tier / Roaming / Legendaries
		reg(new MonsterSpecies("black_dragon", 35, "Black Dragon", RuneType.AIR, RuneType.FIRE,
			110, 108, 98, 102, 92, 86, 45,
			MOVESETS.get("black_dragon"),
			abilities("black_dragon", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, true, true, Arrays.asList("black dragon", "king black dragon"), 250, 500,
			"Rare roaming apex dragon wreathed in dark flames."));

		reg(new MonsterSpecies("chaos_elemental", 36, "Chaos Elemental", RuneType.CHAOS, RuneType.MIND,
			105, 92, 88, 118, 105, 104, 35,
			MOVESETS.get("chaos_elemental"),
			abilities("chaos_elemental", PassiveAbility.SMITE, PassiveAbility.PROTECT_MAGIC),
			false, true, true, Collections.singletonList("chaos elemental"), 300, 600,
			"Roaming Wilderness anomaly distorting stats and reality."));

		reg(new MonsterSpecies("kraken", 37, "Kraken", RuneType.WATER, RuneType.DEATH,
			118, 88, 98, 116, 112, 65, 35,
			MOVESETS.get("kraken"),
			abilities("kraken", PassiveAbility.OVERWHELMING_PRESENCE, PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, true, true, Collections.singletonList("kraken"), 320, 640,
			"Abyssal sea horror surfacing only to the boldest tamers."));

		reg(new MonsterSpecies("zulrah", 38, "Zulrah", RuneType.NATURE, RuneType.FIRE,
			115, 95, 95, 125, 108, 110, 25,
			MOVESETS.get("zulrah"),
			abilities("zulrah", PassiveAbility.OVERWHELMING_PRESENCE, PassiveAbility.VENOMOUS, PassiveAbility.DRAGONHIDE),
			false, true, false, Collections.singletonList("zulrah"), 400, 800,
			"Serpent of the poisoned swamp, worshipped by the people of Zul-Andra."));

		reg(new MonsterSpecies("vorkath", 39, "Vorkath", RuneType.WATER, RuneType.DEATH,
			126, 115, 108, 120, 105, 82, 25,
			MOVESETS.get("vorkath"),
			abilities("vorkath", PassiveAbility.OVERWHELMING_PRESENCE, PassiveAbility.DRAGONHIDE, PassiveAbility.VENOMOUS),
			false, true, false, Collections.singletonList("vorkath"), 450, 850,
			"Undead dragon of Ungael, raised to guard the island."));

		reg(new MonsterSpecies("tztok_jad", 40, "TzTok-Jad", RuneType.FIRE, RuneType.EARTH,
			130, 124, 112, 124, 100, 80, 20,
			MOVESETS.get("tztok_jad"),
			abilities("tztok_jad", PassiveAbility.OVERWHELMING_PRESENCE, PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, true, false, Collections.singletonList("tztok-jad"), 500, 1000,
			"Lord of the Fight Caves. Commands unmatched Fire & Earth power."));

		reg(new MonsterSpecies("rune_dragon", 41, "Rune Dragon", RuneType.AIR, RuneType.NORMAL,
			112, 110, 114, 102, 94, 78, 45,
			MOVESETS.get("rune_dragon"),
			abilities("rune_dragon", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Collections.singletonList("rune dragon"), 260, 520,
			"Runite-scaled dragon of Lithkren crackling with electricity."));

		// Final bosses of the raids
		reg(new MonsterSpecies("great_olm", 42, "Great Olm", RuneType.EARTH, RuneType.FIRE,
			140, 112, 116, 126, 112, 70, 15,
			MOVESETS.get("great_olm"),
			abilities("great_olm", PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, true, false, Collections.singletonList("great olm"), 600, 1200,
			"Ancient guardian slumbering beneath the Chambers of Xeric."));

		reg(new MonsterSpecies("verzik_vitur", 43, "Verzik Vitur", RuneType.BLOOD, RuneType.DEATH,
			132, 118, 104, 130, 112, 96, 15,
			MOVESETS.get("verzik_vitur"),
			abilities("verzik_vitur", PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			false, true, false, Collections.singletonList("verzik vitur"), 600, 1200,
			"Vampyre matriarch presiding over the Theatre of Blood."));

		reg(new MonsterSpecies("tumekens_warden", 44, "Tumeken's Warden", RuneType.MIND, RuneType.FIRE,
			136, 120, 118, 124, 110, 74, 15,
			MOVESETS.get("tumekens_warden"),
			abilities("tumekens_warden", PassiveAbility.PROTECT_MELEE, PassiveAbility.PROTECT_MAGIC),
			false, true, false, Collections.singletonList("tumeken's warden"), 600, 1200,
			"Colossal sentinel corrupted within the Tombs of Amascut."));

		reg(new MonsterSpecies("ocellus", 45, "Ocellus", RuneType.CHAOS, RuneType.NATURE,
			138, 122, 112, 132, 114, 92, 12,
			MOVESETS.get("ocellus"),
			abilities("ocellus", PassiveAbility.PROTECT_MAGIC, PassiveAbility.VENGEANCE),
			false, true, false, Collections.singletonList("ocellus"), 650, 1300,
			"Fallen Guardian of Guthix seeking godhood in the Fractured Archive."));
	}

	/**
	 * Typical OSRS combat levels, used when the level of the defeated NPC is not known.
	 */
	private static final Map<String, Integer> COMBAT_LEVELS = new HashMap<>();

	private static final Set<String> RAID_BOSSES = new HashSet<>(Arrays.asList(
		"great_olm", "verzik_vitur", "tumekens_warden", "ocellus"
	));

	private static final Set<String> BOSSES = new HashSet<>(Arrays.asList(
		"hespori", "chaos_elemental", "kraken", "zulrah", "vorkath", "tztok_jad"
	));

	/**
	 * Wiki page titles of species whose page is not simply their name.
	 */
	private static final Map<String, String> WIKI_TITLES = new HashMap<>();

	/**
	 * Lower case OSRS NPC names and the species they belong to.
	 */
	private static final Map<String, MonsterSpecies> SPECIES_BY_NPC_NAME = new HashMap<>();

	private static final Map<RuneType, List<PassiveAbility>> TYPE_ABILITIES = new EnumMap<>(RuneType.class);

	/** The average base stats of all species. */
	private static final Map<StatType, Double> AVERAGE_STATS = new EnumMap<>(StatType.class);

	static
	{
		combat("imp", 2, "giant_frog", 13, "giant_spider", 2, "goblin", 2, "cow", 2, "guard", 21,
			"barbarian", 10, "hill_giant", 28, "terrorbird", 28, "bat", 6, "aviancie", 92, "lobster", 32,
			"mogre", 60, "ice_warrior", 57, "rock_crab", 13, "moss_giant", 42, "gargoyle", 111,
			"tzhaar_ket", 149, "pyrefiend", 43, "fire_giant", 86, "hellhound", 122, "zygomite", 74,
			"hespori", 284, "dark_wizard", 20, "chaos_druid", 13, "banshee", 23, "lesser_demon", 82,
			"greater_demon", 92, "skeleton", 22, "zombie", 24, "ankou", 75, "werewolf", 88,
			"bloodveld", 76, "vyrewatch", 120, "black_dragon", 227, "chaos_elemental", 305, "kraken", 291,
			"zulrah", 725, "vorkath", 732, "tztok_jad", 702, "rune_dragon", 380);

		BOSSES.addAll(RAID_BOSSES);

		type(RuneType.NORMAL, PassiveAbility.PROTECT_MELEE, PassiveAbility.VENGEANCE, PassiveAbility.KEEN_EYE, PassiveAbility.BRUTE_FORCE, PassiveAbility.STEADFAST);
		type(RuneType.AIR, PassiveAbility.SMITE, PassiveAbility.PROTECT_MAGIC, PassiveAbility.FLEET_FOOTED, PassiveAbility.EVASIVE);
		type(RuneType.WATER, PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC, PassiveAbility.CHILLING_TOUCH, PassiveAbility.REGENERATION);
		type(RuneType.EARTH, PassiveAbility.PROTECT_MELEE, PassiveAbility.DRAGONHIDE, PassiveAbility.SPIKED_HIDE, PassiveAbility.BRUTE_FORCE);
		type(RuneType.FIRE, PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE, PassiveAbility.BURNING_BODY, PassiveAbility.ELEMENTAL_SURGE);
		type(RuneType.NATURE, PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MELEE, PassiveAbility.REGENERATION, PassiveAbility.SPIKED_HIDE);
		type(RuneType.MIND, PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE, PassiveAbility.ARCANE_FOCUS, PassiveAbility.IRON_WILL);
		type(RuneType.CHAOS, PassiveAbility.VENGEANCE, PassiveAbility.SMITE, PassiveAbility.ELEMENTAL_SURGE, PassiveAbility.INTIMIDATING);
		type(RuneType.DEATH, PassiveAbility.VENGEANCE, PassiveAbility.PROTECT_MAGIC, PassiveAbility.ARCANE_FOCUS, PassiveAbility.INTIMIDATING);
		type(RuneType.BLOOD, PassiveAbility.SMITE, PassiveAbility.VENGEANCE, PassiveAbility.ELEMENTAL_SURGE, PassiveAbility.BRUTE_FORCE);

		for (MonsterSpecies species : SPECIES.values())
		{
			for (String npcName : species.getOsrsNpcNames())
			{
				SPECIES_BY_NPC_NAME.put(npcName, species);
			}
		}
		loadMonsterTable();
		for (StatType stat : StatType.values())
		{
			AVERAGE_STATS.put(stat, SPECIES.values().stream().mapToInt(species -> species.getBaseStat(stat)).average().orElse(1));
		}
	}

	private static void type(RuneType type, PassiveAbility... abilities)
	{
		TYPE_ABILITIES.put(type, Arrays.asList(abilities));
	}

	/**
	 * The abilities of a species: those of its family first, then the given ones.
	 */
	private static List<PassiveAbility> abilities(String speciesId, PassiveAbility... others)
	{
		List<PassiveAbility> family = FAMILY_ABILITIES.getOrDefault(FAMILIES.get(speciesId), Collections.emptyList());
		if (family.size() == 1)
		{
			return family;
		}
		Set<PassiveAbility> abilities = new LinkedHashSet<>(family);
		abilities.addAll(Arrays.asList(others));
		return new ArrayList<>(abilities);
	}

	private static List<PassiveAbility> abilitiesForRow(String speciesId, RuneType type, int number, boolean boss)
	{
		List<PassiveAbility> ofType = TYPE_ABILITIES.get(type);
		if (!FAMILIES.containsKey(speciesId))
		{
			return ofType;
		}
		PassiveAbility typeAbility = ofType.get(number % ofType.size());
		return boss
			? abilities(speciesId, PassiveAbility.OVERWHELMING_PRESENCE, typeAbility)
			: abilities(speciesId, typeAbility);
	}

	/**
	 * Loads the monsters that are not hand-written above. Their NPC names win over the aliases above.
	 */
	private static void loadMonsterTable()
	{
		for (String[] row : TsvResource.read("monsters.tsv"))
		{
			registerRow(row);
		}
	}

	private static void registerRow(String[] row)
	{
		String id = row[0];
		String name = row[1];
		RuneType primary = RuneType.valueOf(row[3]);
		RuneType secondary = row[4].isEmpty() ? null : RuneType.valueOf(row[4]);
		int combatLevel = Integer.parseInt(row[5]);
		int atk = Integer.parseInt(row[7]);
		int magAtk = Integer.parseInt(row[9]);
		int speed = Integer.parseInt(row[11]);
		String flags = row[13];
		boolean boss = flags.indexOf('B') >= 0;
		boolean raidBoss = flags.indexOf('R') >= 0;

		if (!row[2].isEmpty())
		{
			WIKI_TITLES.put(id, row[2]);
		}
		if (combatLevel > 0)
		{
			COMBAT_LEVELS.put(id, combatLevel);
		}
		if (boss)
		{
			BOSSES.add(id);
		}
		if (raidBoss)
		{
			RAID_BOSSES.add(id);
		}
		if (flags.indexOf('S') >= 0)
		{
			SLAYER_SPECIES.add(id);
		}

		String npcName = name.toLowerCase(Locale.ROOT);
		int coins = raidBoss ? 500 : Math.min(500, 20 + combatLevel * 3 / 5);
		MonsterSpecies species = new MonsterSpecies(id, SPECIES.size() + 1, name, primary, secondary,
			Integer.parseInt(row[6]), atk, Integer.parseInt(row[8]), magAtk, Integer.parseInt(row[10]), speed,
			Integer.parseInt(row[12]),
			MOVESETS.get(id),
			abilitiesForRow(id, primary, SPECIES.size(), boss),
			false, boss, false, Collections.singletonList(npcName), coins, coins * 2,
			(raidBoss ? "Raid boss" : boss ? "Boss" : "Monster") + " of Gielinor"
				+ (combatLevel > 0 ? ", combat level " + combatLevel + "." : "."));
		reg(species);
		SPECIES_BY_NPC_NAME.put(npcName, species);
	}

	private static Map<String, Map<Integer, String>> loadMovesets()
	{
		Map<String, Map<Integer, String>> movesets = new HashMap<>();
		for (String[] row : TsvResource.read("movesets.tsv"))
		{
			Map<Integer, String> moveset = new LinkedHashMap<>();
			for (String entry : row[2].split(", "))
			{
				String[] levelAndMove = entry.split(":");
				String moveId = "boss".equals(levelAndMove[1]) ? MoveRegistry.getBossMoveId(row[0]) : levelAndMove[1];
				moveset.put(Integer.parseInt(levelAndMove[0]), moveId);
			}
			movesets.put(row[0], moveset);
		}
		return movesets;
	}

	private static Map<String, List<PassiveAbility>> loadFamilies()
	{
		Map<String, List<PassiveAbility>> families = new HashMap<>();
		for (String[] row : TsvResource.read("families.tsv"))
		{
			List<PassiveAbility> abilities = new ArrayList<>();
			for (String ability : row[1].split(","))
			{
				abilities.add(PassiveAbility.valueOf(ability));
			}
			families.put(row[0], abilities);
			for (String speciesId : row[2].split(","))
			{
				FAMILIES.put(speciesId, row[0]);
			}
		}
		return families;
	}

	private static void combat(Object... pairs)
	{
		for (int i = 0; i < pairs.length; i += 2)
		{
			COMBAT_LEVELS.put((String) pairs[i], (Integer) pairs[i + 1]);
		}
	}

	private static void reg(MonsterSpecies species)
	{
		SPECIES.put(species.getId(), species);
	}

	private SpeciesRegistry()
	{
	}

	public static MonsterSpecies get(String id)
	{
		return SPECIES.get(id);
	}

	/**
	 * The name of the family a species belongs to, or null.
	 */
	public static String getFamily(String speciesId)
	{
		return FAMILIES.get(speciesId);
	}

	/**
	 * The stat that defeating this species trains: the one in which it exceeds other species the most.
	 */
	public static StatType getEvStat(MonsterSpecies species)
	{
		return Arrays.stream(StatType.values())
			.max(Comparator.comparingDouble(stat -> species.getBaseStat(stat) / AVERAGE_STATS.get(stat)))
			.orElse(StatType.HP);
	}

	public static int getCombatLevel(String speciesId)
	{
		return COMBAT_LEVELS.getOrDefault(speciesId, 0);
	}

	public static boolean isRaidBoss(String speciesId)
	{
		return RAID_BOSSES.contains(speciesId);
	}

	public static boolean isBoss(String speciesId)
	{
		return BOSSES.contains(speciesId);
	}

	public static String getWikiTitle(MonsterSpecies species)
	{
		return WIKI_TITLES.getOrDefault(species.getId(), species.getName());
	}

	public static boolean isSlayerMonster(String speciesId)
	{
		return SLAYER_SPECIES.contains(speciesId);
	}

	public static List<MonsterSpecies> all()
	{
		return new ArrayList<>(SPECIES.values());
	}

	public static List<MonsterSpecies> getStarters()
	{
		List<MonsterSpecies> list = new ArrayList<>();
		for (MonsterSpecies s : SPECIES.values())
		{
			if (s.isStarter())
			{
				list.add(s);
			}
		}
		return list;
	}

	public static List<MonsterSpecies> getRoaming()
	{
		List<MonsterSpecies> list = new ArrayList<>();
		for (MonsterSpecies s : SPECIES.values())
		{
			if (s.isRoaming())
			{
				list.add(s);
			}
		}
		return list;
	}

	public static MonsterSpecies matchOsrsNpcName(String npcName)
	{
		return npcName == null ? null : SPECIES_BY_NPC_NAME.get(npcName.trim().toLowerCase(Locale.ROOT));
	}
}
