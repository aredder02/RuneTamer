package com.runetamer.ui;

import com.runetamer.data.HealerRegistry;
import com.runetamer.data.ShopRegistry;
import com.runetamer.model.ServiceNpc;
import java.awt.Component;
import java.awt.Dimension;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import net.runelite.client.ui.components.IconTextField;

/**
 * A searchable list of all shopkeepers and healers and where to find them.
 */
class LocationsDialog extends JDialog
{
	private static final String[] COLUMNS = {"Location", "Kind", "NPC"};
	private static final int[] COLUMN_WIDTHS = {220, 170, 200};

	LocationsDialog(Component parent)
	{
		super(WindowOwner.of(parent), "Shops and healers");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		List<ServiceNpc> npcs = new ArrayList<>(HealerRegistry.getHealers());
		npcs.addAll(ShopRegistry.getShopkeepers());
		// Some shopkeepers are in more towns than fit in the column
		JTable table = Ui.table(COLUMNS, COLUMN_WIDTHS, 22, npcs.stream().map(npc -> new Object[]{npc.getLocation(), npc.getService(), npc.getName()})
			.collect(Collectors.toList()), row -> npcs.get(row).getLocation());
		TableRowSorter<TableModel> sorter = new TableRowSorter<>(table.getModel());
		sorter.setSortKeys(Collections.singletonList(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
		table.setRowSorter(sorter);

		IconTextField search = new IconTextField();
		search.setIcon(IconTextField.Icon.SEARCH);
		search.setBackground(Ui.BG_CARD);
		search.setPreferredSize(new Dimension(0, 28));
		search.setToolTipText("Search for a town, a kind of shop, Healer or a name");
		Ui.onChange(search.getDocument(), () -> sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText().trim()))));

		JLabel info = new JLabel("<html>Search for a town, a kind of shop, <b>Healer</b> or a name. Altars you can pray at heal as well.</html>");
		info.setForeground(Ui.TEXT_LIGHT);
		JScrollPane scroll = Ui.scrollTable(table);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		setContentPane(Ui.root(8, Ui.stack(6, info, search, null), scroll, null));
		setSize(620, 480);
		setLocationRelativeTo(WindowOwner.near(parent));
	}
}
