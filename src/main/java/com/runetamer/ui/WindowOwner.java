package com.runetamer.ui;

import java.awt.Component;
import java.awt.Window;
import javax.swing.SwingUtilities;

/**
 * Finds the window that the plugin's windows belong to. They stay above their owner, but not above other programs.
 */
final class WindowOwner
{
	private WindowOwner()
	{
	}

	/**
	 * The window that a dialog opened from the component appears in the middle of. Parts of the sidebar are no good for that,
	 * as they can be much taller than the screen. Null stands for the screen.
	 */
	static Window near(Component component)
	{
		return component == null || component instanceof Window ? (Window) component : SwingUtilities.getWindowAncestor(component);
	}

	/**
	 * The main window that a component is in, or null if it is in none.
	 */
	static Window of(Component component)
	{
		Window window = near(component);
		while (window != null && window.getOwner() != null)
		{
			window = window.getOwner();
		}
		return window;
	}
}
