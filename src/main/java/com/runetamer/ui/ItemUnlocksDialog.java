package com.runetamer.ui;

import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.PlayerSave;
import com.runetamer.service.GameStateManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import lombok.RequiredArgsConstructor;
import net.runelite.client.ui.components.IconTextField;

/**
 * Shows which items are locked and unlocked in a save with the Item Drop rule, and what unlocks them. Follows the save while it is open.
 */
class ItemUnlocksDialog extends JDialog
{
	private static final Color UNLOCKED = new Color(90, 205, 105);
	private static final Color LOCKED = new Color(235, 160, 80);
	private static final Color BG_LIST = new Color(38, 38, 40);
	private static final Color BG_STRIPE = new Color(46, 46, 50);
	private static final Icon LOCK = new LockIcon(16);
	private static final int ROW_HEIGHT = 38;

	private enum Filter
	{
		ALL("Locked and unlocked"),
		LOCKED("Only locked"),
		UNLOCKED("Only unlocked");

		private final String text;

		Filter(String text)
		{
			this.text = text;
		}

		@Override
		public String toString()
		{
			return text;
		}
	}

	@RequiredArgsConstructor
	private static final class Row
	{
		private final String name;
		/** The step that unlocks the item, see {@link ItemLocks}. */
		private final int step;
		private final boolean unlocked;
		/** Finds the picture once the row is on screen. */
		private final Function<Component, Icon> picture;

		private String describe(PlayerSave save)
		{
			if (!unlocked)
			{
				return (step <= GymRegistry.getBadgeCount() ? "Needs " : "Beat ") + ItemLocks.describeStep(step);
			}
			return step == 0 ? "Unlocked from the start" : "Unlocked";
		}
	}

	/**
	 * One line per item: its picture, its name and its status.
	 */
	private final class RowRenderer extends JPanel implements ListCellRenderer<Row>
	{
		private final JLabel pictureLabel = new JLabel("", JLabel.CENTER);
		private final JLabel nameLabel = ShopWindow.smoothLbl("", ShopWindow.TEXT_LIGHT, 16f, Font.PLAIN);
		private final JLabel statusLabel = ShopWindow.smoothLbl("", ShopWindow.TEXT_MUTED, 14f, Font.PLAIN);

		private RowRenderer()
		{
			super(new BorderLayout(10, 0));
			setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 10));
			pictureLabel.setPreferredSize(new Dimension(38, 32));
			add(pictureLabel, BorderLayout.WEST);
			add(nameLabel, BorderLayout.CENTER);
			add(statusLabel, BorderLayout.EAST);
		}

		@Override
		public Component getListCellRendererComponent(JList<? extends Row> list, Row row, int index, boolean selected, boolean focused)
		{
			setBackground(index % 2 == 0 ? BG_LIST : BG_STRIPE);
			pictureLabel.setIcon(row.picture.apply(list));
			nameLabel.setText(row.name);
			nameLabel.setForeground(row.unlocked ? ShopWindow.TEXT_LIGHT : ShopWindow.TEXT_MUTED);
			statusLabel.setText(row.describe(save));
			statusLabel.setIcon(row.unlocked ? null : LOCK);
			statusLabel.setForeground(row.unlocked ? UNLOCKED : LOCKED);
			return this;
		}
	}

	/**
	 * A list of items with a search and filters. Items that unlock first come first.
	 */
	private final class Page extends JPanel
	{
		private final IconTextField search = new IconTextField();
		private final JComboBox<Filter> filterBox = new JComboBox<>(Filter.values());
		private final JComboBox<String> stepBox = new JComboBox<>();
		private final JLabel info = ShopWindow.smoothLbl("", ShopWindow.TEXT_LIGHT, 14f, Font.PLAIN);
		private final JLabel summary = ShopWindow.smoothLbl("", ShopWindow.ACCENT_GOLD, 15f, Font.BOLD);
		private final JList<Row> list = new JList<>();
		private List<Row> rows = Collections.emptyList();

		private Page()
		{
			super(new BorderLayout(0, 8));
			setBackground(ShopWindow.BG_DARK);
			setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

			search.setIcon(IconTextField.Icon.SEARCH);
			search.setBackground(BG_STRIPE);
			search.setPreferredSize(new Dimension(0, 32));
			search.getDocument().addDocumentListener(new DocumentListener()
			{
				@Override
				public void insertUpdate(DocumentEvent e)
				{
					showRows();
				}

				@Override
				public void removeUpdate(DocumentEvent e)
				{
					showRows();
				}

				@Override
				public void changedUpdate(DocumentEvent e)
				{
				}
			});
			stepBox.addItem("Any unlock");
			stepBox.addItem("From the start");
			for (int step = 1; step <= ItemLocks.LAST_STEP; step++)
			{
				stepBox.addItem(ItemLocks.describeStep(step));
			}
			JPanel boxes = new JPanel(new GridLayout(1, 2, 8, 0));
			boxes.setBackground(ShopWindow.BG_DARK);
			for (JComboBox<?> box : List.of(filterBox, stepBox))
			{
				box.setFont(ShopWindow.smoothFont(14f, Font.PLAIN));
				box.setFocusable(false);
				box.addActionListener(e -> showRows());
				boxes.add(box);
			}
			JPanel controls = new JPanel(new BorderLayout(0, 8));
			controls.setBackground(ShopWindow.BG_DARK);
			controls.add(search, BorderLayout.NORTH);
			controls.add(boxes, BorderLayout.CENTER);
			controls.add(summary, BorderLayout.SOUTH);
			JPanel top = new JPanel(new BorderLayout(0, 8));
			top.setBackground(ShopWindow.BG_DARK);
			top.add(info, BorderLayout.NORTH);
			top.add(controls, BorderLayout.CENTER);

			list.setBackground(BG_LIST);
			list.setFocusable(false);
			list.setCellRenderer(new RowRenderer());
			// Measuring thousands of rows would take long
			list.setFixedCellHeight(ROW_HEIGHT);
			list.setFixedCellWidth(100);
			JScrollPane scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
			scroll.setPreferredSize(new Dimension(620, 440));
			add(top, BorderLayout.NORTH);
			add(scroll, BorderLayout.CENTER);
		}

		private void setRows(List<Row> all)
		{
			rows = all;
			rows.sort(Comparator.comparingInt((Row row) -> row.step).thenComparing(row -> row.name));
			showRows();
		}

		private void showRows()
		{
			String query = search.getText().trim().toLowerCase(Locale.ROOT);
			Filter filter = (Filter) filterBox.getSelectedItem();
			int step = stepBox.getSelectedIndex() - 1;
			List<Row> shown = rows.stream()
				.filter(row -> filter == Filter.ALL || row.unlocked == (filter == Filter.UNLOCKED))
				.filter(row -> step < 0 || row.step == step)
				.filter(row -> row.name.toLowerCase(Locale.ROOT).contains(query))
				.collect(Collectors.toList());
			list.setListData(shown.toArray(new Row[0]));
			summary.setText("Unlocked: " + rows.stream().filter(row -> row.unlocked).count() + " of " + rows.size() + "      Shown: " + shown.size());
		}
	}

	private final GameStateManager gameState;
	private final PlayerSave save;
	private final ItemPictures pictures;
	private final Runnable saveListener = () -> SwingUtilities.invokeLater(this::followSave);
	private final Page ownPage = new Page();
	private final Page osrsPage = new Page();
	private List<OsrsItemSearch.OsrsItem> osrsItems = Collections.emptyList();
	private String shownState;

	ItemUnlocksDialog(Component parent, GameStateManager gameState, OsrsItemSearch itemSearch)
	{
		super(WindowOwner.of(parent), "Item Unlocks");
		this.gameState = gameState;
		this.save = gameState.getSave();
		this.pictures = new ItemPictures(itemSearch::getImage);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JTabbedPane tabs = new JTabbedPane();
		tabs.setFont(ShopWindow.smoothFont(14f, Font.BOLD));
		tabs.addTab("RuneTamer items", ownPage);
		tabs.addTab("OSRS items", osrsPage);
		setContentPane(tabs);
		followSave();
		pack();
		setLocationRelativeTo(WindowOwner.near(parent));
		gameState.addListener(saveListener);
		itemSearch.listTradeables(items ->
		{
			osrsItems = items;
			refreshOsrs();
		});
	}

	@Override
	public void dispose()
	{
		gameState.removeListener(saveListener);
		super.dispose();
	}

	/**
	 * Updates the lists if the save changed in a way that matters, and closes the window once the player leaves the save.
	 */
	private void followSave()
	{
		if (gameState.getSave() != save || !save.hasRule(ChallengeRule.ITEM_DROP))
		{
			dispose();
			return;
		}
		String state = save.getBadges().size() + " " + save.getEliteFourDefeated().size() + " " + save.getUnlockedItems().size()
			+ " " + save.getUnlockedOsrsItems().size();
		if (!state.equals(shownState))
		{
			shownState = state;
			refreshOwn();
			refreshOsrs();
		}
	}

	private static String wrap(String text)
	{
		return "<html><body style='width:440px'>" + text + "</body></html>";
	}

	private void refreshOwn()
	{
		List<Row> rows = new ArrayList<>();
		for (BallTier orb : BallTier.values())
		{
			rows.add(new Row(orb.getDisplayName(), orb.getRequiredBadges(), ItemLocks.isUnlocked(save, orb), user -> ItemPictures.ofOrb(orb)));
		}
		for (ItemDefinition item : ItemRegistry.all())
		{
			rows.add(new Row(item.getName(), ItemLocks.getStep(item), ItemLocks.isUnlocked(save, item), user -> pictures.ofItem(item.getId(), user)));
		}
		ownPage.info.setText(wrap("The items of your RuneTamer bag. Each one unlocks with a number of crests, and the best ones with the Grandmasters."));
		ownPage.setRows(rows);
	}

	private void refreshOsrs()
	{
		List<Row> rows = new ArrayList<>();
		for (OsrsItemSearch.OsrsItem item : osrsItems)
		{
			rows.add(new Row(item.getName(), ItemLocks.getStep(item.getItemId(), item.getValue()),
				ItemLocks.isOsrsItemUnlocked(save, item.getItemId(), item.getValue()), user -> pictures.ofOsrsItem(item.getItemId(), user)));
		}
		osrsPage.info.setText(wrap(osrsItems.isEmpty() ? "Looking up all items..."
			: "Every tradeable item. Items of a higher store value need more crests, and endgame items need Grandmasters. " + describeNext(rows)));
		osrsPage.setRows(rows);
	}

	/**
	 * What the next step gives the player.
	 */
	private String describeNext(List<Row> rows)
	{
		int crests = save.getBadges().size();
		int next = (crests < GymRegistry.getBadgeCount() ? crests : crests + save.getEliteFourDefeated().size()) + 1;
		if (next > ItemLocks.LAST_STEP)
		{
			return "You have unlocked all of them.";
		}
		return "<b>" + (next <= GymRegistry.getBadgeCount() ? "Your next crest" : ItemLocks.describeStep(next)) + " unlocks "
			+ rows.stream().filter(row -> row.step == next && !row.unlocked).count() + " more.</b>";
	}
}
