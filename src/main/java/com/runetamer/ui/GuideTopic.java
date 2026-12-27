package com.runetamer.ui;

/**
 * The explanations in the More tab.
 */
enum GuideTopic
{
	ENCOUNTERS("Finding monsters",
		"Kill a monster in OSRS to bank an encounter with it, then fight it from the Battle tab. "
			+ "Bosses only bank one in 1 out of 5 kills. "
			+ "Its level follows its OSRS combat level, up to 85. Raid bosses are always level 90."),
	CATCHING("Catching and catch rate",
		"The catch rate shows how easy a species is to catch: goblins have 220, raid bosses about 15. "
			+ "Your chance is roughly the catch rate times the ball's bonus, out of 255."
			+ "<br><br>At full HP only a third of that counts, so weaken the monster first. "
			+ "Poison, burn and stun make it 1.5x easier, sleep and freeze 2x. "
			+ "Elites can't be caught."),
	BALLS("RuneBalls",
		"Get a bar in OSRS, or two ores, and you receive a ball of that metal. Banking doesn't count. "
			+ "Shops sell balls too, and better metals catch better. "
			+ "Against species with a catch rate below 60, such as most bosses, every metal below runite loses part of its bonus."
			+ "<br><br><b>Slayer Ball:</b> superior slayer monsters. 10x on Slayer monsters."
			+ "<br><b>Gilded Ball:</b> clue scrolls, harder clues more often."
			+ "<br><b>3rd Age Ball:</b> strong bosses. Never fails."),
	ITEMS("Finding items",
		"<b>Food and potions:</b> cook or brew them in OSRS, or visit a shop."
			+ "<br><b>Scrolls and tomes:</b> magic, weapon and other shops. They teach a move to any monster."
			+ "<br><b>Held items:</b> armour, jewellery and other shops. The best ones only drop from wild elites, "
			+ "and some only from elites of one type."
			+ "<br><b>Gilded Shard:</b> every elite you defeat."
			+ "<br><br>Right-click a shopkeeper to trade. More badges unlock better stock."),
	STATS("IVs, EVs and natures",
		"<b>IVs</b> (0-15) are the talent a monster is born with. They never change, so catch several to find a good one. "
			+ "Shinies have at least 10 in every stat."
			+ "<br><br><b>EVs</b> (0-100) are training. The monster that is out when an enemy falls gains 2 in a random stat, "
			+ "or 4 from an elite. At level 100 every EV point is worth one stat point."
			+ "<br><br><b>Natures</b> raise one stat by 10% and lower another."
			+ "<br><br>Click a monster in the Party tab to see its own."),
	BATTLES("Battles and types",
		"Moves deal 2x damage or half depending on the types, and 1.5x if the move has the same type as its user. "
			+ "The faster monster goes first."
			+ "<br><br>Physical moves use Attack against Defence, magic moves use Magic Attack against Magic Defence."
			+ "<br><br>Using food or switching monsters costs your turn."),
	MOVES("Moves",
		"Monsters learn moves as they level up and can know 4 at a time. "
			+ "Click a monster in the Party tab and choose Change Moves to swap them."
			+ "<br><br>Click a monster in the Runepedia to see everything it learns. "
			+ "Every boss has a unique move that no other monster can learn."),
	EVOLUTIONS("Evolutions",
		"Some monsters evolve once they reach a certain level. The Runepedia shows which, and when."
			+ "<br><br>A <b>hidden evolution</b> needs a Gilded Shard, which every elite you defeat drops. "
			+ "Click the monster in the Party tab and choose Use Gilded Shard."
			+ "<br><br>Most only work under certain conditions, such as being in the right place, at night, or holding an item. "
			+ "The monster's info shows a hint for each, and a shard that does nothing is not used up."
			+ "<br><br>Some monsters have several hidden evolutions. Use the shard before the monster evolves by levelling up, or choose Stop Evolving to keep it in its form."),
	RARE("Shinies and elites",
		"Any wild monster can be a <b>shiny</b>, with its own colour and better IVs."
			+ "<br><br><b>Elites</b> are stronger and can't be caught, but they always drop a Gilded Shard, more coins and often a held item."),
	ROAMING("Roamers and Boss Totems",
		"Each kill has a 1/100 chance that a roaming Black Dragon, Chaos Elemental or Kraken appears in the Battle tab. "
			+ "It stays until you fight it."
			+ "<br><br>Zulrah, Vorkath and TzTok-Jad have a 1/250 chance to drop a <b>Boss Totem</b>, "
			+ "which summons one of those three for you to catch."),
	GYMS("Gyms and Elite Four",
		"Right-click a leader in OSRS and choose Challenge. Slayer masters also ask for their usual OSRS levels."
			+ "<br><br>Leaders have trained monsters with held items, use their best moves and heal. "
			+ "Bring good IVs and EVs, held items of your own, food, and types that counter theirs."
			+ "<br><br>The Elite Four have to be beaten in order. The Wise Old Man in Draynor Village comes last."),
	PLACES("Healing and storage",
		"Right-click an altar, priest, monk or nurse and choose RuneTamer Heal. "
			+ "<br><br>Right-click a bank and choose RuneTamer Storage to swap monsters. It closes when you walk away.");

	private final String title;
	private final String text;

	GuideTopic(String title, String text)
	{
		this.title = title;
		this.text = text;
	}

	String getTitle()
	{
		return title;
	}

	String getText()
	{
		return text;
	}
}
