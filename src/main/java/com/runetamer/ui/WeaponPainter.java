package com.runetamer.ui;

import com.runetamer.model.Move;
import com.runetamer.model.MoveEffect;
import java.awt.*;
import java.awt.geom.*;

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
				jaws();
				splash(color, 10, 60);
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
				whip();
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
		double y = wayY(reach);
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
		double y = wayY(reach);
		at(x, y, Math.toDegrees(Math.atan2(toY - fromY, Math.abs(toX - fromX))), Math.min(flight * 5, 1 - burst));
		fill(WOOD, round(-130, -3, 112, 6, 5));
		Path2D tip = path("QLQ", 24, 0, -6, -15, -24, -4, -24, 4, -6, 15, 24, 0);
		fill(light, tip);
		g.setColor(dark);
		g.setStroke(new BasicStroke(2));
		g.draw(tip);
		g.draw(line(-22, 0, 18, 0));
		g = canvas;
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
			at(x, y, Math.toDegrees(Math.atan2(climb, Math.abs(endX - fromX))), 1 - burst * burst);
			g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			draw(WOOD, line(-34, 0, -4, 0));
			fill(light, polygon(6, 0, -9, -6, -5, 0, -9, 6));
			fill(color, polygon(-40, -6, -28, 0, -40, 6, -34, 0));
			g = canvas;
		}
		sparks(light, 9, 56);
	}

	/** A hammer that comes down from above. */
	private void hammer()
	{
		swing(-72, 34, () ->
		{
			fill(WOOD, round(-4, -100, 8, 104, 6));
			fill(dark, round(-34, -126, 68, 42, 12));
			fill(color, round(-30, -123, 60, 30, 10));
			fill(light, round(-24, -119, 48, 7, 6));
		});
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
		swing(-84, 30, () ->
		{
			fill(WOOD, round(-4, -20, 8, 30, 5));
			fill(new Color(225, 180, 70), round(-20, -26, 40, 8, 6));
			fill(STEEL, polygon(-9, -26, -9, -116, 0, -134, 9, -116, 9, -26));
			fill(light, polygon(-3, -26, -3, -112, 0, -122, 3, -112, 3, -26));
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
		double x = wayX(flight) + burst * 46 * side;
		double y = wayY(flight) - Math.sin(flight * Math.PI) * 46;
		for (int i = 3; i >= 0; i--)
		{
			at(x - i * 13 * side, y, flight * 1000 - i * 32 + burst * 260, (1 - burst) * (i == 0 ? 1 : 0.24 - i * 0.05));
			fill(WOOD, round(-4, -42, 8, 88, 6));
			for (int direction = -1; direction <= 1; direction += 2)
			{
				Path2D blade = path("QQQZ", 3 * direction, -38, 18 * direction, -42, 32 * direction, -54,
					44 * direction, -28, 32 * direction, -2, 18 * direction, -14, 3 * direction, -18);
				fill(i == 0 ? STEEL : color, blade);
				g.setStroke(new BasicStroke(3));
				draw(color, blade);
			}
			g = canvas;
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
		fill(Color.BLACK, 0.4 * flight * (1 - burst), circle(toX, toY + 50, 62 * flight, 13 * flight));
		fill(dark, Math.min(flight * 3, 1 - burst * 1.3), round(toX - 26, y - 150, 52, 140, 26));
		g.fill(round(toX - 40, y - 34, 80, 34, 26));
		fill(color, round(toX - 20, y - 146, 26, 130, 20));
		for (int i = 0; i < 3; i++)
		{
			spike(toX - 26 + i * 26, y - 10, 90, 15, 8, light);
		}
		shockwave(DUST);
		rubble(8, 90, 9);
		dust(DUST);
	}

	/** A headlong rush behind a front of force. */
	private void charge()
	{
		double reach = flight * flight;
		double x = wayX(reach);
		double y = wayY(reach);
		alpha((1 - burst) * clamp(flight * 3));
		for (int i = 0; i < 9; i++)
		{
			double streak = (30 + 90 * noise(i)) * reach;
			double streakY = y - 44 + i * 11;
			draw(i % 2 == 0 ? light : color, 2 + 2 * noise(i + 5), line(x - 24 * side, streakY, x - (24 + streak) * side, streakY));
		}
		for (int i = 0; i < 3; i++)
		{
			double size = 1 - i * 0.24;
			Path2D front = path("QQ", x - 22 * side, y - 54 * size, x + 74 * size * side, y, x - 22 * side, y + 54 * size,
				x + 26 * size * side, y, x - 22 * side, y - 54 * size);
			fill(i == 0 ? color : i == 1 ? light : Color.WHITE, front);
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
			g.draw(line(x - 34 * side + offset, y - 44, x - (34 + 50 * reach) * side + offset, y - 44 - 66 * reach));
		}
		at(x, y, angle, Math.min(flight * 4, 1 - burst));
		fill(dark, polygon(6, -8, -30, -66, -58, -72, -36, -8));
		g.fill(polygon(6, 8, -30, 66, -58, 72, -36, 8));
		fill(color, circle(-10, 0, 34, 13));
		g.fill(polygon(-40, -5, -68, -16, -60, 0, -68, 16, -40, 5));
		fill(light, circle(20, 0, 14, 11));
		fill(new Color(240, 180, 50), polygon(31, -6, 48, 0, 31, 6));
		g = canvas;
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
			double x = wayX(progress) + cos(around) * radius;
			double y = wayY(progress) + sin(around) * radius * 0.8;
			double flap = Math.sin(elapsed * 34 + i) * 9;
			double size = 0.8 + 0.5 * noise(i + 30);
			alpha(Math.min(clamp(progress * 6), 1 - burst));
			g.setColor(i % 3 == 0 ? new Color(150, 112, 178) : new Color(108, 82, 134));
			g.fill(polygon(x, y - 3 * size, x - 11 * size, y - (8 + flap) * size, x - 22 * size, y - flap * size, x - 11 * size, y + 4 * size,
				x, y + 8 * size, x + 11 * size, y + 4 * size, x + 22 * size, y - flap * size, x + 11 * size, y - (8 + flap) * size));
		}
	}

	/** Vermin that scurry over the ground and up the target. */
	private void swarm()
	{
		for (int i = 0; i < 16; i++)
		{
			double progress = clamp(flight * 1.6 - i * 0.04);
			double wriggle = Math.sin(elapsed * 50 + i * 2);
			double x = lerp(fromX, toX + (noise(i) - 0.5) * 74, progress) + wriggle * 2;
			double y = lerp(fromY + 46, toY + 48, progress) + (noise(i + 7) - 0.5) * 16;
			y -= clamp(flight * 3 - 2) * 92 * noise(i + 14) - 60 * burst * burst;
			double size = 5 + 4 * noise(i + 21);
			alpha(Math.min(clamp(progress * 8), 1 - burst * burst));
			fill(dark, circle(x, y, size * 1.4, size));
			fill(color, circle(x - size * 0.2 * side, y - size * 0.2, size, size * 0.6));
			fill(light, circle(x + size * 1.2 * side, y, size * 0.4, size * 0.4));
		}
		splash(color, 9, 50);
	}

	/** Tentacles that rise around the target and squeeze it. */
	private void tentacles()
	{
		fill(dark, 0.6 * (1 - burst), circle(toX, toY + 50, 78 * clamp(flight * 2), 17 * clamp(flight * 2)));
		for (int i = 0; i < 6; i++)
		{
			double grown = clamp(flight * 1.8 - 0.25 - i * 0.08) * (1 - burst * burst);
			double baseX = toX - 66 + i * 26.4;
			double lean = (baseX < toX ? 1 : -1) * (14 + 40 * clamp(flight * 2 - 1) + 14 * Math.min(1, burst * 3));
			int parts = (int) (26 * grown);
			for (int part = 0; part < parts; part++)
			{
				double t = part / 26.0;
				double sway = Math.sin(t * 5 + elapsed * 9 + i) * 9 * t;
				double x = baseX + lean * t * t * 1.4 + sway;
				double y = toY + 52 - t * (92 + 26 * noise(i));
				double size = 10 * (1 - t) + 2;
				fill(dark, 1 - burst * burst, circle(x, y, size + 1.6, size + 1.6));
				fill(part % 4 == 0 ? light : color, circle(x, y, size, size));
			}
		}
		splash(light, 12, 66);
	}

	/** A shield that is rammed into the target. */
	private void shieldBash()
	{
		double reach = Math.pow(flight, 2.5);
		double x = lerp(fromX + 26 * side, toX - 28 * side, reach) - 22 * Math.sin(burst * Math.PI) * side;
		double y = wayY(reach);
		alpha(Math.min(flight * 5, 1 - burst));
		for (int i = 0; i < 2; i++)
		{
			double size = 1 - i * 0.2;
			Path2D shield = path("QCC", x - 30 * size, y - 46 * size, x, y - 58 * size, x + 30 * size, y - 46 * size,
				x + 34 * size, y + 4 * size, x + 20 * size, y + 38 * size, x, y + 56 * size,
				x - 20 * size, y + 38 * size, x - 34 * size, y + 4 * size, x - 30 * size, y - 46 * size);
			fill(i == 0 ? STEEL : color, shield);
			draw(dark, 2, shield);
		}
		fill(light, round(x - 4, y - 42, 8, 82, 6));
		g.fill(round(x - 24, y - 14, 48, 8, 6));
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
		double x = wayX(flight);
		double ground = wayY(flight) + 52;
		for (int i = 0; i < 9 && burst == 0; i++)
		{
			double back = Math.max(0, flight - i * 0.05);
			fill(i % 2 == 0 ? new Color(112, 84, 56) : new Color(92, 68, 45), clamp(flight * 5) * (1 - i * 0.09), circle(wayX(back), ground, 24 - i * 1.6, 13 - i));
		}
		for (int i = 0; i < 5 && burst == 0; i++)
		{
			alpha(clamp(flight * 5));
			rock(x + (i - 2) * 10, ground - 12 - 12 * Math.abs(Math.sin(flight * 26 + i * 2)), 4 + 3 * noise(i), flight * 500 + i * 50);
		}
		rubble(16, 140, 10);
		dust(DUST);
	}

	/** A rock that is thrown in a high arc. */
	private void rockThrow()
	{
		if (burst == 0)
		{
			alpha(1);
			rock(wayX(flight), wayY(flight) - Math.sin(flight * Math.PI) * 105, 21, flight * 540 * side);
			return;
		}
		rubble(8, 70, 9);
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
	private void swing(double start, double end, Runnable weapon)
	{
		double turn = Math.pow(clamp(flight * 1.9 - 0.9), 2);
		at(toX - 72 * side, toY + 52, lerp(start, end, turn) + burst * 16, Math.min(flight * 4, 1 - burst));
		weapon.run();
		g = canvas;
	}

	private void shockwave(Color ring)
	{
		for (int i = 0; i < 3 && burst > 0; i++)
		{
			double size = 128 * clamp(burst * 1.4 - i * 0.2);
			draw(ring, 6 - i * 1.5, (1 - burst) * 0.9, circle(toX, toY + 50, size, size * 0.22));
		}
	}
}
