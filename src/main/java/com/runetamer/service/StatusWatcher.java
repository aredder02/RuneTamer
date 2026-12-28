package com.runetamer.service;

import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.StatusCondition;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Notices which status conditions the party got or lost since the last look, no matter how. Not thread-safe.
 */
public final class StatusWatcher
{
	private PlayerSave save;
	private Map<MonsterInstance, StatusCondition> known = new IdentityHashMap<>();

	/**
	 * Returns a text for each condition that is new or gone. The first look at a save only remembers them.
	 * Must not be called during a battle, which tells about them itself.
	 */
	public List<String> update(PlayerSave current)
	{
		List<String> messages = new ArrayList<>();
		Map<MonsterInstance, StatusCondition> seen = new IdentityHashMap<>();
		for (MonsterInstance monster : current.getParty())
		{
			MonsterSpecies species = SpeciesRegistry.get(monster.getSpeciesId());
			if (species == null)
			{
				continue;
			}
			// Nobody asks how a fainted monster feels
			StatusCondition now = monster.isFainted() ? StatusCondition.NONE : monster.getStatus();
			StatusCondition before = known.getOrDefault(monster, StatusCondition.NONE);
			seen.put(monster, now);
			if (current != save || now == before || monster.isFainted())
			{
				continue;
			}
			messages.add(monster.getDisplayName(species) + (now == StatusCondition.NONE
				? " is no longer " + describe(before) + "."
				: " is now " + describe(now) + ". " + describeEnd(now)));
		}
		save = current;
		known = seen;
		return messages;
	}

	private static String describe(StatusCondition status)
	{
		return status.getDisplayName().toLowerCase(Locale.ROOT);
	}

	private static String describeEnd(StatusCondition status)
	{
		return (status.isDamaging() ? "It loses HP every minute" : "It wears off")
			+ (status.getMinutes() == 0 ? " until it is cured." : (status.isDamaging() ? " for " : " in ") + status.getMinutes() + " minutes.");
	}
}
