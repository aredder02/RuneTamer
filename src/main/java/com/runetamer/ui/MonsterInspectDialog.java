package com.runetamer.ui;

import com.runetamer.RuneTamerConfig;
import com.runetamer.data.*;
import com.runetamer.model.*;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.*;
import java.time.LocalTime;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;

public class MonsterInspectDialog extends JDialog
{
	private final RuneTamerConfig config;
	private final GameAudio audio;

	public MonsterInspectDialog(
		Component parent,
		GameStateManager gameState,
		SpriteService spriteService,
		RuneTamerConfig config,
		GameAudio audio,
		int partyIndex)
	{
		super(WindowOwner.of(parent));
		this.config = config;
		this.audio = audio;
		setModal(false);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

		if (partyIndex < 0 || partyIndex >= gameState.getSave().getParty().size())
		{
			dispose();
			return;
		}
		MonsterInstance mon = gameState.getSave().getParty().get(partyIndex);
		MonsterSpecies sp = SpeciesRegistry.get(mon.getSpeciesId());
		if (sp == null)
		{
			dispose();
			return;
		}

		setTitle("Inspect — " + mon.getDisplayName(sp));
		setSize(410, 560);
		setLocationRelativeTo(WindowOwner.near(parent));

		// Header: Sprite + Name + Types + HP/XP bars
		MonsterCard header = new MonsterCard(new BorderLayout(10, 0), config::spriteAnimations);
		if (mon.isShiny())
		{
			header.setRadiant(new Rectangle(11, 9, 76, 76));
		}
		header.setBackground(Ui.BG_CARD);
		header.setBorder(Ui.frame(Ui.GOLD, 8, 10));

		JLabel spriteLabel = new JLabel();
		spriteLabel.setPreferredSize(new Dimension(76, 76));
		spriteLabel.setHorizontalAlignment(SwingConstants.CENTER);
		spriteLabel.setIcon(spriteService.getSprite(sp, 72, mon.isShiny(), spriteLabel::setIcon));
		header.add(spriteLabel, BorderLayout.WEST);

		JPanel hInfo = Ui.column(new JPanel(), Ui.BG_CARD);
		JLabel name = Ui.label(formatName(mon, sp), Ui.GOLD, 16f, Font.BOLD);
		JLabel types = new JLabel("<html>" + RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType()) + "</html>");
		types.setFont(types.getFont().deriveFont(Font.PLAIN, 16f));
		Ui.add(hInfo, name, 2);
		Ui.add(hInfo, types, 4);
		Ui.add(hInfo, Ui.hpBar(mon, sp, " / ", 240, 18), 3);
		hInfo.add(Ui.xpBar(mon, gameState.getSave(), " / ", "MAX LEVEL", "LEVEL CAP (earn the next crest)", 240, 15));
		header.add(hInfo, BorderLayout.CENTER);

		// Nature & Ability & Held Item
		JPanel body = Ui.column(new JPanel(), Ui.BG_DARK);
		JPanel traitCard = card();
		addText(traitCard, "Temperament: " + mon.getNature().getDisplayName() + " (" + mon.getNature().getSummary() + ")", Ui.TEXT_LIGHT,
			"Temperaments boost one non-HP stat by +10% (1.1x) and lower another by -10% (0.9x).");
		traitCard.add(Box.createVerticalStrut(4));
		addText(traitCard, "Ability: " + mon.getAbility().getDisplayName(), Ui.TEXT_LIGHT, mon.getAbility().getDescription());
		JLabel abilityDesc = text(mon.getAbility().getDescription(), Ui.TEXT_MUTED);
		abilityDesc.setToolTipText(mon.getAbility().getDescription());
		traitCard.add(abilityDesc);
		ItemDefinition held = mon.getHeldItemId() == null ? null : ItemRegistry.get(mon.getHeldItemId());
		if (held != null)
		{
			traitCard.add(Box.createVerticalStrut(4));
			addText(traitCard, "Held Item: " + held.getName(), Ui.GOLD, held.getDescription());
			traitCard.add(text(held.getDescription(), Ui.TEXT_MUTED));
		}
		Ui.add(body, traitCard, 8);

		// 6-Stat Breakdown Table
		JPanel statsCard = card();
		addText(statsCard, "Stats (Final  |  Base / Talent / Training)", Ui.GOLD, null);
		JPanel grid = new JPanel(new GridLayout(6, 2, 6, 3));
		grid.setOpaque(false);
		grid.setAlignmentX(Component.LEFT_ALIGNMENT);
		for (StatType stat : StatType.values())
		{
			String tip = statTooltip(stat);
			addText(grid, stat.getDisplayName() + ": " + mon.getStat(sp, stat), Ui.TEXT_LIGHT, tip);
			JLabel parts = Ui.label(sp.getBaseStat(stat) + " / " + mon.getIvs()[stat.ordinal()] + " / " + mon.getEvs()[stat.ordinal()],
				Ui.TEXT_MUTED, 16f, Font.PLAIN);
			parts.setToolTipText(tip);
			grid.add(parts);
		}
		Ui.add(statsCard, 4, grid);
		Ui.add(body, statsCard, 8);

		// Moves
		JPanel movesCard = card();
		addText(movesCard, "Moves (Hover for details)", Ui.GOLD, null);
		movesCard.add(Box.createVerticalStrut(4));
		for (MoveSlot slot : mon.getMoves())
		{
			Move mv = MoveRegistry.get(slot.getMoveId());
			JLabel mvLabel = text(mv.getType().getColoredHtml() + " &mdash; <b>" + mv.getName() + "</b>  ("
				+ mv.getCategory().getDisplayName() + ", " + mv.describePower()
				+ ", RP " + slot.getCurrentPp() + "/" + slot.getMaxPp() + ")", Ui.TEXT_LIGHT);
			mvLabel.setToolTipText(mv.getDescription() + " [Accuracy " + mv.getAccuracy() + "%]"
				+ (mv.describeEffects().isEmpty() ? "" : " [" + mv.describeEffects() + "]")
				+ (mv.isContact() ? " [Contact]" : ""));
			Ui.add(movesCard, mvLabel, 3);
		}
		JButton changeMoves = Ui.button("Change Moves...", () -> changeMove(gameState, mon));
		changeMoves.setEnabled(!GameStateManager.getLearnableMoves(mon).isEmpty());
		changeMoves.setToolTipText(changeMoves.isEnabled()
			? "Learn another move this species knows at this level."
			: "There is no other move to learn at this level.");
		JPanel moveButtons = buttonRow();
		moveButtons.add(changeMoves);
		moveButtons.add(Box.createHorizontalStrut(6));
		moveButtons.add(Ui.button("Species Info", () -> new SpeciesDialog(this, gameState.getSave(), spriteService, sp, false).setVisible(true)));
		movesCard.add(moveButtons);
		Ui.add(body, movesCard, 8);
		body.add(evolutionCard(gameState, spriteService, mon, sp));

		// Footer buttons
		JPanel footer = Ui.panel(new FlowLayout(FlowLayout.CENTER, 8, 2), Ui.BG_DARK);
		if (partyIndex > 0)
		{
			footer.add(Ui.button("Set as Lead", () ->
			{
				gameState.moveToLead(partyIndex);
				dispose();
			}));
		}
		JButton renameBtn = Ui.button("Rename", () ->
		{
			Object chosen = JOptionPane.showInputDialog(this, "New name (leave empty to use " + sp.getName() + "):", "Rename",
				JOptionPane.PLAIN_MESSAGE, null, null, mon.getNickname() == null ? sp.getName() : mon.getNickname());
			if (chosen != null)
			{
				gameState.rename(mon, sp.getName().equals(chosen) ? "" : (String) chosen);
				setTitle("Inspect — " + mon.getDisplayName(sp));
				name.setText(formatName(mon, sp));
			}
		});
		renameBtn.setToolTipText("Give it a nickname of up to " + GameStateManager.MAX_NAME_LENGTH + " characters.");
		footer.add(renameBtn);
		JButton releaseBtn = Ui.color(Ui.button("Release", () ->
		{
			if (gameState.isInBattle())
			{
				JOptionPane.showMessageDialog(this, "Finish your battle first.", "Release", JOptionPane.INFORMATION_MESSAGE);
			}
			else if (ReleaseDialog.release(this, gameState, mon))
			{
				dispose();
			}
		}), new Color(120, 45, 45));
		boolean canRelease = gameState.getSave().getParty().size() > 1;
		releaseBtn.setEnabled(canRelease);
		releaseBtn.setToolTipText(canRelease ? "Let it go forever." : "You can't release your last party member.");
		footer.add(releaseBtn);
		footer.add(Ui.button("Close", this::dispose));
		setContentPane(Ui.root(8, header, Ui.scroll(body, BorderFactory.createEmptyBorder()), footer));
	}

	/**
	 * Adds a line of bold text, with a tooltip unless that is null.
	 */
	private static void addText(JPanel panel, String text, Color color, String tooltip)
	{
		JLabel label = Ui.label(text, color, 16f, Font.BOLD);
		label.setToolTipText(tooltip);
		panel.add(label);
	}

	private static JLabel text(String text, Color color)
	{
		return Ui.label(Ui.wrap(255, text), color, 16f, Font.PLAIN);
	}

	private static JPanel buttonRow()
	{
		JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
		row.setOpaque(false);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		return row;
	}

	/**
	 * How the monster evolves, with buttons to use a Gilded Shard on it or to stop it from evolving.
	 */
	private JPanel evolutionCard(GameStateManager gameState, SpriteService spriteService, MonsterInstance mon, MonsterSpecies species)
	{
		JPanel card = card();
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		addText(card, "Evolution", Ui.GOLD, null);
		Ui.add(card, 4, text(EvolutionText.format(species, gameState.getSave()), Ui.TEXT_LIGHT));

		JPanel buttons = buttonRow();
		if (!EvolutionRegistry.getHiddenEvolutions(species.getId()).isEmpty())
		{
			int shards = gameState.getSave().getItemCount("gilded_shard");
			JButton useShard = Ui.button("Use Gilded Shard (" + shards + ")", () -> useGildedShard(gameState, spriteService, mon));
			useShard.setEnabled(shards > 0);
			useShard.setToolTipText(shards > 0
				? "The shard is only used up if the monster evolves."
				: "Every elite you defeat drops a Gilded Shard.");
			buttons.add(useShard);
			buttons.add(Box.createHorizontalStrut(6));
		}
		if (EvolutionRegistry.getLevelEvolution(species.getId()) != null)
		{
			JButton stop = new JButton();
			stop.setFocusable(false);
			updateStopButton(stop, mon);
			stop.addActionListener(e ->
			{
				gameState.setEvolutionStopped(mon, !mon.isEvolutionStopped());
				updateStopButton(stop, mon);
			});
			buttons.add(stop);
		}
		if (buttons.getComponentCount() > 0)
		{
			card.add(buttons);
		}
		return card;
	}

	private static String formatName(MonsterInstance mon, MonsterSpecies species)
	{
		return mon.getDisplayName(species) + "  (Lv." + mon.getLevel() + ")" + (mon.isShiny() ? " \u2605" : "");
	}

	private static void updateStopButton(JButton button, MonsterInstance mon)
	{
		button.setText(mon.isEvolutionStopped() ? "Allow Evolving" : "Stop Evolving");
		button.setToolTipText(mon.isEvolutionStopped()
			? "It does not evolve by levelling up. Click to allow it again from its next level."
			: "Keep it in this form when it levels up, for example to use a Gilded Shard later.");
	}

	private void useGildedShard(GameStateManager gameState, SpriteService spriteService, MonsterInstance mon)
	{
		EvolutionEvent evolution = gameState.triggerHiddenEvolution(mon);
		if (evolution == null)
		{
			StringBuilder message = new StringBuilder("Nothing happens, and you keep your Gilded Shard.");
			for (Evolution hidden : EvolutionRegistry.getHiddenEvolutions(mon.getSpeciesId()))
			{
				message.append("\n").append(EvolutionText.formatName(hidden.getToId(), gameState.getSave())).append(": ")
					.append(String.join(", ", EvolutionRegistry.getMissing(hidden, mon, gameState.getSave(), gameState.getLocation(), LocalTime.now())));
			}
			JOptionPane.showMessageDialog(this, message.toString(),
				"Gilded Shard", JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		dispose();
		EvolutionDialog.play(getParent(), spriteService, audio, config.evolutionAnimations(), Collections.singletonList(evolution));
	}

	private void changeMove(GameStateManager gameState, MonsterInstance mon)
	{
		List<Move> learnable = GameStateManager.getLearnableMoves(mon);
		int learned = choose("Which move should it learn?", learnable);
		if (learned < 0)
		{
			return;
		}
		int slot = 0;
		if (mon.getMoves().size() >= 4)
		{
			List<Move> known = new ArrayList<>();
			for (MoveSlot current : mon.getMoves())
			{
				known.add(MoveRegistry.get(current.getMoveId()));
			}
			slot = choose("Which move should be replaced?", known);
			if (slot < 0)
			{
				return;
			}
		}
		gameState.changeMove(mon, learnable.get(learned), slot);
		dispose();
	}

	/**
	 * Asks the player to pick a move. Returns its index, or -1 if they cancelled.
	 */
	private int choose(String question, List<Move> moves)
	{
		return ChoiceDialog.show(this, "Change Moves", question, moves.stream().map(ColoredText::move).collect(Collectors.toList()));
	}

	private String statTooltip(StatType stat)
	{
		switch (stat)
		{
			case HP:
				return "Hit Points: Determines how much damage your monster can take before it is knocked out.";
			case ATK:
				return "Attack: Determines damage dealt by Physical moves.";
			case DEF:
				return "Defence: Reduces damage taken from Physical moves.";
			case MAG_ATK:
				return "Magic Attack: Determines damage dealt by Magic (Rune/Special) moves.";
			case MAG_DEF:
				return "Magic Defence: Reduces damage taken from Magic (Rune/Special) moves.";
			case SPEED:
				return "Speed: Determines which monster acts first each turn (unless a Priority move is used).";
			default:
				return "";
		}
	}

	private static JPanel card()
	{
		JPanel card = Ui.column(new JPanel(), Ui.BG_CARD);
		card.setBorder(Ui.frame(Ui.LINE, 8, 10));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
		return card;
	}
}
