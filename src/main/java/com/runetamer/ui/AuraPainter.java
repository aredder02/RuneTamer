package com.runetamer.ui;

import com.runetamer.model.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Draws the moves that don't deal damage and have an animation of their own. They take place around the user or around the foe, whichever
 * the move is about, and arrows show whether it raises or lowers stats.
 */
final class AuraPainter extends MovePainter
{
	private final Move move;
	private final double time;
	/** The middle of the monster that the move is about. */
	private final double x;
	private final double y;
	/** Where that monster stands. */
	private final double ground;
	/** Fades in at the start and out at the end. */
	private final double opacity;
	/** Rises quickly from 0 to 1. */
	private final double growth;

	AuraPainter(Graphics2D g, Move move, Point2D from, Point2D to, double time)
	{
		super(g, move, from, to, time);
		FieldEffect field = move.getFieldEffect();
		boolean self = field == null ? move.isSelfOnly() : !field.isOnFoe();
		this.move = move;
		this.time = time;
		this.x = self ? fromX : toX;
		this.y = self ? fromY : toY;
		this.ground = y + 50;
		this.opacity = Math.min(clamp(time * 6), clamp((1 - time) * 3));
		this.growth = Math.sin(clamp(time * 2.2) * Math.PI / 2);
	}

	void paint(MoveEffect effect)
	{
		switch (effect)
		{
			case HEAL:
				heal();
				break;
			case CLEANSE:
				cleanse();
				break;
			case ARMOUR:
				armour();
				break;
			case PRAYER:
				prayer();
				break;
			case ROAR:
				roar();
				break;
			case SLEEP:
				sleep();
				break;
			case CURSE:
				curse();
				break;
			case FOCUS:
				focus();
				break;
			case EMPOWER:
				empower();
				break;
			case SHARPEN:
				sharpen();
				break;
			case RITUAL:
				ritual();
				break;
			case GALE:
				gale();
				break;
			case IGNITE:
				ignite();
				break;
			case SNARE:
				snare();
				break;
			case FIRE_FIELD:
				fireField();
				break;
			case SPIKE_FIELD:
				spikeField();
				break;
			case DOME:
				dome();
				break;
			case BANNER:
				banner();
				break;
			case MIST:
				mist();
				break;
			case VINE_FIELD:
				vineField();
				break;
			case ICE_FIELD:
				iceField();
				break;
			default:
				graves();
				break;
		}
		statArrows();
	}

	/** Arrows for the stats that the move changes for certain. */
	private void statArrows()
	{
		int stages = 0;
		for (StatChange change : move.getStatChanges())
		{
			stages += change.getStages();
		}
		for (int i = 0; i < 6 && stages != 0; i++)
		{
			double phase = phase(1.6, i);
			double direction = Math.signum(stages);
			alpha(opacity * Math.sin(phase * Math.PI));
			arrow(x + (i % 2 == 0 ? -1 : 1) * (46 + 7 * (i / 2)), y + direction * (44 - 88 * phase), stages > 0 ? -1 : 1, light);
		}
	}

	/** Crosses and light that rise around the user. */
	private void heal()
	{
		Color green = new Color(120, 230, 130);
		glow(x, y, 78, green, 0.55 * opacity);
		fill(green, 0.5 * opacity, circle(x, ground, 66 * growth, 14 * growth));
		for (int i = 0; i < 11; i++)
		{
			double phase = phase(1.5, i);
			double size = 4 + 4 * noise(i + 7);
			double crossX = x - 56 + 112 * noise(i + 3);
			double crossY = ground - 112 * phase;
			fill(i % 3 == 0 ? Color.WHITE : green, opacity * Math.sin(phase * Math.PI), round(crossX - size / 2, crossY - size * 1.6, size, size * 3.2, 2));
			g.fill(round(crossX - size * 1.6, crossY - size / 2, size * 3.2, size, 2));
		}
	}

	/** Rain that washes the user. */
	private void cleanse()
	{
		Color water = new Color(130, 195, 250);
		for (int i = 0; i < 6; i++)
		{
			glow(x + (i - 2.5) * 22, y - 92 + 8 * noise(i), 25, new Color(190, 205, 225), 0.85 * opacity);
		}
		for (int i = 0; i < 24; i++)
		{
			double phase = phase(2.6, i);
			drop(x - 58 + 116 * noise(i + 9), y - 80 + 128 * phase, 4 + 2.5 * noise(i + 2), water, opacity * 0.95);
		}
	}

	/** Plates that close around the user one by one. */
	private void armour()
	{
		glow(x, y, 74, color, 0.4 * opacity);
		for (int i = 0; i < 9; i++)
		{
			double placed = clamp(time * 3.4 - i * 0.2);
			double restX = x + (i % 3 - 1) * 34 + (i / 3 % 2 == 0 ? 0 : 8);
			double restY = y + (i / 3 - 1) * 34;
			double distance = 1 + 1.6 * (1 - placed);
			double[] points = new double[12];
			for (int corner = 0; corner < 6; corner++)
			{
				points[2 * corner] = x + (restX - x) * distance + cos(corner * 60 + 30) * 20;
				points[2 * corner + 1] = y + (restY - y) * distance + sin(corner * 60 + 30) * 20;
			}
			Path2D plate = polygon(points);
			fill(i % 2 == 0 ? color : mix(color, light, 0.4), opacity * placed * 0.6, plate);
			draw(light, 2.5, opacity * placed, plate);
		}
	}

	/** A shield in a disc of light over the head of the user. */
	private void prayer()
	{
		double iconY = y - 80 - 6 * Math.sin(time * 9);
		fill(new Color(255, 240, 180), 0.28 * opacity, polygon(x - 20, iconY, x + 20, iconY, x + 62, ground, x - 62, ground));
		glow(x, iconY, 44, new Color(255, 235, 160), opacity);
		fill(new Color(245, 245, 250), opacity, circle(x, iconY, 24, 24));
		g.setColor(new Color(170, 60, 50));
		Path2D shield = path("LQQ", x - 13, iconY - 13, x + 13, iconY - 13, x + 13, iconY + 8, x, iconY + 17,
			x - 13, iconY + 8, x - 13, iconY - 13);
		g.fill(shield);
		draw(new Color(240, 205, 100), 2.5, shield);
		g.draw(line(x, iconY - 11, x, iconY + 13));
	}

	/** A roar that shakes the air around the user, and the foe if it is meant for it. */
	private void roar()
	{
		for (int i = 0; i < 7; i++)
		{
			double phase = time * 2.2 - i * 0.17;
			if (phase <= 0 || phase >= 1)
			{
				continue;
			}
			double size = 24 + 128 * phase;
			double shake = 3 * Math.sin(time * 90 + i);
			alpha((1 - phase) * opacity);
			stroke(8 * (1 - phase) + 1.5);
			g.setColor(i % 2 == 0 ? light : color);
			for (int part = 0; part < 6; part++)
			{
				g.draw(arc(fromX - size + shake, fromY - size * 0.8, 2 * size, 1.6 * size, part * 60 + i * 20, 36));
			}
		}
	}

	/** Letters of sleep and a moon. */
	private void sleep()
	{
		glow(x, y, 80, new Color(80, 70, 150), 0.6 * opacity);
		Path2D moon = path("CC", 8, -22, -28, -20, -28, 20, 8, 22, -10, 12, -10, -12, 8, -22);
		place(moon, x + 48, y - 64, -14 + 8 * Math.sin(time * 6), opacity, new Color(255, 240, 170));
		for (int i = 0; i < 5; i++)
		{
			double phase = (time * 1.1 + i / 5.0) % 1.0;
			double size = 7 + 13 * phase;
			double letterX = x - 14 + 52 * phase + 9 * Math.sin(phase * 8);
			double letterY = y - 4 - 88 * phase;
			alpha(opacity * Math.sin(phase * Math.PI));
			stroke(4);
			g.setColor(i % 2 == 0 ? new Color(200, 190, 255) : Color.WHITE);
			Path2D letter = path("LLL", letterX - size / 2, letterY - size / 2, letterX + size / 2, letterY - size / 2,
				letterX - size / 2, letterY + size / 2, letterX + size / 2, letterY + size / 2);
			g.draw(letter);
		}
	}

	/** A skull above the foe, with darkness that drips from it. */
	private void curse()
	{
		double skullY = y - 46 + 22 * growth;
		double size = 1.1 + 0.12 * Math.sin(time * 14);
		glow(x, skullY, 74, dark, 0.95 * opacity);
		skull(x, skullY, size, light, color, 0.95 * opacity);
		for (int i = 0; i < 10; i++)
		{
			double phase = phase(1.6, i);
			drop(x - 54 + 108 * noise(i + 5), y - 40 + 92 * phase, 4 + 3 * noise(i), i % 2 == 0 ? dark : color, opacity * (1 - phase * 0.5));
		}
	}

	/** Lines that come together in one point. */
	private void focus()
	{
		double size = lerp(104, 34, growth);
		draw(light, 3.5, opacity, circle(x, y, size, size));
		g.draw(circle(x, y, size * 0.5, size * 0.5));
		for (int i = 0; i < 4; i++)
		{
			double angle = i * 90 + 120 * (1 - growth);
			g.draw(line(x + cos(angle) * size * 0.72, y + sin(angle) * size * 0.72, x + cos(angle) * size * 1.35, y + sin(angle) * size * 1.35));
		}
		star(x, y, 30 * clamp(time * 3 - 1.4), Color.WHITE, opacity * (1 - clamp(time * 2 - 1)));
	}

	/** An aura that blazes up around the user. */
	private void empower()
	{
		glow(x, y, 88, color, 0.6 * opacity);
		for (int i = 0; i < 26; i++)
		{
			double phase = phase(2, i);
			double edge = i % 2 == 0 ? -1 : 1;
			double auraX = x + edge * (52 - 30 * phase) * (0.7 + 0.5 * noise(i + 4));
			double size = 13 * (1 - phase) + 3;
			drop(auraX, ground - 124 * phase, size, i % 3 == 0 ? light : color, opacity * (1 - phase));
		}
		for (int i = 0; i < 3; i++)
		{
			double phase = (time * 2 + i / 3.0) % 1.0;
			draw(light, 4, opacity * (1 - phase), circle(x, ground, 88 * phase, 19 * phase));
		}
	}

	/** A blade that is drawn over a stone. */
	private void sharpen()
	{
		double stroke = Math.abs(Math.sin(time * 3 * Math.PI));
		double bladeX = x - 30 + 40 * stroke;
		double bladeY = y + 8 - 16 * stroke;
		place(round(-34, -9, 68, 18, 8), x, y + 26, 0, opacity, new Color(140, 140, 150));
		place(polygon(-58, 0, -48, -8, 34, -8, 34, 8, -48, 6), bladeX, bladeY, 24, opacity, new Color(215, 222, 232));
		place(rect(34, -13, 6, 26), bladeX, bladeY, 24, opacity, new Color(225, 180, 70));
		place(rect(40, -4, 24, 8), bladeX, bladeY, 24, opacity, new Color(110, 78, 48));
		for (int i = 0; i < 12; i++)
		{
			double phase = phase(5, i);
			place(rect(50 * phase, -1, 10, 2.5), x, y + 16, 180 + 150 * noise(i + 6), opacity, new Color(255, 195, 90));
		}
	}

	/** A circle of runes on the ground, with light that rises from it. */
	private void ritual()
	{
		double turn = time * 150;
		double size = 84 * growth;
		fill(color, 0.4 * opacity, polygon(x - size, ground, x - size * 0.75, y - 84, x + size * 0.75, y - 84, x + size, ground));
		draw(light, 4, opacity, circle(x, ground, size, size * 0.3));
		stroke(2.5);
		g.draw(circle(x, ground, size * 0.78, size * 0.234));
		Path2D star = new Path2D.Double();
		for (int i = 0; i <= 5; i++)
		{
			double starX = x + cos(turn + i * 144) * size * 0.78;
			double starY = ground + sin(turn + i * 144) * size * 0.234;
			extend(star, starX, starY);
		}
		g.draw(star);
		for (int i = 0; i < 6; i++)
		{
			double angle = i * 60 - turn;
			double runeX = x + cos(angle) * size * 0.95;
			double runeY = ground - 34 + sin(angle) * size * 0.28 - 14 * Math.sin(time * 7 + i);
			glow(runeX, runeY, 14, color, opacity);
			draw(Color.WHITE, 2.5, opacity, polygon(runeX, runeY - 7, runeX + 5, runeY, runeX, runeY + 7, runeX - 5, runeY));
		}
	}

	/** Wind that whirls around, with feathers in it. */
	private void gale()
	{
		stroke(4);
		for (int i = 0; i < 9; i++)
		{
			double phase = phase(1.9, i);
			double windY = y - 58 + i * 13;
			double windX = x - 100 * side + 200 * side * phase;
			Path2D gust = path("CQ", windX - 52 * side, windY, windX - 26 * side, windY - 13, windX, windY + 13, windX + 26 * side, windY,
				windX + 40 * side, windY - 13, windX + 28 * side, windY - 15);
			alpha(opacity * Math.sin(phase * Math.PI));
			g.setColor(i % 2 == 0 ? new Color(235, 248, 255) : light);
			g.draw(gust);
		}
		for (int i = 0; i < 6; i++)
		{
			double angle = i * 60 + time * 420;
			feather(x + cos(angle) * 58, y + sin(angle) * 34 - 10, angle + 90, opacity);
		}
	}

	/** Flames that swallow the foe. */
	private void ignite()
	{
		glow(x, y + 10, 76, new Color(240, 100, 30), 0.6 * opacity);
		flames(52, 80);
	}

	/** Threads or crystals that tie the foe to the ground. */
	private void snare()
	{
		for (int i = 0; i < 10; i++)
		{
			double grown = clamp(time * 3 - i * 0.12);
			double anchorX = x - 76 + i * 17;
			double topX = x + (i % 2 == 0 ? 26 : -26);
			double topY = y - 34 + i * 7;
			alpha(opacity);
			stroke(5);
			g.setColor(dark);
			Shape thread = line(anchorX, ground, lerp(anchorX, topX, grown), lerp(ground, topY, grown));
			g.draw(thread);
			draw(light, 2.5, thread);
		}
		for (int i = 0; i < 4; i++)
		{
			double tight = lerp(80, 44, clamp(time * 3 - 0.5 - i * 0.15));
			draw(light, 3.5, opacity * clamp(time * 4 - i * 0.3), circle(x, y + 36 - i * 17, tight, 10));
		}
	}

	/** Flames all over the ground. */
	private void fireField()
	{
		groundOval(new Color(120, 40, 15), 0.6);
		flames(90, 30);
	}

	/** Caltrops that rain down and stay. */
	private void spikeField()
	{
		groundOval(dark, 0.45);
		for (int i = 0; i < 15; i++)
		{
			double fall = clamp(time * 3 - noise(i) * 0.9);
			double spikeX = x + (noise(i + 5) * 2 - 1) * 84;
			double spikeY = lerp(y - 130, ground + 12 * (noise(i + 9) - 0.5), fall * fall);
			alpha(opacity);
			for (int point = 0; point < 3; point++)
			{
				spike(spikeX, spikeY, -90 + (point - 1) * 72 + (1 - fall) * 300, 14, 4, point == 1 ? light : color);
			}
		}
	}

	/** A dome of light over one side. */
	private void dome()
	{
		double size = 96 * growth;
		groundOval(color, 0.4);
		Arc2D shell = new Arc2D.Double(x - size, ground - size * 1.25, 2 * size, size * 2.5, 0, 180, Arc2D.CHORD);
		fill(light, 0.24 * opacity, shell);
		alpha(opacity);
		stroke(4);
		g.draw(shell);
		stroke(1.8);
		g.setColor(color);
		for (int i = 1; i < 4; i++)
		{
			double width = size * (1 - i * 0.27);
			g.draw(arc(x - width, ground - size * 1.25, 2 * width, size * 2.5, 0, 180));
			double height = size * 1.25 * i / 4;
			double half = size * Math.sqrt(1 - i * i / 16.0);
			g.draw(arc(x - half, ground - height - 9, 2 * half, 18, 180, 180));
		}
	}

	/** A banner that is planted and flutters. */
	private void banner()
	{
		double top = ground - 138 + lerp(-120, 0, clamp(time * 4));
		double wave = 7 * Math.sin(time * 26);
		groundOval(color, 0.4);
		fill(new Color(110, 78, 48), opacity, round(x - 3, top - 8, 7, 148, 5));
		Path2D cloth = path("QLLQZ", x + 4 * side, top, x + 44 * side, top + 2 * wave, x + 82 * side, top - wave, x + 62 * side, top + 27, x + 82 * side, top + 54 - wave,
			x + 44 * side, top + 54 + 2 * wave, x + 4 * side, top + 54);
		fill(new Color(185, 45, 45), cloth);
		draw(new Color(240, 205, 100), 3, cloth);
		star(x + 34 * side, top + 27 + wave / 2, 17, new Color(250, 225, 140), opacity);
	}

	/** A haze that settles over one side. */
	private void mist()
	{
		for (int i = 0; i < 20; i++)
		{
			double drift = Math.sin(time * 4 + i * 1.3) * 16;
			double mistX = x + (noise(i) * 2 - 1) * 92 * growth + drift;
			double mistY = ground + 6 - 96 * noise(i + 8) * growth;
			glow(mistX, mistY, 24 + 20 * noise(i + 4), i % 3 == 0 ? light : i % 3 == 1 ? color : dark, 0.42 * opacity);
		}
	}

	/** Vines that grow out of the ground. */
	private void vineField()
	{
		groundOval(dark, 0.5);
		for (int i = 0; i < 9; i++)
		{
			double grown = clamp(time * 2.6 - i * 0.1);
			double baseX = x - 84 + i * 21;
			double height = (34 + 40 * noise(i)) * grown;
			double sway = Math.sin(time * 7 + i) * 9;
			Path2D vine = path("C", baseX, ground + 4,
				baseX - 13, ground - height * 0.4, baseX + 15 + sway, ground - height * 0.7, baseX + sway, ground - height);
			draw(new Color(40, 95, 40), 6, opacity, vine);
			draw(color, 2.5, vine);
			leaf(baseX + sway, ground - height, -50 + sway * 3, opacity * grown, light);
			leaf(baseX + 5 + sway * 0.5, ground - height * 0.55, 30 + sway * 2, opacity * grown, color);
		}
	}

	/** Ice that spreads over the ground. */
	private void iceField()
	{
		Color ice = new Color(175, 225, 255);
		groundOval(ice, 0.75);
		for (int i = 0; i < 11; i++)
		{
			double height = 26 * noise(i) * clamp(time * 3 - 0.6);
			alpha(0.85 * opacity);
			spike(x - 88 + i * 17.6, ground + 8 * (noise(i + 4) - 0.5), -90 + 24 * (noise(i + 8) - 0.5), height + 5, 6, i % 2 == 0 ? ice : Color.WHITE);
		}
	}

	/** Gravestones that rise out of the ground, with a pale light over them. */
	private void graves()
	{
		groundOval(dark, 0.7);
		for (int i = 0; i < 5; i++)
		{
			double risen = clamp(time * 3 - i * 0.18);
			double stoneX = x - 76 + i * 38;
			double height = (38 + 13 * noise(i)) * risen;
			double top = ground + 4 - height;
			fill(new Color(125, 125, 141), opacity, round(stoneX - 13, top - 12, 26, height + 12, 22));
			if (height > 24)
			{
				fill(new Color(60, 60, 72), rect(stoneX - 1.5, top - 2, 3, 16));
				g.fill(rect(stoneX - 6, top + 3, 12, 3));
			}
		}
		for (int i = 0; i < 9; i++)
		{
			double phase = phase(1.4, i);
			glow(x - 80 + 160 * noise(i + 6), ground - 92 * phase, 8 + 5 * noise(i), light, 0.8 * opacity * Math.sin(phase * Math.PI));
		}
	}

	private void flames(double width, double height)
	{
		for (int i = 0; i < 26; i++)
		{
			double phase = phase(2.2, i);
			flame(x + (noise(i + 5) * 2 - 1) * width * growth, ground + 8 * (noise(i + 11) - 0.5) - height * phase, 15 * (1 - phase) + 3, opacity * (1 - phase * 0.5));
		}
	}

	/** How far something that keeps coming back has come, from 0 to 1. */
	private double phase(double speed, int i)
	{
		return (time * speed + noise(i)) % 1.0;
	}

	private void groundOval(Color oval, double strength)
	{
		fill(oval, strength * opacity, circle(x, ground, 100 * growth, 24 * growth));
	}
}
