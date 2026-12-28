package com.runetamer.ui;

import com.runetamer.data.ItemLocks;
import com.runetamer.data.ItemRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.ItemDefinition;
import com.runetamer.model.MonsterInstance;
import com.runetamer.service.GameStateManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.FontManager;

/**
 * The held item of a party member. Dragging it onto the card of another monster hands it over, and a click opens a menu
 * to give it away, put it in the bag or take another one from the bag.
 */
class HeldItemSlot extends JLabel
{
	private static final Color BACKGROUND = new Color(30, 30, 33);
	private static final Color HOVER = new Color(48, 46, 38);
	private static final Color BORDER = new Color(90, 78, 48);
	private static final Color BORDER_TARGET = new Color(235, 185, 65);
	private static final Color TEXT_ITEM = new Color(235, 205, 130);
	private static final Color TEXT_EMPTY = new Color(135, 135, 135);
	private static final int HEIGHT = 22;

	private final GameStateManager gameState;
	private final MonsterInstance monster;
	private HeldItemSlot swapTarget;

	HeldItemSlot(GameStateManager gameState, MonsterInstance monster)
	{
		this.gameState = gameState;
		this.monster = monster;
		ItemDefinition item = getItem(monster);
		setText(item == null ? "Held item: none" : item.getName());
		setForeground(item == null ? TEXT_EMPTY : TEXT_ITEM);
		setFont(FontManager.getRunescapeFont());
		setToolTipText(item == null
			? "Click to give it an item from your bag"
			: item.getDescription() + " Drag it onto another monster, or click for more.");
		setOpaque(true);
		setBackground(BACKGROUND);
		setHighlighted(false);
		setAlignmentX(Component.LEFT_ALIGNMENT);
		setPreferredSize(new Dimension(0, HEIGHT));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, HEIGHT));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

		MouseAdapter mouse = new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				setBackground(HOVER);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				setBackground(BACKGROUND);
			}

			@Override
			public void mouseDragged(MouseEvent e)
			{
				if (item != null)
				{
					setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
					setSwapTarget(findSlot(e.getPoint()));
				}
			}

			@Override
			public void mouseReleased(MouseEvent e)
			{
				setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
				HeldItemSlot target = swapTarget;
				setSwapTarget(null);
				if (target != null)
				{
					gameState.swapHeldItems(monster, target.monster);
				}
				else if (contains(e.getPoint()) && isShowing())
				{
					createMenu().show(HeldItemSlot.this, 0, getHeight());
				}
			}
		};
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
	}

	private static ItemDefinition getItem(MonsterInstance monster)
	{
		return monster.getHeldItemId() == null ? null : ItemRegistry.get(monster.getHeldItemId());
	}

	private void setHighlighted(boolean highlighted)
	{
		setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(highlighted ? BORDER_TARGET : BORDER),
			BorderFactory.createEmptyBorder(0, 5, 0, 5)));
	}

	private void setSwapTarget(HeldItemSlot target)
	{
		if (swapTarget != target)
		{
			if (swapTarget != null)
			{
				swapTarget.setHighlighted(false);
			}
			if (target != null)
			{
				target.setHighlighted(true);
			}
			swapTarget = target;
		}
	}

	/**
	 * The slot of another monster whose card is at a point relative to this slot, or null.
	 */
	private HeldItemSlot findSlot(Point point)
	{
		Container card = getParent();
		Container list = card == null ? null : card.getParent();
		if (list == null)
		{
			return null;
		}
		Component target = list.getComponentAt(SwingUtilities.convertPoint(this, point, list));
		if (target == card || !(target instanceof Container))
		{
			return null;
		}
		for (Component child : ((Container) target).getComponents())
		{
			if (child instanceof HeldItemSlot)
			{
				return (HeldItemSlot) child;
			}
		}
		return null;
	}

	private JPopupMenu createMenu()
	{
		JPopupMenu menu = new JPopupMenu();
		List<MonsterInstance> party = gameState.getSave().getParty();
		ItemDefinition item = getItem(monster);
		if (item != null)
		{
			addHeading(menu, item.getName() + ": " + item.getDescription());
			for (MonsterInstance other : party)
			{
				if (other != monster)
				{
					ItemDefinition otherItem = getItem(other);
					JMenuItem give = new JMenuItem((otherItem == null ? "Give to " : "Swap with ") + getName(other)
						+ (otherItem == null ? "" : " (" + otherItem.getName() + ")"));
					give.addActionListener(e -> gameState.swapHeldItems(monster, other));
					menu.add(give);
				}
			}
			JMenuItem unequip = new JMenuItem("Put in bag");
			unequip.addActionListener(e -> gameState.unequipHeldItem(monster));
			menu.add(unequip);
			menu.addSeparator();
		}

		addHeading(menu, "From your bag");
		boolean any = false;
		for (ItemDefinition owned : ItemRegistry.getByCategory(ItemDefinition.Category.HELD_ITEM))
		{
			int count = gameState.getSave().getItemCount(owned.getId());
			if (count > 0)
			{
				any = true;
				JMenuItem equip = new JMenuItem(owned.getName() + " x" + count + ": " + owned.getDescription());
				if (!ItemLocks.isUnlocked(gameState.getSave(), owned))
				{
					equip.setText(owned.getName() + " x" + count + ": " + ItemLocks.describeLock(owned));
					equip.setDisabledIcon(new LockIcon(14));
					equip.setEnabled(false);
				}
				equip.addActionListener(e -> gameState.equipHeldItem(party.indexOf(monster), owned.getId()));
				menu.add(equip);
			}
		}
		if (!any)
		{
			addHeading(menu, "No held items. Shops sell some, and wild elites drop the best ones.");
		}
		return menu;
	}

	private static String getName(MonsterInstance monster)
	{
		return monster.getDisplayName(SpeciesRegistry.get(monster.getSpeciesId()));
	}

	private static void addHeading(JPopupMenu menu, String text)
	{
		JMenuItem heading = new JMenuItem(text);
		heading.setEnabled(false);
		menu.add(heading);
	}
}
