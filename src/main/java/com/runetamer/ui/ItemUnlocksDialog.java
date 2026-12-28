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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import lombok.Value;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Shows which items are locked and unlocked in a save with the Item Drop rule. Follows the save while it is open.
 */
class ItemUnlocksDialog extends JDialog
{
	private static final int MIN_QUERY_LENGTH = 3;
	private static final Color UNLOCKED = new Color(90, 205, 105);
	private static final Color LOCKED = new Color(225, 150, 70);
	private static final Color BG_LIST = new Color(38, 38, 40);
	private static final Color BG_STRIPE = new Color(44, 44, 48);
	private static final Icon LOCK = new LockIcon(14);

	private enum Filter
	{
		ALL("All items"),
		LOCKED("Locked"),
		UNLOCKED("Unlocked");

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

	@Value
	private static class Row
	{
		String name;
		boolean locked;
		/** What unlocks the item, or how it was unlocked. */
		String status;
		/** The OSRS item to show a picture of, or -1. */
		int itemId;
	}

	/**
	 * One line per item: its picture, its name and its status.
	 */
	private final class RowRenderer extends JPanel implements ListCellRenderer<Row>
	{
		private final JLabel nameLabel = ShopWindow.lbl("", ShopWindow.TEXT_LIGHT, 14f, Font.PLAIN);
		private final JLabel statusLabel = ShopWindow.lbl("", ShopWindow.TEXT_MUTED, 13f, Font.PLAIN);

		private RowRenderer()
		{
			super(new BorderLayout(8, 0));
			setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
			nameLabel.setIconTextGap(8);
			add(nameLabel, BorderLayout.CENTER);
			add(statusLabel, BorderLayout.EAST);
		}

		@Override
		public Component getListCellRendererComponent(JList<? extends Row> list, Row row, int index, boolean selected, boolean focused)
		{
			setBackground(index % 2 == 0 ? BG_LIST : BG_STRIPE);
			nameLabel.setText(row.getName());
			nameLabel.setForeground(row.isLocked() ? ShopWindow.TEXT_MUTED : ShopWindow.TEXT_LIGHT);
			nameLabel.setIcon(row.getItemId() < 0 ? null : getImage(row.getItemId(), list));
			statusLabel.setText(row.getStatus());
			statusLabel.setIcon(row.isLocked() ? LOCK : null);
			statusLabel.setForeground(row.isLocked() ? LOCKED : UNLOCKED);
			return this;
		}
	}

	private final GameStateManager gameState;
	private final OsrsItemSearch itemSearch;
	private final PlayerSave save;
	private final Runnable saveListener = () -> SwingUtilities.invokeLater(this::followSave);
	private final Map<Integer, Icon> images = new HashMap<>();

	private final JTextField ownSearch = new JTextField();
	private final JComboBox<Filter> ownFilter = new JComboBox<>(Filter.values());
	private final JLabel ownSummary = ShopWindow.lbl("", ShopWindow.ACCENT_GOLD, 14f, Font.BOLD);
	private final DefaultListModel<Row> ownRows = new DefaultListModel<>();

	private final JTextField osrsSearch = new JTextField();
	private final JLabel freeLabel = ShopWindow.lbl("", ShopWindow.TEXT_LIGHT, 13f, Font.PLAIN);
	private final JLabel osrsSummary = ShopWindow.lbl("", ShopWindow.ACCENT_GOLD, 14f, Font.BOLD);
	private final DefaultListModel<Row> osrsRows = new DefaultListModel<>();
	/** Answers to older requests are ignored. */
	private int osrsRequest;
	private String shownState;

	ItemUnlocksDialog(Component parent, GameStateManager gameState, OsrsItemSearch itemSearch)
	{
		super(WindowOwner.of(parent), "Item Unlocks");
		this.gameState = gameState;
		this.itemSearch = itemSearch;
		this.save = gameState.getSave();
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		onChange(ownSearch, this::refreshOwn);
		onChange(osrsSearch, this::refreshOsrs);
		ownFilter.setFocusable(false);
		ownFilter.addActionListener(e -> refreshOwn());

		JPanel ownControls = createPanel();
		ownControls.add(ownSummary, BorderLayout.NORTH);
		ownControls.add(ownSearch, BorderLayout.CENTER);
		ownControls.add(ownFilter, BorderLayout.EAST);
		JPanel osrsControls = createPanel();
		osrsControls.add(freeLabel, BorderLayout.NORTH);
		osrsControls.add(osrsSearch, BorderLayout.CENTER);
		osrsControls.add(osrsSummary, BorderLayout.SOUTH);

		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("RuneTamer items", createPage(ownControls, ownRows));
		tabs.addTab("OSRS items", createPage(osrsControls, osrsRows));
		setContentPane(tabs);
		followSave();
		pack();
		setLocationRelativeTo(parent);
		gameState.addListener(saveListener);
	}

	@Override
	public void dispose()
	{
		gameState.removeListener(saveListener);
		super.dispose();
	}

	private static JPanel createPanel()
	{
		JPanel panel = new JPanel(new BorderLayout(6, 6));
		panel.setBackground(ShopWindow.BG_DARK);
		return panel;
	}

	private JPanel createPage(JPanel controls, DefaultListModel<Row> rows)
	{
		JList<Row> list = new JList<>(rows);
		list.setBackground(BG_LIST);
		list.setFocusable(false);
		list.setCellRenderer(new RowRenderer());
		JScrollPane scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setPreferredSize(new Dimension(460, 400));
		JPanel page = createPanel();
		page.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		page.add(controls, BorderLayout.NORTH);
		page.add(scroll, BorderLayout.CENTER);
		return page;
	}

	private static void onChange(JTextField field, Runnable listener)
	{
		field.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				listener.run();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				listener.run();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
			}
		});
	}

	private Icon getImage(int itemId, JList<?> list)
	{
		return images.computeIfAbsent(itemId, id ->
		{
			AsyncBufferedImage image = itemSearch.getImage(id);
			image.onLoaded(list::repaint);
			return new ImageIcon(image);
		});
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
		String state = save.getBadges().size() + " " + save.getUnlockedItems().size() + " " + save.getUnlockedOsrsItems().size();
		if (!state.equals(shownState))
		{
			shownState = state;
			refreshOwn();
			refreshOsrs();
		}
	}

	private static String getQuery(JTextField field)
	{
		return field.getText().trim().toLowerCase(Locale.ROOT);
	}

	private void refreshOwn()
	{
		List<Row> all = new ArrayList<>();
		for (BallTier orb : BallTier.values())
		{
			all.add(createOwnRow(orb.getDisplayName(), ItemLocks.isUnlocked(save, orb), ItemLocks.describeLock(orb.getRequiredBadges())));
		}
		for (ItemDefinition item : ItemRegistry.all())
		{
			all.add(createOwnRow(item.getName(), ItemLocks.isUnlocked(save, item), ItemLocks.describeLock(item)));
		}
		ownSummary.setText("Unlocked: " + all.stream().filter(row -> !row.isLocked()).count() + " / " + all.size());

		String query = getQuery(ownSearch);
		Filter filter = (Filter) ownFilter.getSelectedItem();
		ownRows.clear();
		all.stream()
			.filter(row -> filter == Filter.ALL || row.isLocked() == (filter == Filter.LOCKED))
			.filter(row -> row.getName().toLowerCase(Locale.ROOT).contains(query))
			.forEach(ownRows::addElement);
	}

	private static Row createOwnRow(String name, boolean unlocked, String lock)
	{
		return new Row(name, !unlocked, unlocked ? "Unlocked" : lock, -1);
	}

	/**
	 * Shows what matches the search, or everything that was unlocked while there is none.
	 */
	private void refreshOsrs()
	{
		int crests = save.getBadges().size();
		freeLabel.setText("<html><body style='width:330px'>" + describeFreeItems(crests)
			+ " Others unlock when a monster drops them.<br>Type at least " + MIN_QUERY_LENGTH + " letters to look up any tradeable item.</body></html>");
		int request = ++osrsRequest;
		String query = getQuery(osrsSearch);
		if (query.length() >= MIN_QUERY_LENGTH)
		{
			itemSearch.search(query, false, results -> showOsrs(request, "Found: ", results));
		}
		else
		{
			itemSearch.listUnlocked(results -> showOsrs(request, "Unlocked by drops and scrolls: ", results));
		}
	}

	private static String describeFreeItems(int crests)
	{
		if (crests >= GymRegistry.getBadgeCount())
		{
			return "You have every crest, so all items are free to use.";
		}
		int next = ItemLocks.getFreeValue(crests + 1);
		return String.format(Locale.ENGLISH, "Items with a store value of up to <b>%,d</b> are free to use. Your next crest %s.", ItemLocks.getFreeValue(crests),
			next == Integer.MAX_VALUE ? "frees all items" : String.format(Locale.ENGLISH, "raises that to <b>%,d</b>", next));
	}

	private void showOsrs(int request, String title, List<OsrsItemSearch.Result> results)
	{
		if (request != osrsRequest)
		{
			return;
		}
		osrsSummary.setText(title + results.size());
		osrsRows.clear();
		for (OsrsItemSearch.Result result : results)
		{
			osrsRows.addElement(new Row(result.getName(), result.isLocked(), describe(result), result.getItemId()));
		}
	}

	private String describe(OsrsItemSearch.Result result)
	{
		if (result.isLocked())
		{
			return "Needs a drop or " + result.getFreeCrests() + (result.getFreeCrests() == 1 ? " crest" : " crests");
		}
		return save.getUnlockedOsrsItems().contains(result.getItemId()) ? "Unlocked" : "Free to use";
	}
}
