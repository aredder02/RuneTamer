package com.runetamer.ui;

import com.runetamer.data.TsvResource;
import java.util.*;

/**
 * The explanations in the More tab. Their titles and texts are in guide.txt.
 */
enum GuideTopic
{
	ENCOUNTERS,
	SAVES,
	ITEM_DROP,
	CATCHING,
	BALLS,
	ITEMS,
	STATUSES,
	HELD_ITEMS,
	STATS,
	BATTLES,
	TYPES,
	ABILITIES,
	MOVES,
	EVOLUTIONS,
	RARE,
	ROAMING,
	TRAINERS,
	GYMS,
	SLAYER,
	PLACES;

	static
	{
		Map<GuideTopic, List<String>> lines = new HashMap<>();
		GuideTopic topic = null;
		for (String line : TsvResource.readLines("guide.txt"))
		{
			if (line.startsWith("== "))
			{
				String[] parts = line.split(" ", 3);
				topic = valueOf(parts[1]);
				topic.title = parts[2];
				lines.put(topic, new ArrayList<>());
			}
			else
			{
				lines.get(topic).add(line);
			}
		}
		lines.forEach((key, value) -> key.text = String.join("<br>", value)
			.replace("{challengeRules}", GuideText.challengeRules())
			.replace("{typeChart}", GuideText.typeChart())
			.replace("{fieldEffects}", GuideText.fieldEffects())
			.replace("{townsfolk}", GuideText.townsfolk()));
	}

	private String title;
	private String text;

	String getTitle()
	{
		return title;
	}

	String getText()
	{
		return text;
	}
}
