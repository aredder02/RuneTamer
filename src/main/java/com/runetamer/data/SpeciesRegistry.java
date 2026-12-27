package com.runetamer.data;

import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.RuneType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SpeciesRegistry
{
	private static final Map<String, MonsterSpecies> SPECIES = new LinkedHashMap<>();

	static
	{
		// Starters (Lv 5 choices: Fire / Water / Nature)
		reg(new MonsterSpecies("imp", 1, "Imp", RuneType.AIR, RuneType.CHAOS,
			45, 55, 45, 65, 50, 75, 190, "pyrefiend", 16, null,
			learn(1, "quick_attack", 5, "wind_strike", 9, "chaos_bolt", 14, "fire_strike"),
			Arrays.asList(PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			true, false, false, Collections.singletonList("imp"), 30, 65,
			"A mischievous starter creature woven from Air and Chaos runes."));

		reg(new MonsterSpecies("giant_frog", 2, "Giant Frog", RuneType.WATER, null,
			55, 50, 50, 60, 55, 55, 190, "mogre", 16, null,
			learn(1, "slash", 5, "water_strike", 10, "ice_shard", 15, "poison_sting"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			true, false, false, Collections.singletonList("giant frog"), 30, 65,
			"A sturdy Lumbridge swamp starter with reliable Water magic."));

		reg(new MonsterSpecies("giant_spider", 3, "Giant Spider", RuneType.NATURE, null,
			50, 60, 50, 45, 50, 65, 190, "zygomite", 16, null,
			learn(1, "quick_attack", 5, "poison_sting", 10, "vine_lash", 15, "entangle"),
			Arrays.asList(PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MELEE),
			true, false, false, Arrays.asList("giant spider", "spider"), 30, 65,
			"A quick Nature-type starter capable of poisoning foes early."));

		// Normal
		reg(new MonsterSpecies("goblin", 4, "Goblin", RuneType.NORMAL, null,
			45, 50, 42, 40, 40, 55, 220, "barbarian", 18, null,
			learn(1, "slash", 6, "quick_attack", 14, "crush_slam"),
			Arrays.asList(PassiveAbility.PROTECT_MELEE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("goblin"), 20, 50,
			"A common Lumbridge nuisance that loves shiny coins."));

		reg(new MonsterSpecies("cow", 5, "Cow", RuneType.NORMAL, null,
			65, 48, 55, 40, 48, 40, 220, null, 0, null,
			learn(1, "slash", 8, "crush_slam"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Arrays.asList("cow", "cow calf"), 15, 40,
			"Sturdy farmyard tank with high HP for an early catch."));

		reg(new MonsterSpecies("guard", 6, "Guard", RuneType.NORMAL, null,
			68, 72, 68, 45, 55, 58, 150, null, 0, null,
			learn(1, "slash", 10, "quick_attack", 18, "whip_lash", 26, "crush_slam"),
			Arrays.asList(PassiveAbility.PROTECT_MELEE, PassiveAbility.SMITE),
			false, false, false, Arrays.asList("guard", "varrock guard", "falador guard", "al kharid warrior"), 45, 95,
			"Disciplined city sentinel with balanced physical stats."));

		reg(new MonsterSpecies("barbarian", 7, "Barbarian", RuneType.NORMAL, null,
			75, 85, 65, 45, 50, 70, 130, null, 0, null,
			learn(1, "slash", 12, "whip_lash", 22, "crush_slam"),
			Arrays.asList(PassiveAbility.VENGEANCE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Arrays.asList("barbarian", "gunthor the brave"), 60, 120,
			"Fierce warrior of Barbarian Village hitting hard up close."));

		reg(new MonsterSpecies("hill_giant", 8, "Hill Giant", RuneType.NORMAL, RuneType.EARTH,
			90, 92, 78, 45, 55, 45, 110, null, 0, "moss_giant",
			learn(1, "slash", 12, "rock_smash", 24, "crush_slam", 34, "granite_maul"),
			Arrays.asList(PassiveAbility.PROTECT_MELEE, PassiveAbility.DRAGONHIDE),
			false, false, false, Collections.singletonList("hill giant"), 75, 150,
			"Towering club-wielder; carries a hidden Moss evolution."));

		// Air
		reg(new MonsterSpecies("terrorbird", 9, "Terrorbird", RuneType.AIR, null,
			62, 68, 52, 48, 50, 92, 160, "aviancie", 24, null,
			learn(1, "quick_attack", 9, "gust_wing", 20, "wind_wave"),
			Arrays.asList(PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("terrorbird"), 40, 85,
			"Blazing-fast flightless bird prized by Gnome couriers."));

		reg(new MonsterSpecies("bat", 10, "Bat", RuneType.AIR, RuneType.DEATH,
			50, 58, 45, 58, 52, 85, 180, null, 0, null,
			learn(1, "gust_wing", 10, "shadow_strike", 20, "blood_bite"),
			Arrays.asList(PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Arrays.asList("bat", "giant bat"), 35, 75,
			"Nocturnal cave dweller that darts between attacks."));

		reg(new MonsterSpecies("aviancie", 11, "Aviansie", RuneType.AIR, null,
			78, 84, 72, 78, 72, 95, 95, null, 0, null,
			learn(1, "gust_wing", 14, "wind_wave", 26, "whip_lash"),
			Arrays.asList(PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("aviansie"), 110, 210,
			"Ancient Armadylean warrior ruling the high skies."));

		// Water
		reg(new MonsterSpecies("lobster", 12, "Lobster", RuneType.WATER, null,
			60, 58, 78, 45, 62, 48, 175, null, 0, null,
			learn(1, "water_strike", 10, "rock_smash", 18, "ice_shard"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Collections.singletonList("lobster"), 40, 80,
			"Armored crustacean from Karamja with solid Defence."));

		reg(new MonsterSpecies("mogre", 13, "Mogre", RuneType.WATER, RuneType.EARTH,
			80, 75, 72, 68, 70, 55, 120, "ice_warrior", 30, null,
			learn(1, "water_strike", 12, "rock_smash", 18, "ice_burst", 28, "tidal_surge"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Collections.singletonList("mogre"), 70, 140,
			"Amphibious brute packing surprising Water and Earth force."));

		reg(new MonsterSpecies("ice_warrior", 14, "Ice Warrior", RuneType.WATER, RuneType.NORMAL,
			88, 88, 85, 75, 80, 72, 90, null, 0, null,
			learn(1, "ice_shard", 16, "ice_burst", 26, "crush_slam", 36, "tidal_surge"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MELEE),
			false, false, false, Collections.singletonList("ice warrior"), 100, 190,
			"Frozen knight of the Ice Dungeon wielding chilling strikes."));

		// Earth
		reg(new MonsterSpecies("rock_crab", 15, "Rock Crab", RuneType.EARTH, null,
			75, 55, 88, 45, 60, 40, 175, "gargoyle", 24, null,
			learn(1, "earth_strike", 10, "rock_smash", 20, "granite_maul"),
			Arrays.asList(PassiveAbility.PROTECT_MELEE, PassiveAbility.DRAGONHIDE),
			false, false, false, Arrays.asList("rock crab", "sand crab", "ammonite crab"), 45, 90,
			"Classic training partner with ironclad Defence."));

		reg(new MonsterSpecies("moss_giant", 16, "Moss Giant", RuneType.EARTH, RuneType.NATURE,
			98, 88, 80, 62, 70, 48, 95, null, 0, null,
			learn(1, "rock_smash", 14, "vine_lash", 24, "entangle", 32, "earth_surge"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.VENOMOUS),
			false, false, false, Collections.singletonList("moss giant"), 90, 180,
			"Ancient forest giant harnessing both Earth and Nature runes."));

		reg(new MonsterSpecies("gargoyle", 17, "Gargoyle", RuneType.EARTH, RuneType.AIR,
			85, 94, 96, 65, 75, 72, 80, null, 0, null,
			learn(1, "rock_smash", 16, "gust_wing", 26, "granite_maul", 36, "earth_surge"),
			Arrays.asList(PassiveAbility.PROTECT_MELEE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("gargoyle"), 120, 240,
			"Winged Slayer Tower stone sentinel with immense Defence."));

		reg(new MonsterSpecies("tzhaar_ket", 18, "TzHaar-Ket", RuneType.EARTH, RuneType.FIRE,
			102, 104, 98, 72, 70, 58, 65, null, 0, null,
			learn(1, "rock_smash", 18, "flame_claw", 28, "granite_maul", 38, "fire_wave"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("tzhaar-ket"), 150, 300,
			"Obsidian guardian forged in the heart of TzHaar City."));

		// Fire
		reg(new MonsterSpecies("pyrefiend", 19, "Pyrefiend", RuneType.FIRE, null,
			68, 74, 58, 86, 68, 82, 120, "fire_giant", 30, null,
			learn(1, "fire_strike", 10, "flame_claw", 18, "chaos_bolt", 26, "fire_wave"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("pyrefiend"), 75, 145,
			"Volatile flame elemental radiating intense Magic heat."));

		reg(new MonsterSpecies("fire_giant", 20, "Fire Giant", RuneType.FIRE, RuneType.NORMAL,
			96, 98, 78, 80, 72, 62, 85, null, 0, null,
			learn(1, "flame_claw", 16, "fire_wave", 28, "crush_slam", 38, "jad_inferno"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("fire giant"), 110, 220,
			"Blazing colossus of the Brimhaven Dungeon."));

		reg(new MonsterSpecies("hellhound", 21, "Hellhound", RuneType.FIRE, RuneType.CHAOS,
			80, 92, 66, 70, 68, 96, 95, null, 0, null,
			learn(1, "flame_claw", 14, "demonic_claw", 26, "fire_wave"),
			Arrays.asList(PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("hellhound"), 95, 185,
			"Relentless fiery hound known for ferocious speed."));

		// Nature
		reg(new MonsterSpecies("zygomite", 22, "Zygomite", RuneType.NATURE, null,
			76, 72, 68, 82, 74, 70, 120, "hespori", 32, null,
			learn(1, "vine_lash", 10, "poison_sting", 18, "entangle", 26, "toxic_blow"),
			Arrays.asList(PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Arrays.asList("zygomite", "mutated zygomite"), 70, 140,
			"Fungal creature spreading potent Nature spores."));

		reg(new MonsterSpecies("hespori", 23, "Hespori", RuneType.NATURE, RuneType.EARTH,
			105, 86, 90, 94, 88, 56, 65, null, 0, null,
			learn(1, "entangle", 18, "toxic_blow", 28, "earth_surge"),
			Arrays.asList(PassiveAbility.VENOMOUS, PassiveAbility.DRAGONHIDE),
			false, false, false, Collections.singletonList("hespori"), 160, 320,
			"Demiboss plant of the Farming Guild armed with deadly venom."));

		// Mind
		reg(new MonsterSpecies("dark_wizard", 24, "Dark Wizard", RuneType.MIND, null,
			58, 45, 50, 82, 70, 68, 150, "chaos_druid", 20, null,
			learn(1, "mind_spike", 10, "confuse_hex", 20, "psychic_bolt"),
			Arrays.asList(PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Collections.singletonList("dark wizard"), 50, 100,
			"Robe-clad mage haunting the southern entrance of Varrock."));

		reg(new MonsterSpecies("chaos_druid", 25, "Chaos Druid", RuneType.MIND, RuneType.NATURE,
			70, 58, 62, 86, 80, 74, 120, "banshee", 28, null,
			learn(1, "mind_spike", 12, "entangle", 20, "psychic_bolt", 28, "toxic_blow"),
			Arrays.asList(PassiveAbility.SMITE, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Collections.singletonList("chaos druid"), 80, 150,
			"Zamorakian herbalist channeling Mind and Nature energy."));

		reg(new MonsterSpecies("banshee", 26, "Banshee", RuneType.MIND, RuneType.DEATH,
			78, 62, 68, 96, 92, 88, 85, null, 0, null,
			learn(1, "confuse_hex", 14, "psychic_bolt", 24, "death_bolt", 34, "shadow_barrage"),
			Arrays.asList(PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Arrays.asList("banshee", "twisted banshee"), 105, 210,
			"Shriek-wielding spirit whose wail pierces the mind."));

		// Chaos
		reg(new MonsterSpecies("lesser_demon", 27, "Lesser Demon", RuneType.CHAOS, RuneType.FIRE,
			78, 82, 66, 76, 66, 72, 110, "greater_demon", 30, null,
			learn(1, "chaos_bolt", 14, "flame_claw", 22, "demonic_claw"),
			Arrays.asList(PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("lesser demon"), 85, 170,
			"Fierce Karamja volcano demon channeling Chaos energy."));

		reg(new MonsterSpecies("greater_demon", 28, "Greater Demon", RuneType.CHAOS, RuneType.FIRE,
			96, 102, 78, 92, 74, 80, 70, null, 0, null,
			learn(1, "demonic_claw", 18, "fire_wave", 28, "wild_rift"),
			Arrays.asList(PassiveAbility.SMITE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("greater demon"), 140, 280,
			"Towering demon wreathed in wild Chaos flames."));

		// Death
		reg(new MonsterSpecies("skeleton", 29, "Skeleton", RuneType.DEATH, null,
			55, 62, 58, 50, 50, 62, 180, "ankou", 24, null,
			learn(1, "shadow_strike", 10, "slash", 20, "death_bolt"),
			Arrays.asList(PassiveAbility.PROTECT_MELEE, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("skeleton"), 35, 70,
			"Reanimated bones immune to Normal-type blows."));

		reg(new MonsterSpecies("zombie", 30, "Zombie", RuneType.DEATH, null,
			72, 68, 65, 45, 58, 42, 180, null, 0, null,
			learn(1, "shadow_strike", 12, "poison_sting", 22, "crush_slam"),
			Arrays.asList(PassiveAbility.VENOMOUS, PassiveAbility.PROTECT_MELEE),
			false, false, false, Collections.singletonList("zombie"), 35, 75,
			"Relentless undead shambler with solid staying power."));

		reg(new MonsterSpecies("ankou", 31, "Ankou", RuneType.DEATH, RuneType.MIND,
			88, 86, 76, 94, 84, 88, 80, null, 0, null,
			learn(1, "shadow_strike", 16, "death_bolt", 26, "psychic_bolt", 36, "shadow_barrage"),
			Arrays.asList(PassiveAbility.SMITE, PassiveAbility.PROTECT_MAGIC),
			false, false, false, Collections.singletonList("ankou"), 120, 230,
			"Skeletal specter of the Stronghold of Security."));

		// Blood
		reg(new MonsterSpecies("werewolf", 32, "Werewolf", RuneType.BLOOD, RuneType.NORMAL,
			78, 88, 66, 52, 62, 86, 120, "bloodveld", 26, null,
			learn(1, "blood_bite", 12, "quick_attack", 22, "whip_lash"),
			Arrays.asList(PassiveAbility.VENOMOUS, PassiveAbility.VENGEANCE),
			false, false, false, Collections.singletonList("werewolf"), 75, 145,
			"Savage Canifis lycanthrope thriving on Blood strikes."));

		reg(new MonsterSpecies("bloodveld", 33, "Bloodveld", RuneType.BLOOD, null,
			96, 82, 70, 86, 76, 78, 95, "vyrewatch", 34, null,
			learn(1, "blood_bite", 14, "blood_burst", 26, "demonic_claw"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, false, false, Arrays.asList("bloodveld", "mutated bloodveld"), 100, 195,
			"Ravenous Slayer Tower beast with massive HP."));

		reg(new MonsterSpecies("vyrewatch", 34, "Vyrewatch", RuneType.BLOOD, RuneType.DEATH,
			92, 94, 80, 98, 88, 94, 70, null, 0, null,
			learn(1, "blood_burst", 18, "death_bolt", 28, "blood_barrage"),
			Arrays.asList(PassiveAbility.PROTECT_MAGIC, PassiveAbility.SMITE),
			false, false, false, Arrays.asList("vyrewatch", "vyrewatch sentinel"), 150, 290,
			"Aristocratic vampire of Morytania mastering Blood magic."));

		// High-tier / Roaming / Legendaries & Mythics
		reg(new MonsterSpecies("black_dragon", 35, "Black Dragon", RuneType.AIR, RuneType.FIRE,
			110, 108, 98, 102, 92, 86, 45, null, 0, null,
			learn(1, "flame_claw", 18, "wind_wave", 28, "fire_wave", 38, "jad_inferno"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, true, true, Arrays.asList("black dragon", "king black dragon"), 250, 500,
			"Rare roaming apex dragon wreathed in dark flames."));

		reg(new MonsterSpecies("chaos_elemental", 36, "Chaos Elemental", RuneType.CHAOS, RuneType.MIND,
			105, 92, 88, 118, 105, 104, 35, null, 0, null,
			learn(1, "chaos_bolt", 18, "psychic_bolt", 28, "wild_rift"),
			Arrays.asList(PassiveAbility.SMITE, PassiveAbility.PROTECT_MAGIC),
			false, true, true, Collections.singletonList("chaos elemental"), 300, 600,
			"Roaming Wilderness anomaly distorting stats and reality."));

		reg(new MonsterSpecies("kraken", 37, "Kraken", RuneType.WATER, RuneType.DEATH,
			118, 88, 98, 116, 112, 65, 35, null, 0, null,
			learn(1, "ice_burst", 20, "death_bolt", 30, "tidal_surge"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.PROTECT_MAGIC),
			false, true, true, Collections.singletonList("kraken"), 320, 640,
			"Abyssal sea horror surfacing only to the boldest tamers."));

		reg(new MonsterSpecies("zulrah", 38, "Zulrah", RuneType.NATURE, RuneType.FIRE,
			115, 95, 95, 125, 108, 110, 25, null, 0, null,
			learn(1, "toxic_blow", 20, "fire_wave", 30, "jad_inferno"),
			Arrays.asList(PassiveAbility.VENOMOUS, PassiveAbility.DRAGONHIDE),
			false, true, false, Collections.singletonList("zulrah"), 400, 800,
			"Mythic serpent summoned by a Mythic Lure."));

		reg(new MonsterSpecies("vorkath", 39, "Vorkath", RuneType.WATER, RuneType.DEATH,
			126, 115, 108, 120, 105, 82, 25, null, 0, null,
			learn(1, "ice_burst", 20, "death_bolt", 30, "tidal_surge", 40, "shadow_barrage"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.VENOMOUS),
			false, true, false, Collections.singletonList("vorkath"), 450, 850,
			"Mythic undead dragon awakened via a Mythic Lure."));

		reg(new MonsterSpecies("tztok_jad", 40, "TzTok-Jad", RuneType.FIRE, RuneType.EARTH,
			130, 124, 112, 124, 100, 80, 20, null, 0, null,
			learn(1, "granite_maul", 20, "fire_wave", 30, "earth_surge", 40, "jad_inferno"),
			Arrays.asList(PassiveAbility.DRAGONHIDE, PassiveAbility.VENGEANCE),
			false, true, false, Collections.singletonList("tztok-jad"), 500, 1000,
			"Mythic lord of the Fight Caves. Commands unmatched Fire & Earth power."));
	}

	private static Map<Integer, String> learn(Object... pairs)
	{
		Map<Integer, String> map = new LinkedHashMap<>();
		for (int i = 0; i < pairs.length; i += 2)
		{
			map.put((Integer) pairs[i], (String) pairs[i + 1]);
		}
		return map;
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

	public static List<MonsterSpecies> getMythics()
	{
		return Arrays.asList(SPECIES.get("zulrah"), SPECIES.get("vorkath"), SPECIES.get("tztok_jad"));
	}

	public static MonsterSpecies matchOsrsNpcName(String npcName)
	{
		if (npcName == null || npcName.isEmpty())
		{
			return null;
		}
		String lower = npcName.trim().toLowerCase();
		// Exact match first
		for (MonsterSpecies s : SPECIES.values())
		{
			for (String candidate : s.getOsrsNpcNames())
			{
				if (lower.equals(candidate))
				{
					return s;
				}
			}
		}
		// Contains fallback for variants (e.g. "Goblin (lvl-2)")
		for (MonsterSpecies s : SPECIES.values())
		{
			for (String candidate : s.getOsrsNpcNames())
			{
				if (lower.contains(candidate))
				{
					return s;
				}
			}
		}
		return null;
	}

	public static boolean isMythicLureBoss(String npcName)
	{
		if (npcName == null)
		{
			return false;
		}
		String lower = npcName.trim().toLowerCase();
		return lower.contains("zulrah") || lower.contains("vorkath") || lower.contains("tztok-jad");
	}
}
