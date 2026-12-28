package com.runetamer.ui;

import com.runetamer.data.ItemLocks;
import com.runetamer.data.SlayerRewards;
import com.runetamer.model.PlayerSave;
import com.runetamer.service.GameStateManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 * Trades Slayer points for rewards.
 */
public class SlayerRewardsWindow extends JDialog
{
	private final GameStateManager gameState;
	private final JLabel pointsLabel = ShopWindow.lbl("", ShopWindow.TEXT_LIGHT, 12f, Font.BOLD);
	private final JPanel listPanel = new JPanel();
	private final ItemPictures pictures;

	/**
	 * The item search may be null, and there are no pictures of items then.
	 */
	public SlayerRewardsWindow(Component parent, GameStateManager gameState, OsrsItemSearch itemSearch)
	{
		super(WindowOwner.of(parent));
		this.gameState = gameState;
		this.pictures = new ItemPictures(itemSearch == null ? null : itemSearch::getImage);
		setTitle("Slayer Rewards");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(530, 520);
		setLocationRelativeTo(WindowOwner.near(parent));

		JPanel header = new JPanel(new BorderLayout(0, 4));
		header.setBackground(ShopWindow.BG_DARK);
		header.add(ShopWindow.lbl("Slayer Rewards", ShopWindow.ACCENT_GOLD, 15f, Font.BOLD), BorderLayout.WEST);
		header.add(pointsLabel, BorderLayout.EAST);

		listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
		listPanel.setBackground(ShopWindow.BG_DARK);
		JScrollPane scroll = new JScrollPane(listPanel, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));
		scroll.getVerticalScrollBar().setUnitIncrement(16);

		JPanel root = new JPanel(new BorderLayout(8, 8));
		root.setBackground(ShopWindow.BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(header, BorderLayout.NORTH);
		root.add(scroll, BorderLayout.CENTER);
		setContentPane(root);
		rebuild();
	}

	private void rebuild()
	{
		PlayerSave save = gameState.getSave();
		pointsLabel.setText(save.getSlayerPoints() + (save.getSlayerPoints() == 1 ? " point" : " points"));
		listPanel.removeAll();
		for (SlayerRewards.Reward reward : SlayerRewards.all())
		{
			int owned = reward.getBall() != null ? save.getBallCount(reward.getBall()) : save.getItemCount(reward.getItem().getId());
			JPanel card = ShopWindow.card();
			Icon picture = reward.getBall() != null ? ItemPictures.ofOrb(reward.getBall()) : pictures.ofItem(reward.getItem().getId(), this);
			boolean unlocked = reward.getItem() == null || ItemLocks.isUnlocked(save, reward.getItem());
			card.add(ShopWindow.info(picture, reward.getName() + " (Owned: " + owned + ")", reward.getDescription()), BorderLayout.CENTER);
			JButton button = new JButton(reward.getCost() + " points");
			if (!unlocked)
			{
				button.setIcon(new LockIcon(14));
				button.setDisabledIcon(button.getIcon());
				button.setToolTipText(ItemLocks.describeLock(reward.getItem()));
			}
			button.setFocusable(false);
			button.setEnabled(unlocked && save.getSlayerPoints() >= reward.getCost());
			button.addActionListener(e ->
			{
				gameState.buySlayerReward(reward);
				rebuild();
			});
			card.add(button, BorderLayout.EAST);
			listPanel.add(card);
			listPanel.add(Box.createVerticalStrut(5));
		}
		listPanel.revalidate();
		listPanel.repaint();
	}
}
