package com.runetamer.ui;

import java.awt.Component;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Asks the player to pick one of several texts, which may be HTML.
 */
final class ChoiceDialog
{
	/** Two choices with the same text are still different. */
	private static final class Choice
	{
		private final int index;
		private final String text;

		private Choice(int index, String text)
		{
			this.index = index;
			this.text = text;
		}

		@Override
		public String toString()
		{
			return text;
		}
	}

	private ChoiceDialog()
	{
	}

	/**
	 * Returns the index of the chosen text, or -1 if the player cancelled.
	 */
	static int show(Component parent, String title, String question, List<String> texts)
	{
		if (texts.isEmpty())
		{
			return -1;
		}
		Choice[] choices = new Choice[texts.size()];
		for (int i = 0; i < choices.length; i++)
		{
			choices[i] = new Choice(i, texts.get(i));
		}
		Object chosen = JOptionPane.showInputDialog(WindowOwner.near(parent), question, title, JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
		return chosen == null ? -1 : ((Choice) chosen).index;
	}
}
