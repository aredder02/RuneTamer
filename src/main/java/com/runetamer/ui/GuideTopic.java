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
		"<b>Food and potions:</b> cook or brew them in OSRS, or visit a shop. Use them in battle or from the Food page of your bag."
			+ "<br><b>Scrolls and tomes:</b> magic, weapon and other shops. They teach a move to any monster."
			+ "<br><b>Held items:</b> armour, jewellery and other shops. The best ones only drop from wild elites, "
			+ "and some only from elites of one type."
			+ "<br><b>Gilded Shard:</b> every elite you defeat."
			+ "<br><br>Right-click a shopkeeper to trade. More badges unlock better stock. "
			+ "Any shop also buys whatever is in your bag: open its Sell tab."),
	STATUSES("Status conditions",
		"Each condition has its own cure:"
			+ "<br><b>Poisoned:</b> Antipoison or Super Antipoison"
			+ "<br><b>Burned:</b> Antifire Potion"
			+ "<br><b>Frozen:</b> Curry"
			+ "<br><b>Asleep:</b> Energy Potion"
			+ "<br><b>Stunned:</b> Relicym's Balm"
			+ "<br><br>A Sanfew Serum cures them all. Wild elites sometimes drop one, and Slayer masters trade them for points. Healers cure everything too."
			+ "<br><br>Conditions stay after the battle. While you play, poison and burns take 5% of the monster's HP every minute, but never its last one. "
			+ "Burns end after 5 minutes, and sleep, frost and stuns after 3. Poison stays until you cure it."),
	HELD_ITEMS("Giving held items",
		"Every monster in the Party tab has a slot with its held item. "
			+ "Drag it onto another monster to hand the item over. If that one holds something too, they swap."
			+ "<br><br>Click the slot to put the item in your bag or to pick another one from it."),
	STATS("IVs, EVs and natures",
		"<b>IVs</b> (0-31) are the talent a monster is born with. They never change, so catch several to find a good one. "
			+ "Shinies and elites have at least 20 in every stat."
			+ "<br><br><b>EVs</b> (0-100) are training. The monster that is out when an enemy falls gains 2 in one stat, or 4 from an elite. "
			+ "Which stat depends on the enemy: click it in the Runepedia to see what it trains. "
			+ "At level 100 every EV point is worth one stat point."
			+ "<br><br><b>Natures</b> raise one stat by 10% and lower another."
			+ "<br><br>Click a monster in the Party tab to see its own."),
	BATTLES("Battles",
		"The faster monster goes first."
			+ "<br><br>Physical moves use Attack against Defence, magic moves use Magic Attack against Magic Defence."
			+ "<br><br>Using food or switching monsters costs your turn."
			+ "<br><br>The picture on a move shows its kind: a sword for physical, a spark for magic, and two arrows for a status move. "
			+ "Point at the ability or nature of a monster to read what it does."
			+ "<br><br>Some moves and abilities raise or lower stats. The green and red labels under a monster show by how many stages. "
			+ "One stage up is 1.5x and two are 2x, one down is 0.67x and two are 0.5x. "
			+ "The changes are gone once the monster leaves the battle."),
	TYPES("Types and damage",
		"A move deals more or less damage depending on its type and the types of its target. "
			+ "If the target has two types, multiply both: 2x and 2x make 4x, 2x and 0.5x make 1x."
			+ "<br><br>A move of the same type as its user deals another 1.5x."
			+ GuideText.typeChart()),
	ABILITIES("Abilities and families",
		"Every monster has one ability that works by itself, such as healing a little every turn. "
			+ "Which one it gets is decided when you meet it."
			+ "<br><br>Many monsters belong to a <b>family</b>, such as dragons, the undead or the bosses of a raid, "
			+ "with abilities that no other family has."
			+ "<br><br>A monster that evolves keeps its ability only if its new form can have it too. Otherwise it gets one that fits."
			+ "<br><br>Click a monster in the Runepedia to see its family and possible abilities."),
	MOVES("Moves",
		"Monsters learn moves as they level up and can know 4 at a time. "
			+ "Click a monster in the Party tab and choose Change Moves to swap them."
			+ "<br><br>Status moves deal no damage. They put the foe to sleep, for example, or raise your own stats."
			+ "<br><br><b>Charged moves</b> take a turn to gather power and hit very hard the next. The user takes 25% less damage meanwhile."
			+ "<br><b>Moves that hurt their user</b> cost it a quarter of the damage they deal."
			+ "<br><b>Draining moves</b> heal their user for half of the damage."
			+ "<br><b>Field effects</b> stay on one side of the battle, and are listed above the monster there:"
			+ GuideText.fieldEffects()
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
			+ "<br><br><b>Elites</b> are stronger and can't be caught, but they always drop a Gilded Shard, more coins and often a held item or a Sanfew Serum."),
	ROAMING("Roamers and bosses",
		"Each kill has a 1/100 chance that a roaming Black Dragon, Chaos Elemental or Kraken appears in the Battle tab. "
			+ "It stays until you fight it."
			+ "<br><br>Every boss has a 1/5 chance to bank an encounter with itself when you defeat it."),
	TRAINERS("Trainers around the world",
		"Many ordinary people battle too. Stand next to one, right-click and choose Challenge. "
			+ "They pay coins, more the first time, and rest for 10 minutes after you beat them. The plugin settings can change how long they rest, or turn these trainers off."
			+ "<br><br>" + GuideText.townsfolk()
			+ "<br><br>Others with one of these names as a word in their own battle as well, such as any Guard or Wizard."),
	GYMS("Gyms and Grandmasters",
		"Stand next to a leader in OSRS, right-click and choose Challenge. The first win gives a badge, a lot of coins and a held item. "
			+ "After a win they rest for 10 minutes, which the plugin settings can change, and a rematch pays a quarter of the coins."
			+ "<br><br>Leaders have trained monsters with held items, use their best moves and heal. "
			+ "Bring good IVs and EVs, held items of your own, food, and types that counter theirs."
			+ "<br><br>The four Grandmasters have to be beaten in order. After the Wise Old Man in Draynor Village, Death himself waits as the champion."),
	SLAYER("Slayer masters",
		"Slayer masters are as tough as gym leaders and ask for their usual OSRS levels. "
			+ "They give double XP and Slayer points instead of coins and badges, and five times the points for the first win. They never rest, so you can fight them again right away."
			+ "<br><br>Right-click any of them and choose RuneTamer Rewards to trade points for Slayer Balls, Sanfew Serums, Gilded Shards and held items."),
	PLACES("Shops, healing and storage",
		"Right-click a shopkeeper and choose the RuneTamer shop option to trade."
			+ "<br><br>Right-click an altar, priest, monk or nurse and choose RuneTamer Heal. "
			+ "Any altar you can pray at works. "
			+ "You can hold 3 free heals, and every 10 kills in OSRS earn one back. "
			+ "Without a free heal you pay coins, more the higher the level of your strongest party member is."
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
