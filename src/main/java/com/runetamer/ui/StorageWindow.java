package com.runetamer.ui;

import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterInstance;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.RuneType;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.FontManager;

public class StorageWindow extends JDialog
{
	private static final int PARTY_SIZE = 6;
	private static final int COLUMNS = 6;
	private static final int ROWS = 5;
	private static final int PAGE_SIZE = COLUMNS * ROWS;
	private static final int GAP = 4;
	private static final Dimension SLOT_SIZE = new Dimension(94, 82);
	private static final Color BG_DARK = new Color(30, 30, 30);
	private static final Color BG_EMPTY = new Color(36, 36, 36);
	private static final Color BG_CARD = new Color(44, 44, 44);
	private static final Color BG_HOVER = new Color(62, 62, 66);
	private static final Color BORDER = new Color(65, 65, 65);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color TEXT_LIGHT = new Color(235, 235, 235);
	private static final Color TEXT_MUTED = new Color(175, 175, 175);
	private static final String HINT = "Click a monster to move it between your party and storage.";

	private final GameStateManager gameState;
	private final SpriteService spriteService;
	private final BooleanSupplier animated;
	private final JPanel partyGrid = new JPanel(new GridLayout(1, PARTY_SIZE, GAP, GAP));
	private final JPanel storageGrid = new JPanel(new GridLayout(ROWS, COLUMNS, GAP, GAP));
	private final JLabel partyLabel = headerLabel(SwingConstants.LEFT);
	private final JLabel storageLabel = headerLabel(SwingConstants.LEFT);
	private final JLabel pageLabel = headerLabel(SwingConstants.CENTER);
	private final JLabel statusLabel = new JLabel(HINT);
	private final JButton prevButton = new JButton("<");
	private final JButton nextButton = new JButton(">");
	private final Runnable stateListener = () -> SwingUtilities.invokeLater(this::rebuild);
	private int page;

	public StorageWindow(Component parent, GameStateManager gameState, SpriteService spriteService, BooleanSupplier animated)
	{
		super(WindowOwner.of(parent));
		this.gameState = gameState;
		this.spriteService = spriteService;
		this.animated = animated;

		setTitle("RuneTamer Storage Box");
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setResizable(false);

		prevButton.setFocusable(false);
		prevButton.addActionListener(e -> showPage(page - 1));
		nextButton.setFocusable(false);
		nextButton.addActionListener(e -> showPage(page + 1));
		pageLabel.setPreferredSize(new Dimension(90, 24));

		JPanel pager = darkPanel(new BorderLayout(GAP, 0));
		pager.add(prevButton, BorderLayout.WEST);
		pager.add(pageLabel, BorderLayout.CENTER);
		pager.add(nextButton, BorderLayout.EAST);

		JPanel storageHeader = darkPanel(new BorderLayout());
		storageHeader.add(storageLabel, BorderLayout.CENTER);
		storageHeader.add(pager, BorderLayout.EAST);

		partyGrid.setBackground(BG_DARK);
		storageGrid.setBackground(BG_DARK);

		statusLabel.setForeground(TEXT_MUTED);
		statusLabel.setFont(FontManager.getRunescapeFont());

		JPanel root = darkPanel(new BorderLayout(0, 12));
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(section(partyLabel, partyGrid), BorderLayout.NORTH);
		root.add(section(storageHeader, storageGrid), BorderLayout.CENTER);
		root.add(statusLabel, BorderLayout.SOUTH);
		setContentPane(root);

		gameState.addListener(stateListener);
		rebuild();
		pack();
		setLocationRelativeTo(WindowOwner.near(parent));
	}

	@Override
	public void dispose()
	{
		gameState.removeListener(stateListener);
		super.dispose();
	}

	private void showPage(int newPage)
	{
		page = newPage;
		rebuild();
	}

	private void rebuild()
	{
		List<MonsterInstance> party = gameState.getSave().getParty();
		List<MonsterInstance> storage = gameState.getSave().getStorage();
		int pages = Math.max(1, (storage.size() + PAGE_SIZE - 1) / PAGE_SIZE);
		page = Math.max(0, Math.min(page, pages - 1));

		partyLabel.setText("Party (" + party.size() + "/" + PARTY_SIZE + ")");
		storageLabel.setText("Storage (" + storage.size() + ")");
		pageLabel.setText("Page " + (page + 1) + " / " + pages);
		prevButton.setEnabled(page > 0);
		nextButton.setEnabled(page < pages - 1);

		fillGrid(partyGrid, party, 0, PARTY_SIZE, "Click to deposit", this::deposit);
		fillGrid(storageGrid, storage, page * PAGE_SIZE, PAGE_SIZE, "Click to withdraw", this::withdraw);
	}

	private void deposit(int index)
	{
		String name = nameOf(gameState.getSave().getParty(), index);
		statusLabel.setText(gameState.depositToStorage(index)
			? name + " was moved to storage."
			: "You need to keep at least one monster in your party.");
	}

	private void withdraw(int index)
	{
		String name = nameOf(gameState.getSave().getStorage(), index);
		statusLabel.setText(gameState.withdrawFromStorage(index)
			? name + " joined your party."
			: "Your party is full. Deposit a monster first.");
	}

	private static String nameOf(List<MonsterInstance> monsters, int index)
	{
		if (index >= monsters.size())
		{
			return "";
		}
		MonsterInstance mon = monsters.get(index);
		return mon.getDisplayName(SpeciesRegistry.get(mon.getSpeciesId()));
	}

	private void fillGrid(JPanel grid, List<MonsterInstance> monsters, int offset, int slots, String hint, IntConsumer onClick)
	{
		grid.removeAll();
		for (int i = offset; i < offset + slots; i++)
		{
			MonsterInstance mon = i < monsters.size() ? monsters.get(i) : null;
			MonsterSpecies species = mon == null ? null : SpeciesRegistry.get(mon.getSpeciesId());
			grid.add(species == null ? emptySlot() : monsterSlot(mon, species, i, hint, onClick));
		}
		grid.revalidate();
		grid.repaint();
	}

	private static JPanel emptySlot()
	{
		JPanel slot = new JPanel(new BorderLayout());
		slot.setBackground(BG_EMPTY);
		slot.setBorder(BorderFactory.createLineBorder(new Color(48, 48, 48)));
		slot.setPreferredSize(SLOT_SIZE);
		return slot;
	}

	private JPanel monsterSlot(MonsterInstance mon, MonsterSpecies species, int index, String hint, IntConsumer onClick)
	{
		MonsterCard slot = new MonsterCard(new BorderLayout(), animated);
		slot.setPreferredSize(SLOT_SIZE);
		slot.setBackground(BG_CARD);
		if (mon.isShiny())
		{
			slot.setRadiant(new Rectangle(24, 18, 46, 42));
		}
		slot.setBorder(BorderFactory.createCompoundBorder(
			BorderFactory.createLineBorder(BORDER),
			BorderFactory.createEmptyBorder(3, 3, 3, 3)
		));
		slot.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		slot.setToolTipText("<html><b>" + mon.getDisplayName(species) + "</b> Lv." + mon.getLevel() + "<br>"
			+ RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType())
			+ " &bull; " + mon.getNature().getDisplayName() + "<br>" + hint + "</html>");

		JLabel level = slotLabel("Lv." + mon.getLevel(), TEXT_MUTED);
		JLabel sprite = new JLabel("", SwingConstants.CENTER);
		sprite.setIcon(spriteService.getSprite(species, 40, mon.isShiny(), sprite::setIcon));
		JLabel name = slotLabel(mon.getDisplayName(species), TEXT_LIGHT);
		slot.add(level, BorderLayout.NORTH);
		slot.add(sprite, BorderLayout.CENTER);
		slot.add(name, BorderLayout.SOUTH);

		slot.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				slot.setBackground(BG_HOVER);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				slot.setBackground(BG_CARD);
			}

			@Override
			public void mousePressed(MouseEvent e)
			{
				if (SwingUtilities.isLeftMouseButton(e))
				{
					onClick.accept(index);
				}
			}
		});
		return slot;
	}

	private static JLabel slotLabel(String text, Color color)
	{
		JLabel label = new JLabel(text, SwingConstants.CENTER);
		label.setForeground(color);
		label.setFont(FontManager.getRunescapeSmallFont());
		return label;
	}

	private static JLabel headerLabel(int alignment)
	{
		JLabel label = new JLabel("", alignment);
		label.setForeground(ACCENT_GOLD);
		label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
		return label;
	}

	private static JPanel darkPanel(BorderLayout layout)
	{
		JPanel panel = new JPanel(layout);
		panel.setBackground(BG_DARK);
		return panel;
	}

	private static JPanel section(Component header, JPanel grid)
	{
		JPanel section = darkPanel(new BorderLayout(0, 6));
		section.add(header, BorderLayout.NORTH);
		section.add(grid, BorderLayout.CENTER);
		return section;
	}
}
