package com.runetamer.ui;

import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.*;
import com.runetamer.service.GameStateManager;
import com.runetamer.service.SpriteService;
import java.awt.*;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;
import javax.swing.*;
import net.runelite.client.ui.FontManager;

public class StorageWindow extends JDialog
{
	private static final int PARTY_SIZE = 6;
	private static final int COLUMNS = 6;
	private static final int ROWS = 5;
	private static final int PAGE_SIZE = COLUMNS * ROWS;
	private static final int GAP = 4;
	private static final Dimension SLOT_SIZE = new Dimension(94, 82);
	private static final Color BG_EMPTY = new Color(36, 36, 36);
	private static final Color BG_HOVER = new Color(62, 62, 66);
	private static final Color TEXT_LIGHT = new Color(235, 235, 235);
	private static final Color TEXT_MUTED = new Color(175, 175, 175);
	private static final String HINT = "Click a monster to move it between your party and storage.";

	private final GameStateManager gameState;
	private final SpriteService spriteService;
	private final BooleanSupplier animated;
	private final JPanel partyGrid = Ui.panel(new GridLayout(1, PARTY_SIZE, GAP, GAP), Ui.BG_DARK);
	private final JPanel storageGrid = Ui.panel(new GridLayout(ROWS, COLUMNS, GAP, GAP), Ui.BG_DARK);
	private final JLabel partyLabel = Ui.label("", Ui.GOLD, 13f, Font.BOLD);
	private final JLabel storageLabel = Ui.label("", Ui.GOLD, 13f, Font.BOLD);
	private final JLabel pageLabel = Ui.label("", Ui.GOLD, 13f, Font.BOLD);
	private final JLabel statusLabel = Ui.label(HINT, TEXT_MUTED, FontManager.getRunescapeFont());
	private final Runnable stateListener = () -> SwingUtilities.invokeLater(this::rebuild);
	private int page;
	private final JButton prevButton = Ui.button("<", () -> showPage(page - 1));
	private final JButton nextButton = Ui.button(">", () -> showPage(page + 1));

	public StorageWindow(Component parent, GameStateManager gameState, SpriteService spriteService, BooleanSupplier animated)
	{
		super(WindowOwner.of(parent), "RuneTamer Storage Box");
		this.gameState = gameState;
		this.spriteService = spriteService;
		this.animated = animated;

		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		setResizable(false);

		pageLabel.setHorizontalAlignment(SwingConstants.CENTER);
		pageLabel.setPreferredSize(new Dimension(90, 24));

		JPanel pager = Ui.panel(new BorderLayout(GAP, 0), Ui.BG_DARK);
		pager.add(prevButton, BorderLayout.WEST);
		pager.add(pageLabel, BorderLayout.CENTER);
		pager.add(nextButton, BorderLayout.EAST);

		JPanel storageHeader = Ui.panel(new BorderLayout(), Ui.BG_DARK);
		storageHeader.add(storageLabel, BorderLayout.CENTER);
		storageHeader.add(pager, BorderLayout.EAST);

		gameState.addListener(stateListener);
		rebuild();
		Ui.open(this, parent, Ui.root(12, Ui.stack(6, partyLabel, partyGrid, null), Ui.stack(6, storageHeader, storageGrid, null), statusLabel));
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
		Ui.refresh(grid);
	}

	private static JPanel emptySlot()
	{
		JPanel slot = Ui.panel(new BorderLayout(), BG_EMPTY);
		slot.setBorder(BorderFactory.createLineBorder(new Color(48, 48, 48)));
		slot.setPreferredSize(SLOT_SIZE);
		return slot;
	}

	private JPanel monsterSlot(MonsterInstance mon, MonsterSpecies species, int index, String hint, IntConsumer onClick)
	{
		MonsterCard slot = new MonsterCard(new BorderLayout(), animated);
		slot.setPreferredSize(SLOT_SIZE);
		slot.setBackground(Ui.BG_CARD);
		if (mon.isShiny())
		{
			slot.setRadiant(new Rectangle(24, 18, 46, 42));
		}
		slot.setBorder(Ui.frame(Ui.LINE, 3, 3));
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

		Ui.makeClickable(slot, Ui.BG_CARD, BG_HOVER, () -> onClick.accept(index));
		return slot;
	}

	private static JLabel slotLabel(String text, Color color)
	{
		JLabel label = Ui.label(text, color, FontManager.getRunescapeSmallFont());
		label.setHorizontalAlignment(SwingConstants.CENTER);
		return label;
	}
}
