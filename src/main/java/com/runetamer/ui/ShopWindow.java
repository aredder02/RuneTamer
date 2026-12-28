package com.runetamer.ui;

import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.ShopRegistry.ShopStock;
import com.runetamer.model.*;
import com.runetamer.service.GameStateManager;
import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;
import javax.swing.*;
import lombok.RequiredArgsConstructor;

public class ShopWindow extends JDialog
{
	private static final int[] AMOUNTS = {1, 5, 10, 50};

	@RequiredArgsConstructor
	private enum Filter
	{
		ALL("All"),
		ORBS("Orbs"),
		FOOD("Food & Potions"),
		HELD("Held"),
		SCROLLS("Scrolls");

		private final String text;
	}

	@RequiredArgsConstructor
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
	private final JLabel coinLabel = Ui.label("", Ui.TEXT_LIGHT, 12f, Font.BOLD);
	private final JPanel listPanel = Ui.column(new JPanel(), Ui.BG_DARK);
	private final JScrollPane scroll = Ui.scrollList(listPanel, BorderFactory.createLineBorder(Ui.LINE));
	private final JToggleButton buyTab = new JToggleButton("Buy", true);
	private final JToggleButton sellTab = new JToggleButton("Sell");
	private final JPanel amountRow = Ui.panel(new GridLayout(1, AMOUNTS.length + 1, 6, 0), Ui.BG_DARK);
	private final JComboBox<Sort> sortBox = new JComboBox<>(Sort.values());
	private final ItemPictures pictures;
	private Filter filter = Filter.ALL;
	private int amount = 1;

	/**
	 * The item search may be null, and there are no pictures of items then.
	 */
	public ShopWindow(Component parent, GameStateManager gameState, String npcName, ShopStock stock, OsrsItemSearch itemSearch)
	{
		super(WindowOwner.of(parent), npcName + " — " + stock.getShopName());
		this.gameState = gameState;
		this.stock = stock;
		this.pictures = new ItemPictures(itemSearch == null ? null : itemSearch::getImage);

		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setSize(550, 600);
		setLocationRelativeTo(WindowOwner.near(parent));

		JPanel header = Ui.panel(new BorderLayout(), Ui.BG_DARK);
		header.add(Ui.label(stock.getShopName() + " (" + npcName + ")", Ui.GOLD, 15f, Font.BOLD), BorderLayout.WEST);
		header.add(coinLabel, BorderLayout.EAST);
		amountRow.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
		amountRow.add(Ui.label("Amount:", Ui.TEXT_MUTED, 12f, Font.PLAIN));
		ButtonGroup amounts = new ButtonGroup();
		for (int option : AMOUNTS)
		{
			amountRow.add(toggle(new JToggleButton("x" + option, option == amount), amounts, () ->
			{
				amount = option;
				rebuild();
			}));
		}
		JPanel modes = Ui.panel(new GridLayout(1, 2, 6, 0), Ui.BG_DARK);
		modes.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
		ButtonGroup group = new ButtonGroup();
		modes.add(toggle(buyTab, group, this::rebuildFromTop));
		modes.add(toggle(sellTab, group, this::rebuildFromTop));
		header.add(Ui.stack(0, modes, createFilterRow(), amountRow), BorderLayout.SOUTH);

		JPanel bottom = Ui.panel(new FlowLayout(), Ui.BG_DARK);
		bottom.add(Ui.button("Close", this::dispose));
		setContentPane(Ui.root(8, header, scroll, bottom));
		rebuild();
	}

	private static JToggleButton toggle(JToggleButton button, ButtonGroup group, Runnable onClick)
	{
		button.setFocusable(false);
		button.addActionListener(e -> onClick.run());
		group.add(button);
		return button;
	}

	/**
	 * What kind of things to list, and in which order.
	 */
	private JPanel createFilterRow()
	{
		JPanel filters = new JPanel();
		filters.setLayout(new BoxLayout(filters, BoxLayout.X_AXIS));
		filters.setBackground(Ui.BG_DARK);
		ButtonGroup group = new ButtonGroup();
		for (Filter option : Filter.values())
		{
			JToggleButton button = toggle(new JToggleButton(option.text, option == filter), group, () ->
			{
				filter = option;
				rebuildFromTop();
			});
			button.setMargin(new Insets(2, 8, 2, 8));
			filters.add(button);
			filters.add(Box.createHorizontalStrut(5));
		}
		sortBox.setFocusable(false);
		sortBox.addActionListener(e -> rebuildFromTop());
		JPanel sort = Ui.panel(new BorderLayout(6, 0), Ui.BG_DARK);
		sort.add(Ui.label("Sort by", Ui.TEXT_MUTED, 13f, Font.PLAIN), BorderLayout.WEST);
		sort.add(sortBox, BorderLayout.CENTER);

		JPanel row = Ui.stack(6, filters, sort, null);
		row.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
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
		Ui.refresh(listPanel);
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
			listPanel.add(Ui.label("Your bag is empty.", Ui.TEXT_MUTED, 16f, Font.PLAIN));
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
			listPanel.add(Ui.label("There is nothing of this kind here.", Ui.TEXT_MUTED, 16f, Font.PLAIN));
		}
		return shown;
	}

	private void addSellCard(Ware ware, int count, boolean unique, IntConsumer sell)
	{
		String name = ware.getName();
		int price = ware.price;
		JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
		buttons.setOpaque(false);
		for (int sold : count > 1 ? new int[]{1, count} : new int[]{1})
		{
			JButton button = Ui.button(sold == 1 ? "Sell" : "Sell all", () ->
			{
				if (!unique || confirmSale(name, sold, sold * price))
				{
					sell.accept(sold);
					rebuild();
				}
			});
			button.setToolTipText("For " + sold * price + " gp");
			buttons.add(button);
		}
		Ui.add(listPanel, Ui.card(Ui.info(ware.getPicture(pictures, this), name + " x" + count, price + " gp each"), buttons), 5);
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
			Ui.add(listPanel, Ui.card(Ui.info(ware.getPicture(pictures, this), ware.getName() + " (Owned: " + owned + ")",
				orb ? ware.orb.getBonusMultiplier() + "x catch rate" : ware.item.getDescription()), buy), 5);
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
}
