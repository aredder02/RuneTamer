package com.runetamer.ui;

import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.Evolution;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import java.util.StringJoiner;

/**
 * Describes how a species evolves, without giving away species the player has not found yet.
 */
final class EvolutionText
{
	private EvolutionText()
	{
	}

	static String format(MonsterSpecies species, PlayerSave save)
	{
		StringJoiner lines = new StringJoiner("<br>");
		Evolution levelUp = EvolutionRegistry.getLevelEvolution(species.getId());
		if (levelUp != null)
		{
			lines.add("Evolves into <b>" + formatName(levelUp.getToId(), save) + "</b> at Lv. " + levelUp.getLevel());
		}
		for (Evolution hidden : EvolutionRegistry.getHiddenEvolutions(species.getId()))
		{
			boolean caught = save.getRuneDexCaught().contains(hidden.getToId());
			lines.add("Hidden evolution: <b>" + formatName(hidden.getToId(), save)
				+ "</b> (Gilded Shard" + (hidden.getLevel() > 0 ? ", Lv. " + hidden.getLevel() + "+" : "")
				+ (levelUp != null ? ", before it evolves at Lv. " + levelUp.getLevel() : "") + ")"
				+ "<br><font color='#EBB941'>" + (caught ? formatConditions(hidden) : "Hint: <i>" + hidden.getHint() + "</i>") + "</font>");
		}
		if (levelUp != null && !EvolutionRegistry.getHiddenEvolutions(species.getId()).isEmpty())
		{
			lines.add("<font color='#E68C5A'>Use the shard while it is still in this form. From Lv. " + levelUp.getLevel()
				+ " it evolves when it levels up, unless you click it in the Party tab and choose Stop Evolving.</font>");
		}
		return lines.length() == 0 ? "Does not evolve" : lines.toString();
	}

	/**
	 * The name of a species, or ??? until the player has seen or caught it.
	 */
	private static String formatName(String speciesId, PlayerSave save)
	{
		return save.getRuneDexSeen().contains(speciesId) || save.getRuneDexCaught().contains(speciesId)
			? SpeciesRegistry.get(speciesId).getName()
			: "???";
	}

	private static String formatConditions(Evolution evolution)
	{
		StringJoiner conditions = new StringJoiner(" &bull; ");
		if (evolution.getArea() != null)
		{
			conditions.add("Place: " + evolution.getArea().getDescription());
		}
		if (evolution.getDay() != null)
		{
			conditions.add(evolution.getDay() ? "By day (6:00 to 18:00)" : "At night (18:00 to 6:00)");
		}
		if (evolution.getHeldItemId() != null)
		{
			conditions.add("Holding: " + ItemRegistry.get(evolution.getHeldItemId()).getName());
		}
		if (evolution.getPartySpeciesId() != null)
		{
			conditions.add("In your party: " + SpeciesRegistry.get(evolution.getPartySpeciesId()).getName());
		}
		return conditions.toString();
	}
}
