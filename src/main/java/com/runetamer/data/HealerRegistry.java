package com.runetamer.data;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * NPCs that heal the player's party. Altars heal as well.
 */
public final class HealerRegistry
{
	private static final String[] CLERGY_PREFIXES = {
		"father ", "brother ", "priest", "nurse ", "doctor ", "surgeon ", "monk of "
	};

	private static final Set<String> HEALERS = new HashSet<>(Arrays.asList(
		"a'abla", "abbot langley", "apothecary", "crefydd", "drezel", "jaraah", "kaqemeex", "monk", "sabreen",
		// Cities without an altar or a priest
		"aggie", // Draynor Village
		"bert", // Yanille
		"dunstan", // Burthorpe
		"femi", // Tree Gnome Stronghold
		"peer the seer", // Rellekka
		"rind the gardener", // Keldagrim
		"sir vyvin", // Falador
		"taxidermist", // Canifis
		"tzhaar-mej-kah", // Mor Ul Rek
		"zembo" // Musa Point
	));

	private HealerRegistry()
	{
	}

	public static boolean isHealer(String npcName)
	{
		if (npcName == null)
		{
			return false;
		}
		String lower = npcName.trim().toLowerCase(Locale.ROOT);
		if (HEALERS.contains(lower))
		{
			return true;
		}
		for (String prefix : CLERGY_PREFIXES)
		{
			if (lower.startsWith(prefix))
			{
				return true;
			}
		}
		return false;
	}
}
