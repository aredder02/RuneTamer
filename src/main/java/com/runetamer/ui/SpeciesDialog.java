package com.runetamer.ui;

import com.runetamer.battle.BattleEngine;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.MonsterSpecies;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.PassiveAbility;
import com.runetamer.model.PlayerSave;
import com.runetamer.model.RuneType;
import com.runetamer.model.StatType;
import com.runetamer.service.SpriteService;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Shows the base stats, evolutions and moves of a species.
 */
class SpeciesDialog extends JDialog
{
	private static final Color BG_DARK = new Color(30, 30, 30);
	private static final Color BG_CARD = new Color(44, 44, 44);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color TEXT_LIGHT = new Color(238, 238, 238);
	private static final String[] COLUMNS = {"Lv", "Move", "Type", "Kind", "Power", "Acc", "RP", "Effect"};
	private static final int[] COLUMN_WIDTHS = {34, 150, 60, 66, 48, 48, 34, 300};

	private static final int ROW_HEIGHT = 24;
	private static final int LINE_HEIGHT = 16;

	SpeciesDialog(Component parent, PlayerSave save, SpriteService spriteService, MonsterSpecies species, boolean shiny)
	{
		super(WindowOwner.of(parent));
		setTitle("Runepedia - " + species.getName());
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JLabel header = new JLabel("<html><body style='width:430px'><b>#" + species.getDexNumber() + " " + species.getName() + "</b> &nbsp; "
			+ RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType())
			+ "<br>" + species.getDescription()
			+ "<br>" + formatStats(species)
			+ "<br>Defeating it trains <b>" + SpeciesRegistry.getEvStat(species).getDisplayName() + "</b> (+" + BattleEngine.EV_GAIN
			+ " Training, +" + BattleEngine.ELITE_EV_GAIN + " from an elite)"
			+ "<br>" + EvolutionText.format(species, save)
			+ "<br>" + formatAbilities(species) + "</body></html>");
		header.setForeground(TEXT_LIGHT);
		header.setFont(header.getFont().deriveFont(Font.PLAIN, 14f));
		header.setIconTextGap(12);
		header.setIcon(spriteService.getSprite(species, 80, shiny, header::setIcon));

		JTable table = createMoveTable(species);
		JScrollPane scroll = new JScrollPane(table);
		scroll.getViewport().setBackground(BG_CARD);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));
		scroll.setPreferredSize(new Dimension(750, table.getPreferredSize().height + ROW_HEIGHT + 8));

		JPanel root = new JPanel(new BorderLayout(0, 10));
		root.setBackground(BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(header, BorderLayout.NORTH);
		root.add(scroll, BorderLayout.CENTER);
		setContentPane(root);
		pack();
		setLocationRelativeTo(WindowOwner.near(parent));
	}

	private static JTable createMoveTable(MonsterSpecies species)
	{
		DefaultTableModel model = new DefaultTableModel(COLUMNS, 0)
		{
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}
		};
		String bossMove = MoveRegistry.getBossMoveId(species.getId());
		for (Map.Entry<Integer, String> learned : new TreeMap<>(species.getLearnset()).entrySet())
		{
			Move move = MoveRegistry.get(learned.getValue());
			boolean unique = learned.getValue().equals(bossMove);
			model.addRow(new Object[]{
				learned.getKey(),
				(unique ? "★ " : "") + move.getName(),
				"<html>" + move.getType().getColoredHtml() + "</html>",
				move.getCategory().getDisplayName(),
				move.getCategory() == MoveCategory.STATUS ? "-" : move.getPower(),
				move.getAccuracy() + "%",
				move.getMaxPp(),
				move.describeEffects().isEmpty() ? "-" : "<html>" + move.describeEffects() + "</html>"
			});
		}

		JTable table = new JTable(model)
		{
			@Override
			public String getToolTipText(MouseEvent event)
			{
				int row = rowAtPoint(event.getPoint());
				return row < 0 ? null : MoveRegistry.get(new TreeMap<>(species.getLearnset()).values().toArray(new String[0])[row]).getDescription();
			}
		};
		table.setRowHeight(ROW_HEIGHT);
		table.setBackground(BG_CARD);
		table.setForeground(TEXT_LIGHT);
		table.setGridColor(new Color(60, 60, 60));
		table.setRowSelectionAllowed(false);
		table.setFocusable(false);
		table.getTableHeader().setReorderingAllowed(false);
		table.getTableHeader().setForeground(ACCENT_GOLD);
		DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
		centered.setHorizontalAlignment(SwingConstants.CENTER);
		for (int i = 0; i < COLUMN_WIDTHS.length; i++)
		{
			table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
			if (i != 1 && i != COLUMN_WIDTHS.length - 1)
			{
				table.getColumnModel().getColumn(i).setCellRenderer(centered);
			}
		}
		// Long effects take several lines
		int effectColumn = COLUMNS.length - 1;
		int usableWidth = COLUMN_WIDTHS[effectColumn] * 9 / 10;
		for (int row = 0; row < table.getRowCount(); row++)
		{
			int width = table.getFontMetrics(table.getFont()).stringWidth(table.getValueAt(row, effectColumn).toString().replaceAll("</?html>", ""));
			table.setRowHeight(row, ROW_HEIGHT + width / usableWidth * LINE_HEIGHT);
		}
		return table;
	}

	/**
	 * The family of a species, and the abilities it can have. Each monster has one of them.
	 */
	private static String formatAbilities(MonsterSpecies species)
	{
		String family = SpeciesRegistry.getFamily(species.getId());
		StringJoiner lines = new StringJoiner("<br>");
		lines.add((family == null ? "" : "Family: <b>" + family + "</b> &bull; ")
			+ (species.getPossibleAbilities().size() == 1 ? "Ability:" : "Has one of these abilities:"));
		for (PassiveAbility ability : species.getPossibleAbilities())
		{
			lines.add("&bull; <font color='#EBB941'>" + ability.getDisplayName() + "</font>: " + ability.getDescription());
		}
		return lines.toString();
	}

	private static String formatStats(MonsterSpecies species)
	{
		StringJoiner stats = new StringJoiner(" &bull; ");
		for (StatType stat : StatType.values())
		{
			stats.add(stat.getDisplayName() + " " + species.getBaseStat(stat));
		}
		return stats.toString();
	}
}
