package com.runetamer.ui;

import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.StatusCondition;
import java.awt.Color;

/**
 * One-line descriptions for menus and lists, as HTML with the colours that the rest of the plugin uses.
 */
final class ColoredText
{
	private static final Color HP_HIGH = new Color(90, 205, 105);
	private static final Color HP_MIDDLE = new Color(235, 195, 65);
	private static final Color HP_LOW = new Color(240, 90, 80);

	private ColoredText()
	{
	}

	/**
	 * The name and level of a monster, and in colour its HP and status condition.
	 */
	static String monster(MonsterInstance mon, MonsterSpecies species)
	{
		return "<html>" + mon.getDisplayName(species) + " Lv." + mon.getLevel() + "&nbsp; " + hp(mon, species) + status(mon, "&nbsp; ") + "</html>";
	}

	/**
	 * The status condition of a monster in its colour behind the given separator, or nothing if it is healthy.
	 */
	static String status(MonsterInstance mon, String separator)
	{
		StatusCondition status = mon.getStatus();
		return status == StatusCondition.NONE || mon.isFainted() ? "" : separator + color(status.getColor(), status.getDisplayName());
	}

	static String move(Move move)
	{
		// Status moves describe their effects instead of a power
		String kind = move.getCategory() == MoveCategory.STATUS ? "" : move.getCategory().getDisplayName() + ", ";
		return "<html>" + move.getName() + "&nbsp; " + move.getType().getColoredHtml() + "&nbsp; "
			+ kind + move.describePower() + "</html>";
	}

	private static String hp(MonsterInstance mon, MonsterSpecies species)
	{
		if (mon.isFainted())
		{
			return color(HP_LOW, "Knocked out");
		}
		int maxHp = mon.getMaxHp(species);
		double share = (double) mon.getCurrentHp() / maxHp;
		return color(share > 0.5 ? HP_HIGH : share > 0.25 ? HP_MIDDLE : HP_LOW, mon.getCurrentHp() + "/" + maxHp + " HP");
	}

	static String color(Color color, String text)
	{
		return String.format("<font color='#%06x'>%s</font>", color.getRGB() & 0xFFFFFF, text);
	}
}
