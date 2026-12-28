package com.runetamer.ui;

import com.runetamer.data.MoveEffects;
import com.runetamer.model.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Map;

/**
 * Draws one frame of the animation of a move. Many moves have one that fits them, which the other painters draw.
 * For the rest, every type has its own animation for physical and for magic moves.
 */
final class AttackPainter extends MovePainter
{
	/** The types whose physical moves look like others. */
	private static final Map<RuneType, MoveEffect> PHYSICAL = Map.of(RuneType.WATER, MoveEffect.WAVE, RuneType.EARTH, MoveEffect.ROCKFALL,
		RuneType.NATURE, MoveEffect.LASH, RuneType.BLOOD, MoveEffect.BITE);

	private AttackPainter(Graphics2D g, Move move, Point2D from, Point2D to, double time)
	{
		super(g, move, from, to, time);
	}

	/**
	 * Draws a move, or how its user gathers power for it.
	 */
	static void paint(Graphics2D g, Move move, boolean charging, Point2D from, Point2D to, double time)
	{
		AttackPainter painter = new AttackPainter(g, move, from, to, time);
		MoveEffect effect = MoveEffects.get(move);
		if (effect == null && move.getCategory() == MoveCategory.PHYSICAL)
		{
			effect = PHYSICAL.get(move.getType());
		}
		if (charging)
		{
			painter.gatherPower(move.getType().getColor().brighter(), time);
		}
		else if (effect != null)
		{
			paintEffect(effect, g, move, from, to, time);
		}
		else if (move.getCategory() == MoveCategory.PHYSICAL)
		{
			painter.physical(move.getType());
		}
		else
		{
			painter.magic(move.getType());
		}
	}

	private static void paintEffect(MoveEffect effect, Graphics2D g, Move move, Point2D from, Point2D to, double time)
	{
		switch (effect.getGroup())
		{
			case WEAPON:
				new WeaponPainter(g, move, from, to, time).paint(effect);
				break;
			case SPELL:
				new SpellPainter(g, move, from, to, time).paint(effect);
				break;
			default:
				new AuraPainter(g, move, from, to, time).paint(effect);
				break;
		}
	}

	private void physical(RuneType type)
	{
		switch (type)
		{
			case AIR:
				windBlades();
				break;
			case FIRE:
				burningClaws();
				break;
			case MIND:
				spectralFist();
				break;
			case CHAOS:
				wildSlashes();
				break;
			case DEATH:
				scythe();
				break;
			default:
				slashes();
				break;
		}
	}

	private void magic(RuneType type)
	{
		switch (type)
		{
			case AIR:
				tornado();
				break;
			case WATER:
				bubbleStream();
				break;
			case EARTH:
				risingSpikes();
				break;
			case FIRE:
				fireball();
				break;
			case NATURE:
				leafStorm();
				break;
			case MIND:
				psychicRings();
				break;
			case CHAOS:
				lightning();
				break;
			case DEATH:
				shadowSkull();
				break;
			case BLOOD:
				bloodDrain();
				break;
			default:
				essenceOrb();
				break;
		}
	}

	// Physical moves

	/** Normal: three clean cuts. */
	private void slashes()
	{
		for (int i = 0; i < 3; i++)
		{
			double progress = clamp(flight * 2.2 - 0.6 - i * 0.25);
			slash(toX - 34 + i * 26, toY - 46, toX - 20 + i * 26 - 28 * side, toY + 46, progress, 7, new Color(245, 245, 250), 1 - burst);
		}
		sparks(new Color(255, 240, 190), 8, 52);
	}

	/** Air: crescents of wind that fly at the target and cut through it. */
	private void windBlades()
	{
		for (int i = 0; i < 4; i++)
		{
			double progress = clamp(flight * 1.45 - i * 0.15) + burst * 0.22;
			double x = wayX(progress);
			double y = wayY(progress) + (i - 1.5) * 24;
			alpha((1 - burst) * clamp(progress * 5));
			Path2D blade = path("QQ", x - 14 * side, y - 24, x + 26 * side, y, x - 14 * side, y + 24, x + 8 * side, y, x - 14 * side, y - 24);
			fill(new Color(215, 245, 255), blade);
		}
		for (int i = 0; i < 6 && burst > 0; i++)
		{
			feather(toX + cos(i * 60 + burst * 90) * 58 * burst, toY + sin(i * 60 + burst * 90) * 46 * burst, i * 60 + burst * 200, 1 - burst);
		}
	}

	/** Fire: claw marks that burn. */
	private void burningClaws()
	{
		for (int i = 0; i < 3; i++)
		{
			double progress = clamp(flight * 2 - 0.55 - i * 0.12);
			double startX = toX + (i * 28 - 46) * side;
			slash(startX, toY - 50, startX + 34 * side, toY + 48, progress, 15, new Color(235, 80, 25), 1 - burst);
			slash(startX, toY - 50, startX + 34 * side, toY + 48, progress, 7, new Color(255, 205, 80), 1 - burst);
		}
		for (int i = 0; i < 14 && burst > 0; i++)
		{
			double rise = burst * (40 + 50 * noise(i));
			flame(toX - 50 + noise(i + 20) * 100, toY + 40 - noise(i + 40) * 70 - rise, 13 * (1 - burst), 1 - burst);
		}
	}

	/** Mind: a fist of pure thought. */
	private void spectralFist()
	{
		Color violet = new Color(205, 120, 245);
		double x = lerp(fromX + 30 * side, toX - 12 * side, flight * flight);
		double y = wayY(flight);
		for (int i = 3; i >= 0; i--)
		{
			alpha((1 - burst) * (i == 0 ? 0.95 : 0.28 - i * 0.06));
			fist(x - i * 22 * flight * side, y, 1 + 0.25 * flight, i == 0 ? new Color(230, 175, 255) : violet, new Color(110, 45, 150));
		}
		rings(toX, toY, violet, 3, 72);
	}

	/** Chaos: slashes from all directions. */
	private void wildSlashes()
	{
		Color[] colors = {new Color(225, 60, 140), new Color(150, 70, 235), new Color(255, 200, 70)};
		for (int i = 0; i < 7; i++)
		{
			double angle = noise(i + 3) * 360;
			double offsetX = (noise(i + 11) - 0.5) * 50;
			double offsetY = (noise(i + 17) - 0.5) * 50;
			double progress = clamp(flight * 3 - 0.4 - i * 0.24);
			slash(toX + offsetX - cos(angle) * 52, toY + offsetY - sin(angle) * 52, toX + offsetX + cos(angle) * 52, toY + offsetY + sin(angle) * 52,
				progress, 6, colors[i % 3], 1 - burst);
		}
		sparks(colors[2], 10, 70);
	}

	/** Death: the swing of a scythe. */
	private void scythe()
	{
		double swing = lerp(-110, 22, clamp(flight * 1.7 - 0.7)) + burst * 45;
		at(toX - 72 * side, toY + 52, swing, Math.min(flight * 4, 1 - burst));
		draw(new Color(85, 65, 50), 6, line(0, 0, 0, -104));
		Path2D blade = path("CCZ", -6, -106, 40, -124, 80, -98, 90, -54, 66, -86, 34, -94, -4, -90);
		g.setColor(new Color(205, 215, 225));
		g.fill(blade);
		g.setStroke(new BasicStroke(2));
		g.setColor(new Color(95, 60, 130));
		g.draw(blade);
		g = canvas;
		if (burst > 0)
		{
			slash(toX - 62 * side, toY - 26, toX + 62 * side, toY + 22, 1, 12 * (1 - burst), new Color(150, 90, 205), 1 - burst);
		}
		sparks(new Color(165, 110, 215), 9, 62);
	}

	// Magic moves

	/** Normal: an orb of rune essence. */
	private void essenceOrb()
	{
		Color essence = new Color(235, 235, 215);
		if (burst == 0)
		{
			double x = wayX(flight);
			double y = wayY(flight);
			glow(x, y, 30 + 5 * Math.sin(flight * 25), essence, 1);
			for (int i = 0; i < 3; i++)
			{
				glow(x + cos(flight * 700 + i * 120) * 30, y + sin(flight * 700 + i * 120) * 30, 8, new Color(255, 250, 190), 1);
			}
		}
		glow(toX, toY, 74 * burst, essence, 1 - burst);
		rings(toX, toY, essence, 2, 78);
	}

	/** Air: a tornado that moves to the target. */
	private void tornado()
	{
		double x = wayX(clamp(flight * 1.15));
		alpha(Math.min(clamp(flight * 4), 1 - burst));
		for (int i = 0; i < 11; i++)
		{
			double width = 14 + i * 9;
			double y = toY + 54 - i * 11;
			double sway = Math.sin(flight * 14 + burst * 10 + i * 0.6) * (3 + i * 0.7);
			draw(i % 2 == 0 ? new Color(225, 245, 252, 225) : new Color(155, 205, 225, 225), 5, arc(x + sway - width / 2, y - 7, width, 15, flight * 900 + burst * 700 + i * 45, 285));
		}
	}

	/** Water: a stream of bubbles. */
	private void bubbleStream()
	{
		for (int i = 0; i < 16; i++)
		{
			double progress = flight * 1.7 - i * 0.045;
			if (progress <= 0 || progress >= 1 || burst > 0)
			{
				continue;
			}
			bubble(wayX(progress), wayY(progress) + Math.sin(progress * 9 + i) * 22, 7 + noise(i) * 9, 1);
		}
		if (flight > 0.55)
		{
			glow(toX, toY, 60 * clamp(flight * 2.2 - 1.2), new Color(60, 140, 230), 0.8 * (1 - burst));
		}
		for (int i = 0; i < 14 && burst > 0; i++)
		{
			bubble(toX + cos(i * 26) * (18 + 60 * burst * noise(i + 5)), toY + sin(i * 26) * 46 * burst - 40 * burst, 5 + noise(i) * 9, 1 - burst);
		}
	}

	/** Earth: spikes of rock that break out of the ground, closer and closer to the target. */
	private void risingSpikes()
	{
		int count = 8;
		for (int i = 0; i < count; i++)
		{
			double place = (i + 1.0) / count;
			double growth = clamp((flight - place * 0.8) * 6) * (1 - burst * burst);
			double height = growth * (22 + 74 * place * place);
			double x = lerp(fromX + 40 * side, toX + 12 * side, place);
			spike(x, toY + 54, -90 + 14 * side, height, 13, new Color(125, 95, 65));
			spike(x + 3, toY + 54, -90 + 14 * side, height * 0.8, 6, new Color(185, 150, 105));
		}
		dust(new Color(160, 130, 95));
	}

	/** Fire: a fireball that explodes. */
	private void fireball()
	{
		if (burst == 0)
		{
			for (int i = 11; i >= 0; i--)
			{
				double progress = Math.max(0, flight - i * 0.022);
				double y = wayY(progress) - Math.sin(progress * Math.PI) * 40;
				glow(wayX(progress), y, 30 - i * 1.9, i < 3 ? new Color(255, 220, 110) : new Color(240, 95, 25), 0.9 - i * 0.06);
			}
			return;
		}
		glow(toX, toY, 40 + 55 * burst, new Color(240, 80, 20), 1 - burst);
		glow(toX, toY, 24 + 34 * burst, new Color(255, 225, 120), 1 - burst);
		for (int i = 0; i < 12; i++)
		{
			flame(toX + cos(i * 30) * 72 * burst, toY + sin(i * 30) * 60 * burst, 15 * (1 - burst), 1 - burst);
		}
	}

	/** Nature: leaves that spiral into the target and leave a cloud of spores. */
	private void leafStorm()
	{
		for (int i = 0; i < 16; i++)
		{
			double progress = clamp(flight * 1.5 - i * 0.03);
			double radius = 40 * Math.sin(progress * Math.PI) + 10 + burst * 60;
			double angle = i * 50 + flight * 520 + burst * 220;
			double opacity = Math.min(clamp(progress * 6), 1 - burst);
			leaf(wayX(progress) + cos(angle) * radius * 0.7, wayY(progress) + sin(angle) * radius, angle * 1.7, opacity,
				i % 3 == 0 ? new Color(165, 210, 70) : new Color(70, 160, 65));
		}
		for (int i = 0; i < 6 && burst > 0; i++)
		{
			glow(toX + cos(i * 60) * 34, toY + sin(i * 60) * 26, 22 + 26 * burst, new Color(120, 190, 60), 0.5 * (1 - burst));
		}
	}

	/** Mind: rings of thought that travel to the target and close in on it. */
	private void psychicRings()
	{
		Color pink = new Color(240, 130, 230);
		for (int i = 0; i < 6 && burst == 0; i++)
		{
			double progress = flight * 1.4 - i * 0.09;
			if (progress > 0 && progress < 1)
			{
				double size = 10 + 30 * progress;
				draw(i % 2 == 0 ? pink : new Color(150, 100, 235), 4, 0.9, circle(wayX(progress), wayY(progress), size * 0.45, size));
			}
		}
		alpha(1 - burst);
		Path2D spiral = new Path2D.Double();
		double turns = clamp(flight * 2 - 1);
		for (int i = 0; i <= 60 * turns; i++)
		{
			double angle = i * 18 + elapsed * 540;
			double radius = i * (0.9 + burst * 0.7);
			extend(spiral, toX + cos(angle) * radius, toY + sin(angle) * radius);
		}
		draw(pink, 4, spiral);
	}

	/** Chaos: forked lightning that keeps changing. */
	private void lightning()
	{
		int flicker = (int) (flight * 9 + burst * 7);
		double reach = clamp(flight * 2.2 - 0.3);
		if (flight < 0.5)
		{
			glow(fromX + 20 * side, fromY, 34 * flight * 2, new Color(165, 60, 240), 0.9);
		}
		if (reach > 0)
		{
			for (int fork = 0; fork < 3; fork++)
			{
				Path2D bolt = bolt(fork * 31 + flicker * 7, reach, (fork - 1) * 34);
				draw(new Color(150, 50, 235, 190), fork == 1 ? 11 : 6, (1 - burst) * (fork == 1 ? 1 : 0.7), bolt);
				draw(new Color(250, 225, 255), fork == 1 ? 4 : 2, bolt);
			}
		}
		glow(toX, toY, 70 * Math.sin(burst * Math.PI), new Color(230, 90, 200), 0.8);
		sparks(new Color(255, 215, 90), 10, 74);
	}

	/** Death: a skull of shadow that swallows the target. */
	private void shadowSkull()
	{
		double x = wayX(flight);
		double y = wayY(flight) - Math.sin(flight * Math.PI) * 26;
		for (int i = 7; i > 0 && burst == 0; i--)
		{
			double back = Math.max(0, flight - i * 0.035);
			glow(wayX(back), wayY(back) - Math.sin(back * Math.PI) * 26, 28 - i * 2, new Color(65, 30, 95), 0.6);
		}
		double size = 0.75 + 0.35 * flight + burst * 0.9;
		glow(x, y, 48 * size, new Color(60, 20, 95), 0.95 * (1 - burst));
		skull(x, y, size, new Color(205, 190, 225), new Color(170, 60, 255), 1 - burst);
	}

	/** Blood: an orb of blood that bursts, with drops flowing back to the attacker. */
	private void bloodDrain()
	{
		Color blood = new Color(190, 15, 35);
		if (burst == 0)
		{
			for (int i = 0; i < 5; i++)
			{
				double angle = flight * 600 + i * 72;
				drop(wayX(flight) + cos(angle) * 26, wayY(flight) + sin(angle) * 26, 9, blood, 1);
			}
			glow(wayX(flight), wayY(flight), 24, new Color(235, 35, 55), 1);
			return;
		}
		glow(toX, toY, 66 * Math.sin(Math.min(1, burst * 1.4) * Math.PI), new Color(205, 15, 40), 0.9);
		for (int i = 0; i < 14; i++)
		{
			double progress = clamp(burst * 1.5 - noise(i) * 0.5);
			double x = lerp(toX + cos(i * 26) * 34, fromX, progress);
			double y = lerp(toY + sin(i * 26) * 34, fromY, progress) - Math.sin(progress * Math.PI) * (20 + 45 * noise(i + 9));
			drop(x, y, 5 + 5 * noise(i + 30), blood, progress >= 1 ? 0 : 1);
		}
	}

	// Status moves

	/** Sparks that are pulled into the user, which glows brighter and brighter. */
	private void gatherPower(Color color, double time)
	{
		double opacity = Math.min(1, (1 - time) * 5);
		glow(fromX, fromY, 30 + 50 * time, color, (0.2 + 0.6 * time) * opacity);
		g.setColor(color);
		stroke(3);
		for (int i = 0; i < 18; i++)
		{
			double phase = (time * 2 + noise(i)) % 1.0;
			double angle = i * 137.5;
			double outer = 95 * (1 - phase);
			double inner = Math.max(0, outer - 14);
			alpha(opacity * phase);
			g.draw(line(fromX + cos(angle) * outer, fromY + sin(angle) * outer,
				fromX + cos(angle) * inner, fromY + sin(angle) * inner));
		}
	}
}
