package com.runetamer.data;

import com.runetamer.model.ServiceNpc;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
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

	private static final Set<String> HEALERS = new HashSet<>();
	private static final List<ServiceNpc> KNOWN_HEALERS = new ArrayList<>();

	static
	{
		for (String[] row : TsvResource.read("healers.tsv"))
		{
			HEALERS.add(row[0].toLowerCase(Locale.ROOT));
			KNOWN_HEALERS.add(new ServiceNpc(row[0], "Healer", row[1]));
		}
	}

	private HealerRegistry()
	{
	}

	/**
	 * The healers with a known location. Others with a clerical or medical title heal as well.
	 */
	public static List<ServiceNpc> getHealers()
	{
		return Collections.unmodifiableList(KNOWN_HEALERS);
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
