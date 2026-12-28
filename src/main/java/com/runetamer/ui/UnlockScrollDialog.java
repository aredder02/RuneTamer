package com.runetamer.ui;

import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.PlayerSave;
import com.runetamer.service.GameStateManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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

		searchField.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				search();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				search();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
			}
		});
		list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		list.setBackground(new Color(38, 38, 40));
		list.setFont(ShopWindow.smoothFont(15f, Font.PLAIN));
		searchField.setFont(ShopWindow.smoothFont(15f, Font.PLAIN));
		list.addListSelectionListener(e -> unlockButton.setEnabled(list.getSelectedValue() != null));
		unlockButton.setEnabled(false);
		unlockButton.setFocusable(false);
		unlockButton.addActionListener(e -> unlock());

		JPanel top = new JPanel(new BorderLayout(0, 6));
		top.setBackground(ShopWindow.BG_DARK);
		top.add(ShopWindow.smoothLbl("<html><body style='width:330px'>Pick <b>any one item</b> to unlock. You also receive one of it if it is a RuneTamer item. "
			+ "Type at least " + MIN_QUERY_LENGTH + " letters to find real OSRS items as well.</body></html>", ShopWindow.TEXT_LIGHT, 14f, Font.PLAIN), BorderLayout.NORTH);
		top.add(searchField, BorderLayout.SOUTH);

		JScrollPane scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setPreferredSize(new Dimension(470, 380));
		JPanel root = new JPanel(new BorderLayout(0, 8));
		root.setBackground(ShopWindow.BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(top, BorderLayout.NORTH);
		root.add(scroll, BorderLayout.CENTER);
		root.add(unlockButton, BorderLayout.SOUTH);
		setContentPane(root);
		search();
		pack();
		setLocationRelativeTo(WindowOwner.near(parent));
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
