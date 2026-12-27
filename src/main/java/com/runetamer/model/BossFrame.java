package com.runetamer.model;

import java.awt.Color;

/**
 * How the card of a boss is decorated in battle.
 */
public class BossFrame
{
	private static final int MIN_TEXT_BRIGHTNESS = 900;

	private final String title;
	private final Color mainColor;
	private final Color accentColor;
	private final String ornament;
	private final String edge;

	public BossFrame(String title, Color mainColor, Color accentColor, String ornament, String edge)
	{
		this.title = title;
		this.mainColor = mainColor;
		this.accentColor = accentColor;
		this.ornament = ornament;
		this.edge = edge;
	}

	public String getTitle()
	{
		return title;
	}

	public Color getMainColor()
	{
		return mainColor;
	}

	public Color getAccentColor()
	{
		return accentColor;
	}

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
