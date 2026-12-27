package com.runetamer.model;

import java.awt.Color;
import java.util.EnumMap;
import java.util.Map;

public enum RuneType
{
	NORMAL("Normal", new Color(168, 168, 120)),
	AIR("Air", new Color(168, 144, 240)),
	WATER("Water", new Color(104, 144, 240)),
	EARTH("Earth", new Color(224, 192, 104)),
	FIRE("Fire", new Color(240, 128, 48)),
	NATURE("Nature", new Color(120, 200, 80)),
	MIND("Mind", new Color(248, 88, 136)),
	CHAOS("Chaos", new Color(112, 56, 248)),
	DEATH("Death", new Color(112, 88, 152)),
	BLOOD("Blood", new Color(192, 48, 40));

	private static final Map<RuneType, Map<RuneType, Double>> CHART = new EnumMap<>(RuneType.class);

	static
	{
		for (RuneType t : values())
		{
			CHART.put(t, new EnumMap<>(RuneType.class));
		}

		// Normal: SE — | NVE Earth, Death | Immune Mind
		set(NORMAL, EARTH, 0.5);
		set(NORMAL, DEATH, 0.5);
		set(NORMAL, MIND, 0.0);

		// Air: SE Nature, Mind | NVE Earth, Air
		set(AIR, NATURE, 2.0);
		set(AIR, MIND, 2.0);
		set(AIR, EARTH, 0.5);
		set(AIR, AIR, 0.5);

		// Water: SE Fire, Earth | NVE Water, Nature
		set(WATER, FIRE, 2.0);
		set(WATER, EARTH, 2.0);
		set(WATER, WATER, 0.5);
		set(WATER, NATURE, 0.5);

		// Earth: SE Fire, Chaos | NVE Water, Nature | Immune Air
		set(EARTH, FIRE, 2.0);
		set(EARTH, CHAOS, 2.0);
		set(EARTH, WATER, 0.5);
		set(EARTH, NATURE, 0.5);
		set(EARTH, AIR, 0.0);

		// Fire: SE Nature, Death | NVE Water, Earth, Fire
		set(FIRE, NATURE, 2.0);
		set(FIRE, DEATH, 2.0);
		set(FIRE, WATER, 0.5);
		set(FIRE, EARTH, 0.5);
		set(FIRE, FIRE, 0.5);

		// Nature: SE Water, Earth, Blood | NVE Fire, Air, Nature
		set(NATURE, WATER, 2.0);
		set(NATURE, EARTH, 2.0);
		set(NATURE, BLOOD, 2.0);
		set(NATURE, FIRE, 0.5);
		set(NATURE, AIR, 0.5);
		set(NATURE, NATURE, 0.5);

		// Mind: SE Chaos, Normal | NVE Mind, Death
		set(MIND, CHAOS, 2.0);
		set(MIND, NORMAL, 2.0);
		set(MIND, MIND, 0.5);
		set(MIND, DEATH, 0.5);

		// Chaos: SE Mind, Air | NVE Earth, Chaos
		set(CHAOS, MIND, 2.0);
		set(CHAOS, AIR, 2.0);
		set(CHAOS, EARTH, 0.5);
		set(CHAOS, CHAOS, 0.5);

		// Death: SE Mind, Blood | NVE Fire, Death | Immune Normal
		set(DEATH, MIND, 2.0);
		set(DEATH, BLOOD, 2.0);
		set(DEATH, FIRE, 0.5);
		set(DEATH, DEATH, 0.5);
		set(DEATH, NORMAL, 0.0);

		// Blood: SE Normal, Water | NVE Death, Nature, Blood
		set(BLOOD, NORMAL, 2.0);
		set(BLOOD, WATER, 2.0);
		set(BLOOD, DEATH, 0.5);
		set(BLOOD, NATURE, 0.5);
		set(BLOOD, BLOOD, 0.5);
	}

	private static void set(RuneType atk, RuneType def, double mult)
	{
		CHART.get(atk).put(def, mult);
	}

	private final String displayName;
	private final Color color;

	RuneType(String displayName, Color color)
	{
		this.displayName = displayName;
		this.color = color;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public Color getColor()
	{
		return color;
	}

	public String toHex()
	{
		return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
	}

	public String getColoredHtml()
	{
		return "<font color='" + toHex() + "'><b>" + displayName + "</b></font>";
	}

	public static String formatColoredTypes(RuneType primary, RuneType secondary)
	{
		if (primary == null)
		{
			return "";
		}
		if (secondary != null && secondary != primary)
		{
			return primary.getColoredHtml() + " / " + secondary.getColoredHtml();
		}
		return primary.getColoredHtml();
	}

	public static double getEffectiveness(RuneType attackType, RuneType defPrimary, RuneType defSecondary)
	{
		double mult = CHART.get(attackType).getOrDefault(defPrimary, 1.0);
		if (defSecondary != null && defSecondary != defPrimary)
		{
			mult *= CHART.get(attackType).getOrDefault(defSecondary, 1.0);
		}
		return mult;
	}
}
