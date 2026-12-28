package com.runetamer.ui;

import com.runetamer.RuneTamerConfig;
import com.runetamer.battle.Leveling;
import com.runetamer.data.ArenaTrials;
import com.runetamer.data.GymRegistry;
import com.runetamer.data.SpeciesRegistry;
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
 * A small box over the game with the progress of a challenge, for viewers who join in the middle of it.
 */
public class RunOverlay extends OverlayPanel
{
	private static final Color GOLD = new Color(235, 185, 65);
	private static final Color RED = new Color(240, 90, 80);
	private static final int WIDTH = 165;

	private final GameStateManager gameState;
	private final RuneTamerConfig config;
	/** What the box shows. It only changes with the save. */
	private volatile List<LayoutableRenderableEntity> lines = Collections.emptyList();

	@Inject
	private RunOverlay(GameStateManager gameState, RuneTamerConfig config)
	{
		this.gameState = gameState;
		this.config = config;
		setPosition(OverlayPosition.TOP_LEFT);
	}

	/**
	 * Must be called whenever the save changes.
	 */
	public void update()
	{
		PlayerSave save = gameState.getSave();
		if (save.getRules().isEmpty() || !save.isStarterChosen())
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
		addLine(updated, "Crests", save.getBadges().size() + "/" + GymRegistry.getBadgeCount(), Color.WHITE);
		if (save.hasRule(ChallengeRule.LEVEL_CAP))
		{
			addLine(updated, "Level cap", String.valueOf(Leveling.getCap(save)), Color.WHITE);
		}
		TrainerData next = GymRegistry.getNextArena(save);
		if (next != null && save.hasRule(ChallengeRule.YAMA))
		{
			int required = ArenaTrials.getRequired(save, next).size();
			int missing = ArenaTrials.getMissing(save, next).size();
			addLine(updated, "Evolutions", required - missing + "/" + required, missing == 0 ? Color.GREEN : Color.WHITE);
		}
		if (save.hasRule(ChallengeRule.PERMADEATH))
		{
			addLine(updated, "Deaths", String.valueOf(save.getFallen().size()), save.getFallen().isEmpty() ? Color.WHITE : RED);
		}
		addLine(updated, "Radiants", String.valueOf(save.getRuneDexShiny().size()), Color.WHITE);
		addLine(updated, "Runepedia", save.getRuneDexCaught().size() + "/" + SpeciesRegistry.all().size(), Color.WHITE);
		if (next != null)
		{
			addLine(updated, "Next", next.getName(), GOLD);
		}
		lines = updated;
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
