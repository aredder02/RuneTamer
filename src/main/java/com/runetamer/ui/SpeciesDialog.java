package com.runetamer.ui;

import com.runetamer.battle.BattleEngine;
import com.runetamer.data.MoveRegistry;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.*;
import com.runetamer.service.SpriteService;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Shows the base stats, evolutions and moves of a species.
 */
class SpeciesDialog extends JDialog
{
	private static final String[] COLUMNS = {"Lv", "Move", "Type", "Kind", "Power", "Acc", "RP", "Effect"};
	private static final int[] COLUMN_WIDTHS = {34, 150, 60, 66, 48, 48, 34, 300};

	private static final int ROW_HEIGHT = 24;
	private static final int LINE_HEIGHT = 16;

	SpeciesDialog(Component parent, PlayerSave save, SpriteService spriteService, MonsterSpecies species, boolean shiny)
	{
		super(WindowOwner.of(parent), "Runepedia - " + species.getName());
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		JLabel header = Ui.label(Ui.wrap(430, "<b>#" + species.getDexNumber() + " " + species.getName() + "</b> &nbsp; "
			+ RuneType.formatColoredTypes(species.getPrimaryType(), species.getSecondaryType())
			+ "<br>" + species.getDescription()
			+ "<br>" + formatStats(species)
			+ "<br>Defeating it trains <b>" + SpeciesRegistry.getEvStat(species).getDisplayName() + "</b> (+" + BattleEngine.EV_GAIN
			+ " Training, +" + BattleEngine.ELITE_EV_GAIN + " from an elite)"
			+ "<br>" + EvolutionText.format(species, save)
			+ "<br>" + formatAbilities(species)), Ui.TEXT_LIGHT, 14f, Font.PLAIN);
		header.setIconTextGap(12);
		header.setIcon(spriteService.getSprite(species, 80, shiny, header::setIcon));

		JTable table = createMoveTable(species);
		JScrollPane scroll = Ui.scrollTable(table);
		scroll.setPreferredSize(new Dimension(750, table.getPreferredSize().height + ROW_HEIGHT + 8));
		Ui.open(this, parent, Ui.root(10, header, scroll, null));
	}

	private static JTable createMoveTable(MonsterSpecies species)
	{
		List<Object[]> rows = new ArrayList<>();
		List<Move> moves = new ArrayList<>();
		String bossMove = MoveRegistry.getBossMoveId(species.getId());
		for (Map.Entry<Integer, String> learned : new TreeMap<>(species.getLearnset()).entrySet())
		{
			Move move = MoveRegistry.get(learned.getValue());
			moves.add(move);
			boolean unique = learned.getValue().equals(bossMove);
			rows.add(new Object[]{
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

		JTable table = Ui.table(COLUMNS, COLUMN_WIDTHS, ROW_HEIGHT, rows, row -> moves.get(row).getDescription());
		DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
		centered.setHorizontalAlignment(SwingConstants.CENTER);
		for (int i = 0; i < COLUMN_WIDTHS.length; i++)
		{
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
