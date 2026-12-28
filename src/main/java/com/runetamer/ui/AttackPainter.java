package com.runetamer.ui;

import com.runetamer.data.MoveEffects;
import com.runetamer.model.Move;
import com.runetamer.model.MoveCategory;
import com.runetamer.model.MoveEffect;
import com.runetamer.model.RuneType;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * Draws one frame of the animation of a move. Many moves have one that fits them, which the other painters draw.
 * For the rest, every type has its own animation for physical and for magic moves.
 */
final class AttackPainter extends MovePainter
{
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
		if (charging)
		{
			painter.gatherPower(move.getType().getColor().brighter(), time);
		}
		else if (effect != null)
		{
			paintEffect(effect, g, move, from, to, time);
		}
		else if (move.getFieldEffect() != null)
		{
			painter.field(move, time);
		}
		else if (move.getCategory() == MoveCategory.STATUS)
		{
			painter.status(move, time);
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
			case WATER:
				crashingWave();
				break;
			case EARTH:
				fallingBoulder();
				break;
			case FIRE:
				burningClaws();
				break;
			case NATURE:
				vineWhip();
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
			case BLOOD:
				bloodyJaws();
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
			double x = lerp(fromX, toX, progress);
			double y = lerp(fromY, toY, progress) + (i - 1.5) * 24;
			alpha((1 - burst) * clamp(progress * 5));
			Path2D blade = new Path2D.Double();
			blade.moveTo(x - 14 * side, y - 24);
			blade.quadTo(x + 26 * side, y, x - 14 * side, y + 24);
			blade.quadTo(x + 8 * side, y, x - 14 * side, y - 24);
			g.setColor(new Color(215, 245, 255));
			g.fill(blade);
		}
		for (int i = 0; i < 6 && burst > 0; i++)
		{
			feather(toX + cos(i * 60 + burst * 90) * 58 * burst, toY + sin(i * 60 + burst * 90) * 46 * burst, i * 60 + burst * 200, 1 - burst);
		}
	}

	/** Water: a wave that breaks over the target. */
	private void crashingWave()
	{
		double x = lerp(fromX + 40 * side, toX, flight);
		double height = 30 + 44 * flight;
		alpha(1 - burst);
		Path2D wave = new Path2D.Double();
		wave.moveTo(x - 86 * side, toY + 50);
		wave.curveTo(x - 50 * side, toY + 44, x - 40 * side, toY + 50 - height * 1.5, x + 8 * side, toY + 46 - height * 1.5);
		wave.curveTo(x + 36 * side, toY + 50 - height * 1.4, x + 34 * side, toY + 62 - height, x + 14 * side, toY + 64 - height);
		wave.curveTo(x - 4 * side, toY + 62 - height, x - 2 * side, toY + 44, x + 28 * side, toY + 50);
		wave.closePath();
		g.setColor(new Color(50, 130, 220, 220));
		g.fill(wave);
		g.setColor(new Color(215, 240, 255));
		stroke(4);
		g.draw(new Arc2D.Double(x - 20, toY + 44 - height * 1.5, 52, 34, 20, 150, Arc2D.OPEN));
		splash(new Color(120, 195, 255), 14, 74);
	}

	/** Earth: a boulder that falls on the target and breaks. */
	private void fallingBoulder()
	{
		if (burst == 0)
		{
			double y = lerp(toY - 230, toY, flight * flight);
			alpha(0.35 * flight);
			g.setColor(Color.BLACK);
			g.fill(circle(toX, toY + 50, 40 * flight, 9 * flight));
			alpha(1);
			rock(toX, y, 40, flight * 160);
			return;
		}
		for (int i = 0; i < 9; i++)
		{
			double angle = 200 + i * 17.5;
			alpha(1 - burst);
			rock(toX + cos(angle) * 84 * burst, toY + 20 + sin(angle) * 70 * burst + 90 * burst * burst, 8 + noise(i) * 9, angle + burst * 300);
		}
		dust(new Color(150, 120, 85));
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

	/** Nature: a thorny vine that lashes out from the attacker. */
	private void vineWhip()
	{
		whip(new Color(35, 95, 40), new Color(95, 175, 70), new Color(200, 225, 150));
		sparks(new Color(140, 215, 90), 9, 56);
	}

	/** Mind: a fist of pure thought. */
	private void spectralFist()
	{
		Color violet = new Color(205, 120, 245);
		double x = lerp(fromX + 30 * side, toX - 12 * side, flight * flight);
		double y = lerp(fromY, toY, flight);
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
		Graphics2D g2 = (Graphics2D) g.create();
		g2.translate(toX - 72 * side, toY + 52);
		g2.scale(side, 1);
		g2.rotate(Math.toRadians(swing));
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) clamp(Math.min(flight * 4, 1 - burst))));
		g2.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g2.setColor(new Color(85, 65, 50));
		g2.drawLine(0, 0, 0, -104);
		Path2D blade = new Path2D.Double();
		blade.moveTo(-6, -106);
		blade.curveTo(40, -124, 80, -98, 90, -54);
		blade.curveTo(66, -86, 34, -94, -4, -90);
		blade.closePath();
		g2.setColor(new Color(205, 215, 225));
		g2.fill(blade);
		g2.setStroke(new BasicStroke(2));
		g2.setColor(new Color(95, 60, 130));
		g2.draw(blade);
		g2.dispose();
		if (burst > 0)
		{
			slash(toX - 62 * side, toY - 26, toX + 62 * side, toY + 22, 1, 12 * (1 - burst), new Color(150, 90, 205), 1 - burst);
		}
		sparks(new Color(165, 110, 215), 9, 62);
	}

	/** Blood: jaws that snap shut. */
	private void bloodyJaws()
	{
		jaws(new Color(120, 10, 25));
		splash(new Color(205, 20, 40), 12, 66);
	}

	// Magic moves

	/** Normal: an orb of rune essence. */
	private void essenceOrb()
	{
		Color essence = new Color(235, 235, 215);
		if (burst == 0)
		{
			double x = lerp(fromX, toX, flight);
			double y = lerp(fromY, toY, flight);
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
		double x = lerp(fromX, toX, clamp(flight * 1.15));
		alpha(Math.min(clamp(flight * 4), 1 - burst));
		for (int i = 0; i < 11; i++)
		{
			double width = 14 + i * 9;
			double y = toY + 54 - i * 11;
			double sway = Math.sin(flight * 14 + burst * 10 + i * 0.6) * (3 + i * 0.7);
			g.setColor(i % 2 == 0 ? new Color(225, 245, 252, 225) : new Color(155, 205, 225, 225));
			stroke(5);
			g.draw(new Arc2D.Double(x + sway - width / 2, y - 7, width, 15, flight * 900 + burst * 700 + i * 45, 285, Arc2D.OPEN));
		}
		for (int i = 0; i < 8; i++)
		{
			double angle = flight * 800 + burst * 600 + i * 45;
			g.setColor(new Color(240, 250, 255));
			g.fill(circle(x + cos(angle) * (30 + 4 * i), toY + 40 - i * 13, 2.5, 2.5));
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
			bubble(lerp(fromX, toX, progress), lerp(fromY, toY, progress) + Math.sin(progress * 9 + i) * 22, 7 + noise(i) * 9, 1);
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
				double y = lerp(fromY, toY, progress) - Math.sin(progress * Math.PI) * 40;
				glow(lerp(fromX, toX, progress), y, 30 - i * 1.9, i < 3 ? new Color(255, 220, 110) : new Color(240, 95, 25), 0.9 - i * 0.06);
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
			leaf(lerp(fromX, toX, progress) + cos(angle) * radius * 0.7, lerp(fromY, toY, progress) + sin(angle) * radius, angle * 1.7, opacity,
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
				alpha(0.9);
				g.setColor(i % 2 == 0 ? pink : new Color(150, 100, 235));
				stroke(4);
				g.draw(circle(lerp(fromX, toX, progress), lerp(fromY, toY, progress), size * 0.45, size));
			}
		}
		alpha(1 - burst);
		Path2D spiral = new Path2D.Double();
		double turns = clamp(flight * 2 - 1);
		for (int i = 0; i <= 60 * turns; i++)
		{
			double angle = i * 18 + (flight + burst) * 540;
			double radius = i * (0.9 + burst * 0.7);
			if (i == 0)
			{
				spiral.moveTo(toX, toY);
			}
			else
			{
				spiral.lineTo(toX + cos(angle) * radius, toY + sin(angle) * radius);
			}
		}
		stroke(4);
		g.setColor(pink);
		g.draw(spiral);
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
				alpha((1 - burst) * (fork == 1 ? 1 : 0.7));
				g.setColor(new Color(150, 50, 235, 190));
				stroke(fork == 1 ? 11 : 6);
				g.draw(bolt);
				g.setColor(new Color(250, 225, 255));
				stroke(fork == 1 ? 4 : 2);
				g.draw(bolt);
			}
		}
		glow(toX, toY, 70 * Math.sin(burst * Math.PI), new Color(230, 90, 200), 0.8);
		sparks(new Color(255, 215, 90), 10, 74);
	}

	/** Death: a skull of shadow that swallows the target. */
	private void shadowSkull()
	{
		double x = lerp(fromX, toX, flight);
		double y = lerp(fromY, toY, flight) - Math.sin(flight * Math.PI) * 26;
		for (int i = 7; i > 0 && burst == 0; i--)
		{
			double back = Math.max(0, flight - i * 0.035);
			glow(lerp(fromX, toX, back), lerp(fromY, toY, back) - Math.sin(back * Math.PI) * 26, 28 - i * 2, new Color(65, 30, 95), 0.6);
		}
		double size = 0.75 + 0.35 * flight + burst * 0.9;
		glow(x, y, 48 * size, new Color(60, 20, 95), 0.95 * (1 - burst));
		alpha(1 - burst);
		g.setColor(new Color(205, 190, 225));
		g.fill(circle(x, y - 6 * size, 22 * size, 20 * size));
		g.fill(new Rectangle2D.Double(x - 12 * size, y + 6 * size, 24 * size, 15 * size));
		g.setColor(new Color(30, 10, 45));
		g.fill(circle(x - 9 * size, y - 5 * size, 6 * size, 6 * size));
		g.fill(circle(x + 9 * size, y - 5 * size, 6 * size, 6 * size));
		stroke(2);
		for (int i = -1; i <= 1; i++)
		{
			g.draw(new Line2D.Double(x + i * 7 * size, y + 12 * size, x + i * 7 * size, y + 21 * size));
		}
		g.setColor(new Color(170, 60, 255));
		g.fill(circle(x - 9 * size, y - 5 * size, 2.4 * size, 2.4 * size));
		g.fill(circle(x + 9 * size, y - 5 * size, 2.4 * size, 2.4 * size));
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
				drop(lerp(fromX, toX, flight) + cos(angle) * 26, lerp(fromY, toY, flight) + sin(angle) * 26, 9, blood, 1);
			}
			glow(lerp(fromX, toX, flight), lerp(fromY, toY, flight), 24, new Color(235, 35, 55), 1);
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

	/**
	 * Arrows in the colour of the type: rising around the user, or sinking around the foe.
	 */
	private void status(Move move, double time)
	{
		boolean self = move.isSelfOnly();
		double x = self ? fromX : toX;
		double y = self ? fromY : toY;
		Color color = move.getType().getColor().brighter();
		double opacity = Math.min(clamp(time * 5), clamp((1 - time) * 3));
		glow(x, y, 66, color, 0.45 * opacity);
		alpha(opacity);
		g.setColor(color);
		stroke(3);
		for (int i = 0; i < 3; i++)
		{
			double phase = (time * 1.5 + i / 3.0) % 1.0;
			double ringY = self ? y + 48 - 96 * phase : y - 48 + 96 * phase;
			g.draw(circle(x, ringY, 54, 12));
		}
		for (int i = 0; i < 7; i++)
		{
			double phase = (time * 1.7 + noise(i)) % 1.0;
			double arrowY = self ? y + 50 - 100 * phase : y - 50 + 100 * phase;
			alpha(opacity * Math.sin(phase * Math.PI));
			arrow(x - 48 + i * 16, arrowY, self ? -1 : 1, color);
		}
	}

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
			g.draw(new Line2D.Double(fromX + cos(angle) * outer, fromY + sin(angle) * outer,
				fromX + cos(angle) * inner, fromY + sin(angle) * inner));
		}
	}

	/** A ring that spreads over the ground of one side, with motes rising from it. */
	private void field(Move move, double time)
	{
		boolean foe = move.getFieldEffect().isOnFoe();
		double x = foe ? toX : fromX;
		double y = (foe ? toY : fromY) + 44;
		Color color = move.getType().getColor().brighter();
		double opacity = Math.min(clamp(time * 5), clamp((1 - time) * 3));
		double radius = 90 * Math.sqrt(Math.min(1, time * 1.6));
		alpha(0.35 * opacity);
		g.setColor(color);
		g.fill(circle(x, y, radius, radius * 0.25));
		alpha(opacity);
		stroke(3);
		g.draw(circle(x, y, radius, radius * 0.25));
		for (int i = 0; i < 16; i++)
		{
			double phase = (time * 1.4 + noise(i)) % 1.0;
			double size = 4 + 5 * noise(i + 20);
			alpha(opacity * Math.sin(phase * Math.PI));
			g.fill(circle(x + (noise(i + 40) * 2 - 1) * radius * 0.85, y - 80 * phase, size, size));
		}
	}
}
