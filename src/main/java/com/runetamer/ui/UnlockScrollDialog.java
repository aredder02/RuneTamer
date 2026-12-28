package com.runetamer.ui;

import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.model.*;
import com.runetamer.service.GameStateManager;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.BooleanSupplier;
import javax.swing.*;
import lombok.RequiredArgsConstructor;

/**
 * Lets the player pick the item that an Unlock Scroll unlocks.
 */
class UnlockScrollDialog extends JDialog
{
	private static final int MIN_QUERY_LENGTH = 3;
	private static final int MAX_OSRS_RESULTS = 60;

	@RequiredArgsConstructor
	private static final class Choice
	{
		private final String name;
		private final String detail;
		/** Uses up the scroll. */
		private final BooleanSupplier unlock;

		@Override
		public String toString()
		{
			return "<html>" + name + " <font color='#a0a0a0'>" + detail + "</font></html>";
		}
	}

	private final GameStateManager gameState;
	private List<OsrsItemSearch.OsrsItem> osrsItems = Collections.emptyList();
	private final JTextField searchField = new JTextField();
	private final DefaultListModel<Choice> model = new DefaultListModel<>();
	private final JList<Choice> list = new JList<>(model);
	private final JButton unlockButton = new JButton("Unlock");

	UnlockScrollDialog(Component parent, GameStateManager gameState, OsrsItemSearch itemSearch)
	{
		super(WindowOwner.of(parent), "Unlock Scroll");
		this.gameState = gameState;
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		Ui.onChange(searchField.getDocument(), this::search);
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setBackground(new Color(38, 38, 40));
		list.setFont(Ui.smoothFont(15f, Font.PLAIN));
		searchField.setFont(Ui.smoothFont(15f, Font.PLAIN));
		list.addListSelectionListener(e -> unlockButton.setEnabled(list.getSelectedValue() != null));
		unlockButton.setEnabled(false);
		Ui.setUp(unlockButton, this::unlock);

		JLabel intro = Ui.smoothLabel(Ui.wrap(330, "Pick <b>any one item</b> to unlock. You also receive one of it if it is a RuneTamer item. "
			+ "Type at least " + MIN_QUERY_LENGTH + " letters to find real OSRS items as well."), Ui.TEXT_LIGHT, 14f, Font.PLAIN);
		JScrollPane scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setPreferredSize(new Dimension(470, 380));
		search();
		Ui.open(this, parent, Ui.root(8, Ui.stack(6, intro, null, searchField), scroll, unlockButton));
		itemSearch.listTradeables(items ->
		{
			osrsItems = items;
			search();
		});
	}

	private void search()
	{
		String query = searchField.getText().trim().toLowerCase(Locale.ROOT);
		model.clear();
		findOwnItems(query).forEach(model::addElement);
		if (query.length() >= MIN_QUERY_LENGTH)
		{
			osrsItems.stream()
				.filter(item -> item.getName().toLowerCase(Locale.ROOT).contains(query))
				.filter(item -> !ItemLocks.isOsrsItemUnlocked(gameState.getSave(), item.getItemId(), item.getValue()))
				.limit(MAX_OSRS_RESULTS)
				.forEach(item -> model.addElement(new Choice(item.getName(), "OSRS item", () -> gameState.useUnlockScroll(item.getItemId()))));
		}
	}

	private List<Choice> findOwnItems(String query)
	{
		PlayerSave save = gameState.getSave();
		List<Choice> choices = new ArrayList<>();
		for (BallTier orb : BallTier.values())
		{
			if (!ItemLocks.isUnlocked(save, orb) && orb.getDisplayName().toLowerCase(Locale.ROOT).contains(query))
			{
				choices.add(new Choice(orb.getDisplayName(), "RuneTamer orb", () -> gameState.useUnlockScroll(orb)));
			}
		}
		for (ItemDefinition item : ItemRegistry.all())
		{
			if (!ItemLocks.isUnlocked(save, item) && item.getName().toLowerCase(Locale.ROOT).contains(query))
			{
				choices.add(new Choice(item.getName(), "RuneTamer: " + item.getDescription(), () -> gameState.useUnlockScroll(item)));
			}
		}
		return choices;
	}

	private void unlock()
	{
		Choice choice = list.getSelectedValue();
		if (choice == null || JOptionPane.showConfirmDialog(this, "Use the scroll to unlock " + choice.name + "?", "Unlock Scroll",
			JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
		{
			return;
		}
		if (choice.unlock.getAsBoolean())
		{
			dispose();
		}
	}
}
