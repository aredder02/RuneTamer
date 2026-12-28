package com.runetamer.ui;

import com.runetamer.RuneTamerConfig;
import com.runetamer.battle.Leveling;
import com.runetamer.data.EvolutionRegistry;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.Evolution;
import com.runetamer.model.EvolutionEvent;
import com.runetamer.model.GameSound;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveSlot;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatType;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class MonsterInspectDialog extends JDialog
{
	private static final Color BG_DARK = new Color(30, 30, 30);
	private static final Color BG_CARD = new Color(44, 44, 44);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color XP_BLUE = new Color(75, 155, 235);
	private static final Color TEXT_LIGHT = new Color(238, 238, 238);
	private static final Color TEXT_MUTED = new Color(180, 180, 180);

	private final RuneTamerConfig config;
	private final Consumer<GameSound> soundPlayer;

	public MonsterInspectDialog(
		Component parent,
		GameStateManager gameState,
		SpriteService spriteService,
		RuneTamerConfig config,
		Consumer<GameSound> soundPlayer,
		int partyIndex)
	{
		super(WindowOwner.of(parent));
		this.config = config;
		this.soundPlayer = soundPlayer;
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
		setLocationRelativeTo(parent);

		JPanel root = new JPanel(new BorderLayout(8, 8));
		root.setBackground(BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		// Header: Sprite + Name + Types + HP/XP bars
		MonsterCard header = new MonsterCard(new BorderLayout(10, 0), config::spriteAnimations);
		if (mon.isShiny())
		{
			header.setRadiant(new Rectangle(11, 9, 76, 76));
		}
		header.setBackground(BG_CARD);
		header.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(ACCENT_GOLD, 1),
			BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));

		JLabel spriteLabel = new JLabel();
		spriteLabel.setPreferredSize(new Dimension(76, 76));
		spriteLabel.setHorizontalAlignment(SwingConstants.CENTER);
		spriteLabel.setIcon(spriteService.getSprite(sp, 72, mon.isShiny(), spriteLabel::setIcon));
		header.add(spriteLabel, BorderLayout.WEST);

		JPanel hInfo = new JPanel();
		hInfo.setLayout(new BoxLayout(hInfo, BoxLayout.Y_AXIS));
		hInfo.setOpaque(false);

		JLabel name = new JLabel(formatName(mon, sp));
		name.setForeground(ACCENT_GOLD);
		name.setFont(name.getFont().deriveFont(Font.BOLD, 16f));

		JLabel types = new JLabel("<html>" + RuneType.formatColoredTypes(sp.getPrimaryType(), sp.getSecondaryType()) + "</html>");
		types.setFont(types.getFont().deriveFont(Font.PLAIN, 16f));

		int maxHp = mon.getMaxHp(sp);
		int curHp = Math.min(maxHp, mon.getCurrentHp());
		JProgressBar hpBar = new JProgressBar(0, maxHp);
		hpBar.setValue(curHp);
		hpBar.setStringPainted(true);
		hpBar.setString("HP " + curHp + " / " + maxHp);
		hpBar.setBorderPainted(false);
		double pct = maxHp == 0 ? 0 : (double) curHp / maxHp;
		hpBar.setForeground(pct > 0.5 ? new Color(70, 185, 85) : (pct > 0.25 ? new Color(225, 185, 55) : new Color(210, 65, 65)));
		hpBar.setPreferredSize(new Dimension(240, 18));
		hpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

		int xpNeeded = mon.getXpNeededForCurrentLevel();
		int xpInto = mon.getXpIntoCurrentLevel();
		JProgressBar xpBar = new JProgressBar(0, xpNeeded);
		xpBar.setValue(Math.min(xpNeeded, xpInto));
		xpBar.setStringPainted(true);
		xpBar.setString(mon.getLevel() >= MonsterInstance.MAX_LEVEL ? "MAX LEVEL"
			: mon.getLevel() >= Leveling.getCap(gameState.getSave()) ? "LEVEL CAP (earn the next crest)" : ("XP " + xpInto + " / " + xpNeeded));
		xpBar.setForeground(XP_BLUE);
		xpBar.setBackground(new Color(30, 38, 52));
		xpBar.setBorderPainted(false);
		xpBar.setPreferredSize(new Dimension(240, 15));
		xpBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 15));

		hInfo.add(name);
		hInfo.add(Box.createVerticalStrut(2));
		hInfo.add(types);
		hInfo.add(Box.createVerticalStrut(4));
		hInfo.add(hpBar);
		hInfo.add(Box.createVerticalStrut(3));
		hInfo.add(xpBar);
		header.add(hInfo, BorderLayout.CENTER);
		root.add(header, BorderLayout.NORTH);

		// Center body
		JPanel body = new JPanel();
		body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
		body.setBackground(BG_DARK);

		// Nature & Ability & Held Item
		JPanel traitCard = card();
		JLabel natureLabel = label("Temperament: " + mon.getNature().getDisplayName() + " (" + mon.getNature().getSummary() + ")", TEXT_LIGHT, 16f, Font.BOLD);
		natureLabel.setToolTipText("Temperaments boost one non-HP stat by +10% (1.1x) and lower another by -10% (0.9x).");
		traitCard.add(natureLabel);
		traitCard.add(Box.createVerticalStrut(4));

		JLabel abilityLabel = label("Ability: " + mon.getAbility().getDisplayName(), TEXT_LIGHT, 16f, Font.BOLD);
		abilityLabel.setToolTipText(mon.getAbility().getDescription());
		traitCard.add(abilityLabel);
		JLabel abilityDesc = label("<html><body style='width:255px'>" + mon.getAbility().getDescription() + "</body></html>", TEXT_MUTED, 16f, Font.PLAIN);
		abilityDesc.setToolTipText(mon.getAbility().getDescription());
		traitCard.add(abilityDesc);

		if (mon.getHeldItemId() != null)
		{
			ItemDefinition held = ItemRegistry.get(mon.getHeldItemId());
			if (held != null)
			{
				traitCard.add(Box.createVerticalStrut(4));
				JLabel heldLabel = label("Held Item: " + held.getName(), ACCENT_GOLD, 16f, Font.BOLD);
				heldLabel.setToolTipText(held.getDescription());
				traitCard.add(heldLabel);
				traitCard.add(label("<html><body style='width:255px'>" + held.getDescription() + "</body></html>", TEXT_MUTED, 16f, Font.PLAIN));
			}
		}
		body.add(traitCard);
		body.add(Box.createVerticalStrut(8));

		// 6-Stat Breakdown Table
		JPanel statsCard = card();
		statsCard.add(label("Stats (Final  |  Base / Talent / Training)", ACCENT_GOLD, 16f, Font.BOLD));
		statsCard.add(Box.createVerticalStrut(4));
		JPanel grid = new JPanel(new GridLayout(6, 2, 6, 3));
		grid.setOpaque(false);
		grid.setAlignmentX(Component.LEFT_ALIGNMENT);
		for (StatType stat : StatType.values())
		{
			int finalVal = mon.getStat(sp, stat);
			int baseVal = sp.getBaseStat(stat);
			int ivVal = mon.getIvs()[stat.ordinal()];
			int evVal = mon.getEvs()[stat.ordinal()];
			JLabel sName = label(stat.getDisplayName() + ": " + finalVal, TEXT_LIGHT, 16f, Font.BOLD);
			JLabel sBreak = label(baseVal + " / " + ivVal + " / " + evVal, TEXT_MUTED, 16f, Font.PLAIN);
			String tip = statTooltip(stat);
			sName.setToolTipText(tip);
			sBreak.setToolTipText(tip);
			grid.add(sName);
			grid.add(sBreak);
		}
		statsCard.add(grid);
		body.add(statsCard);
		body.add(Box.createVerticalStrut(8));

		// Moves
		JPanel movesCard = card();
		movesCard.add(label("Moves (Hover for details)", ACCENT_GOLD, 16f, Font.BOLD));
		movesCard.add(Box.createVerticalStrut(4));
		for (MoveSlot slot : mon.getMoves())
		{
			Move mv = MoveRegistry.get(slot.getMoveId());
			JLabel mvLabel = label(
				"<html><body style='width:255px'>" + mv.getType().getColoredHtml() + " &mdash; <b>" + mv.getName() + "</b>  ("
					+ mv.getCategory().getDisplayName() + ", " + mv.describePower()
					+ ", RP " + slot.getCurrentPp() + "/" + slot.getMaxPp() + ")</body></html>",
				TEXT_LIGHT, 16f, Font.PLAIN
			);
			String tip = mv.getDescription() + " [Accuracy " + mv.getAccuracy() + "%]"
				+ (mv.describeEffects().isEmpty() ? "" : " [" + mv.describeEffects() + "]")
				+ (mv.isContact() ? " [Contact]" : "");
			mvLabel.setToolTipText(tip);
			movesCard.add(mvLabel);
			movesCard.add(Box.createVerticalStrut(3));
		}
		JButton changeMoves = new JButton("Change Moves...");
		changeMoves.setFocusable(false);
		changeMoves.setEnabled(!GameStateManager.getLearnableMoves(mon).isEmpty());
		changeMoves.setToolTipText(changeMoves.isEnabled()
			? "Learn another move this species knows at this level."
			: "There is no other move to learn at this level.");
		changeMoves.addActionListener(e -> changeMove(gameState, mon));
		JButton allMoves = new JButton("Species Info");
		allMoves.setFocusable(false);
		allMoves.addActionListener(e -> new SpeciesDialog(this, gameState.getSave(), spriteService, sp, false).setVisible(true));
		JPanel moveButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
		moveButtons.setOpaque(false);
		moveButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
		moveButtons.add(changeMoves);
		moveButtons.add(Box.createHorizontalStrut(6));
		moveButtons.add(allMoves);
		movesCard.add(moveButtons);
		body.add(movesCard);
		body.add(Box.createVerticalStrut(8));
		body.add(evolutionCard(gameState, spriteService, mon, sp));

		JScrollPane scroll = new JScrollPane(body);
		scroll.setBorder(BorderFactory.createEmptyBorder());
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		root.add(scroll, BorderLayout.CENTER);

		// Footer buttons
		JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
		footer.setBackground(BG_DARK);

		if (partyIndex > 0)
		{
			JButton leadBtn = new JButton("Set as Lead");
			leadBtn.setFocusable(false);
			leadBtn.addActionListener(e ->
			{
				gameState.moveToLead(partyIndex);
				dispose();
			});
			footer.add(leadBtn);
		}
		JButton renameBtn = new JButton("Rename");
		renameBtn.setFocusable(false);
		renameBtn.setToolTipText("Give it a nickname of up to " + GameStateManager.MAX_NAME_LENGTH + " characters.");
		renameBtn.addActionListener(e ->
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
		footer.add(renameBtn);
		JButton releaseBtn = new JButton("Release");
		releaseBtn.setFocusable(false);
		releaseBtn.setBackground(new Color(120, 45, 45));
		releaseBtn.setForeground(Color.WHITE);
		boolean canRelease = gameState.getSave().getParty().size() > 1;
		releaseBtn.setEnabled(canRelease);
		releaseBtn.setToolTipText(canRelease ? "Let it go forever." : "You can't release your last party member.");
		releaseBtn.addActionListener(e ->
		{
			if (gameState.isInBattle())
			{
				JOptionPane.showMessageDialog(this, "Finish your battle first.", "Release", JOptionPane.INFORMATION_MESSAGE);
			}
			else if (ReleaseDialog.release(this, gameState, mon))
			{
				dispose();
			}
		});
		footer.add(releaseBtn);
		JButton closeBtn = new JButton("Close");
		closeBtn.setFocusable(false);
		closeBtn.addActionListener(e -> dispose());
		footer.add(closeBtn);
		root.add(footer, BorderLayout.SOUTH);

		setContentPane(root);
	}

	/**
	 * How the monster evolves, with buttons to use a Gilded Shard on it or to stop it from evolving.
	 */
	private JPanel evolutionCard(GameStateManager gameState, SpriteService spriteService, MonsterInstance mon, MonsterSpecies species)
	{
		JPanel card = card();
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		card.add(label("Evolution", ACCENT_GOLD, 16f, Font.BOLD));
		card.add(Box.createVerticalStrut(4));
		card.add(label("<html><body style='width:255px'>" + EvolutionText.format(species, gameState.getSave()) + "</body></html>",
			TEXT_LIGHT, 16f, Font.PLAIN));

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
		buttons.setOpaque(false);
		buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
		if (!EvolutionRegistry.getHiddenEvolutions(species.getId()).isEmpty())
		{
			int shards = gameState.getSave().getItemCount("gilded_shard");
			JButton useShard = new JButton("Use Gilded Shard (" + shards + ")");
			useShard.setFocusable(false);
			useShard.setEnabled(shards > 0);
			useShard.setToolTipText(shards > 0
				? "The shard is only used up if the monster evolves."
				: "Every elite you defeat drops a Gilded Shard.");
			useShard.addActionListener(e -> useGildedShard(gameState, spriteService, mon));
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
		EvolutionDialog.play(getParent(), spriteService, soundPlayer, config.evolutionAnimations(), Collections.singletonList(evolution));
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

	private JPanel card()
	{
		JPanel p = new JPanel();
		p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
		p.setBackground(BG_CARD);
		p.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(new Color(65, 65, 65)),
			BorderFactory.createEmptyBorder(8, 10, 8, 10)
		));
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
		return p;
	}

	private JLabel label(String text, Color color, float size, int style)
	{
		JLabel l = new JLabel(text);
		l.setForeground(color);
		l.setFont(l.getFont().deriveFont(style, size));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}
}
