package com.runetamer.ui;

import com.runetamer.RuneTamerConfig;
import com.runetamer.data.ItemLocks;
import com.runetamer.model.ChallengeRule;
import com.runetamer.model.PlayerSave;
import com.runetamer.service.GameStateManager;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.ItemComposition;
import net.runelite.api.widgets.WidgetItem;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.WidgetItemOverlay;

/**
 * Marks the OSRS items that are locked in saves with the Item Drop rule. It only shows them, and does not keep anyone from using them.
 */
public class LockedItemOverlay extends WidgetItemOverlay
{
	private static final Color SHADE = new Color(20, 12, 8, 150);
	private static final LockIcon LOCK = new LockIcon(14);

	private final GameStateManager gameState;
	private final RuneTamerConfig config;
	private final ItemManager itemManager;
	/** Item id to whether it is locked. Only used on the client thread. */
	private final Map<Integer, Boolean> locked = new HashMap<>();
	private volatile boolean outdated;

	@Inject
	private LockedItemOverlay(GameStateManager gameState, RuneTamerConfig config, ItemManager itemManager)
	{
		this.gameState = gameState;
		this.config = config;
		this.itemManager = itemManager;
		showOnInventory();
		showOnEquipment();
		showOnBank();
	}

	/**
	 * Must be called whenever the save changes.
	 */
	public void update()
	{
		outdated = true;
	}

	@Override
	public void renderItemOverlay(Graphics2D g, int itemId, WidgetItem widgetItem)
	{
		PlayerSave save = gameState.getSave();
		if (!config.lockedItemOverlay() || !save.isStarterChosen() || !save.hasRule(ChallengeRule.ITEM_DROP))
		{
			return;
		}
		if (outdated)
		{
			outdated = false;
			locked.clear();
		}
		if (locked.computeIfAbsent(itemId, id -> isLocked(save, id)))
		{
			Rectangle area = widgetItem.getCanvasBounds();
			g.setColor(SHADE);
			g.fillRect(area.x, area.y, area.width, area.height);
			LOCK.paintIcon(null, g, area.x + area.width - LOCK.getIconWidth() - 1, area.y + area.height - LOCK.getIconHeight() - 1);
		}
	}

	/**
	 * Must be called on the client thread. Items that can't be traded, such as quest items, are never locked.
	 */
	public boolean isLocked(PlayerSave save, int itemId)
	{
		int id = itemManager.canonicalize(itemId);
		ItemComposition item = itemManager.getItemComposition(id);
		return item.isTradeable() && !ItemLocks.isOsrsItemUnlocked(save, id, item.getPrice());
	}
}
