package com.runetamer.ui;

import com.runetamer.model.FieldEffect;
import com.runetamer.model.Move;
import com.runetamer.model.MoveEffect;
import com.runetamer.model.StatChange;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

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
			double phase = (time * 1.6 + noise(i)) % 1.0;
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
		alpha(0.5 * opacity);
		g.setColor(green);
		g.fill(circle(x, ground, 66 * growth, 14 * growth));
		for (int i = 0; i < 11; i++)
		{
			double phase = (time * 1.5 + noise(i)) % 1.0;
			double size = 4 + 4 * noise(i + 7);
			double crossX = x - 56 + 112 * noise(i + 3);
			double crossY = ground - 112 * phase;
			alpha(opacity * Math.sin(phase * Math.PI));
			g.setColor(i % 3 == 0 ? Color.WHITE : green);
			g.fill(new RoundRectangle2D.Double(crossX - size / 2, crossY - size * 1.6, size, size * 3.2, 2, 2));
			g.fill(new RoundRectangle2D.Double(crossX - size * 1.6, crossY - size / 2, size * 3.2, size, 2, 2));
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
			double phase = (time * 2.6 + noise(i)) % 1.0;
			drop(x - 58 + 116 * noise(i + 9), y - 80 + 128 * phase, 4 + 2.5 * noise(i + 2), water, opacity * 0.95);
		}
		for (int i = 0; i < 4; i++)
		{
			double phase = (time * 2.2 + i / 4.0) % 1.0;
			alpha(opacity * (1 - phase));
			stroke(2);
			g.setColor(water);
			g.draw(circle(x - 42 + i * 28, ground, 24 * phase, 6 * phase));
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
			alpha(opacity * placed * 0.6);
			g.setColor(i % 2 == 0 ? color : mix(color, light, 0.4));
			g.fill(plate);
			alpha(opacity * placed);
			stroke(2.5);
			g.setColor(light);
			g.draw(plate);
		}
		double shine = clamp(time * 2.4 - 1.2);
		if (shine > 0 && shine < 1)
		{
			slash(x - 90 + 150 * shine, y - 58, x - 120 + 150 * shine, y + 58, 1, 11, Color.WHITE, 0.8 * opacity);
		}
	}

	/** A shield in a disc of light over the head of the user. */
	private void prayer()
	{
		double iconY = y - 80 - 6 * Math.sin(time * 9);
		alpha(0.28 * opacity);
		g.setColor(new Color(255, 240, 180));
		g.fill(polygon(x - 20, iconY, x + 20, iconY, x + 62, ground, x - 62, ground));
		glow(x, iconY, 44, new Color(255, 235, 160), opacity);
		alpha(opacity);
		g.setColor(new Color(245, 245, 250));
		g.fill(circle(x, iconY, 24, 24));
		g.setColor(new Color(170, 60, 50));
		Path2D shield = new Path2D.Double();
		shield.moveTo(x - 13, iconY - 13);
		shield.lineTo(x + 13, iconY - 13);
		shield.quadTo(x + 13, iconY + 8, x, iconY + 17);
		shield.quadTo(x - 13, iconY + 8, x - 13, iconY - 13);
		g.fill(shield);
		stroke(2.5);
		g.setColor(new Color(240, 205, 100));
		g.draw(shield);
		g.draw(new Line2D.Double(x, iconY - 11, x, iconY + 13));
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
				g.draw(new Arc2D.Double(fromX - size + shake, fromY - size * 0.8, 2 * size, 1.6 * size, part * 60 + i * 20, 36, Arc2D.OPEN));
			}
		}
		if (!move.isSelfOnly())
		{
			for (int i = 0; i < 8; i++)
			{
				double tremble = 5 * Math.sin(time * 80 + i * 2);
				alpha(opacity * clamp(time * 4 - 1.2));
				stroke(3);
				g.setColor(light);
				g.draw(new Line2D.Double(toX - 66 + i * 19, toY - 62 + tremble, toX - 66 + i * 19 + 8, toY - 80 - tremble));
			}
		}
	}

	/** Letters of sleep and a moon. */
	private void sleep()
	{
		glow(x, y, 80, new Color(80, 70, 150), 0.6 * opacity);
		Path2D moon = new Path2D.Double();
		moon.moveTo(8, -22);
		moon.curveTo(-28, -20, -28, 20, 8, 22);
		moon.curveTo(-10, 12, -10, -12, 8, -22);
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
			Path2D letter = new Path2D.Double();
			letter.moveTo(letterX - size / 2, letterY - size / 2);
			letter.lineTo(letterX + size / 2, letterY - size / 2);
			letter.lineTo(letterX - size / 2, letterY + size / 2);
			letter.lineTo(letterX + size / 2, letterY + size / 2);
			g.draw(letter);
		}
	}

	/** A skull above the foe, with darkness that drips from it. */
	private void curse()
	{
		double skullY = y - 46 + 22 * growth;
		double size = 1.1 + 0.12 * Math.sin(time * 14);
		glow(x, skullY, 74, dark, 0.95 * opacity);
		alpha(0.95 * opacity);
		g.setColor(light);
		g.fill(circle(x, skullY - 6, 25 * size, 22 * size));
		g.fill(new RoundRectangle2D.Double(x - 14 * size, skullY + 6, 28 * size, 19 * size, 8, 8));
		g.setColor(new Color(25, 12, 32));
		g.fill(circle(x - 10 * size, skullY - 4, 7 * size, 7 * size));
		g.fill(circle(x + 10 * size, skullY - 4, 7 * size, 7 * size));
		g.fill(polygon(x, skullY + 4, x - 4, skullY + 12, x + 4, skullY + 12));
		stroke(2);
		for (int i = -1; i <= 1; i++)
		{
			g.draw(new Line2D.Double(x + i * 7, skullY + 15, x + i * 7, skullY + 24 * size));
		}
		g.setColor(color);
		g.fill(circle(x - 10 * size, skullY - 4, 2.6, 2.6));
		g.fill(circle(x + 10 * size, skullY - 4, 2.6, 2.6));
		for (int i = 0; i < 10; i++)
		{
			double phase = (time * 1.6 + noise(i)) % 1.0;
			drop(x - 54 + 108 * noise(i + 5), y - 40 + 92 * phase, 4 + 3 * noise(i), i % 2 == 0 ? dark : color, opacity * (1 - phase * 0.5));
		}
	}

	/** Lines that come together in one point. */
	private void focus()
	{
		double size = lerp(104, 34, growth);
		alpha(opacity);
		stroke(3.5);
		g.setColor(light);
		g.draw(circle(x, y, size, size));
		g.draw(circle(x, y, size * 0.5, size * 0.5));
		for (int i = 0; i < 4; i++)
		{
			double angle = i * 90 + 120 * (1 - growth);
			g.draw(new Line2D.Double(x + cos(angle) * size * 0.72, y + sin(angle) * size * 0.72, x + cos(angle) * size * 1.35, y + sin(angle) * size * 1.35));
		}
		for (int i = 0; i < 14; i++)
		{
			double phase = (time * 1.8 + noise(i)) % 1.0;
			double angle = i * 25.7;
			glow(x + cos(angle) * 108 * (1 - phase), y + sin(angle) * 92 * (1 - phase), 5, color, phase * opacity);
		}
		star(x, y, 30 * clamp(time * 3 - 1.4), Color.WHITE, opacity * (1 - clamp(time * 2 - 1)));
	}

	/** An aura that blazes up around the user. */
	private void empower()
	{
		glow(x, y, 88, color, 0.6 * opacity);
		for (int i = 0; i < 26; i++)
		{
			double phase = (time * 2 + noise(i)) % 1.0;
			double edge = i % 2 == 0 ? -1 : 1;
			double auraX = x + edge * (52 - 30 * phase) * (0.7 + 0.5 * noise(i + 4));
			double size = 13 * (1 - phase) + 3;
			drop(auraX, ground - 124 * phase, size, i % 3 == 0 ? light : color, opacity * (1 - phase));
		}
		for (int i = 0; i < 3; i++)
		{
			double phase = (time * 2 + i / 3.0) % 1.0;
			alpha(opacity * (1 - phase));
			stroke(4);
			g.setColor(light);
			g.draw(circle(x, ground, 88 * phase, 19 * phase));
		}
	}

	/** A blade that is drawn over a stone. */
	private void sharpen()
	{
		double stroke = Math.abs(Math.sin(time * 3 * Math.PI));
		place(new RoundRectangle2D.Double(-34, -9, 68, 18, 8, 8), x, y + 26, 0, opacity, new Color(130, 130, 140));
		place(new Rectangle2D.Double(-32, -8, 64, 4), x, y + 26, 0, opacity, new Color(175, 175, 185));
		double bladeX = x - 30 + 40 * stroke;
		double bladeY = y + 8 - 16 * stroke;
		place(polygon(-58, 0, -48, -8, 34, -8, 34, 8, -48, 6), bladeX, bladeY, 24, opacity, new Color(215, 222, 232));
		place(polygon(-58, 0, -48, -1, 34, -1, 34, 2, -48, 2), bladeX, bladeY, 24, opacity, Color.WHITE);
		place(new RoundRectangle2D.Double(34, -13, 6, 26, 4, 4), bladeX, bladeY, 24, opacity, new Color(225, 180, 70));
		place(new RoundRectangle2D.Double(40, -4, 24, 8, 5, 5), bladeX, bladeY, 24, opacity, new Color(110, 78, 48));
		alpha(opacity);
		stroke(2.5);
		for (int i = 0; i < 12; i++)
		{
			double phase = (time * 5 + noise(i)) % 1.0;
			double angle = 180 + 150 * noise(i + 6);
			g.setColor(i % 2 == 0 ? new Color(255, 225, 120) : new Color(255, 165, 60));
			g.draw(new Line2D.Double(x + cos(angle) * 50 * phase, y + 16 + sin(angle) * 50 * phase,
				x + cos(angle) * (50 * phase + 10), y + 16 + sin(angle) * (50 * phase + 10)));
		}
	}

	/** A circle of runes on the ground, with light that rises from it. */
	private void ritual()
	{
		double turn = time * 150;
		double size = 84 * growth;
		alpha(0.4 * opacity);
		g.setColor(color);
		g.fill(polygon(x - size, ground, x - size * 0.75, y - 84, x + size * 0.75, y - 84, x + size, ground));
		alpha(opacity);
		stroke(4);
		g.setColor(light);
		g.draw(circle(x, ground, size, size * 0.3));
		stroke(2.5);
		g.draw(circle(x, ground, size * 0.78, size * 0.234));
		Path2D star = new Path2D.Double();
		for (int i = 0; i <= 5; i++)
		{
			double starX = x + cos(turn + i * 144) * size * 0.78;
			double starY = ground + sin(turn + i * 144) * size * 0.234;
			if (i == 0)
			{
				star.moveTo(starX, starY);
			}
			else
			{
				star.lineTo(starX, starY);
			}
		}
		g.draw(star);
		for (int i = 0; i < 6; i++)
		{
			double angle = i * 60 - turn;
			double runeX = x + cos(angle) * size * 0.95;
			double runeY = ground - 34 + sin(angle) * size * 0.28 - 14 * Math.sin(time * 7 + i);
			glow(runeX, runeY, 14, color, opacity);
			alpha(opacity);
			stroke(2.5);
			g.setColor(Color.WHITE);
			g.draw(polygon(runeX, runeY - 7, runeX + 5, runeY, runeX, runeY + 7, runeX - 5, runeY));
		}
	}

	/** Wind that whirls around, with feathers in it. */
	private void gale()
	{
		stroke(4);
		for (int i = 0; i < 9; i++)
		{
			double phase = (time * 1.9 + noise(i)) % 1.0;
			double windY = y - 58 + i * 13;
			double windX = x - 100 * side + 200 * side * phase;
			Path2D gust = new Path2D.Double();
			gust.moveTo(windX - 52 * side, windY);
			gust.curveTo(windX - 26 * side, windY - 13, windX, windY + 13, windX + 26 * side, windY);
			gust.quadTo(windX + 40 * side, windY - 13, windX + 28 * side, windY - 15);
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

	/** A spark that sets the foe alight. */
	private void ignite()
	{
		double reach = clamp(time * 2.8);
		if (reach < 1)
		{
			double sparkX = lerp(fromX, x, reach);
			double sparkY = lerp(fromY, y, reach) - Math.sin(reach * Math.PI) * 50;
			glow(sparkX, sparkY, 17, new Color(255, 170, 60), 1);
			return;
		}
		double burning = clamp(time * 5 - 1.8) * opacity;
		glow(x, y + 10, 76, new Color(240, 100, 30), 0.6 * burning);
		for (int i = 0; i < 24; i++)
		{
			double phase = (time * 2.4 + noise(i)) % 1.0;
			flame(x - 52 + 104 * noise(i + 3), ground - 6 - 88 * phase * (0.5 + 0.5 * noise(i + 9)), 14 * (1 - phase) + 3, burning * (1 - phase * 0.6));
		}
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
			Line2D thread = new Line2D.Double(anchorX, ground, lerp(anchorX, topX, grown), lerp(ground, topY, grown));
			g.draw(thread);
			stroke(2.5);
			g.setColor(light);
			g.draw(thread);
		}
		for (int i = 0; i < 4; i++)
		{
			double tight = lerp(80, 44, clamp(time * 3 - 0.5 - i * 0.15));
			alpha(opacity * clamp(time * 4 - i * 0.3));
			stroke(3.5);
			g.setColor(light);
			g.draw(circle(x, y + 36 - i * 17, tight, 10));
		}
	}

	/** Flames all over the ground. */
	private void fireField()
	{
		groundOval(new Color(120, 40, 15), 0.6);
		for (int i = 0; i < 26; i++)
		{
			double phase = (time * 2.2 + noise(i)) % 1.0;
			double flameX = x + (noise(i + 5) * 2 - 1) * 90 * growth;
			flame(flameX, ground + 8 * (noise(i + 11) - 0.5) - 30 * phase, 15 * (1 - phase) + 3, opacity * (1 - phase * 0.5));
		}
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
		alpha(0.24 * opacity);
		g.setColor(light);
		g.fill(shell);
		alpha(opacity);
		stroke(4);
		g.draw(shell);
		stroke(1.8);
		g.setColor(color);
		for (int i = 1; i < 4; i++)
		{
			double width = size * (1 - i * 0.27);
			g.draw(new Arc2D.Double(x - width, ground - size * 1.25, 2 * width, size * 2.5, 0, 180, Arc2D.OPEN));
			double height = size * 1.25 * i / 4;
			double half = size * Math.sqrt(1 - i * i / 16.0);
			g.draw(new Arc2D.Double(x - half, ground - height - 9, 2 * half, 18, 180, 180, Arc2D.OPEN));
		}
		double shine = (time * 1.6) % 1.0;
		glow(x - size * 0.7 + 1.4 * size * shine, ground - size * (0.4 + 0.75 * Math.sin(shine * Math.PI)), 17, Color.WHITE, 0.9 * opacity);
	}

	/** A banner that is planted and flutters. */
	private void banner()
	{
		double planted = lerp(-120, 0, clamp(time * 4));
		groundOval(color, 0.4);
		alpha(opacity);
		g.setColor(new Color(110, 78, 48));
		g.fill(new RoundRectangle2D.Double(x - 3, ground - 146 + planted, 7, 148, 5, 5));
		g.setColor(new Color(235, 195, 85));
		g.fill(circle(x, ground - 148 + planted, 7, 7));
		Path2D cloth = new Path2D.Double();
		double top = ground - 138 + planted;
		for (int i = 0; i <= 14; i++)
		{
			double clothX = x + 4 * side + i * 5.6 * side;
			double clothY = top + Math.sin(time * 26 - i * 0.6) * i * 0.55;
			if (i == 0)
			{
				cloth.moveTo(clothX, clothY);
			}
			else
			{
				cloth.lineTo(clothX, clothY);
			}
		}
		cloth.lineTo(x + 62 * side, top + 27 + Math.sin(time * 26 - 7) * 6);
		for (int i = 14; i >= 0; i--)
		{
			cloth.lineTo(x + 4 * side + i * 5.6 * side, top + 54 + Math.sin(time * 26 - i * 0.6) * i * 0.55);
		}
		cloth.closePath();
		g.setColor(new Color(185, 45, 45));
		g.fill(cloth);
		stroke(3);
		g.setColor(new Color(240, 205, 100));
		g.draw(cloth);
		star(x + 34 * side, top + 27 + Math.sin(time * 26 - 3.4) * 4, 17, new Color(250, 225, 140), opacity);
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
		for (int i = 0; i < 12; i++)
		{
			double phase = (time * 1.3 + noise(i)) % 1.0;
			glow(x - 84 + 168 * noise(i + 3), ground - 104 * phase, 5, light, opacity * Math.sin(phase * Math.PI));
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
			Path2D vine = new Path2D.Double();
			vine.moveTo(baseX, ground + 4);
			vine.curveTo(baseX - 13, ground - height * 0.4, baseX + 15 + sway, ground - height * 0.7, baseX + sway, ground - height);
			alpha(opacity);
			stroke(6);
			g.setColor(new Color(40, 95, 40));
			g.draw(vine);
			stroke(2.5);
			g.setColor(color);
			g.draw(vine);
			leaf(baseX + sway, ground - height, -50 + sway * 3, opacity * grown, light);
			leaf(baseX + 5 + sway * 0.5, ground - height * 0.55, 30 + sway * 2, opacity * grown, color);
		}
	}

	/** Ice that spreads over the ground. */
	private void iceField()
	{
		Color ice = new Color(175, 225, 255);
		groundOval(ice, 0.75);
		alpha(opacity);
		stroke(2);
		g.setColor(Color.WHITE);
		for (int i = 0; i < 9; i++)
		{
			double angle = i * 40 + 8;
			double length = 92 * growth;
			g.draw(new Line2D.Double(x + cos(angle) * length * 0.25, ground + sin(angle) * length * 0.06,
				x + cos(angle + 9) * length, ground + sin(angle + 9) * length * 0.24));
		}
		for (int i = 0; i < 11; i++)
		{
			double height = 26 * noise(i) * clamp(time * 3 - 0.6);
			alpha(0.85 * opacity);
			spike(x - 88 + i * 17.6, ground + 8 * (noise(i + 4) - 0.5), -90 + 24 * (noise(i + 8) - 0.5), height + 5, 6, i % 2 == 0 ? ice : Color.WHITE);
		}
		double shine = (time * 1.8) % 1.0;
		star(x - 70 + 140 * shine, ground - 2, 13 * Math.sin(shine * Math.PI), Color.WHITE, opacity);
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
			alpha(opacity);
			g.setColor(new Color(72, 72, 84));
			g.fill(new Arc2D.Double(stoneX - 13, top - 12, 26, 26, 0, 180, Arc2D.CHORD));
			g.fill(new Rectangle2D.Double(stoneX - 13, top, 26, height));
			g.setColor(new Color(132, 132, 148));
			g.fill(new Arc2D.Double(stoneX - 10, top - 9, 20, 22, 0, 180, Arc2D.CHORD));
			g.fill(new Rectangle2D.Double(stoneX - 10, top + 1, 20, Math.max(0, height - 3)));
			if (height > 24)
			{
				g.setColor(new Color(60, 60, 72));
				g.fill(new Rectangle2D.Double(stoneX - 1.5, top - 2, 3, 16));
				g.fill(new Rectangle2D.Double(stoneX - 6, top + 3, 12, 3));
			}
		}
		for (int i = 0; i < 9; i++)
		{
			double phase = (time * 1.4 + noise(i)) % 1.0;
			glow(x - 80 + 160 * noise(i + 6), ground - 92 * phase, 8 + 5 * noise(i), light, 0.8 * opacity * Math.sin(phase * Math.PI));
		}
	}

	private void groundOval(Color oval, double strength)
	{
		alpha(strength * opacity);
		g.setColor(oval);
		g.fill(circle(x, ground, 100 * growth, 24 * growth));
	}
}
