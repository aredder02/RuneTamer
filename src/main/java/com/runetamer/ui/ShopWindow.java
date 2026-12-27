package com.runetamer.ui;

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
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;

public class ShopWindow extends JDialog
{
	private static final Color BG_DARK = new Color(30, 30, 30);
	private static final Color BG_CARD = new Color(44, 44, 48);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color TEXT_LIGHT = new Color(238, 238, 238);
	private static final Color TEXT_MUTED = new Color(180, 180, 180);

	private final GameStateManager gameState;
	private final ShopStock stock;
	private final String npcName;
	private final JLabel coinLabel = new JLabel();
	private final JPanel listPanel = new JPanel();
	private final JScrollPane scroll = new JScrollPane(listPanel,
		JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
	private final JToggleButton buyTab = new JToggleButton("Buy", true);
	private final JToggleButton sellTab = new JToggleButton("Sell");

	public ShopWindow(Component parent, GameStateManager gameState, String npcName, ShopStock stock)
	{
		super();
		this.gameState = gameState;
		this.npcName = npcName;
		this.stock = stock;

		setTitle(npcName + " — " + stock.getShopName());
		setAlwaysOnTop(true);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setSize(420, 480);
		setLocationRelativeTo(parent);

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
		modes.setBackground(BG_DARK);
		modes.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
		ButtonGroup group = new ButtonGroup();
		for (JToggleButton tab : new JToggleButton[]{buyTab, sellTab})
		{
			tab.setFocusable(false);
			tab.addActionListener(e ->
			{
				rebuild();
				scroll.getVerticalScrollBar().setValue(0);
			});
			group.add(tab);
			modes.add(tab);
		}
		header.add(modes, BorderLayout.SOUTH);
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

	private void rebuild()
	{
		PlayerSave save = gameState.getSave();
		int badges = save.getBadges().size();
		coinLabel.setText(save.getCoins() + " gp  |  " + badges + (badges == 1 ? " badge" : " badges"));
		listPanel.removeAll();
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
		for (BallTier tier : BallTier.values())
		{
			if (save.getBallCount(tier) > 0)
			{
				addSellCard(tier.getDisplayName(), save.getBallCount(tier), tier.getSellPrice(), tier.getShopPrice() == 0,
					amount -> gameState.sellBall(tier, amount));
			}
		}
		for (ItemDefinition def : ItemRegistry.all())
		{
			if (save.getItemCount(def.getId()) > 0)
			{
				addSellCard(def.getName(), save.getItemCount(def.getId()), def.getSellPrice(), def.getShopPrice() == 0,
					amount -> gameState.sellItem(def.getId(), amount));
			}
		}
		if (listPanel.getComponentCount() == 0)
		{
			listPanel.add(lbl("Your bag is empty.", TEXT_MUTED, 16f, Font.PLAIN));
		}
	}

	private void addSellCard(String name, int count, int price, boolean unique, IntConsumer sell)
	{
		JPanel card = card();
		JPanel info = new JPanel();
		info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
		info.setOpaque(false);
		info.add(lbl(name + " x" + count, TEXT_LIGHT, 16f, Font.BOLD));
		info.add(lbl(price + " gp each", TEXT_MUTED, 16f, Font.PLAIN));
		card.add(info, BorderLayout.CENTER);

		JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
		buttons.setOpaque(false);
		for (int amount : count > 1 ? new int[]{1, count} : new int[]{1})
		{
			JButton button = new JButton(amount == 1 ? "Sell" : "Sell all");
			button.setFocusable(false);
			button.setToolTipText("For " + amount * price + " gp");
			button.addActionListener(e ->
			{
				if (!unique || confirmSale(name, amount, amount * price))
				{
					sell.accept(amount);
					rebuild();
				}
			});
			buttons.add(button);
		}
		card.add(buttons, BorderLayout.EAST);
		listPanel.add(card);
		listPanel.add(Box.createVerticalStrut(5));
	}

	private boolean confirmSale(String name, int amount, int coins)
	{
		return JOptionPane.showConfirmDialog(this, "Sell " + amount + " x " + name + " for " + coins + " gp?\nShops don't sell this, so you can't buy it back.",
			"Sell", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}

	private void addStockCards(PlayerSave save)
	{
		if (!stock.getBalls().isEmpty())
		{
			listPanel.add(section("RuneBalls"));
			listPanel.add(Box.createVerticalStrut(4));
			for (BallTier tier : stock.getBalls())
			{
				JPanel card = card();
				JPanel info = new JPanel();
				info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
				info.setOpaque(false);
				info.add(lbl(tier.getDisplayName() + " (Owned: " + save.getBallCount(tier) + ")", TEXT_LIGHT, 16f, Font.BOLD));
				info.add(lbl(tier.getBonusMultiplier() + "x catch rate", TEXT_MUTED, 16f, Font.PLAIN));
				card.add(info, BorderLayout.CENTER);

				JButton buy = buyButton(save, tier.getShopPrice(), tier.getRequiredBadges());
				buy.addActionListener(e ->
				{
					gameState.buyBall(tier);
					rebuild();
				});
				card.add(buy, BorderLayout.EAST);
				listPanel.add(card);
				listPanel.add(Box.createVerticalStrut(5));
			}
		}

		if (!stock.getItemIds().isEmpty())
		{
			listPanel.add(Box.createVerticalStrut(6));
			listPanel.add(section("Items & Scrolls"));
			listPanel.add(Box.createVerticalStrut(4));
			for (String itemId : stock.getItemIds())
			{
				ItemDefinition def = ItemRegistry.get(itemId);
				if (def == null || def.getShopPrice() <= 0)
				{
					continue;
				}
				JPanel card = card();
				JPanel info = new JPanel();
				info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
				info.setOpaque(false);
				info.add(lbl(def.getName() + " (Owned: " + save.getItemCount(itemId) + ")", TEXT_LIGHT, 16f, Font.BOLD));
				info.add(lbl("<html><body style='width:175px'>" + def.getDescription() + "</body></html>", TEXT_MUTED, 16f, Font.PLAIN));
				card.add(info, BorderLayout.CENTER);

				JButton buy = buyButton(save, def.getShopPrice(), def.getRequiredBadges());
				buy.addActionListener(e ->
				{
					gameState.buyShopItem(itemId);
					rebuild();
				});
				card.add(buy, BorderLayout.EAST);
				listPanel.add(card);
				listPanel.add(Box.createVerticalStrut(5));
			}
		}
	}

	/**
	 * A buy button, or a locked one while the player has too few gym badges.
	 */
	private static JButton buyButton(PlayerSave save, int price, int requiredBadges)
	{
		boolean unlocked = save.getBadges().size() >= requiredBadges;
		JButton buy = new JButton(unlocked
			? "Buy " + price + " gp"
			: "Needs " + requiredBadges + (requiredBadges == 1 ? " badge" : " badges"));
		buy.setFocusable(false);
		buy.setEnabled(unlocked && save.getCoins() >= price);
		return buy;
	}

	private JPanel card()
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

	private JLabel section(String text)
	{
		JLabel l = lbl(text, ACCENT_GOLD, 13f, Font.BOLD);
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	private JLabel lbl(String text, Color color, float size, int style)
	{
		JLabel l = new JLabel(text);
		l.setForeground(color);
		l.setFont(l.getFont().deriveFont(style, size));
		return l;
	}
}
