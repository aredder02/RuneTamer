package com.runetamer.ui;

import com.runetamer.data.HealerRegistry;
import com.runetamer.data.ShopRegistry;
import com.runetamer.model.ServiceNpc;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import net.runelite.client.ui.components.IconTextField;

/**
 * A searchable list of all shopkeepers and healers and where to find them.
 */
class LocationsDialog extends JDialog
{
	private static final Color BG_DARK = new Color(30, 30, 30);
	private static final Color BG_CARD = new Color(44, 44, 44);
	private static final Color ACCENT_GOLD = new Color(235, 185, 65);
	private static final Color TEXT_LIGHT = new Color(238, 238, 238);
	private static final String[] COLUMNS = {"Location", "Kind", "NPC"};
	private static final int[] COLUMN_WIDTHS = {220, 170, 200};

	LocationsDialog(Component parent)
	{
		super(WindowOwner.of(parent));
		setTitle("Shops and healers");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);

		DefaultTableModel model = new DefaultTableModel(COLUMNS, 0)
		{
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}
		};
		List<ServiceNpc> npcs = new ArrayList<>(HealerRegistry.getHealers());
		npcs.addAll(ShopRegistry.getShopkeepers());
		for (ServiceNpc npc : npcs)
		{
			model.addRow(new Object[]{npc.getLocation(), npc.getService(), npc.getName()});
		}

		JTable table = new JTable(model)
		{
			@Override
			public String getToolTipText(MouseEvent event)
			{
				// Some shopkeepers are in more towns than fit in the column
				int row = rowAtPoint(event.getPoint());
				return row < 0 ? null : getValueAt(row, 0).toString();
			}
		};
		table.setRowHeight(22);
		table.setBackground(BG_CARD);
		table.setForeground(TEXT_LIGHT);
		table.setGridColor(new Color(60, 60, 60));
		table.setRowSelectionAllowed(false);
		table.setFocusable(false);
		table.getTableHeader().setReorderingAllowed(false);
		table.getTableHeader().setForeground(ACCENT_GOLD);
		for (int i = 0; i < COLUMN_WIDTHS.length; i++)
		{
			table.getColumnModel().getColumn(i).setPreferredWidth(COLUMN_WIDTHS[i]);
		}
		TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
		sorter.setSortKeys(Collections.singletonList(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
		table.setRowSorter(sorter);

		IconTextField search = new IconTextField();
		search.setIcon(IconTextField.Icon.SEARCH);
		search.setBackground(BG_CARD);
		search.setPreferredSize(new Dimension(0, 28));
		search.setToolTipText("Search for a town, a kind of shop, Healer or a name");
		search.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				filter();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				filter();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
			}

			private void filter()
			{
				sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(search.getText().trim())));
			}
		});

		JLabel info = new JLabel("<html>Search for a town, a kind of shop, <b>Healer</b> or a name. Altars you can pray at heal as well.</html>");
		info.setForeground(TEXT_LIGHT);
		JPanel top = new JPanel(new BorderLayout(0, 6));
		top.setBackground(BG_DARK);
		top.add(info, BorderLayout.NORTH);
		top.add(search, BorderLayout.CENTER);

		JScrollPane scroll = new JScrollPane(table);
		scroll.getViewport().setBackground(BG_CARD);
		scroll.setBorder(BorderFactory.createLineBorder(new Color(65, 65, 65)));
		scroll.getVerticalScrollBar().setUnitIncrement(16);

		JPanel root = new JPanel(new BorderLayout(0, 8));
		root.setBackground(BG_DARK);
		root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		root.add(top, BorderLayout.NORTH);
		root.add(scroll, BorderLayout.CENTER);
		setContentPane(root);
		setSize(620, 480);
		setLocationRelativeTo(WindowOwner.near(parent));
	}
}
