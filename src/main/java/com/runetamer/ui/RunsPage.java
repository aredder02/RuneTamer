package com.runetamer.ui;

import com.runetamer.battle.Leveling;
import com.runetamer.data.GymRegistry;
import com.runetamer.model.ChallengePreset;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.SaveSlot;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import net.runelite.client.ui.FontManager;

/**
 * The page of the sidebar with the current save, new challenges and all other saves.
 */
@RequiredArgsConstructor
class RunsPage
{
	private static final Color RED = new Color(240, 90, 80);
	private static final Color BUTTON_START = new Color(45, 115, 65);
	private static final Color BUTTON_DANGER = new Color(120, 45, 45);
	private static final int BADGES_WIDTH = 180;

	private final JPanel content;
	private final GameStateManager gameState;
	private final SpriteService spriteService;
	private final Runnable unlocksOpener;
	private final Set<ChallengeRule> customRules = EnumSet.noneOf(ChallengeRule.class);
	private boolean customOpen;

	void rebuild()
	{
		content.removeAll();
		addSection("Current Save");
		add(currentCard(gameState.getSave(), gameState.getActiveSlot()));

		addSection("New Challenge");
		content.add(RuneTamerPanel.mutedLabel("Pick one to start a new save. Your current save stays in the list below."));
		content.add(Box.createVerticalStrut(4));
		for (ChallengePreset preset : ChallengePreset.values())
		{
			add(presetCard(preset));
		}
		add(customCard());

		addSection("Your Saves");
		for (SaveSlot slot : gameState.getSlots())
		{
			add(slotCard(slot));
		}
		JButton normal = RuneTamerPanel.smallButton("New save without rules");
		normal.addActionListener(e -> start("New save", Collections.emptySet()));
		content.add(normal);
		content.revalidate();
		content.repaint();
	}

	private void add(JPanel card)
	{
		content.add(card);
		content.add(Box.createVerticalStrut(5));
	}

	private void addSection(String title)
	{
		if (content.getComponentCount() > 0)
		{
			content.add(Box.createVerticalStrut(8));
		}
		content.add(RuneTamerPanel.sectionLabel(title));
		content.add(Box.createVerticalStrut(3));
	}

	private static JPanel card()
	{
		JPanel card = RuneTamerPanel.cardPanel();
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		return card;
	}

	private static void addBadges(JPanel card, Set<ChallengeRule> rules)
	{
		if (!rules.isEmpty())
		{
			card.add(Box.createVerticalStrut(3));
			card.add(new RuleBadges(rules, BADGES_WIDTH, FontManager.getRunescapeSmallFont()));
			card.add(Box.createVerticalStrut(3));
		}
	}

	private static JPanel buttonRow(JButton... buttons)
	{
		JPanel row = new JPanel(new GridLayout(1, buttons.length, 4, 0));
		row.setOpaque(false);
		row.setAlignmentX(Component.LEFT_ALIGNMENT);
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		for (JButton button : buttons)
		{
			button.setMargin(new Insets(2, 2, 2, 2));
			row.add(button);
		}
		return row;
	}

	private JPanel currentCard(PlayerSave save, SaveSlot slot)
	{
		JPanel card = card();
		card.add(RuneTamerPanel.boldLabel(slot.getName()));
		if (!slot.getName().equals(ChallengePreset.describe(save.getRules())))
		{
			card.add(RuneTamerPanel.mutedLabel(ChallengePreset.describe(save.getRules())));
		}
		addBadges(card, save.getRules());
		if (save.isRunOver())
		{
			JLabel over = RuneTamerPanel.boldLabel("RUN OVER");
			over.setForeground(RED);
			card.add(over);
		}
		card.add(RuneTamerPanel.mutedLabel("Crests: " + save.getBadges().size() + "/" + GymRegistry.getBadgeCount()
			+ (save.hasRule(ChallengeRule.LEVEL_CAP) ? " &bull; Level cap: " + Leveling.getCap(save) : "")
			+ (save.hasRule(ChallengeRule.PERMADEATH) ? " &bull; Deaths: " + save.getFallen().size() : "")));
		TrainerData next = GymRegistry.getNextArena(save);
		if (save.hasRule(ChallengeRule.YAMA) && next != null)
		{
			card.add(Box.createVerticalStrut(3));
			card.add(RuneTamerPanel.mutedLabel("Next: " + next.getTitle()));
			card.add(TrialDialog.createBar(save, next));
			JButton trial = RuneTamerPanel.smallButton("Show Evolutions");
			trial.addActionListener(e -> new TrialDialog(content, save, next, spriteService).setVisible(true));
			card.add(Box.createVerticalStrut(3));
			card.add(trial);
		}
		card.add(Box.createVerticalStrut(4));

		JButton runCard = RuneTamerPanel.smallButton("Run Card");
		runCard.setToolTipText("A picture of this run to share.");
		runCard.addActionListener(e -> new RunCardDialog(content, save, slot.getName(), spriteService).setVisible(true));
		JButton restart = RuneTamerPanel.smallButton("Restart");
		restart.setToolTipText("Start this save over from the beginning, with the same rules.");
		restart.setBackground(BUTTON_DANGER);
		restart.setForeground(Color.WHITE);
		restart.addActionListener(e -> restart(slot));
		card.add(buttonRow(runCard, restart));

		if (save.hasRule(ChallengeRule.ITEM_DROP))
		{
			JButton unlocks = RuneTamerPanel.smallButton("Item Unlocks");
			unlocks.setToolTipText("Which items are locked, and what unlocks them.");
			unlocks.addActionListener(e -> unlocksOpener.run());
			card.add(Box.createVerticalStrut(4));
			card.add(unlocks);
		}
		if (save.hasRule(ChallengeRule.PERMADEATH) || !save.getFallen().isEmpty())
		{
			JButton memorial = RuneTamerPanel.smallButton("Memorial (" + save.getFallen().size() + ")");
			memorial.addActionListener(e -> new MemorialDialog(content, spriteService, slot.getName(), save.getFallen()).setVisible(true));
			card.add(Box.createVerticalStrut(4));
			card.add(memorial);
		}
		if (!save.getRules().isEmpty())
		{
			JButton end = RuneTamerPanel.smallButton("Turn off all rules");
			end.setToolTipText("Keep playing this save without its challenge rules. They can't be turned on again.");
			end.addActionListener(e -> endChallenge());
			card.add(Box.createVerticalStrut(4));
			card.add(end);
		}
		return card;
	}

	private JPanel presetCard(ChallengePreset preset)
	{
		JPanel card = card();
		JLabel title = RuneTamerPanel.boldLabel(preset.getDisplayName());
		title.setForeground(new Color(235, 185, 65));
		card.add(title);
		card.add(RuneTamerPanel.mutedLabel(preset.getDescription()));
		addBadges(card, preset.getRules());
		JButton start = RuneTamerPanel.smallButton("Start");
		start.setBackground(BUTTON_START);
		start.setForeground(Color.WHITE);
		start.addActionListener(e -> start(preset.getDisplayName(), preset.getRules()));
		card.add(start);
		return card;
	}

	private JPanel customCard()
	{
		JPanel card = card();
		JLabel title = RuneTamerPanel.boldLabel((customOpen ? "▾ " : "▸ ") + "Advanced / Custom Rules");
		card.add(title);
		RuneTamerPanel.makeClickable(card, () ->
		{
			customOpen = !customOpen;
			rebuild();
		});
		if (!customOpen)
		{
			return card;
		}
		JButton start = RuneTamerPanel.smallButton("Start with these rules");
		for (ChallengeRule rule : ChallengeRule.values())
		{
			JCheckBox box = new JCheckBox(rule.getDisplayName(), customRules.contains(rule));
			box.setOpaque(false);
			box.setForeground(rule.getColor().brighter());
			box.setFont(FontManager.getRunescapeBoldFont());
			box.setAlignmentX(Component.LEFT_ALIGNMENT);
			box.setBorder(BorderFactory.createEmptyBorder(5, 0, 1, 0));
			box.addActionListener(e ->
			{
				if (box.isSelected())
				{
					customRules.add(rule);
				}
				else
				{
					customRules.remove(rule);
				}
				start.setEnabled(!customRules.isEmpty());
			});
			card.add(box);
			card.add(RuneTamerPanel.mutedLabel(rule.getDescription()));
		}
		start.setEnabled(!customRules.isEmpty());
		start.setBackground(BUTTON_START);
		start.setForeground(Color.WHITE);
		start.addActionListener(e -> start(ChallengePreset.describe(customRules), EnumSet.copyOf(customRules)));
		card.add(Box.createVerticalStrut(5));
		card.add(start);
		return card;
	}

	private JPanel slotCard(SaveSlot slot)
	{
		boolean active = slot == gameState.getActiveSlot();
		JPanel card = card();
		JLabel title = RuneTamerPanel.boldLabel(slot.getName());
		if (active)
		{
			title.setForeground(new Color(110, 210, 120));
		}
		card.add(title);
		card.add(RuneTamerPanel.mutedLabel((active ? "Playing now &bull; " : "") + ChallengePreset.describe(slot.getRules())
			+ "<br>Crests: " + slot.getCrests() + " &bull; Lv.&nbsp;" + slot.getHighestLevel() + " &bull; Caught: " + slot.getCaught()
			+ (slot.getDeaths() == 0 ? "" : " &bull; Deaths: " + slot.getDeaths())
			+ (slot.isOver() ? "<br>" + ColoredText.color(RED, "Run over") : "")));
		card.add(Box.createVerticalStrut(3));
		JButton rename = RuneTamerPanel.smallButton("Rename");
		rename.addActionListener(e -> rename(slot));
		if (active)
		{
			card.add(buttonRow(rename));
			return card;
		}
		JButton load = RuneTamerPanel.smallButton("Load");
		load.setBackground(BUTTON_START);
		load.setForeground(Color.WHITE);
		load.addActionListener(e ->
		{
			if (!isBusy())
			{
				gameState.loadSlot(slot);
			}
		});
		JButton delete = RuneTamerPanel.smallButton("Delete");
		delete.setBackground(BUTTON_DANGER);
		delete.setForeground(Color.WHITE);
		delete.addActionListener(e -> delete(slot));
		card.add(buttonRow(load, rename, delete));
		return card;
	}

	private boolean isBusy()
	{
		if (gameState.isInBattle())
		{
			JOptionPane.showMessageDialog(WindowOwner.near(content), "Finish your battle first.", "RuneTamer", JOptionPane.INFORMATION_MESSAGE);
			return true;
		}
		return false;
	}

	private void start(String suggestedName, Set<ChallengeRule> rules)
	{
		if (isBusy())
		{
			return;
		}
		Object name = JOptionPane.showInputDialog(WindowOwner.near(content), "This starts a new save, and your current one stays in the list.\nName of the new save:",
			"New Save", JOptionPane.PLAIN_MESSAGE, null, null, suggestedName);
		if (name != null)
		{
			gameState.startNewSave(((String) name).trim().isEmpty() ? suggestedName : (String) name, rules);
		}
	}

	private void restart(SaveSlot slot)
	{
		if (!isBusy() && confirm("Start " + slot.getName() + " over?\nAll its progress is lost for good. Its rules stay the same.", "Restart"))
		{
			gameState.resetSave();
		}
	}

	private void endChallenge()
	{
		if (!isBusy() && confirm("Turn off all rules of this save?\nIt becomes a normal save, and you can't turn them on again.", "Turn Off Rules"))
		{
			gameState.endChallenge();
		}
	}

	private void delete(SaveSlot slot)
	{
		if (confirm("Delete " + slot.getName() + "?\nAll its progress is lost for good.", "Delete Save"))
		{
			gameState.deleteSlot(slot);
		}
	}

	private void rename(SaveSlot slot)
	{
		Object name = JOptionPane.showInputDialog(WindowOwner.near(content), "New name:", "Rename", JOptionPane.PLAIN_MESSAGE, null, null, slot.getName());
		if (name != null)
		{
			gameState.renameSlot(slot, (String) name);
		}
	}

	private boolean confirm(String question, String title)
	{
		return JOptionPane.showConfirmDialog(WindowOwner.near(content), question, title, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
	}
}
