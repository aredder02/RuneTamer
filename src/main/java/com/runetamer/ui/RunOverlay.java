package com.runetamer.ui;

import com.runetamer.RuneTamerConfig;
import com.runetamer.battle.Leveling;
import com.runetamer.data.ArenaTrials;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.ItemLocks;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.TrainerData;
import com.runetamer.service.GameStateManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LayoutableRenderableEntity;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * A small box over the game with the progress of a save and what its challenge rules make important, also for viewers who join late.
 */
public class RunOverlay extends OverlayPanel
{
	private static final Color GOLD = new Color(235, 185, 65);
	private static final Color RED = new Color(240, 90, 80);
	private static final int WIDTH = 200;

	private final GameStateManager gameState;
	private final RuneTamerConfig config;
	/** What the box shows. It only changes with the save. */
	private volatile List<LayoutableRenderableEntity> lines = Collections.emptyList();
	/** Every tradeable OSRS item, or none while they are not known. */
	private volatile List<OsrsItemSearch.OsrsItem> osrsItems = Collections.emptyList();

	@Inject
	private RunOverlay(GameStateManager gameState, RuneTamerConfig config)
	{
		this.gameState = gameState;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	public void setOsrsItems(List<OsrsItemSearch.OsrsItem> items)
	{
		osrsItems = items;
		update();
	}

	/**
	 * Must be called whenever the save changes.
	 */
	public void update()
	{
		PlayerSave save = gameState.getSave();
		if (!save.isStarterChosen())
		{
			lines = Collections.emptyList();
			return;
		}
		List<LayoutableRenderableEntity> updated = new ArrayList<>();
		updated.add(TitleComponent.builder().text(gameState.getActiveSlot().getName()).color(GOLD).build());
		if (save.isRunOver())
		{
			updated.add(TitleComponent.builder().text("RUN OVER").color(RED).build());
		}
		// First what the player works on now, and then the totals
		TrainerData next = getNextLeader(save);
		if (next != null)
		{
			addLine(updated, "Next battle", next.getName(), GOLD);
			int required = ArenaTrials.getRequired(save, next).size();
			if (required > 0)
			{
				int done = required - ArenaTrials.getMissing(save, next).size();
				addLine(updated, "Evolutions for it", done + "/" + required, done == required ? Color.GREEN : Color.WHITE);
			}
		}
		addLine(updated, "Crests", save.getBadges().size() + "/" + GymRegistry.getBadgeCount(), Color.WHITE);
		addLine(updated, "Champions", save.getEliteFourDefeated().size() + "/" + GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR).size(), Color.WHITE);
		if (save.hasRule(ChallengeRule.PERMADEATH) || !save.getFallen().isEmpty())
		{
			addLine(updated, "Monsters lost", String.valueOf(save.getFallen().size()), save.getFallen().isEmpty() ? Color.WHITE : RED);
		}
		if (save.hasRule(ChallengeRule.ITEM_DROP))
		{
			addLine(updated, "Bag items unlocked", ItemLocks.countUnlocked(save) + "/" + ItemLocks.countAll(), Color.WHITE);
			List<OsrsItemSearch.OsrsItem> items = osrsItems;
			if (!items.isEmpty())
			{
				addLine(updated, "OSRS items unlocked", items.stream()
					.filter(item -> ItemLocks.isOsrsItemUnlocked(save, item.getItemId(), item.getValue())).count() + "/" + items.size(), Color.WHITE);
			}
		}
		if (save.hasRule(ChallengeRule.LEVEL_CAP))
		{
			addLine(updated, "Level cap", String.valueOf(Leveling.getCap(save)), Color.WHITE);
		}
		lines = updated;
	}

	/**
	 * The arena leader, Grandmaster or champion that the player has to beat next, or null if none is left.
	 */
	private static TrainerData getNextLeader(PlayerSave save)
	{
		TrainerData arena = GymRegistry.getNextArena(save);
		return arena != null ? arena : GymRegistry.getByKind(TrainerData.Kind.ELITE_FOUR).stream()
			.filter(leader -> !save.hasBeaten(leader)).findFirst().orElse(null);
	}

	private static void addLine(List<LayoutableRenderableEntity> lines, String left, String right, Color color)
	{
		lines.add(LineComponent.builder().left(left).right(right).rightColor(color).build());
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.runOverlay() || lines.isEmpty())
		{
			return null;
		}
		panelComponent.setPreferredSize(new Dimension(WIDTH, 0));
		panelComponent.getChildren().addAll(lines);
		return super.render(graphics);
	}
}
