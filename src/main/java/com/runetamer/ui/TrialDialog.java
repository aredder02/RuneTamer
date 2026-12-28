package com.runetamer.ui;

import com.runetamer.data.ArenaTrials;
import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.Evolution;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.TrainerData;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;

/**
 * Lists the evolutions that the Runepedia needs before an arena leader accepts a battle.
 */
class TrialDialog extends JDialog
{
	private static final Color DONE = new Color(90, 205, 105);

	TrialDialog(Component parent, PlayerSave save, TrainerData arena, SpriteService spriteService)
	{
		super(WindowOwner.of(parent), arena.getTitle());
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		List<MonsterSpecies> required = ArenaTrials.getRequired(save, arena);

		JPanel list = new JPanel();
		list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
		list.setBackground(ShopWindow.BG_DARK);
		for (MonsterSpecies species : required)
		{
			boolean registered = save.getRuneDexCaught().contains(species.getId());
			JPanel card = ShopWindow.card();
			JLabel sprite = new JLabel();
			sprite.setPreferredSize(new Dimension(40, 40));
			sprite.setIcon(spriteService.getSprite(species, 36, false, sprite::setIcon));
			card.add(sprite, BorderLayout.WEST);
			card.add(ShopWindow.info(null, species.getName(), describeOrigin(species)), BorderLayout.CENTER);
			card.add(ShopWindow.lbl(registered ? "✓ Registered" : "Missing", registered ? DONE : ShopWindow.TEXT_MUTED, 13f, Font.BOLD), BorderLayout.EAST);
			list.add(card);
			list.add(Box.createVerticalStrut(4));
		}
		JScrollPane scroll = new JScrollPane(list, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.setPreferredSize(new Dimension(420, 400));

		JPanel top = new JPanel(new BorderLayout(0, 6));
		top.setBackground(ShopWindow.BG_DARK);
		top.add(ShopWindow.lbl("<html><body style='width:290px'>" + arena.getName() + " battles you once all of these are registered in your Runepedia. "
			+ "You don't have to keep them.</body></html>", ShopWindow.TEXT_LIGHT, 13f, Font.PLAIN), BorderLayout.NORTH);
		top.add(createBar(save, arena), BorderLayout.SOUTH);
		JPanel root = new JPanel(new BorderLayout(0, 8));
		root.setBackground(ShopWindow.BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(top, BorderLayout.NORTH);
		root.add(scroll, BorderLayout.CENTER);
		setContentPane(root);
		pack();
		setLocationRelativeTo(WindowOwner.near(parent));
	}

	private static String describeOrigin(MonsterSpecies species)
	{
		return SpeciesRegistry.all().stream()
			.filter(before ->
			{
				Evolution evolution = EvolutionRegistry.getLevelEvolution(before.getId());
				return evolution != null && evolution.getToId().equals(species.getId());
			})
			.map(before -> before.getName() + " at Lv. " + EvolutionRegistry.getLevelEvolution(before.getId()).getLevel())
			.collect(Collectors.joining(" or ", "Evolves from ", ""));
	}

	/**
	 * How much of what an arena asks for is registered.
	 */
	static JProgressBar createBar(PlayerSave save, TrainerData arena)
	{
		int required = ArenaTrials.getRequired(save, arena).size();
		int registered = required - ArenaTrials.getMissing(save, arena).size();
		JProgressBar bar = new JProgressBar(0, Math.max(1, required));
		bar.setValue(required == 0 ? 1 : registered);
		bar.setStringPainted(true);
		bar.setString("Evolutions " + registered + "/" + required);
		bar.setForeground(registered == required ? new Color(70, 165, 85) : new Color(205, 100, 45));
		bar.setBackground(new Color(32, 32, 34));
		bar.setBorderPainted(false);
		bar.setAlignmentX(LEFT_ALIGNMENT);
		bar.setPreferredSize(new Dimension(0, 16));
		bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
		return bar;
	}
}
