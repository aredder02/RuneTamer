package com.runetamer.ui;

import com.runetamer.data.*;
import com.runetamer.model.*;
import com.runetamer.service.SpriteService;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;

/**
 * Lists the evolutions that the Runepedia needs before an arena leader accepts a battle.
 */
class TrialDialog extends JDialog
{
	TrialDialog(Component parent, PlayerSave save, TrainerData arena, SpriteService spriteService)
	{
		super(WindowOwner.of(parent), arena.getTitle());
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		List<MonsterSpecies> required = ArenaTrials.getRequired(save, arena);

		JPanel list = Ui.column(new JPanel(), Ui.BG_DARK);
		for (MonsterSpecies species : required)
		{
			boolean registered = save.getRuneDexCaught().contains(species.getId());
			JLabel sprite = new JLabel();
			sprite.setPreferredSize(new Dimension(40, 40));
			sprite.setIcon(spriteService.getSprite(species, 36, false, sprite::setIcon));
			JPanel card = Ui.card(Ui.info(null, species.getName(), describeOrigin(species)),
				Ui.label(registered ? "✓ Registered" : "Missing", registered ? Ui.GREEN : Ui.TEXT_MUTED, 13f, Font.BOLD));
			card.add(sprite, BorderLayout.WEST, 0);
			Ui.add(list, card, 4);
		}
		JScrollPane scroll = Ui.scrollList(list, BorderFactory.createEmptyBorder());
		scroll.setPreferredSize(new Dimension(420, 400));
		JLabel intro = Ui.label(Ui.wrap(290, arena.getName() + " battles you once all of these are registered in your Runepedia. "
			+ "You don't have to keep them."), Ui.TEXT_LIGHT, 13f, Font.PLAIN);
		Ui.open(this, parent, Ui.root(8, Ui.stack(6, intro, null, createBar(save, arena)), scroll, null));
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
		JProgressBar bar = Ui.bar(required == 0 ? 1 : registered, Math.max(1, required), "Evolutions " + registered + "/" + required,
			registered == required ? new Color(70, 165, 85) : new Color(205, 100, 45), 0, 16);
		bar.setBackground(new Color(32, 32, 34));
		bar.setAlignmentX(LEFT_ALIGNMENT);
		return bar;
	}
}
