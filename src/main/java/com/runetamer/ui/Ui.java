package com.runetamer.ui;

import com.runetamer.battle.Leveling;
import com.runetamer.model.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.Document;
import net.runelite.client.ui.FontManager;

/**
 * The colors and the parts that the windows and the sidebar have in common.
 */
final class Ui
{
	static final Color BG_DARK = new Color(30, 30, 30);
	static final Color BG_CARD = new Color(44, 44, 44);
	static final Color LINE = new Color(65, 65, 65);
	static final Color GOLD = new Color(235, 185, 65);
	static final Color GREEN = new Color(90, 205, 105);
	static final Color TEXT_LIGHT = new Color(238, 238, 238);
	static final Color TEXT_MUTED = new Color(180, 180, 180);
	static final Color BUTTON_GO = new Color(45, 115, 65);
	private static final Color SIDEBAR_CARD = new Color(45, 45, 48);
	private static final Color SIDEBAR_HOVER = new Color(56, 56, 62);

	private Ui()
	{
	}

	static JPanel panel(LayoutManager layout, Color background)
	{
		JPanel panel = new JPanel(layout);
		panel.setBackground(background);
		return panel;
	}

	/**
	 * A dark panel with components below each other, of which the one in the middle gets the room that is left. Null leaves one out.
	 */
	static JPanel stack(int gap, Component top, Component middle, Component bottom)
	{
		JPanel panel = panel(new BorderLayout(0, gap), BG_DARK);
		add(panel, top, BorderLayout.NORTH);
		add(panel, middle, BorderLayout.CENTER);
		add(panel, bottom, BorderLayout.SOUTH);
		return panel;
	}

	private static void add(JPanel panel, Component component, String place)
	{
		if (component != null)
		{
			panel.add(component, place);
		}
	}

	/**
	 * Lets a panel put its components below each other, each as high as it wants to be.
	 */
	static JPanel column(JPanel panel, Color background)
	{
		panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
		panel.setBackground(background);
		return panel;
	}

	/**
	 * Adds a component to a column, below a gap.
	 */
	static void add(JComponent column, int gap, Component component)
	{
		column.add(Box.createVerticalStrut(gap));
		column.add(component);
	}

	/**
	 * Adds a component to a column, above a gap.
	 */
	static void add(JComponent column, Component component, int gap)
	{
		column.add(component);
		column.add(Box.createVerticalStrut(gap));
	}

	/**
	 * Must be called after the components of a visible panel have changed.
	 */
	static void refresh(JComponent panel)
	{
		panel.revalidate();
		panel.repaint();
	}

	static void smooth(Graphics2D g)
	{
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
	}

	static Border padding(int size)
	{
		return BorderFactory.createEmptyBorder(size, size, size, size);
	}

	static Border frame(Color color, int vertical, int horizontal)
	{
		return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color),
			BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal));
	}

	static void setHeight(JComponent component, int width, int height)
	{
		component.setPreferredSize(new Dimension(width, height));
		component.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
	}

	/**
	 * Fills a new window, and puts it in the middle of the one that it belongs to.
	 */
	static void open(JDialog dialog, Component parent, JComponent content)
	{
		dialog.setContentPane(content);
		dialog.pack();
		dialog.setLocationRelativeTo(WindowOwner.near(parent));
	}

	/**
	 * A window as its content usually is: with a margin, and with a gap between its parts.
	 */
	static JPanel root(int gap, Component top, Component middle, Component bottom)
	{
		JPanel root = stack(gap, top, middle, bottom);
		root.setBorder(padding(10));
		return root;
	}

	static JScrollPane scroll(Component view, Border border)
	{
		JScrollPane scroll = new JScrollPane(view);
		scroll.setBorder(border);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		return scroll;
	}

	/**
	 * Scrolls a list that is always as wide as the window.
	 */
	static JScrollPane scrollList(Component list, Border border)
	{
		JScrollPane scroll = scroll(list, border);
		scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		return scroll;
	}

	static JLabel label(String text, Color color, Font font)
	{
		JLabel label = new JLabel(text);
		label.setForeground(color);
		label.setFont(font);
		return label;
	}

	static JLabel label(String text, Color color, float size, int style)
	{
		JLabel label = new JLabel(text);
		style(label, color, size, style);
		return label;
	}

	static void style(JComponent component, Color color, float size, int style)
	{
		component.setForeground(color);
		component.setFont(component.getFont().deriveFont(style, size));
	}

	/**
	 * A label in a smooth font. The RuneScape font of the client is made of pixels and only looks right at its own size of 16.
	 */
	static JLabel smoothLabel(String text, Color color, float size, int style)
	{
		return label(text, color, smoothFont(size, style));
	}

	static Font smoothFont(float size, int style)
	{
		return FontManager.getDefaultFont().deriveFont(style, size);
	}

	/**
	 * Text that is broken into lines of a width.
	 */
	static String wrap(int width, String text)
	{
		return "<html><body style='width:" + width + "px'>" + text + "</body></html>";
	}

	static JButton button(String text, Runnable onClick)
	{
		JButton button = new JButton(text);
		setUp(button, onClick);
		return button;
	}

	static void setUp(JButton button, Runnable onClick)
	{
		button.setFocusable(false);
		button.addActionListener(e -> onClick.run());
	}

	static <T extends JComponent> T color(T component, Color background)
	{
		component.setBackground(background);
		component.setForeground(Color.WHITE);
		return component;
	}

	static void onChange(Document text, Runnable listener)
	{
		text.addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e)
			{
				listener.run();
			}

			@Override
			public void removeUpdate(DocumentEvent e)
			{
				listener.run();
			}

			@Override
			public void changedUpdate(DocumentEvent e)
			{
			}
		});
	}

	static void makeClickable(JComponent card, Color background, Color hover, Runnable onClick)
	{
		card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		card.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseEntered(MouseEvent e)
			{
				card.setBackground(hover);
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				card.setBackground(background);
			}

			@Override
			public void mousePressed(MouseEvent e)
			{
				if (SwingUtilities.isLeftMouseButton(e))
				{
					onClick.run();
				}
			}
		});
	}

	/**
	 * A table that can't be edited. The tooltip is that of a row, by its number in the list.
	 */
	static JTable table(String[] columns, int[] widths, int rowHeight, List<Object[]> rows, IntFunction<String> tooltip)
	{
		JTable table = new JTable(new DefaultTableModel(rows.toArray(new Object[0][]), columns))
		{
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}

			@Override
			public String getToolTipText(MouseEvent event)
			{
				int row = rowAtPoint(event.getPoint());
				return row < 0 ? null : tooltip.apply(convertRowIndexToModel(row));
			}
		};
		table.setRowHeight(rowHeight);
		table.setBackground(BG_CARD);
		table.setForeground(TEXT_LIGHT);
		table.setGridColor(new Color(60, 60, 60));
		table.setRowSelectionAllowed(false);
		table.setFocusable(false);
		table.getTableHeader().setReorderingAllowed(false);
		table.getTableHeader().setForeground(GOLD);
		for (int i = 0; i < widths.length; i++)
		{
			table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
		}
		return table;
	}

	static JScrollPane scrollTable(JTable table)
	{
		JScrollPane scroll = new JScrollPane(table);
		scroll.setBorder(BorderFactory.createLineBorder(LINE));
		scroll.getViewport().setBackground(BG_CARD);
		return scroll;
	}

	static JProgressBar bar(int value, int max, String text, Color color, int width, int height)
	{
		JProgressBar bar = new JProgressBar(0, max);
		bar.setValue(value);
		bar.setStringPainted(true);
		bar.setString(text);
		bar.setForeground(color);
		bar.setBorderPainted(false);
		setHeight(bar, width, height);
		return bar;
	}

	static JProgressBar hpBar(MonsterInstance mon, MonsterSpecies species, String slash, int width, int height)
	{
		int max = mon.getMaxHp(species);
		int hp = Math.min(max, mon.getCurrentHp());
		double share = max == 0 ? 0 : (double) hp / max;
		return bar(hp, max, "HP " + hp + slash + max,
			share > 0.5 ? new Color(70, 185, 85) : share > 0.25 ? new Color(225, 185, 55) : new Color(210, 65, 65), width, height);
	}

	static JProgressBar xpBar(MonsterInstance mon, PlayerSave save, String slash, String maxText, String capText, int width, int height)
	{
		int needed = mon.getXpNeededForCurrentLevel();
		int xp = mon.getXpIntoCurrentLevel();
		JProgressBar bar = bar(Math.min(needed, xp), needed, mon.getLevel() >= MonsterInstance.MAX_LEVEL ? maxText
			: mon.getLevel() >= Leveling.getCap(save) ? capText : "XP " + xp + slash + needed, new Color(75, 155, 235), width, height);
		bar.setBackground(new Color(30, 38, 52));
		return bar;
	}

	/**
	 * A row of a list in a window.
	 */
	static JPanel card(Component content, Component button)
	{
		JPanel card = panel(new BorderLayout(8, 0), new Color(44, 44, 48));
		card.setBorder(frame(LINE, 7, 8));
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.add(content, BorderLayout.CENTER);
		card.add(button, BorderLayout.EAST);
		return card;
	}

	/**
	 * A title above a description, next to a picture unless that is null.
	 */
	static JPanel info(Icon picture, String title, String description)
	{
		JPanel root = new JPanel(new BorderLayout(8, 0));
		root.setOpaque(false);
		if (picture != null)
		{
			JLabel pictureLabel = new JLabel(picture, SwingConstants.CENTER);
			pictureLabel.setPreferredSize(new Dimension(36, 32));
			root.add(pictureLabel, BorderLayout.WEST);
		}
		JPanel info = column(new JPanel(), root.getBackground());
		info.setOpaque(false);
		info.add(label(title, TEXT_LIGHT, 16f, Font.BOLD));
		info.add(label(wrap(175, description), TEXT_MUTED, 16f, Font.PLAIN));
		root.add(info, BorderLayout.CENTER);
		return root;
	}

	/**
	 * A card for the sidebar.
	 */
	static JPanel sidebarCard()
	{
		return styleSidebarCard(new JPanel());
	}

	static <T extends JPanel> T styleSidebarCard(T card)
	{
		column(card, SIDEBAR_CARD);
		card.setBorder(frame(new Color(68, 68, 72), 6, 7));
		card.setAlignmentX(Component.LEFT_ALIGNMENT);
		card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));
		return card;
	}

	static void makeClickable(JPanel sidebarCard, Runnable onClick)
	{
		makeClickable(sidebarCard, SIDEBAR_CARD, SIDEBAR_HOVER, onClick);
	}

	static JLabel sectionLabel(String text)
	{
		return label(text, GOLD, FontManager.getRunescapeBoldFont());
	}

	static JLabel boldLabel(String text)
	{
		return label(text, TEXT_LIGHT, FontManager.getRunescapeBoldFont());
	}

	static String wrapSidebar(String text)
	{
		return wrap(145, text);
	}

	static JLabel mutedLabel(String text)
	{
		return label(wrapSidebar(text), TEXT_MUTED, FontManager.getRunescapeFont());
	}

	static JButton smallButton(String text, Runnable onClick)
	{
		return smallButton(text, (JButton button) -> onClick.run());
	}

	/**
	 * The listener gets the button itself.
	 */
	static JButton smallButton(String text, Consumer<JButton> onClick)
	{
		JButton button = new JButton(text);
		setUp(button, () -> onClick.accept(button));
		button.setFont(FontManager.getRunescapeFont());
		button.setAlignmentX(Component.LEFT_ALIGNMENT);
		button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
		return button;
	}
}
