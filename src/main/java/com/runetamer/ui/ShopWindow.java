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
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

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
		root.add(header, BorderLayout.NORTH);

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(BG_DARK);
		JScrollPane sp = new JScrollPane(listPanel,
			JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		sp.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));
		sp.getVerticalScrollBar().setUnitIncrement(16);
		root.add(sp, BorderLayout.CENTER);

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

		listPanel.revalidate();
		listPanel.repaint();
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
