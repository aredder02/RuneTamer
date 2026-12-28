package com.runetamer.ui;

/**
 * The explanations in the More tab.
 */
enum GuideTopic
{
	ENCOUNTERS("Finding monsters",
		"Kill a monster in OSRS to bank an encounter with it, then fight it from the Battle tab. "
			+ "Bosses only bank one in 1 out of 5 kills. "
			+ "Its level follows its OSRS combat level, up to 85, and the Battle tab shows which levels it can have. Raid bosses are always level 90."),
	SAVES("Saves and challenges",
		"The Saves & Challenges page of the More tab holds all your saves. Starting a challenge makes a new save with its rules, and you can switch between saves whenever you are not in a battle. "
			+ "Pick a ready-made challenge, or put your own together under Advanced / Custom Rules."
			+ "<br><br>" + GuideText.challengeRules()
			+ "<br><br>The <b>Run Card</b> is a picture of your run to share, and a small box over the game shows your progress. The plugin settings can hide it."),
	ITEM_DROP("The Item Drop rule",
		"Every crest unlocks more items, and the endgame items unlock with the Grandmasters and their champion. Getting an item as a drop does not unlock it."
			+ "<br><br>This covers the items and orbs of RuneTamer and every tradeable OSRS item. Cheap OSRS items, up to a store value of 150, are free from the start. "
			+ "The others show a lock, and RuneTamer ignores your clicks that would equip, eat or use them. You can still drop, bank, sell or take them off. "
			+ "The plugin settings can turn that off."
			+ "<br><br>Open <b>Item Unlocks</b> on the Saves & Challenges page for a list of all items and what unlocks them."
			+ "<br><br>Every wild elite you defeat drops an <b>Unlock Scroll</b>. Use it from your bag to unlock any one item early, from RuneTamer or OSRS."),
	CATCHING("Catching and catch rate",
		"The catch rate shows how easy a species is to catch: goblins have 220, raid bosses about 15. "
			+ "Your chance is roughly the catch rate times the orb's bonus, out of 255."
			+ "<br><br>At full HP only a third of that counts, so weaken the monster first. "
			+ "Poison, burn and stun make it 1.5x easier, sleep and freeze 2x. "
			+ "Elites can't be caught."),
	BALLS("RuneOrbs",
		"Get a bar in OSRS, or two ores, and you receive an orb of that metal. Banking doesn't count. "
			+ "Shops sell orbs too, and better metals catch better. "
			+ "Against species with a catch rate below 60, such as most bosses, every metal below runite loses part of its bonus."
			+ "<br><br><b>Slayer Orb:</b> superior slayer monsters. 10x on Slayer monsters."
			+ "<br><b>Gilded Orb:</b> clue scrolls, harder clues more often."
			+ "<br><b>3rd Age Orb:</b> strong bosses. Never fails."),
	ITEMS("Finding items",
		"<b>Food and potions:</b> cook or brew them in OSRS, or visit a shop. Use them in battle or from the Food page of your bag."
			+ "<br><b>Battle potions:</b> shops, or brew them in OSRS. Drinking one in battle raises the stats of the monster that is out until it leaves the battle. "
			+ "They cost a turn, so drink them when the foe can't do much."
			+ "<br><b>Scrolls and tomes:</b> magic, weapon and other shops. They teach a move to any monster."
			+ "<br><b>Held items:</b> armour, jewellery and other shops. The best ones only drop from wild elites, "
			+ "and some only from elites of one type."
			+ "<br><b>Gilded Shard:</b> every elite you defeat."
			+ "<br><br>Right-click a shopkeeper to trade. More crests unlock better stock. "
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
			+ "<br><br>Click the slot to put the item in your bag or to pick another one from it."
			+ "<br><br><b>Choosing one:</b> point at an item to read what it does. Some simply make moves stronger, others fit a plan: "
			+ "robes for one type, masks that poison or burn with every hit, armour that survives a lethal blow, "
			+ "or weapons that hit harder but lock the holder into one move."),
	STATS("Talent and training",
		"<b>Talent</b> (0-31) is what a monster is born with. It differs per stat and never changes, so catch several to find a good one. "
			+ "Radiant monsters and elites have at least 20 in every stat."
			+ "<br><br><b>Training</b> (0-100) is what a monster gains from battles. The monster that is out when an enemy falls gains 2 in one stat, or 4 from an elite. "
			+ "Which stat depends on the enemy: click it in the Runepedia to see what it trains. "
			+ "At level 100 every point of Training is worth one stat point."
			+ "<br><br>A <b>temperament</b> raises one stat by 10% and lowers another."
			+ "<br><br>Click a monster in the Party tab to see its own. There you can also release it, which is forever."),
	BATTLES("Battles",
		"The faster monster goes first."
			+ "<br><br>Physical moves use Attack against Defence, magic moves use Magic Attack against Magic Defence."
			+ "<br><br>Using food or switching monsters costs your turn."
			+ "<br><br>You always get away from a wild monster if yours is at least as fast. Otherwise the Flee button shows your chance. "
			+ "Failing costs your turn, but every attempt makes the next one more likely to work. "
			+ "You can't flee from other tamers."
			+ "<br><br>The picture on a move shows its kind: a sword for physical, a spark for magic, and two arrows for a status move. "
			+ "Point at the ability or temperament of a monster to read what it does."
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
			+ "<br><br>Every use of a move costs 1 of its <b>Rune Points (RP)</b>. Healers, Prayer Potions and Super Restores bring them back. "
			+ "A monster without any left can only use Desperate Bash, which costs a quarter of its HP every time."
			+ "<br><br>Status moves deal no damage. They put the foe to sleep, for example, or raise your own stats."
			+ "<br><br><b>Charged moves</b> take a turn to gather power and hit very hard the next. The user takes 25% less damage meanwhile."
			+ "<br><b>Moves that hurt their user</b> cost it a quarter of the damage they deal."
			+ "<br><b>Draining moves</b> heal their user for half of the damage."
			+ "<br><b>Combo moves</b> are weak by themselves, but do much more under a condition, such as a frozen foe or a critical hit. "
			+ "Another move or a held item has to set it up. Their description shows the condition."
			+ "<br><b>Guarding moves</b> block the foe's move this turn, but fail if you use them twice in a row."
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
	RARE("Radiant monsters and elites",
		"Any wild monster can be <b>radiant</b>, with its own colour, a shimmering frame and more Talent. An alert tells you when you meet one."
			+ "<br><br><b>Elites</b> have a red frame. They are about 65% stronger than others of their kind and can't be caught, so bring several monsters or one of a much higher level. They always drop a Gilded Shard, more coins and often a held item or a Sanfew Serum."),
	ROAMING("Bosses and roamers",
		"Every boss has a 1/5 chance to bank an encounter with itself when you defeat it."
			+ "<br><br><b>Roamers</b> are off by default, and meant for hardcore characters who would rather not fight bosses in the Wilderness. "
			+ "Turn on Wilderness Roamers in the plugin settings, and defeating any other monster of combat level 50 or higher has a 1/100 chance "
			+ "to make a random Wilderness boss roam, instead of giving a token. It waits in the Battle tab until you fight it, and only one roams at a time."),
	TRAINERS("Tamers around the world",
		"Many ordinary people battle too. Stand next to one, right-click and choose Challenge. "
			+ "They pay coins after the battle, and rest for 10 minutes after you beat them. The plugin settings can change how long they rest, or turn these tamers off."
			+ "<br><br>" + GuideText.townsfolk()
			+ "<br><br>Others with one of these names as a word in their own battle as well, such as any Guard or Wizard."),
	GYMS("Arenas and Grandmasters",
		"Stand next to a leader in OSRS, right-click and choose Challenge. The first win gives a crest, a lot of coins and a held item. "
			+ "After a win they rest for 10 minutes, which the plugin settings can change, and a rematch pays a quarter of the coins."
			+ "<br><br>Leaders have trained monsters with held items, and they heal. The further you get, the better they plan: "
			+ "they raise their stats, weaken you, use field effects and combos, and send out the monster that suits them best."
			+ "<br><br><b>City arenas:</b> come at about their level, with types that counter theirs, held items, and food and potions. You don't need much Training."
			+ "<br><b>Grandmasters:</b> also bring about 50 Training in every stat, the best held items you can find, and a plan of your own: "
			+ "set up your stats, the field or a combo instead of only attacking."
			+ "<br><br>The Battle tab lists all of them. Leaders you haven't unlocked yet show as ???. "
			+ "<br><br>The Grandmasters only battle you once you have beaten <b>every arena leader</b>. Beat the four of them in order to face their champion."),
	SLAYER("Slayer masters",
		"Slayer masters are tougher than other tamers but a little easier than arena leaders, and ask for their usual OSRS levels. "
			+ "They give as much XP as other tamers, and Slayer points instead of coins and crests, and five times the points for the first win. They never rest, so you can fight them again right away."
			+ "<br><br>Right-click any of them and choose RuneTamer Rewards to trade points for Slayer Orbs, Sanfew Serums, Gilded Shards, held items and the Beer of Wisdom. "
			+ "That gives a party monster 25% of the XP between its level and the next. Drink it outside of battle, from the Food page of the bag."),
	PLACES("Shops, healing and storage",
		"Colored pins mark the people who do something in RuneTamer: yellow for shopkeepers, green for healers, blue for tamers, orange for arena leaders, "
			+ "red for Slayer masters and purple for the Grandmasters and their champion. The plugin settings can hide each kind."
			+ "<br><br>Right-click a shopkeeper and choose the RuneTamer shop option to trade."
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
