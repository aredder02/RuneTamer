package com.runetamer.model;

import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * How the card of a boss is decorated in battle.
 */
@RequiredArgsConstructor
public class BossFrame
{
	private static final int MIN_TEXT_BRIGHTNESS = 900;

	@Getter
	private final String title;
	@Getter
	private final Color mainColor;
	@Getter
	private final Color accentColor;
	private final String ornament;
	private final String edge;

	/**
	 * The accent colour, or the main one if the accent is too dark to read on a dark background.
	 */
	public Color getTextColor()
	{
		int brightness = accentColor.getRed() * 3 + accentColor.getGreen() * 6 + accentColor.getBlue();
		return brightness < MIN_TEXT_BRIGHTNESS ? mainColor : accentColor;
	}

	/**
	 * The name of the drawing in the corners.
	 */
	public String getOrnament()
	{
		return ornament;
	}

	/**
	 * The name of the pattern along the edges.
	 */
	public String getEdge()
	{
		return edge;
	}
}
