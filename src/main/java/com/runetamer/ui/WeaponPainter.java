package com.runetamer.ui;

import com.runetamer.model.Move;
import com.runetamer.model.MoveEffect;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * Draws the physical moves that have an animation of their own: weapons, bodies and beasts, in the colour of the type of the move.
 */
final class WeaponPainter extends MovePainter
{
	private static final Color STEEL = new Color(205, 212, 222);
	private static final Color WOOD = new Color(110, 78, 48);
	private static final Color DUST = new Color(155, 130, 100);

	WeaponPainter(Graphics2D g, Move move, Point2D from, Point2D to, double time)
	{
		super(g, move, from, to, time);
	}

	void paint(MoveEffect effect)
	{
		switch (effect)
		{
			case PUNCH:
				punch();
				break;
			case BITE:
				jaws(dark);
				splash(light, 10, 60);
				break;
			case THRUST:
				thrust();
				break;
			case VOLLEY:
				volley();
				break;
			case HAMMER:
				hammer();
				break;
			case GREATSWORD:
				greatsword();
				break;
			case AXE:
				axe();
				break;
			case LASH:
				whip(dark, color, null);
				sparks(light, 11, 62);
				break;
			case STOMP:
				stomp();
				break;
			case CHARGE:
				charge();
				break;
			case DIVE:
				dive();
				break;
			case BATS:
				bats();
				break;
			case SWARM:
				swarm();
				break;
			case TENTACLES:
				tentacles();
				break;
			case SHIELD_BASH:
				shieldBash();
				break;
			case BURROW:
				burrow();
				break;
			case ROCK_THROW:
				rockThrow();
				break;
			default:
				rockfall();
				break;
		}
	}

	/** A fist that shoots forward, with a star where it lands. */
	private void punch()
	{
		double reach = Math.pow(flight, 3);
		double x = lerp(fromX + 30 * side, toX - 16 * side, reach);
		double y = lerp(fromY, toY, reach);
		for (int i = 4; i > 0 && burst == 0; i--)
		{
			glow(x - i * 20 * reach * side, y, 26 - i * 3, color, 0.5 * flight);
		}
		alpha(1 - burst);
		fist(x, y, 1.25, light, dark);
		if (burst > 0)
		{
			star(toX, toY, 66 * Math.sqrt(burst), Color.WHITE, 1 - burst);
			star(toX, toY, 44 * Math.sqrt(burst), light, 1 - burst);
		}
		sparks(color, 12, 78);
	}

	/** A spear that is drawn back and driven through the target. */
	private void thrust()
	{
		double pull = flight < 0.45 ? -26 * Math.sin(flight / 0.45 * Math.PI / 2) : 0;
		double reach = flight < 0.45 ? 0 : Math.pow((flight - 0.45) / 0.55, 2);
		double x = lerp(fromX + 20 * side, toX + 14 * side, reach) + pull * side;
		double y = lerp(fromY, toY, reach);
		Graphics2D g2 = at(x, y, Math.toDegrees(Math.atan2(toY - fromY, Math.abs(toX - fromX))), Math.min(flight * 5, 1 - burst));
		g2.setColor(WOOD);
		g2.fill(new RoundRectangle2D.Double(-130, -3, 112, 6, 5, 5));
		Path2D tip = new Path2D.Double();
		tip.moveTo(24, 0);
		tip.quadTo(-6, -15, -24, -4);
		tip.lineTo(-24, 4);
		tip.quadTo(-6, 15, 24, 0);
		g2.setColor(light);
		g2.fill(tip);
		g2.setColor(dark);
		g2.setStroke(new BasicStroke(2));
		g2.draw(tip);
		g2.draw(new Line2D.Double(-22, 0, 18, 0));
		g2.dispose();
		if (burst > 0)
		{
			slash(toX - 76 * side, toY - 8, toX + 84 * side, toY + 8, 1, 9 * (1 - burst), Color.WHITE, 1 - burst);
		}
		rings(toX, toY, light, 2, 58);
		sparks(color, 8, 66);
	}

	/** Arrows that rain on the target and stick in it. */
	private void volley()
	{
		for (int i = 0; i < 8; i++)
		{
			double progress = clamp(flight * 1.5 - i * 0.065);
			if (progress <= 0)
			{
				continue;
			}
			double height = 90 + 40 * noise(i);
			double endX = toX + (noise(i + 9) - 0.5) * 66;
			double endY = toY + (noise(i + 19) - 0.5) * 76;
			double x = lerp(fromX, endX, progress);
			double y = lerp(fromY, endY, progress) - Math.sin(progress * Math.PI) * height;
			double climb = endY - fromY - Math.cos(progress * Math.PI) * Math.PI * height;
			Graphics2D g2 = at(x, y, Math.toDegrees(Math.atan2(climb, Math.abs(endX - fromX))), 1 - burst * burst);
			g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.setColor(WOOD);
			g2.draw(new Line2D.Double(-34, 0, -4, 0));
			g2.setColor(light);
			g2.fill(polygon(6, 0, -9, -6, -5, 0, -9, 6));
			g2.setColor(color);
			g2.fill(polygon(-40, -6, -28, 0, -40, 6, -34, 0));
			g2.dispose();
		}
		sparks(light, 9, 56);
	}

	/** A hammer that comes down from above. */
	private void hammer()
	{
		swing(-72, 34, g2 ->
		{
			g2.setColor(WOOD);
			g2.fill(new RoundRectangle2D.Double(-4, -100, 8, 104, 6, 6));
			g2.setColor(dark);
			g2.fill(new RoundRectangle2D.Double(-34, -126, 68, 42, 12, 12));
			g2.setColor(color);
			g2.fill(new RoundRectangle2D.Double(-30, -123, 60, 30, 10, 10));
			g2.setColor(light);
			g2.fill(new RoundRectangle2D.Double(-24, -119, 48, 7, 6, 6));
		});
		cracks(toX, toY + 48);
		if (burst > 0)
		{
			star(toX + 6 * side, toY, 62 * Math.sqrt(burst), light, 1 - burst);
		}
		dust(DUST);
	}

	/** A sword as tall as its bearer, and the arc that it leaves in the air. */
	private void greatsword()
	{
		double turn = clamp(flight * 1.9 - 0.9);
		for (int i = 0; i < 7 && turn > 0; i++)
		{
			double angle = Math.toRadians(lerp(-84, 30, turn * (0.35 + i * 0.1)) - 90);
			glow(toX - 72 * side + Math.cos(angle) * 112 * side, toY + 52 + Math.sin(angle) * 112, 12 + i * 2.2, color, 0.5 * (1 - burst));
		}
		swing(-84, 30, g2 ->
		{
			g2.setColor(WOOD);
			g2.fill(new RoundRectangle2D.Double(-4, -20, 8, 30, 5, 5));
			g2.setColor(new Color(225, 180, 70));
			g2.fill(new RoundRectangle2D.Double(-20, -26, 40, 8, 6, 6));
			g2.setColor(STEEL);
			g2.fill(polygon(-9, -26, -9, -116, 0, -134, 9, -116, 9, -26));
			g2.setColor(light);
			g2.fill(polygon(-3, -26, -3, -112, 0, -122, 3, -112, 3, -26));
		});
		if (burst > 0)
		{
			slash(toX - 60 * side, toY - 60, toX + 56 * side, toY + 50, 1, 16 * (1 - burst), light, 1 - burst);
			slash(toX - 60 * side, toY - 60, toX + 56 * side, toY + 50, 1, 7 * (1 - burst), Color.WHITE, 1 - burst);
		}
		sparks(color, 11, 74);
	}

	/** An axe that spins through the air. */
	private void axe()
	{
		double x = lerp(fromX, toX, flight) + burst * 46 * side;
		double y = lerp(fromY, toY, flight) - Math.sin(flight * Math.PI) * 46;
		for (int i = 3; i >= 0; i--)
		{
			Graphics2D g2 = at(x - i * 13 * side, y, flight * 1000 - i * 32 + burst * 260, (1 - burst) * (i == 0 ? 1 : 0.24 - i * 0.05));
			g2.setColor(WOOD);
			g2.fill(new RoundRectangle2D.Double(-4, -42, 8, 88, 6, 6));
			for (int direction = -1; direction <= 1; direction += 2)
			{
				Path2D blade = new Path2D.Double();
				blade.moveTo(3 * direction, -38);
				blade.quadTo(18 * direction, -42, 32 * direction, -54);
				blade.quadTo(44 * direction, -28, 32 * direction, -2);
				blade.quadTo(18 * direction, -14, 3 * direction, -18);
				blade.closePath();
				g2.setColor(i == 0 ? STEEL : color);
				g2.fill(blade);
				g2.setStroke(new BasicStroke(3));
				g2.setColor(color);
				g2.draw(blade);
			}
			g2.dispose();
		}
		if (burst > 0)
		{
			slash(toX - 8, toY - 58, toX + 8, toY + 58, 1, 14 * (1 - burst), light, 1 - burst);
		}
		sparks(light, 10, 70);
	}

	/** A giant foot that shakes the ground. */
	private void stomp()
	{
		double y = lerp(toY - 210, toY + 46, Math.pow(flight, 3));
		alpha(0.4 * flight * (1 - burst));
		g.setColor(Color.BLACK);
		g.fill(circle(toX, toY + 50, 62 * flight, 13 * flight));
		alpha(Math.min(flight * 3, 1 - burst * 1.3));
		g.setColor(dark);
		g.fill(new RoundRectangle2D.Double(toX - 26, y - 150, 52, 140, 26, 26));
		g.fill(new RoundRectangle2D.Double(toX - 40, y - 34, 80, 34, 26, 26));
		g.setColor(color);
		g.fill(new RoundRectangle2D.Double(toX - 20, y - 146, 26, 130, 20, 20));
		for (int i = 0; i < 3; i++)
		{
			spike(toX - 26 + i * 26, y - 10, 90, 15, 8, light);
		}
		cracks(toX, toY + 48);
		shockwave(DUST);
		for (int i = 0; i < 8 && burst > 0; i++)
		{
			double angle = 200 + i * 20;
			alpha(1 - burst);
			rock(toX + cos(angle) * 96 * burst, toY + 44 + sin(angle) * 74 * burst + 70 * burst * burst, 5 + noise(i) * 7, burst * 400);
		}
		dust(DUST);
	}

	/** A headlong rush behind a front of force. */
	private void charge()
	{
		double reach = flight * flight;
		double x = lerp(fromX, toX, reach);
		double y = lerp(fromY, toY, reach);
		alpha((1 - burst) * clamp(flight * 3));
		for (int i = 0; i < 9; i++)
		{
			double streak = (30 + 90 * noise(i)) * reach;
			double streakY = y - 44 + i * 11;
			stroke(2 + 2 * noise(i + 5));
			g.setColor(i % 2 == 0 ? light : color);
			g.draw(new Line2D.Double(x - 24 * side, streakY, x - (24 + streak) * side, streakY));
		}
		for (int i = 0; i < 3; i++)
		{
			double size = 1 - i * 0.24;
			Path2D front = new Path2D.Double();
			front.moveTo(x - 22 * side, y - 54 * size);
			front.quadTo(x + 74 * size * side, y, x - 22 * side, y + 54 * size);
			front.quadTo(x + 26 * size * side, y, x - 22 * side, y - 54 * size);
			g.setColor(i == 0 ? color : i == 1 ? light : Color.WHITE);
			g.fill(front);
		}
		for (int i = 0; i < 6 && burst == 0; i++)
		{
			double back = Math.max(0, reach - i * 0.05);
			glow(lerp(fromX, toX, back) - 20 * side, lerp(fromY, toY, back) + 50, 12 + i * 3, DUST, 0.5 * flight);
		}
		if (burst > 0)
		{
			star(toX, toY, 80 * Math.sqrt(burst), light, 1 - burst);
		}
		rings(toX, toY, color, 3, 92);
		dust(DUST);
	}

	/** A bird of prey that falls on the target. */
	private void dive()
	{
		double reach = Math.pow(flight, 1.3);
		double x = lerp(toX - 150 * side, toX + 6 * side, reach) + burst * 70 * side;
		double y = lerp(toY - 150, toY, reach) - burst * 90;
		double angle = burst > 0 ? -40 : 52;
		alpha(0.6 * flight * (1 - burst));
		stroke(3);
		g.setColor(light);
		for (int i = 0; i < 5; i++)
		{
			double offset = (i - 2) * 16;
			g.draw(new Line2D.Double(x - 34 * side + offset, y - 44, x - (34 + 50 * reach) * side + offset, y - 44 - 66 * reach));
		}
		Graphics2D g2 = at(x, y, angle, Math.min(flight * 4, 1 - burst));
		g2.setColor(dark);
		g2.fill(polygon(6, -8, -30, -66, -58, -72, -36, -8));
		g2.fill(polygon(6, 8, -30, 66, -58, 72, -36, 8));
		g2.setColor(color);
		g2.fill(circle(-10, 0, 34, 13));
		g2.fill(polygon(-40, -5, -68, -16, -60, 0, -68, 16, -40, 5));
		g2.setColor(light);
		g2.fill(circle(20, 0, 14, 11));
		g2.setColor(new Color(240, 180, 50));
		g2.fill(polygon(31, -6, 48, 0, 31, 6));
		g2.setColor(Color.BLACK);
		g2.fill(circle(23, -4, 2.4, 2.4));
		g2.dispose();
		for (int i = 0; i < 9 && burst > 0; i++)
		{
			feather(toX + cos(i * 40 + burst * 70) * 72 * burst, toY + sin(i * 40 + burst * 70) * 50 * burst + 30 * burst, i * 40 + burst * 240, 1 - burst);
		}
		sparks(light, 9, 62);
	}

	/** Bats that flutter around the target. */
	private void bats()
	{
		for (int i = 0; i < 11; i++)
		{
			double progress = clamp(flight * 1.5 - i * 0.05);
			double around = (flight * 1.6 + burst) * 260 + i * 33;
			double radius = 24 + 34 * noise(i) + burst * 46;
			double x = lerp(fromX, toX, progress) + cos(around) * radius;
			double y = lerp(fromY, toY, progress) + sin(around) * radius * 0.8;
			double flap = Math.sin((flight + burst) * 34 + i) * 9;
			double size = 0.8 + 0.5 * noise(i + 30);
			alpha(Math.min(clamp(progress * 6), 1 - burst));
			g.setColor(i % 3 == 0 ? new Color(150, 112, 178) : new Color(108, 82, 134));
			Path2D bat = new Path2D.Double();
			bat.moveTo(x, y - 3 * size);
			bat.quadTo(x - 10 * size, y - (12 + flap) * size, x - 22 * size, y - flap * size);
			bat.quadTo(x - 13 * size, y, x - 11 * size, y + 5 * size);
			bat.quadTo(x - 5 * size, y + 1, x, y + 8 * size);
			bat.quadTo(x + 5 * size, y + 1, x + 11 * size, y + 5 * size);
			bat.quadTo(x + 13 * size, y, x + 22 * size, y - flap * size);
			bat.quadTo(x + 10 * size, y - (12 + flap) * size, x, y - 3 * size);
			g.fill(bat);
			g.setColor(new Color(255, 70, 60));
			g.fill(circle(x - 2 * size, y, 1.3, 1.3));
			g.fill(circle(x + 2 * size, y, 1.3, 1.3));
		}
	}

	/** Vermin that scurry over the ground and up the target. */
	private void swarm()
	{
		for (int i = 0; i < 16; i++)
		{
			double progress = clamp(flight * 1.6 - i * 0.04);
			double wriggle = Math.sin((flight + burst) * 50 + i * 2);
			double x = lerp(fromX, toX + (noise(i) - 0.5) * 74, progress) + wriggle * 2;
			double y = lerp(fromY + 46, toY + 48, progress) + (noise(i + 7) - 0.5) * 16;
			y -= clamp(flight * 3 - 2) * 92 * noise(i + 14) - 60 * burst * burst;
			double size = 5 + 4 * noise(i + 21);
			alpha(Math.min(clamp(progress * 8), 1 - burst * burst));
			stroke(1.6);
			g.setColor(dark);
			for (int leg = -1; leg <= 1; leg++)
			{
				g.draw(new Line2D.Double(x + leg * size * 0.7, y - size, x + leg * size * 0.7 + wriggle * 2, y - size * 1.7));
				g.draw(new Line2D.Double(x + leg * size * 0.7, y + size, x + leg * size * 0.7 - wriggle * 2, y + size * 1.7));
			}
			g.fill(circle(x, y, size * 1.4, size));
			g.setColor(color);
			g.fill(circle(x - size * 0.2 * side, y - size * 0.2, size, size * 0.6));
			g.setColor(light);
			g.fill(circle(x + size * 1.2 * side, y, size * 0.4, size * 0.4));
		}
		splash(color, 9, 50);
	}

	/** Tentacles that rise around the target and squeeze it. */
	private void tentacles()
	{
		alpha(0.6 * (1 - burst));
		g.setColor(dark);
		g.fill(circle(toX, toY + 50, 78 * clamp(flight * 2), 17 * clamp(flight * 2)));
		for (int i = 0; i < 6; i++)
		{
			double grown = clamp(flight * 1.8 - 0.25 - i * 0.08) * (1 - burst * burst);
			double baseX = toX - 66 + i * 26.4;
			double lean = (baseX < toX ? 1 : -1) * (14 + 40 * clamp(flight * 2 - 1) + 14 * Math.min(1, burst * 3));
			int parts = (int) (26 * grown);
			for (int part = 0; part < parts; part++)
			{
				double t = part / 26.0;
				double sway = Math.sin(t * 5 + (flight + burst) * 9 + i) * 9 * t;
				double x = baseX + lean * t * t * 1.4 + sway;
				double y = toY + 52 - t * (92 + 26 * noise(i));
				double size = 10 * (1 - t) + 2;
				alpha(1 - burst * burst);
				g.setColor(dark);
				g.fill(circle(x, y, size + 1.6, size + 1.6));
				g.setColor(part % 4 == 0 ? light : color);
				g.fill(circle(x, y, size, size));
			}
		}
		splash(light, 12, 66);
	}

	/** A shield that is rammed into the target. */
	private void shieldBash()
	{
		double reach = Math.pow(flight, 2.5);
		double x = lerp(fromX + 26 * side, toX - 28 * side, reach) - 22 * Math.sin(burst * Math.PI) * side;
		double y = lerp(fromY, toY, reach);
		alpha(Math.min(flight * 5, 1 - burst));
		for (int i = 0; i < 2; i++)
		{
			double size = 1 - i * 0.2;
			Path2D shield = new Path2D.Double();
			shield.moveTo(x - 30 * size, y - 46 * size);
			shield.quadTo(x, y - 58 * size, x + 30 * size, y - 46 * size);
			shield.curveTo(x + 34 * size, y + 4 * size, x + 20 * size, y + 38 * size, x, y + 56 * size);
			shield.curveTo(x - 20 * size, y + 38 * size, x - 34 * size, y + 4 * size, x - 30 * size, y - 46 * size);
			g.setColor(i == 0 ? STEEL : color);
			g.fill(shield);
			g.setColor(dark);
			stroke(2);
			g.draw(shield);
		}
		g.setColor(light);
		g.fill(new RoundRectangle2D.Double(x - 4, y - 42, 8, 82, 6, 6));
		g.fill(new RoundRectangle2D.Double(x - 24, y - 14, 48, 8, 6, 6));
		if (burst > 0)
		{
			star(toX, toY, 60 * Math.sqrt(burst), Color.WHITE, 1 - burst);
		}
		rings(toX, toY, STEEL, 2, 76);
		sparks(new Color(255, 225, 130), 12, 80);
	}

	/** A mound that moves towards the target, and what breaks out of it. */
	private void burrow()
	{
		double x = lerp(fromX, toX, flight);
		double ground = lerp(fromY, toY, flight) + 52;
		for (int i = 0; i < 9 && burst == 0; i++)
		{
			double back = Math.max(0, flight - i * 0.05);
			alpha(clamp(flight * 5) * (1 - i * 0.09));
			g.setColor(i % 2 == 0 ? new Color(112, 84, 56) : new Color(92, 68, 45));
			g.fill(circle(lerp(fromX, toX, back), ground, 24 - i * 1.6, 13 - i));
		}
		for (int i = 0; i < 5 && burst == 0; i++)
		{
			alpha(clamp(flight * 5));
			rock(x + (i - 2) * 10, ground - 12 - 12 * Math.abs(Math.sin(flight * 26 + i * 2)), 4 + 3 * noise(i), flight * 500 + i * 50);
		}
		cracks(toX, toY + 48);
		for (int i = 0; i < 16 && burst > 0; i++)
		{
			double angle = 215 + i * 7.4;
			double distance = (90 + 70 * noise(i)) * burst;
			alpha(1 - burst);
			rock(toX + cos(angle) * distance, toY + 50 + sin(angle) * distance * 1.3 + 120 * burst * burst, 5 + noise(i + 3) * 10, burst * 360 + i * 30);
		}
		dust(DUST);
	}

	/** A rock that is thrown in a high arc. */
	private void rockThrow()
	{
		if (burst == 0)
		{
			alpha(1);
			rock(lerp(fromX, toX, flight), lerp(fromY, toY, flight) - Math.sin(flight * Math.PI) * 105, 21, flight * 540 * side);
			return;
		}
		for (int i = 0; i < 8; i++)
		{
			double angle = i * 45 + 20;
			alpha(1 - burst);
			rock(toX + cos(angle) * 64 * burst, toY + sin(angle) * 54 * burst + 70 * burst * burst, 5 + 6 * noise(i), angle + burst * 400);
		}
		star(toX, toY, 48 * Math.sqrt(burst), light, 1 - burst);
		dust(DUST);
	}

	/** The ceiling that comes down, piece by piece. */
	private void rockfall()
	{
		for (int i = 0; i < 9; i++)
		{
			double progress = clamp((flight + burst * 0.6) * 1.35 - i * 0.085);
			double x = toX - 64 + 128 * noise(i + 2);
			double landing = toY + 40 - 60 * noise(i + 12);
			if (progress > 0 && progress < 1)
			{
				alpha(1);
				rock(x, lerp(toY - 220, landing, progress * progress), 10 + 12 * noise(i + 22), progress * 260 + i * 40);
			}
			else if (progress >= 1)
			{
				glow(x, landing, 24 + 20 * burst, DUST, 0.7 * (1 - burst));
			}
		}
		shockwave(DUST);
		dust(DUST);
	}

	// Shapes

	/** Swings a weapon at the target around the hand of its bearer. The weapon points up from the origin. */
	private void swing(double start, double end, Consumer<Graphics2D> weapon)
	{
		double turn = Math.pow(clamp(flight * 1.9 - 0.9), 2);
		Graphics2D g2 = at(toX - 72 * side, toY + 52, lerp(start, end, turn) + burst * 16, Math.min(flight * 4, 1 - burst));
		weapon.accept(g2);
		g2.dispose();
	}

	/** A canvas around a point that is turned towards the target. */
	private Graphics2D at(double x, double y, double angle, double opacity)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.translate(x, y);
		g2.scale(side, 1);
		g2.rotate(Math.toRadians(angle));
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) clamp(opacity)));
		return g2;
	}

	/** Cracks that spread over the ground. */
	private void cracks(double x, double y)
	{
		if (burst <= 0)
		{
			return;
		}
		alpha(1 - burst * burst);
		g.setColor(new Color(40, 30, 25));
		stroke(3);
		for (int i = 0; i < 7; i++)
		{
			double angle = i * 51.4 + 12;
			double length = 84 * Math.min(1, burst * 3) * (0.6 + 0.5 * noise(i));
			Path2D crack = new Path2D.Double();
			crack.moveTo(x, y);
			crack.lineTo(x + cos(angle + 12) * length * 0.5, y + sin(angle + 12) * length * 0.12);
			crack.lineTo(x + cos(angle) * length, y + sin(angle) * length * 0.24);
			g.draw(crack);
		}
	}

	private void shockwave(Color ring)
	{
		for (int i = 0; i < 3 && burst > 0; i++)
		{
			double size = 128 * clamp(burst * 1.4 - i * 0.2);
			alpha((1 - burst) * 0.9);
			g.setColor(ring);
			stroke(6 - i * 1.5);
			g.draw(circle(toX, toY + 50, size, size * 0.22));
		}
	}
}
