package com.runetamer.ui;

import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.ShopRegistry.ShopStock;
import com.runetamer.model.BallTier;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.PlayerSave;
import com.runetamer.service.GameStateManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import lombok.RequiredArgsConstructor;
import net.runelite.client.ui.FontManager;

public class ShopWindow extends JDialog
{
	static final Color BG_DARK = new Color(30, 30, 30);
	private static final Color BG_CARD = new Color(44, 44, 48);
	static final Color ACCENT_GOLD = new Color(235, 185, 65);
	static final Color TEXT_LIGHT = new Color(238, 238, 238);
	static final Color TEXT_MUTED = new Color(180, 180, 180);
	private static final int[] AMOUNTS = {1, 5, 10, 50};

	private enum Filter
	{
		ALL("All"),
		ORBS("Orbs"),
		FOOD("Food & Potions"),
		HELD("Held"),
		SCROLLS("Scrolls");

		private final String text;

		Filter(String text)
		{
			this.text = text;
		}
	}

	private enum Sort
	{
		SHOP("Shop order", null),
		CHEAPEST("Cost: low to high", Comparator.comparingInt(ware -> ware.price)),
		DEAREST("Cost: high to low", Comparator.comparingInt(ware -> -ware.price)),
		FEWEST_CRESTS("Crests: low to high", Comparator.comparingInt(ware -> ware.crests)),
		MOST_CRESTS("Crests: high to low", Comparator.comparingInt(ware -> -ware.crests));

		private final String text;
		/** Null keeps the order. */
		private final Comparator<Ware> order;

		Sort(String text, Comparator<Ware> order)
		{
			this.text = text;
			this.order = order;
		}

		@Override
		public String toString()
		{
			return text;
		}
	}

	/**
	 * An orb or an item that is bought or sold here.
	 */
	@RequiredArgsConstructor
	private static final class Ware
	{
		/** Null for items. */
		private final BallTier orb;
		/** Null for orbs. */
		private final ItemDefinition item;
		private final int price;
		private final int crests;

		private String getName()
		{
			return orb != null ? orb.getDisplayName() : item.getName();
		}

		private Icon getPicture(ItemPictures pictures, Component user)
		{
			return orb != null ? ItemPictures.ofOrb(orb) : pictures.ofItem(item.getId(), user);
		}

		private Filter getFilter()
		{
			if (orb != null)
			{
				return Filter.ORBS;
			}
			switch (item.getCategory())
			{
				case CONSUMABLE:
					return Filter.FOOD;
				case HELD_ITEM:
					return Filter.HELD;
				case TEACHABLE_SCROLL:
					return Filter.SCROLLS;
				default:
					return Filter.ALL;
			}
		}
	}

	private final GameStateManager gameState;
	private final ShopStock stock;
	private final String npcName;
	private final JLabel coinLabel = new JLabel();
	private final JPanel listPanel = new JPanel();
	private final JScrollPane scroll = new JScrollPane(listPanel,
		JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
	private final JToggleButton buyTab = new JToggleButton("Buy", true);
	private final JToggleButton sellTab = new JToggleButton("Sell");
	private final JPanel amountRow = new JPanel(new GridLayout(1, AMOUNTS.length + 1, 6, 0));
	private final JComboBox<Sort> sortBox = new JComboBox<>(Sort.values());
	private final ItemPictures pictures;
	private Filter filter = Filter.ALL;
	private int amount = 1;

	/**
	 * The item search may be null, and there are no pictures of items then.
	 */
	public ShopWindow(Component parent, GameStateManager gameState, String npcName, ShopStock stock, OsrsItemSearch itemSearch)
	{
		super(WindowOwner.of(parent));
		this.gameState = gameState;
		this.npcName = npcName;
		this.stock = stock;
		this.pictures = new ItemPictures(itemSearch == null ? null : itemSearch::getImage);

		setTitle(npcName + " — " + stock.getShopName());
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setSize(550, 600);
		setLocationRelativeTo(WindowOwner.near(parent));

		JPanel root = new JPanel(new BorderLayout(8, 8));
		root.setBackground(BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JPanel header = new JPanel(new BorderLayout());
		header.setBackground(BG_DARK);
		JLabel title = new JLabel(stock.getShopName() + " (" + npcName + ")");
		title.setForeground(ACCENT_GOLD);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
		coinLabel.setForeground(TEXT_LIGHT);
		coinLabel.setFont(coinLabel.getFont().deriveFont(Font.BOLD, 12f));
		header.add(title, BorderLayout.WEST);
		header.add(coinLabel, BorderLayout.EAST);
		JPanel modes = new JPanel(new GridLayout(1, 2, 6, 0));
		amountRow.setBackground(BG_DARK);
		amountRow.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
		amountRow.add(lbl("Amount:", TEXT_MUTED, 12f, Font.PLAIN));
		ButtonGroup amounts = new ButtonGroup();
		for (int option : AMOUNTS)
		{
			JToggleButton button = new JToggleButton("x" + option, option == amount);
			button.setFocusable(false);
			button.addActionListener(e ->
			{
				amount = option;
				rebuild();
			});
			amounts.add(button);
			amountRow.add(button);
		}
		modes.setBackground(BG_DARK);
		modes.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
		ButtonGroup group = new ButtonGroup();
		for (JToggleButton tab : new JToggleButton[]{buyTab, sellTab})
		{
			tab.setFocusable(false);
			tab.addActionListener(e -> rebuildFromTop());
			group.add(tab);
			modes.add(tab);
		}
		JPanel controls = new JPanel(new BorderLayout());
		controls.add(modes, BorderLayout.NORTH);
		controls.add(createFilterRow(), BorderLayout.CENTER);
		controls.add(amountRow, BorderLayout.SOUTH);
		header.add(controls, BorderLayout.SOUTH);
		root.add(header, BorderLayout.NORTH);

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(BG_DARK);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		root.add(scroll, BorderLayout.CENTER);

		JButton close = new JButton("Close");
		close.setFocusable(false);
		close.addActionListener(e -> dispose());
		JPanel bottom = new JPanel();
		bottom.setBackground(BG_DARK);
		bottom.add(close);
		root.add(bottom, BorderLayout.SOUTH);

		setContentPane(root);
		rebuild();
	}

	/**
	 * What kind of things to list, and in which order.
	 */
	private JPanel createFilterRow()
	{
		JPanel filters = new JPanel();
		filters.setLayout(new BoxLayout(filters, BoxLayout.X_AXIS));
		filters.setBackground(BG_DARK);
		ButtonGroup group = new ButtonGroup();
		for (Filter option : Filter.values())
		{
			JToggleButton button = new JToggleButton(option.text, option == filter);
			button.setFocusable(false);
			button.setMargin(new Insets(2, 8, 2, 8));
			button.addActionListener(e ->
			{
				filter = option;
				rebuildFromTop();
			});
			group.add(button);
			filters.add(button);
			filters.add(Box.createHorizontalStrut(5));
		}
		sortBox.setFocusable(false);
		sortBox.addActionListener(e -> rebuildFromTop());
		JPanel sort = new JPanel(new BorderLayout(6, 0));
		sort.setBackground(BG_DARK);
		sort.add(lbl("Sort by", TEXT_MUTED, 13f, Font.PLAIN), BorderLayout.WEST);
		sort.add(sortBox, BorderLayout.CENTER);

		JPanel row = new JPanel(new BorderLayout(0, 6));
		row.setBackground(BG_DARK);
		row.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
		row.add(filters, BorderLayout.NORTH);
		row.add(sort, BorderLayout.CENTER);
		return row;
	}

	private void rebuildFromTop()
	{
		rebuild();
		scroll.getVerticalScrollBar().setValue(0);
	}

	private void rebuild()
	{
		PlayerSave save = gameState.getSave();
		int badges = save.getBadges().size();
		coinLabel.setText(save.getCoins() + " gp  |  " + badges + (badges == 1 ? " crest" : " crests"));
		listPanel.removeAll();
		amountRow.setVisible(buyTab.isSelected());
		if (sellTab.isSelected())
		{
			addSellCards(save);
		}
		else
		{
			addStockCards(save);
		}
		listPanel.revalidate();
		listPanel.repaint();
	}

	/**
	 * Everything in the bag, as any shop buys any item.
	 */
	private void addSellCards(PlayerSave save)
	{
		List<Ware> wares = new ArrayList<>();
		for (BallTier tier : BallTier.values())
		{
			if (save.getBallCount(tier) > 0)
			{
				wares.add(new Ware(tier, null, tier.getSellPrice(), tier.getRequiredBadges()));
			}
		}
		for (ItemDefinition def : ItemRegistry.all())
		{
			if (save.getItemCount(def.getId()) > 0)
			{
				wares.add(new Ware(null, def, def.getSellPrice(), def.getRequiredBadges()));
			}
		}
		if (wares.isEmpty())
		{
			listPanel.add(lbl("Your bag is empty.", TEXT_MUTED, 16f, Font.PLAIN));
			return;
		}
		for (Ware ware : filterAndSort(wares))
		{
			if (ware.orb != null)
			{
				addSellCard(ware, save.getBallCount(ware.orb), ware.orb.getShopPrice() == 0, count -> gameState.sellBall(ware.orb, count));
			}
			else
			{
				addSellCard(ware, save.getItemCount(ware.item.getId()), ware.item.getShopPrice() == 0, count -> gameState.sellItem(ware.item.getId(), count));
			}
		}
	}

	private List<Ware> filterAndSort(List<Ware> wares)
	{
		List<Ware> shown = wares.stream().filter(ware -> filter == Filter.ALL || ware.getFilter() == filter).collect(Collectors.toList());
		Sort sort = (Sort) sortBox.getSelectedItem();
		if (sort.order != null)
		{
			shown.sort(sort.order);
		}
		if (shown.isEmpty())
		{
			listPanel.add(lbl("There is nothing of this kind here.", TEXT_MUTED, 16f, Font.PLAIN));
		}
		return shown;
	}

	private void addSellCard(Ware ware, int count, boolean unique, IntConsumer sell)
	{
		String name = ware.getName();
		int price = ware.price;
		JPanel card = card();
		card.add(info(ware.getPicture(pictures, this), name + " x" + count, price + " gp each"), BorderLayout.CENTER);

		JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
		buttons.setOpaque(false);
		for (int sold : count > 1 ? new int[]{1, count} : new int[]{1})
		{
			JButton button = new JButton(sold == 1 ? "Sell" : "Sell all");
			button.setFocusable(false);
			button.setToolTipText("For " + sold * price + " gp");
			button.addActionListener(e ->
			{
				if (!unique || confirmSale(name, sold, sold * price))
				{
					sell.accept(sold);
					rebuild();
				}
			});
			buttons.add(button);
		}
		card.add(buttons, BorderLayout.EAST);
		listPanel.add(card);
		listPanel.add(Box.createVerticalStrut(5));
	}

	private boolean confirmSale(String name, int count, int coins)
	{
		return JOptionPane.showConfirmDialog(this, "Sell " + count + " x " + name + " for " + coins + " gp?\nShops don't sell this, so you can't buy it back.",
			"Sell", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}

	private void addStockCards(PlayerSave save)
	{
		List<Ware> wares = new ArrayList<>();
		stock.getBalls().forEach(orb -> wares.add(new Ware(orb, null, orb.getShopPrice(), orb.getRequiredBadges())));
		stock.getItemIds().stream().map(ItemRegistry::get).filter(def -> def != null && def.getShopPrice() > 0)
			.forEach(def -> wares.add(new Ware(null, def, def.getShopPrice(), def.getRequiredBadges())));
		for (Ware ware : filterAndSort(wares))
		{
			boolean orb = ware.orb != null;
			int owned = orb ? save.getBallCount(ware.orb) : save.getItemCount(ware.item.getId());
			JButton buy = buyButton(save, ware.price, orb ? ItemLocks.getRequiredCrests(save, ware.orb) : ItemLocks.getRequiredCrests(save, ware.item));
			buy.addActionListener(e ->
			{
				if (orb)
				{
					gameState.buyBall(ware.orb, amount);
				}
				else
				{
					gameState.buyShopItem(ware.item.getId(), amount);
				}
				rebuild();
			});
			JPanel card = card();
			card.add(info(ware.getPicture(pictures, this), ware.getName() + " (Owned: " + owned + ")",
				orb ? ware.orb.getBonusMultiplier() + "x catch rate" : ware.item.getDescription()), BorderLayout.CENTER);
			card.add(buy, BorderLayout.EAST);
			listPanel.add(card);
			listPanel.add(Box.createVerticalStrut(5));
		}
	}

	/**
	 * A button that buys the chosen amount, or a locked one while the player has too few gym badges.
	 */
	private JButton buyButton(PlayerSave save, int price, int requiredBadges)
	{
		boolean unlocked = save.getBadges().size() >= requiredBadges;
		JButton buy = new JButton(unlocked
			? (amount == 1 ? "Buy " : "Buy " + amount + " for ") + price * amount + " gp"
			: "Needs " + requiredBadges + (requiredBadges == 1 ? " crest" : " crests"));
		if (!unlocked)
		{
			buy.setDisabledIcon(new LockIcon(14));
			buy.setIcon(buy.getDisabledIcon());
		}
		buy.setFocusable(false);
		buy.setEnabled(unlocked && save.getCoins() >= price * amount);
		return buy;
	}

	static JPanel card()
	{
		JPanel p = new JPanel(new BorderLayout(8, 0));
		p.setBackground(BG_CARD);
		p.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(65, 65, 65)),
			BorderFactory.createEmptyBorder(7, 8, 7, 8)
		));
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		return p;
	}

	/**
	 * A title above a description, next to a picture unless that is null.
	 */
	static JPanel info(Icon picture, String title, String description)
	{
		JPanel root = new JPanel(new BorderLayout(8, 0));
		root.setOpaque(false);
		if (picture != null)
		{
			JLabel pictureLabel = new JLabel(picture, SwingConstants.CENTER);
			pictureLabel.setPreferredSize(new Dimension(36, 32));
			root.add(pictureLabel, BorderLayout.WEST);
		}
		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);
		info.add(lbl(title, TEXT_LIGHT, 16f, Font.BOLD));
		info.add(lbl("<html><body style='width:175px'>" + description + "</body></html>", TEXT_MUTED, 16f, Font.PLAIN));
		root.add(info, BorderLayout.CENTER);
		return root;
	}

	/**
	 * A label in a smooth font. The RuneScape font of the client is made of pixels and only looks right at its own size of 16.
	 */
	static JLabel smoothLbl(String text, Color color, float size, int style)
	{
		JLabel l = lbl(text, color, size, style);
		l.setFont(smoothFont(size, style));
		return l;
	}

	static Font smoothFont(float size, int style)
	{
		return FontManager.getDefaultFont().deriveFont(style, size);
	}

	static JLabel lbl(String text, Color color, float size, int style)
	{
		JLabel l = new JLabel(text);
		l.setForeground(color);
		l.setFont(l.getFont().deriveFont(style, size));
		return l;
	}
}
