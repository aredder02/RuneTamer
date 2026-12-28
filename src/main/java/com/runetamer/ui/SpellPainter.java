package com.runetamer.ui;

import com.runetamer.model.Move;
import com.runetamer.model.MoveEffect;
import java.awt.*;
import java.awt.geom.*;

/**
 * Draws the magic moves that have an animation of their own, in the colour of the type of the move.
 */
final class SpellPainter extends MovePainter
{
	private static final Color ICE = new Color(165, 225, 255);
	private static final Color EMBER = new Color(240, 95, 25);
	private static final Color FLAME = new Color(255, 215, 105);
	private static final Color PAPER = new Color(240, 230, 200);
	private static final Color INK = new Color(90, 70, 50);

	SpellPainter(Graphics2D g, Move move, Point2D from, Point2D to, double time)
	{
		super(g, move, from, to, time);
	}

	void paint(MoveEffect effect)
	{
		switch (effect)
		{
			case MISSILES:
				missiles();
				break;
			case BEAM:
				beam();
				break;
			case ICE:
				ice();
				break;
			case CLOUD:
				cloud();
				break;
			case FIRE_BREATH:
				breath(EMBER, FLAME);
				break;
			case ICE_BREATH:
				breath(new Color(95, 170, 240), new Color(225, 245, 255));
				break;
			case TOXIC_BREATH:
				breath(new Color(85, 150, 45), new Color(195, 230, 90));
				break;
			case ERUPTION:
				eruption();
				break;
			case METEOR:
				meteor();
				break;
			case RIFT:
				rift();
				break;
			case GHOSTS:
				ghosts();
				break;
			case SKY_BOLT:
				skyBolt();
				break;
			case WAVE:
				wave();
				break;
			case GAZE:
				gaze();
				break;
			case ROOTS:
				roots();
				break;
			case WEB:
				web();
				break;
			case CRYSTALS:
				crystals();
				break;
			case ACID:
				acid();
				break;
			case SCREAM:
				scream();
				break;
			case PAGES:
				pages();
				break;
			case SPECTRAL_CLAWS:
				spectralClaws();
				break;
			case FIRE_PILLAR:
				firePillar();
				break;
			default:
				bell();
				break;
		}
	}

	/** Bolts that each find their own way to the target. */
	private void missiles()
	{
		for (int i = 0; i < 6; i++)
		{
			double progress = clamp((flight + burst * 0.5) * 1.4 - i * 0.07);
			double bend = (i - 2.5) * 42;
			for (int trail = 7; trail >= 0; trail--)
			{
				double at = progress - trail * 0.03;
				if (at <= 0 || progress >= 1)
				{
					continue;
				}
				double x = wayX(at);
				double y = wayY(at) + Math.sin(at * Math.PI) * bend;
				glow(x, y, 13 - trail, trail == 0 ? light : color, 1 - trail * 0.11);
			}
			if (progress >= 1)
			{
				glow(toX + cos(i * 60) * 26, toY + sin(i * 60) * 26, 14 + 24 * burst, color, 1 - burst);
			}
		}
		sparks(light, 14, 72);
	}

	/** A beam that burns for a moment. */
	private void beam()
	{
		double startX = fromX + 26 * side;
		double reach = clamp(flight * 3 - 1.8);
		double width = (17 + 4 * Math.sin(elapsed * 60)) * (1 - burst);
		glow(startX, fromY, 14 + 26 * flight, color, 1 - burst);
		if (reach > 0 && width > 0.5)
		{
			Shape line = line(startX, fromY, lerp(startX, toX, reach), wayY(reach));
			draw(color, width * 2, 0.4, line);
			alpha(0.9);
			stroke(width);
			g.draw(line);
			draw(Color.WHITE, width * 0.45, line);
		}
		glow(toX, toY, 40 + 44 * burst, light, reach >= 1 ? 1 - burst : 0);
		rings(toX, toY, color, 3, 88);
	}

	/** Ice that closes around the target and shatters. */
	private void ice()
	{
		for (int i = 0; i < 9 && burst == 0; i++)
		{
			double progress = clamp(flight * 1.5 - i * 0.05);
			double x = wayX(progress);
			double y = wayY(progress) + Math.sin(progress * 9 + i * 2) * 26;
			snowflake(x, y, 6 + 6 * noise(i), flight * 300 + i * 30, progress >= 1 ? 0 : clamp(progress * 6));
		}
		double grown = clamp(flight * 3 - 2.2) * 0.6 + clamp(burst * 5) * 0.4;
		double broken = clamp(burst * 2.2 - 1.2);
		glow(toX, toY, 84 * grown, ICE, 0.6 * (1 - burst));
		for (int i = 0; i < 7 && grown > 0; i++)
		{
			double x = toX - 48 + i * 16;
			double height = grown * (62 + 56 * Math.sin((i + 0.5) / 7 * Math.PI) + 12 * noise(i));
			double lean = (i - 3) * 5;
			double drift = broken * (i - 3) * 18;
			double y = toY + 54 + broken * broken * 40;
			Path2D shard = polygon(x - 10 + drift, y, x - 12 + lean + drift, y - height * 0.72, x + lean * 1.4 + drift, y - height,
				x + 12 + lean + drift, y - height * 0.7, x + 10 + drift, y);
			fill(i % 2 == 0 ? ICE : new Color(110, 180, 240), 0.62 * (1 - broken), shard);
			draw(Color.WHITE, 1.8, 0.95 * (1 - broken), shard);
			g.draw(line(x - 3 + drift, y, x + lean * 1.2 + drift, y - height * 0.85));
		}
		sparks(Color.WHITE, 12, 84);
	}

	/** Fumes that creep to the target and swallow it. */
	private void cloud()
	{
		for (int i = 0; i < 22; i++)
		{
			double progress = clamp(flight * 1.5 - i * 0.022);
			double angle = i * 47 + elapsed * 60;
			double spread = (12 + 46 * progress) * (0.4 + 0.8 * noise(i)) + 26 * burst;
			double x = wayX(progress) + cos(angle) * spread;
			double y = wayY(progress) + sin(angle) * spread * 0.8 - 22 * burst;
			double opacity = Math.min(clamp(progress * 5), 1 - burst) * 0.55;
			glow(x, y, 16 + 24 * progress * (0.6 + 0.6 * noise(i + 9)), i % 3 == 0 ? dark : i % 3 == 1 ? color : mix(color, Color.DARK_GRAY, 0.5), opacity);
		}
	}

	/** A cone of breath that widens towards the target. */
	private void breath(Color outer, Color inner)
	{
		for (int i = 0; i < 74; i++)
		{
			double phase = flight * 2.3 + burst * 1.2 - noise(i) * 1.8;
			// What has not left the mouth before the end of the breath stays there
			if (phase <= 0 || phase >= 1.12 || phase < burst)
			{
				continue;
			}
			double spread = (noise(i + 60) - 0.5) * 104 * phase;
			double x = lerp(fromX + 28 * side, toX + 20 * side, phase);
			double y = lerp(fromY - 8, toY, phase) + spread;
			glow(x, y, 9 + 21 * phase, Math.abs(spread) < 22 ? inner : outer, 0.8 * (1 - burst));
		}
		glow(toX, toY, 82 * Math.sin(burst * Math.PI), outer, 0.8);
		for (int i = 0; i < 11 && burst > 0; i++)
		{
			glow(toX - 54 + 108 * noise(i), toY + 42 - 100 * burst * noise(i + 20), 9 * (1 - burst), inner, 1 - burst);
		}
	}

	/** The ground opens beneath the target and lava shoots out. */
	private void eruption()
	{
		double ground = toY + 52;
		double open = clamp(flight * 1.4);
		fill(new Color(60, 25, 15), 1 - burst * burst, circle(toX, ground, 66 * open, 13 * open));
		fill(mix(EMBER, FLAME, 0.5 + 0.5 * Math.sin(flight * 30)), circle(toX, ground, 54 * open, 9 * open));
		if (burst <= 0)
		{
			return;
		}
		double height = 170 * Math.sqrt(Math.min(1, burst * 2.4)) * (1 - burst * 0.4);
		for (int layer = 0; layer < 3; layer++)
		{
			double width = (32 - layer * 9) * (1 - burst * 0.6);
			alpha(1 - burst);
			g.setColor(layer == 0 ? new Color(205, 50, 15) : layer == 1 ? EMBER : FLAME);
			Path2D column = path("QQQZ", toX - width * 1.5, ground, toX - width * 0.5, ground - height * 0.5, toX - width, ground - height,
				toX, ground - height - 26, toX + width, ground - height, toX + width * 0.5, ground - height * 0.5, toX + width * 1.5, ground);
			g.fill(column);
		}
		for (int i = 0; i < 16; i++)
		{
			double reach = (noise(i) - 0.5) * 210 * burst;
			double y = ground - 60 - 300 * burst * (0.5 + 0.5 * noise(i + 8)) + 330 * burst * burst;
			flame(toX + reach, y, 6 + 6 * noise(i + 16), 1 - burst);
		}
	}

	/** A burning rock from the sky. */
	private void meteor()
	{
		double reach = Math.pow(flight, 1.4);
		double startX = toX - 190 * side;
		double startY = toY - 170;
		if (burst == 0)
		{
			for (int i = 14; i > 0; i--)
			{
				double back = Math.max(0, reach - i * 0.03);
				glow(lerp(startX, toX, back), lerp(startY, toY, back), 38 - i * 1.8, i < 5 ? FLAME : i < 10 ? color : dark, 0.85 - i * 0.05);
			}
			alpha(1);
			rock(lerp(startX, toX, reach), lerp(startY, toY, reach), 27, flight * 420);
			return;
		}
		glow(toX, toY, 50 + 70 * burst, color, 1 - burst);
		glow(toX, toY, 30 + 44 * burst, FLAME, 1 - burst);
		star(toX, toY, 90 * Math.sqrt(burst), light, 0.6 * (1 - burst));
		rubble(10, 100, 9);
		rings(toX, toY, color, 3, 112);
	}

	/** A tear in the world that pulls at the target. */
	private void rift()
	{
		double open = Math.sin(clamp(flight * 1.2) * Math.PI / 2) * (1 - clamp(burst * 1.6 - 0.6));
		double turn = elapsed * 620;
		glow(toX, toY, 92 * open, color, 0.75);
		for (int arm = 0; arm < 5; arm++)
		{
			Path2D spiral = new Path2D.Double();
			for (int i = 0; i <= 22; i++)
			{
				double radius = open * (8 + i * 3.6);
				double angle = arm * 72 + i * 11 - turn;
				double x = toX + cos(angle) * radius;
				double y = toY + sin(angle) * radius * 0.86;
				extend(spiral, x, y);
			}
			draw(dark, 6, open, spiral);
			draw(light, 2.5, spiral);
		}
		fill(new Color(15, 5, 25), open, circle(toX, toY, 27 * open, 31 * open));
		rings(toX, toY, light, 3, 104 * clamp(burst * 2));
	}

	/** Spirits that pass through the target. */
	private void ghosts()
	{
		for (int i = 0; i < 4; i++)
		{
			double progress = clamp(flight * 1.35 - i * 0.12) + burst * 0.3;
			double x = wayX(progress);
			double y = wayY(progress) + Math.sin(progress * 7 + i * 1.7) * 32 + (i - 1.5) * 12;
			double size = 0.75 + 0.3 * noise(i + 4);
			double opacity = Math.min(clamp(progress * 5), 1 - burst) * 0.85;
			glow(x, y, 38 * size, color, opacity * 0.7);
			double wave = Math.sin(elapsed * 26 + i) * 5;
			Path2D ghost = path("CQQQ", x + 18 * size * side, y + 4,
				x + 20 * size * side, y - 28 * size, x - 14 * size * side, y - 30 * size, x - 18 * size * side, y - 2,
				x - 34 * size * side, y + 12 * size + wave, x - 56 * size * side, y + 6 * size - wave,
				x - 34 * size * side, y + 26 * size, x - 12 * size * side, y + 22 * size,
				x + 10 * size * side, y + 24 * size, x + 18 * size * side, y + 4);
			fill(mix(light, Color.WHITE, 0.4), opacity, ghost);
			fill(new Color(25, 15, 40), circle(x + 8 * size * side, y - 6 * size, 3.6 * size, 5 * size));
			g.fill(circle(x - 4 * size * side, y - 6 * size, 3.6 * size, 5 * size));
			g.fill(circle(x + 3 * size * side, y + 7 * size, 4 * size, 6 * size));
		}
		rings(toX, toY, color, 2, 74);
	}

	/** A cloud that gathers above the target, and the bolt that falls from it. */
	private void skyBolt()
	{
		double top = toY - 108;
		double gathered = clamp(flight * 1.6);
		for (int i = 0; i < 9; i++)
		{
			double x = toX + (i - 4) * 17 + (noise(i) - 0.5) * 60 * (1 - gathered);
			glow(x, top + 10 * noise(i + 5), 28 + 10 * noise(i + 8), i % 2 == 0 ? new Color(70, 75, 95) : new Color(105, 110, 135), gathered * 0.9 * (1 - burst));
		}
		if (burst <= 0)
		{
			glow(toX, top, 44, light, flight > 0.6 && (int) (flight * 24) % 3 == 0 ? 0.8 : 0);
			return;
		}
		glow(toX, toY - 20, 170, Color.WHITE, 0.6 * Math.max(0, 1 - burst * 4));
		int flicker = (int) (burst * 6);
		for (int fork = 0; fork < 2; fork++)
		{
			Path2D bolt = path("", toX + (noise(flicker) - 0.5) * 40, top + 8);
			for (int i = 1; i <= 8; i++)
			{
				double jitter = i == 8 ? fork * 40 - 14 : (noise(flicker * 9 + i + fork * 20) - 0.5) * 52;
				bolt.lineTo(toX + jitter, lerp(top, toY + 48, i / 8.0));
			}
			draw(color, fork == 0 ? 13 : 6, (1 - burst) * (fork == 0 ? 1 : 0.6), bolt);
			draw(Color.WHITE, fork == 0 ? 5 : 2, bolt);
		}
		glow(toX, toY + 44, 66, light, 1 - burst);
		sparks(new Color(255, 245, 170), 12, 82);
	}

	/** A wall of water, or of something worse, that rolls over the target. */
	private void wave()
	{
		for (int layer = 2; layer >= 0; layer--)
		{
			double reach = clamp(flight * 1.15 - layer * 0.07) + burst * 0.28;
			double x = lerp(fromX - 20 * side, toX + 10 * side, reach);
			double height = (64 + 62 * clamp(flight * 1.4)) * (1 - layer * 0.17) * (1 - burst * 0.6);
			double base = wayY(clamp(reach)) + 56;
			Path2D water = path("CCCQZ", x - 130 * side, base,
				x - 90 * side, base - height * 0.3, x - 60 * side, base - height, x + 8 * side, base - height,
				x + 44 * side, base - height, x + 50 * side, base - height * 0.55, x + 26 * side, base - height * 0.5,
				x + 34 * side, base - height * 0.7, x + 4 * side, base - height * 0.66, x + 14 * side, base - height * 0.3,
				x + 22 * side, base - 6, x + 40 * side, base);
			fill(layer == 0 ? color : layer == 1 ? mix(color, dark, 0.5) : dark, Math.min(clamp(flight * 5), 1 - burst) * 0.85, water);
			draw(light, 3.5, arc(x - 26, base - height, 66, height * 0.5, side > 0 ? 0 : 60, 120));
		}
		for (int i = 0; i < 12; i++)
		{
			double x = wayX(flight) + (noise(i) - 0.3) * 90 * side;
			drop(x, wayY(flight) - 60 * Math.abs(Math.sin(flight * 9 + i)) - 10, 4 + 4 * noise(i + 4), light, clamp(flight * 4) * (1 - burst));
		}
		splash(light, 16, 92);
	}

	/** An eye that opens above its owner and looks at the target. */
	private void gaze()
	{
		double open = Math.sin(clamp(flight * 1.8) * Math.PI / 2) * (1 - clamp(burst * 2 - 1));
		double x = fromX + 14 * side;
		double y = fromY - 34;
		double look = clamp(flight * 2.6 - 1.5);
		if (look > 0)
		{
			Path2D light = polygon(x, y - 5, lerp(x, toX, look), lerp(y, toY, look) - 56 * look, lerp(x, toX, look), lerp(y, toY, look) + 56 * look, x, y + 5);
			fill(color, 0.42 * (1 - burst), light);
		}
		glow(x, y, 62 * open, color, 0.8);
		alpha(open);
		Path2D eye = path("QQ", x - 46, y, x, y - 48 * open, x + 46, y, x, y + 48 * open, x - 46, y);
		fill(new Color(250, 245, 230), eye);
		draw(dark, 3.5, eye);
		fill(color, circle(x + 8 * side, y, 16 * open, 16 * open));
		fill(Color.BLACK, circle(x + 9 * side, y, 5, 14 * open));
		for (int i = 0; i < 4 && burst > 0; i++)
		{
			double size = 88 * (1 - clamp(burst * 1.3 - i * 0.16));
			draw(i % 2 == 0 ? light : color, 3.5, 1 - burst, circle(toX, toY, size, size));
		}
		sparks(light, 8, 60);
	}

	/** Roots that break out of the ground and wind around the target. */
	private void roots()
	{
		Color bark = new Color(92, 66, 40);
		for (int i = 0; i < 7; i++)
		{
			double place = (i + 1) / 8.0;
			double hump = Math.sin(clamp(flight * 2.4 - place * 1.4) * Math.PI);
			alpha(hump);
			g.setColor(bark);
			stroke(8);
			double x = lerp(fromX + 30 * side, toX - 40 * side, place);
			g.draw(arc(x - 15, wayY(place) + 52 - 24 * hump, 30, 48 * hump, 0, 180));
		}
		double grown = clamp(flight * 2 - 1);
		for (int root = 0; root < 3 && grown > 0; root++)
		{
			Path2D coil = new Path2D.Double();
			int parts = (int) (40 * grown);
			for (int i = 0; i <= parts; i++)
			{
				double angle = i * 17 + root * 120;
				double x = toX + cos(angle) * (52 - i * 0.55 - 8 * Math.sin(burst * Math.PI));
				double y = toY + 52 - i * 2.6 + sin(angle) * 9;
				extend(coil, x, y);
			}
			draw(bark, 9, 1 - burst * burst, coil);
			draw(root == 1 ? color : mix(color, bark, 0.5), 4, coil);
			for (int i = 4; i < parts; i += 9)
			{
				double angle = i * 17 + root * 120;
				leaf(toX + cos(angle) * 58, toY + 52 - i * 2.6 + sin(angle) * 9, angle, 1 - burst * burst, light);
			}
		}
		dust(new Color(140, 115, 80));
	}

	/** A ball of silk that opens into a web. */
	private void web()
	{
		Color silk = new Color(238, 240, 245);
		if (burst == 0)
		{
			double x = wayX(flight);
			double y = wayY(flight) - Math.sin(flight * Math.PI) * 30;
			alpha(0.8);
			stroke(2);
			g.setColor(silk);
			for (int i = -1; i <= 1; i++)
			{
				g.draw(line(fromX + 20 * side, fromY + i * 5, x, y + i * 3));
			}
			glow(x, y, 17, silk, 1);
			return;
		}
		double size = 78 * Math.sqrt(Math.min(1, burst * 3.5));
		alpha(clamp(2 - burst * 2));
		g.setColor(silk);
		for (int ring = 0; ring <= 4; ring++)
		{
			Path2D strand = new Path2D.Double();
			for (int i = 0; i <= 10; i++)
			{
				double radius = size * (ring + 1) / 5 * (0.9 + 0.2 * noise(i % 10));
				double x = toX + cos(i * 36) * radius;
				double y = toY + sin(i * 36) * radius;
				if (i == 0)
				{
					strand.moveTo(x, y);
				}
				else
				{
					// Threads sag between the spokes
					strand.quadTo(toX + cos(i * 36 - 18) * radius * 0.82, toY + sin(i * 36 - 18) * radius * 0.82, x, y);
				}
			}
			stroke(1.8);
			g.draw(strand);
		}
		stroke(2.5);
		for (int i = 0; i < 10; i++)
		{
			g.draw(line(toX, toY, toX + cos(i * 36) * size * 1.14, toY + sin(i * 36) * size * 1.14));
		}
		sparks(color, 8, 60);
	}

	/** Crystals that fly at the target and splinter. */
	private void crystals()
	{
		for (int i = 0; i < 8; i++)
		{
			double progress = clamp(flight * 1.45 - i * 0.055);
			if (progress <= 0)
			{
				continue;
			}
			double endX = toX + (noise(i) - 0.5) * 64;
			double endY = toY + (noise(i + 6) - 0.5) * 78;
			double x = lerp(fromX, endX, progress);
			double y = lerp(fromY + (noise(i + 12) - 0.5) * 110, endY, progress);
			double scale = 0.8 + 0.7 * noise(i + 18);
			double angle = side > 0 ? noise(i) * 14 : 180 - noise(i) * 14;
			place(polygon(24 * scale, 0, 4 * scale, -8 * scale, -16 * scale, 0, 4 * scale, 8 * scale), x, y, angle, 1 - burst, color);
			place(polygon(24 * scale, 0, 4 * scale, -8 * scale, -16 * scale, 0), x, y, angle, 1 - burst, light);
		}
		for (int i = 0; i < 14 && burst > 0; i++)
		{
			double angle = i * 25.7;
			double distance = 86 * Math.sqrt(burst) * (0.6 + 0.6 * noise(i));
			place(polygon(9, 0, 0, -4, -7, 0, 0, 4), toX + cos(angle) * distance, toY + sin(angle) * distance + 30 * burst * burst,
				angle + burst * 300, 1 - burst, i % 2 == 0 ? light : color);
		}
		if (burst > 0)
		{
			star(toX, toY, 58 * Math.sqrt(burst), Color.WHITE, 0.8 * (1 - burst));
		}
	}

	/** Globs that splash and leave a puddle. */
	private void acid()
	{
		for (int i = 0; i < 6 && burst == 0; i++)
		{
			double progress = clamp(flight * 1.3 - i * 0.06);
			if (progress > 0 && progress < 1)
			{
				double x = lerp(fromX, toX + (noise(i) - 0.5) * 40, progress);
				double y = wayY(progress) - Math.sin(progress * Math.PI) * (52 + 40 * noise(i + 3));
				alpha(1);
				double wobble = 2.5 * Math.sin(flight * 40 + i);
				double size = 9 + 6 * noise(i + 6);
				fill(dark, circle(x, y, size + 2 + wobble, size + 2 - wobble));
				fill(color, circle(x, y, size + wobble, size - wobble));
				fill(light, circle(x - 3, y - 3, size * 0.3, size * 0.3));
			}
		}
		if (burst <= 0)
		{
			return;
		}
		fill(color, 0.8 * (1 - burst * burst), circle(toX, toY + 52, 74 * Math.sqrt(burst), 14 * Math.sqrt(burst)));
		for (int i = 0; i < 8; i++)
		{
			double x = toX - 38 + i * 11;
			double length = 66 * clamp(burst * 1.6 - 0.3 * noise(i));
			double top = toY - 34 + 26 * noise(i + 5);
			draw(color, 6, 1 - burst, line(x, top, x, top + length));
			drop(x, top + length + 4, 6, color, 1 - burst);
		}
		splash(light, 13, 80);
	}

	/** Waves of sound. */
	private void scream()
	{
		for (int i = 0; i < 7; i++)
		{
			double progress = flight * 1.6 + burst * 0.6 - i * 0.1;
			if (progress <= 0 || progress >= 1.1)
			{
				continue;
			}
			double size = 16 + 58 * progress;
			double x = wayX(progress);
			double y = lerp(fromY - 10, toY, progress);
			draw(i % 2 == 0 ? light : color, 6 - 3 * progress, (1 - burst) * (1 - progress * 0.4), arc(x - size, y - size, 2 * size, 2 * size, side > 0 ? -48 : 132, 96));
		}
		sparks(light, 9, 80);
	}

	/** Pages that whirl through the air and burst. */
	private void pages()
	{
		for (int i = 0; i < 10; i++)
		{
			double progress = clamp(flight * 1.5 - i * 0.05);
			double angle = i * 36 + elapsed * 340;
			double radius = 10 + 40 * Math.sin(progress * Math.PI) + 18 * progress + 70 * burst;
			double x = wayX(progress) + cos(angle) * radius;
			double y = wayY(progress) + sin(angle) * radius * 0.8;
			double fold = 0.45 + 0.55 * Math.abs(Math.sin(flight * 12 + burst * 6 + i));
			double opacity = Math.min(clamp(progress * 6), 1 - burst);
			place(rect(-14 * fold, -17, 28 * fold, 34), x, y, angle * 0.6, opacity, PAPER);
			for (int line = 0; line < 4; line++)
			{
				place(rect(-10 * fold, -11 + line * 7, (line == 3 ? 12 : 20) * fold, 2), x, y, angle * 0.6, opacity, INK);
			}
		}
		glow(toX, toY, 82 * Math.sin(burst * Math.PI), color, 0.8);
		for (int i = 0; i < 9 && burst > 0; i++)
		{
			flame(toX + cos(i * 40) * 62 * burst, toY + sin(i * 40) * 52 * burst, 10 * (1 - burst), 1 - burst);
		}
	}

	/** Claws of light that rise from the ground and close over the target. */
	private void spectralClaws()
	{
		double grown = clamp(flight * 1.6 - 0.35);
		glow(toX, toY + 50, 84 * clamp(flight * 2), color, 0.7 * (1 - burst));
		for (int i = 0; i < 5; i++)
		{
			double offset = (i - 2) * 30;
			double height = (150 - Math.abs(i - 2) * 16) * grown;
			double close = offset * (0.2 + 0.7 * Math.min(1, burst * 3));
			Path2D claw = path("QQZ", toX + offset - 11, toY + 56,
				toX + offset * 1.7 - 12, toY + 56 - height * 0.62, toX + offset - close, toY + 56 - height,
				toX + offset * 1.7 + 12, toY + 56 - height * 0.5, toX + offset + 11, toY + 56);
			fill(i % 2 == 0 ? color : mix(color, light, 0.4), 0.85 * (1 - burst), claw);
			draw(light, 2.5, claw);
		}
		sparks(light, 9, 70);
	}

	/** A pillar of fire that swallows the target. */
	private void firePillar()
	{
		double ground = toY + 54;
		double warning = clamp(flight * 1.5);
		draw(color, 4, 0.8 * (1 - burst), circle(toX, ground, 64 * warning, 14 * warning));
		g.draw(circle(toX, ground, 42 * warning, 9 * warning));
		double height = 190 * (clamp(flight * 3 - 2.3) * 0.4 + clamp(burst * 4) * 0.6);
		if (height < 2)
		{
			return;
		}
		for (int i = 0; i < 34; i++)
		{
			double phase = (noise(i) + elapsed * 2.2) % 1.0;
			double width = 44 * (1 - phase * 0.45);
			double x = toX + Math.sin(phase * 9 + i) * width;
			double size = (18 - 9 * phase) * (1 - burst * 0.5);
			flame(x, ground - 8 - height * phase, size, (1 - burst) * (1 - phase * 0.6));
		}
		glow(toX, toY + 10, 74, color, 0.55 * (1 - burst));
	}

	/** A bell that tolls above the target. */
	private void bell()
	{
		double swing = Math.sin(elapsed * 11) * 24;
		double opacity = Math.min(clamp(flight * 4), 1 - burst);
		double x = toX;
		double y = toY - 92;
		glow(x, y + 30, 58, color, 0.7 * opacity);
		Path2D bell = path("CLCZ", -7, 0, -28, 8, -20, 42, -38, 58, 38, 58, 20, 42, 28, 8, 7, 0);
		place(circle(0, 62, 8, 8), x, y, swing * 1.5, opacity, dark);
		place(bell, x, y, swing, opacity, new Color(185, 150, 80));
		place(rect(-36, 48, 72, 6), x, y, swing, opacity, new Color(120, 90, 40));
		for (int i = 0; i < 4; i++)
		{
			double size = (elapsed * 1.4 + i * 0.25) % 1.0;
			draw(light, 4, opacity * (1 - size), circle(x, y + 34, 100 * size, 74 * size));
		}
		sparks(color, 10, 66);
	}

	private void snowflake(double x, double y, double size, double angle, double opacity)
	{
		alpha(opacity);
		stroke(2);
		g.setColor(Color.WHITE);
		for (int i = 0; i < 3; i++)
		{
			double dx = cos(angle + i * 60) * size;
			double dy = sin(angle + i * 60) * size;
			g.draw(line(x - dx, y - dy, x + dx, y + dy));
		}
	}
}
