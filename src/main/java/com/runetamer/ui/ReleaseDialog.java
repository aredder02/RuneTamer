package com.runetamer.ui;

import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterInstance;
import com.runetamer.service.GameStateManager;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Asks the player about monsters that leave them forever.
 */
final class ReleaseDialog
{
	private ReleaseDialog()
	{
	}

	/**
	 * Releases a party member if the player is sure. Returns whether it is gone.
	 */
	static boolean release(Component parent, GameStateManager gameState, MonsterInstance mon)
	{
		return confirm(parent, mon) && gameState.release(mon);
	}

	private static boolean confirm(Component parent, MonsterInstance mon)
	{
		String[] options = {"Release forever", "Keep"};
		return JOptionPane.showOptionDialog(WindowOwner.near(parent), "Release " + describe(mon) + "?\nIt is gone forever, and you can't undo this."
				+ (mon.getHeldItemId() == null ? "" : "\nIts held item returns to your bag."),
			"Release", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]) == 0;
	}

	private static String describe(MonsterInstance mon)
	{
		return (mon.isShiny() ? "the radiant " : "") + mon.getDisplayName(SpeciesRegistry.get(mon.getSpeciesId())) + " (Lv." + mon.getLevel() + ")";
	}

	/**
	 * Asks who has to go for the caught monster that has no place, if there is one. It keeps waiting if the player cancels.
	 */
	static void placeWaitingMonster(Component parent, GameStateManager gameState)
	{
		MonsterInstance waiting = gameState.getSave().getWaitingMonster();
		if (waiting == null)
		{
			return;
		}
		List<MonsterInstance> monsters = new ArrayList<>(gameState.getSave().getParty());
		monsters.add(0, waiting);
		List<String> texts = new ArrayList<>();
		for (MonsterInstance mon : monsters)
		{
			texts.add(ColoredText.monster(mon, SpeciesRegistry.get(mon.getSpeciesId())).replace("<html>", mon == waiting ? "<html>(new) " : "<html>"));
		}
		int chosen = ChoiceDialog.show(parent, "No Room", "Your party is full and you have no storage. Who should be released?", texts);
		if (chosen >= 0 && confirm(parent, monsters.get(chosen)))
		{
			gameState.placeWaitingMonster(chosen == 0 ? null : monsters.get(chosen));
		}
	}
}
