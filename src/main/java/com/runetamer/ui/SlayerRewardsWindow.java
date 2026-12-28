package com.runetamer.ui;

import com.runetamer.data.ItemLocks;
import com.runetamer.data.SlayerRewards;
import com.runetamer.model.PlayerSave;
import com.runetamer.service.GameStateManager;
import java.awt.*;
import javax.swing.*;

/**
 * Trades Slayer points for rewards.
 */
public class SlayerRewardsWindow extends JDialog
{
	private final GameStateManager gameState;
	private final JLabel pointsLabel = Ui.label("", Ui.TEXT_LIGHT, 12f, Font.BOLD);
	private final JPanel listPanel = Ui.column(new JPanel(), Ui.BG_DARK);
	private final ItemPictures pictures;

	/**
	 * The item search may be null, and there are no pictures of items then.
	 */
	public SlayerRewardsWindow(Component parent, GameStateManager gameState, OsrsItemSearch itemSearch)
	{
		super(WindowOwner.of(parent), "Slayer Rewards");
		this.gameState = gameState;
		this.pictures = new ItemPictures(itemSearch == null ? null : itemSearch::getImage);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(530, 520);
		setLocationRelativeTo(WindowOwner.near(parent));

		JPanel header = Ui.panel(new BorderLayout(0, 4), Ui.BG_DARK);
		header.add(Ui.label("Slayer Rewards", Ui.GOLD, 15f, Font.BOLD), BorderLayout.WEST);
		header.add(pointsLabel, BorderLayout.EAST);
		setContentPane(Ui.root(8, header, Ui.scrollList(listPanel, BorderFactory.createLineBorder(Ui.LINE)), null));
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
			Icon picture = reward.getBall() != null ? ItemPictures.ofOrb(reward.getBall()) : pictures.ofItem(reward.getItem().getId(), this);
			boolean unlocked = reward.getItem() == null || ItemLocks.isUnlocked(save, reward.getItem());
			JButton button = Ui.button(reward.getCost() + " points", () ->
			{
				gameState.buySlayerReward(reward);
				rebuild();
			});
			if (!unlocked)
			{
				button.setIcon(new LockIcon(14));
				button.setDisabledIcon(button.getIcon());
				button.setToolTipText(ItemLocks.describeLock(reward.getItem()));
			}
			button.setEnabled(unlocked && save.getSlayerPoints() >= reward.getCost());
			Ui.add(listPanel, Ui.card(Ui.info(picture, reward.getName() + " (Owned: " + owned + ")", reward.getDescription()), button), 5);
		}
		Ui.refresh(listPanel);
	}
}
