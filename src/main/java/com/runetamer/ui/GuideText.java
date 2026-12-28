package com.runetamer.ui;

import com.runetamer.data.NpcTrainerRegistry;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.FieldEffect;
import com.runetamer.model.RuneType;
import com.runetamer.model.TrainerData;
import java.util.List;
import java.util.StringJoiner;

/**
 * The parts of the guide that are made from the game data, so they always match it.
 */
final class GuideText
{
	private GuideText()
	{
	}

	/**
	 * For every type, what its moves are good and bad against.
	 */
	static String typeChart()
	{
		StringBuilder text = new StringBuilder();
		for (RuneType attack : RuneType.values())
		{
			text.append("<br><br>").append(attack.getColoredHtml()).append(" moves");
			appendTypes(text, attack, 2.0, "2x");
			appendTypes(text, attack, 0.5, "0.5x");
			appendTypes(text, attack, 0.0, "0x");
		}
		return text.toString();
	}

	private static void appendTypes(StringBuilder text, RuneType attack, double multiplier, String label)
	{
		StringJoiner types = new StringJoiner(", ");
		for (RuneType defender : RuneType.values())
		{
			if (RuneType.getEffectiveness(attack, defender, null) == multiplier)
			{
				types.add(defender.getColoredHtml());
			}
		}
		if (types.length() > 0)
		{
			text.append("<br>").append(label).append(": ").append(types);
		}
	}

	static String challengeRules()
	{
		StringJoiner text = new StringJoiner("<br>");
		for (ChallengeRule rule : ChallengeRule.values())
		{
			text.add("<b>" + rule.getDisplayName() + ":</b> " + rule.getDescription());
		}
		return text.toString();
	}

	static String fieldEffects()
	{
		StringBuilder text = new StringBuilder();
		for (FieldEffect effect : FieldEffect.values())
		{
			text.append("<br>- ").append(effect.getDisplayName()).append(": ").append(effect.getDescription());
		}
		return text.toString();
	}

	/**
	 * The townsfolk that can be challenged and the levels of their monsters.
	 */
	static String townsfolk()
	{
		StringJoiner lines = new StringJoiner("<br>");
		for (TrainerData trainer : NpcTrainerRegistry.getTownsfolk())
		{
			List<TrainerData.TeamEntry> team = trainer.getTeam();
			lines.add("<b>" + trainer.getName() + "</b> (" + trainer.getLocation() + "): Lv. " + team.get(0).getLevel() + "-" + trainer.getHighestLevel());
		}
		return lines.toString();
	}
}
