package com.runetamer.model;

import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * A rule that makes a save harder. Saves store the names of these constants, so they must not change.
 */
@Getter
@RequiredArgsConstructor
public enum ChallengeRule
{
	PERMADEATH("Permadeath", new Color(200, 70, 75),
		"A monster that is knocked out is gone forever. The memorial remembers it, and its held item returns to your bag."),
	LEVEL_CAP("Level Caps", new Color(80, 150, 230),
		"Your monsters stop gaining XP at the highest level of the next arena, until you earn its crest."),
	ITEM_DROP("Item Drop", new Color(215, 165, 55),
		"Items unlock with crests, and endgame items with the Grandmasters. An Unlock Scroll from a wild elite unlocks one early. "
			+ "This includes real OSRS items: you can't equip, eat or use them while they are locked."),
	UIM("UIM", new Color(165, 170, 180),
		"No storage box, and only one encounter token at a time. You can discard a token that you don't want to fight."),
	YAMA("Yama's Arena", new Color(225, 105, 45),
		"An arena leader only battles you once the Runepedia has every evolution that can be completed by the level of that arena. "
			+ "The Runepedia only shows what the next one asks for, unless you switch it to all monsters."),
	RANDOMIZER("Randomizer", new Color(170, 95, 215),
		"Every kill gives a token for a random monster at the level of what you killed. 1 in 200 is for a random boss, "
			+ "which comes slightly stronger. Fleeing always works.");

	private final String displayName;
	private final Color color;
	private final String description;
}
