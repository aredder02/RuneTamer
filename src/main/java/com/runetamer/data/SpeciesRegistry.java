package com.runetamer.data;

import com.runetamer.model.*;
import java.util.*;
import java.util.stream.Collectors;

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
	private static final Set<String> SLAYER_SPECIES = new HashSet<>();

	/**
	 * Typical OSRS combat levels, used when the level of the defeated NPC is not known.
	 */
	private static final Map<String, Integer> COMBAT_LEVELS = new HashMap<>();

	private static final Set<String> RAID_BOSSES = new HashSet<>();
	private static final Set<String> BOSSES = new HashSet<>();

	private static final List<String> WILDERNESS_BOSSES = Arrays.asList(
		"artio", "callisto", "calvar_ion", "chaos_elemental", "chaos_fanatic", "crazy_archaeologist",
		"king_black_dragon", "revenant_maledictus", "scorpia", "spindel", "venenatis", "vet_ion"
	);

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
		for (String[] row : TsvResource.read("type_abilities.tsv"))
		{
			TYPE_ABILITIES.put(RuneType.valueOf(row[0]), parseAbilities(row[1]));
		}
		TsvResource.read("core_monsters.tsv").forEach(SpeciesRegistry::registerCoreRow);
		// The NPC names in this table win over the aliases in the one above
		TsvResource.read("monsters.tsv").forEach(SpeciesRegistry::registerRow);
		for (StatType stat : StatType.values())
		{
			AVERAGE_STATS.put(stat, SPECIES.values().stream().mapToInt(species -> species.getBaseStat(stat)).average().orElse(1));
		}
	}

	private static List<PassiveAbility> parseAbilities(String cell)
	{
		return TsvResource.list(cell).stream().map(PassiveAbility::valueOf).collect(Collectors.toList());
	}

	/**
	 * The abilities of a species: those of its family first, then the given ones.
	 */
	private static List<PassiveAbility> abilities(String speciesId, List<PassiveAbility> others)
	{
		List<PassiveAbility> family = FAMILY_ABILITIES.getOrDefault(FAMILIES.get(speciesId), Collections.emptyList());
		if (family.size() == 1)
		{
			return family;
		}
		Set<PassiveAbility> abilities = new LinkedHashSet<>(family);
		abilities.addAll(others);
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
			? abilities(speciesId, Arrays.asList(PassiveAbility.OVERWHELMING_PRESENCE, typeAbility))
			: abilities(speciesId, Collections.singletonList(typeAbility));
	}

	/**
	 * Registers a monster whose abilities, coins and description were chosen by hand.
	 */
	private static void registerCoreRow(String[] row)
	{
		String id = row[0];
		String flags = row[12];
		setFlags(id, flags, Integer.parseInt(row[4]));
		MonsterSpecies species = new MonsterSpecies(id, SPECIES.size() + 1, row[1], RuneType.valueOf(row[2]), parseType(row[3]),
			Integer.parseInt(row[5]), Integer.parseInt(row[6]), Integer.parseInt(row[7]), Integer.parseInt(row[8]),
			Integer.parseInt(row[9]), Integer.parseInt(row[10]), Integer.parseInt(row[11]),
			MOVESETS.get(id),
			abilities(id, parseAbilities(row[13])),
			flags.contains("T"), flags.contains("L"), Arrays.asList(row[14].split("\\|")), Integer.parseInt(row[15]), Integer.parseInt(row[16]),
			row[17]);
		reg(species);
		species.getOsrsNpcNames().forEach(npcName -> SPECIES_BY_NPC_NAME.put(npcName, species));
	}

	private static RuneType parseType(String cell)
	{
		return cell.isEmpty() ? null : RuneType.valueOf(cell);
	}

	private static void setFlags(String id, String flags, int combatLevel)
	{
		if (combatLevel > 0)
		{
			COMBAT_LEVELS.put(id, combatLevel);
		}
		if (flags.contains("B"))
		{
			BOSSES.add(id);
		}
		if (flags.contains("R"))
		{
			RAID_BOSSES.add(id);
		}
		if (flags.contains("S"))
		{
			SLAYER_SPECIES.add(id);
		}
	}

	private static void registerRow(String[] row)
	{
		String id = row[0];
		String name = row[1];
		RuneType primary = RuneType.valueOf(row[3]);
		RuneType secondary = parseType(row[4]);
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
		setFlags(id, flags, combatLevel);

		String npcName = name.toLowerCase(Locale.ROOT);
		int coins = raidBoss ? 500 : Math.min(500, 20 + combatLevel * 3 / 5);
		MonsterSpecies species = new MonsterSpecies(id, SPECIES.size() + 1, name, primary, secondary,
			Integer.parseInt(row[6]), atk, Integer.parseInt(row[8]), magAtk, Integer.parseInt(row[10]), speed,
			Integer.parseInt(row[12]),
			MOVESETS.get(id),
			abilitiesForRow(id, primary, SPECIES.size(), boss),
			false, boss, Collections.singletonList(npcName), coins, coins * 2,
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
			families.put(row[0], parseAbilities(row[1]));
			for (String speciesId : row[2].split(","))
			{
				FAMILIES.put(speciesId, row[0]);
			}
		}
		return families;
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

	/**
	 * The bosses of the Wilderness, which can appear as roaming monsters.
	 */
	public static List<MonsterSpecies> getWildernessBosses()
	{
		return WILDERNESS_BOSSES.stream().map(SPECIES::get).collect(Collectors.toList());
	}

	public static MonsterSpecies matchOsrsNpcName(String npcName)
	{
		return npcName == null ? null : SPECIES_BY_NPC_NAME.get(npcName.trim().toLowerCase(Locale.ROOT));
	}
}
