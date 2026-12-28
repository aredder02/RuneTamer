package com.runetamer.ui;

import static com.runetamer.ui.Ui.boldLabel;
import static com.runetamer.ui.Ui.makeClickable;
import static com.runetamer.ui.Ui.mutedLabel;
import static com.runetamer.ui.Ui.sectionLabel;
import static com.runetamer.ui.Ui.smallButton;
import com.runetamer.battle.Leveling;
import com.runetamer.data.GymRegistry;
import com.runetamer.model.*;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import lombok.RequiredArgsConstructor;
import net.runelite.client.ui.FontManager;

/**
 * The page of the sidebar with the current save, new challenges and all other saves.
 */
@RequiredArgsConstructor
class RunsPage
{
	private static final Color RED = new Color(240, 90, 80);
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
		Ui.add(content, mutedLabel("Pick one to start a new save. Your current save stays in the list below."), 4);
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
		content.add(smallButton("New save without rules", () -> start("New save", Collections.emptySet())));
		Ui.refresh(content);
	}

	private void add(JPanel card)
	{
		Ui.add(content, card, 5);
	}

	private void addSection(String title)
	{
		if (content.getComponentCount() > 0)
		{
			content.add(Box.createVerticalStrut(8));
		}
		Ui.add(content, sectionLabel(title), 3);
	}

	private static JPanel card()
	{
		JPanel card = Ui.sidebarCard();
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
		return card;
	}

	private static void addBadges(JPanel card, Set<ChallengeRule> rules)
	{
		if (!rules.isEmpty())
		{
			Ui.add(card, 3, new RuleBadges(rules, BADGES_WIDTH, FontManager.getRunescapeSmallFont()));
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
		card.add(boldLabel(slot.getName()));
		if (!slot.getName().equals(ChallengePreset.describe(save.getRules())))
		{
			card.add(mutedLabel(ChallengePreset.describe(save.getRules())));
		}
		addBadges(card, save.getRules());
		if (save.isRunOver())
		{
			JLabel over = boldLabel("RUN OVER");
			over.setForeground(RED);
			card.add(over);
		}
		card.add(mutedLabel("Crests: " + save.getBadges().size() + "/" + GymRegistry.getBadgeCount()
			+ (save.hasRule(ChallengeRule.LEVEL_CAP) ? " &bull; Level cap: " + Leveling.getCap(save) : "")
			+ (save.hasRule(ChallengeRule.PERMADEATH) ? " &bull; Deaths: " + save.getFallen().size() : "")));
		TrainerData next = GymRegistry.getNextArena(save);
		if (save.hasRule(ChallengeRule.YAMA) && next != null)
		{
			Ui.add(card, 3, mutedLabel("Next: " + next.getTitle()));
			card.add(TrialDialog.createBar(save, next));
			Ui.add(card, 3, smallButton("Show Evolutions", () -> new TrialDialog(content, save, next, spriteService).setVisible(true)));
		}

		JButton runCard = smallButton("Run Card", () -> new RunCardDialog(content, save, slot.getName(), spriteService).setVisible(true));
		runCard.setToolTipText("A picture of this run to share.");
		JButton restart = Ui.color(smallButton("Restart", () -> restart(slot)), BUTTON_DANGER);
		restart.setToolTipText("Start this save over from the beginning, with the same rules.");
		Ui.add(card, 4, buttonRow(runCard, restart));

		if (save.hasRule(ChallengeRule.ITEM_DROP))
		{
			JButton unlocks = smallButton("Item Unlocks", unlocksOpener);
			unlocks.setToolTipText("Which items are locked, and what unlocks them.");
			Ui.add(card, 4, unlocks);
		}
		if (save.hasRule(ChallengeRule.PERMADEATH) || !save.getFallen().isEmpty())
		{
			Ui.add(card, 4, smallButton("Memorial (" + save.getFallen().size() + ")",
				() -> new MemorialDialog(content, spriteService, slot.getName(), save.getFallen()).setVisible(true)));
		}
		if (!save.getRules().isEmpty())
		{
			JButton end = smallButton("Turn off all rules", this::endChallenge);
			end.setToolTipText("Keep playing this save without its challenge rules. They can't be turned on again.");
			Ui.add(card, 4, end);
		}
		return card;
	}

	private JPanel presetCard(ChallengePreset preset)
	{
		JPanel card = card();
		JLabel title = boldLabel(preset.getDisplayName());
		title.setForeground(Ui.GOLD);
		card.add(title);
		card.add(mutedLabel(preset.getDescription()));
		addBadges(card, preset.getRules());
		card.add(Ui.color(smallButton("Start", () -> start(preset.getDisplayName(), preset.getRules())), Ui.BUTTON_GO));
		return card;
	}

	private JPanel customCard()
	{
		JPanel card = card();
		JLabel title = boldLabel((customOpen ? "▾ " : "▸ ") + "Advanced / Custom Rules");
		card.add(title);
		makeClickable(card, () ->
		{
			customOpen = !customOpen;
			rebuild();
		});
		if (!customOpen)
		{
			return card;
		}
		JButton start = Ui.color(smallButton("Start with these rules", () -> start(ChallengePreset.describe(customRules), EnumSet.copyOf(customRules))),
			Ui.BUTTON_GO);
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
			card.add(mutedLabel(rule.getDescription()));
		}
		start.setEnabled(!customRules.isEmpty());
		Ui.add(card, 5, start);
		return card;
	}

	private JPanel slotCard(SaveSlot slot)
	{
		boolean active = slot == gameState.getActiveSlot();
		JPanel card = card();
		JLabel title = boldLabel(slot.getName());
		if (active)
		{
			title.setForeground(new Color(110, 210, 120));
		}
		card.add(title);
		card.add(mutedLabel((active ? "Playing now &bull; " : "") + ChallengePreset.describe(slot.getRules())
			+ "<br>Crests: " + slot.getCrests() + " &bull; Lv.&nbsp;" + slot.getHighestLevel() + " &bull; Caught: " + slot.getCaught()
			+ (slot.getDeaths() == 0 ? "" : " &bull; Deaths: " + slot.getDeaths())
			+ (slot.isOver() ? "<br>" + ColoredText.color(RED, "Run over") : "")));
		JButton rename = smallButton("Rename", () -> rename(slot));
		if (active)
		{
			Ui.add(card, 3, buttonRow(rename));
			return card;
		}
		JButton load = smallButton("Load", () ->
		{
			if (!isBusy())
			{
				gameState.loadSlot(slot);
			}
		});
		JButton delete = smallButton("Delete", () -> delete(slot));
		Ui.add(card, 3, buttonRow(Ui.color(load, Ui.BUTTON_GO), rename, Ui.color(delete, BUTTON_DANGER)));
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
