package com.runetamer.ui;

import com.runetamer.battle.BattleLogEntry;
import java.awt.Color;
import java.awt.Font;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JTextPane;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;

/**
 * The battle history, with a colour for every kind of line.
 */
class BattleLogPane extends JTextPane
{
	private static final Map<BattleLogEntry.Kind, AttributeSet> STYLES = new EnumMap<>(BattleLogEntry.Kind.class);

	static
	{
		style(BattleLogEntry.Kind.INFO, new Color(225, 225, 225), false);
		style(BattleLogEntry.Kind.PLAYER_MOVE, new Color(120, 190, 255), true);
		style(BattleLogEntry.Kind.ENEMY_MOVE, new Color(255, 145, 125), true);
		style(BattleLogEntry.Kind.DAMAGE, new Color(225, 225, 225), false);
		style(BattleLogEntry.Kind.STRONG_DAMAGE, new Color(255, 165, 50), true);
		style(BattleLogEntry.Kind.WEAK_DAMAGE, new Color(150, 150, 160), false);
		style(BattleLogEntry.Kind.FAILED, new Color(150, 150, 160), false);
		style(BattleLogEntry.Kind.HEAL, new Color(115, 220, 130), false);
		style(BattleLogEntry.Kind.STATUS, new Color(205, 150, 255), false);
		style(BattleLogEntry.Kind.STAT_UP, new Color(145, 225, 115), false);
		style(BattleLogEntry.Kind.STAT_DOWN, new Color(240, 125, 150), false);
		style(BattleLogEntry.Kind.ABILITY, new Color(95, 215, 215), false);
		style(BattleLogEntry.Kind.FAINT, new Color(255, 85, 75), true);
		style(BattleLogEntry.Kind.REWARD, new Color(235, 185, 65), false);
		style(BattleLogEntry.Kind.LEVEL_UP, new Color(125, 165, 255), false);
		style(BattleLogEntry.Kind.CAUGHT, new Color(110, 235, 125), true);
	}

	BattleLogPane()
	{
		setEditable(false);
		setBackground(new Color(18, 18, 20));
		setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
	}

	private static void style(BattleLogEntry.Kind kind, Color color, boolean bold)
	{
		SimpleAttributeSet style = new SimpleAttributeSet();
		StyleConstants.setForeground(style, color);
		StyleConstants.setBold(style, bold);
		StyleConstants.setFontFamily(style, Font.MONOSPACED);
		StyleConstants.setFontSize(style, 12);
		STYLES.put(kind, style);
	}

	void showEntries(List<BattleLogEntry> entries)
	{
		Document document = getDocument();
		try
		{
			document.remove(0, document.getLength());
			for (BattleLogEntry entry : entries)
			{
				document.insertString(document.getLength(), (document.getLength() == 0 ? "" : "\n") + entry.getText(), STYLES.get(entry.getKind()));
			}
		}
		catch (BadLocationException e)
		{
			throw new IllegalStateException(e);
		}
		setCaretPosition(document.getLength());
	}
}
