package com.runetamer.ui;

import com.runetamer.model.MonsterInstance;
import java.awt.Color;
import java.awt.Graphics;
import java.util.function.BooleanSupplier;
import javax.swing.JProgressBar;
import javax.swing.Timer;

/**
 * The HP bar of a monster in battle. It runs to its new value, and pulses while the monster is close to being knocked out.
 */
class HealthBar extends JProgressBar
{
	private static final Color HIGH = new Color(70, 185, 85);
	private static final Color MIDDLE = new Color(225, 185, 55);
	private static final Color LOW = new Color(205, 50, 50);
	private static final Color LOW_BRIGHT = new Color(255, 120, 110);
	private static final double LOW_SHARE = 0.25;
	private static final int FRAME_MS = 30;
	private static final int RUN_MS = 550;
	private static final int PULSE_MS = 900;
	/** The bar is finer than HP, so that it runs smoothly. */
	private static final int STEPS = 1000;

	private final BooleanSupplier animated;
	private final Timer timer = new Timer(FRAME_MS, e -> step());
	private MonsterInstance shown;
	private double shownHp;
	private int hp;
	private int maxHp = 1;
	private double hpPerFrame;

	/**
	 * The bar jumps to its new value instead of running there whenever it should not be animated.
	 */
	HealthBar(BooleanSupplier animated)
	{
		super(0, STEPS);
		this.animated = animated;
		setStringPainted(true);
	}

	/**
	 * Runs to the HP of a monster, or jumps there if it is not the one that was shown before.
	 */
	void show(MonsterInstance mon, int newHp, int newMaxHp, double speed)
	{
		if (mon != shown || newMaxHp != maxHp || !isShowing() || !animated.getAsBoolean())
		{
			shownHp = newHp;
		}
		shown = mon;
		hp = newHp;
		maxHp = Math.max(1, newMaxHp);
		hpPerFrame = Math.max(Math.abs(hp - shownHp) * FRAME_MS * speed / RUN_MS, 0.01);
		update();
		if (shownHp != hp || isGlowing())
		{
			timer.start();
		}
	}

	void stop()
	{
		timer.stop();
		shownHp = hp;
		update();
	}

	/**
	 * Whether the bar pulses to warn of low HP.
	 */
	private boolean isGlowing()
	{
		return isLow() && animated.getAsBoolean();
	}

	private boolean isLow()
	{
		return hp > 0 && shownHp <= maxHp * LOW_SHARE;
	}

	private void step()
	{
		shownHp = shownHp < hp ? Math.min(hp, shownHp + hpPerFrame) : Math.max(hp, shownHp - hpPerFrame);
		update();
		if (shownHp == hp && !isGlowing())
		{
			timer.stop();
		}
	}

	private void update()
	{
		double share = shownHp / maxHp;
		setValue((int) Math.ceil(share * STEPS));
		setString((int) Math.ceil(shownHp) + " / " + maxHp + " HP");
		setForeground(share > 0.5 ? HIGH : share > LOW_SHARE ? MIDDLE : isGlowing() ? mix(LOW, LOW_BRIGHT, getPulse()) : LOW);
		repaint();
	}

	/**
	 * Goes from 0 to 1 and back all the time.
	 */
	private static double getPulse()
	{
		return 0.5 - 0.5 * Math.cos(2 * Math.PI * (System.currentTimeMillis() % PULSE_MS) / PULSE_MS);
	}

	private static Color mix(Color a, Color b, double share)
	{
		return new Color(
			(int) (a.getRed() + (b.getRed() - a.getRed()) * share),
			(int) (a.getGreen() + (b.getGreen() - a.getGreen()) * share),
			(int) (a.getBlue() + (b.getBlue() - a.getBlue()) * share));
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		if (isGlowing())
		{
			g.setColor(new Color(255, 70, 60, (int) (60 + 195 * getPulse())));
			g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
			g.drawRect(1, 1, getWidth() - 3, getHeight() - 3);
		}
	}
}
