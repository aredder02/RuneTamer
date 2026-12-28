package com.runetamer.ui;

import com.runetamer.model.MonsterInstance;
import java.awt.Color;
import java.util.function.BooleanSupplier;
import javax.swing.JProgressBar;
import javax.swing.Timer;

/**
 * The XP bar of a monster in battle. It fills up to its new value, once for every level that was gained, and flashes at each.
 */
class ExperienceBar extends JProgressBar
{
	private static final Color BLUE = new Color(75, 155, 235);
	private static final Color FLASH = new Color(255, 215, 95);
	private static final int FRAME_MS = 30;
	private static final int RUN_MS = 1000;
	private static final int FLASH_MS = 420;
	private static final int STEPS = 1000;

	private final Timer timer = new Timer(FRAME_MS, e -> step());
	private final Runnable onLevelUp;
	private final BooleanSupplier animated;
	private MonsterInstance shown;
	private int shownLevel;
	private double shownXp;
	private double xpPerFrame;
	private long flashEnd;

	/**
	 * Runs the given task whenever the bar comes to a new level. The bar jumps to its new value instead of running
	 * there whenever it should not be animated.
	 */
	ExperienceBar(Runnable onLevelUp, BooleanSupplier animated)
	{
		super(0, STEPS);
		this.onLevelUp = onLevelUp;
		this.animated = animated;
		setStringPainted(true);
		setForeground(BLUE);
	}

	/**
	 * Runs to the XP of a monster, or jumps there if it is not the one that was shown before.
	 */
	void show(MonsterInstance mon, double speed)
	{
		if (mon != shown || !isShowing())
		{
			shown = mon;
			jump();
		}
		else if (!animated.getAsBoolean())
		{
			boolean levelUp = shownLevel < mon.getLevel();
			jump();
			if (levelUp)
			{
				onLevelUp.run();
			}
		}
		xpPerFrame = Math.max((mon.getXp() - shownXp) * FRAME_MS * speed / RUN_MS, 0.01);
		update();
		if (shownXp < mon.getXp())
		{
			timer.start();
		}
	}

	void stop()
	{
		timer.stop();
		flashEnd = 0;
		if (shown != null)
		{
			jump();
			update();
		}
	}

	private void jump()
	{
		shownXp = shown.getXp();
		shownLevel = shown.getLevel();
	}

	private void step()
	{
		shownXp = Math.min(shown.getXp(), shownXp + xpPerFrame);
		if (shownLevel < shown.getLevel() && shownXp >= MonsterInstance.xpForLevel(shownLevel + 1))
		{
			while (shownLevel < shown.getLevel() && shownXp >= MonsterInstance.xpForLevel(shownLevel + 1))
			{
				shownLevel++;
			}
			flashEnd = System.currentTimeMillis() + FLASH_MS;
			onLevelUp.run();
		}
		update();
		if (shownXp >= shown.getXp() && System.currentTimeMillis() > flashEnd)
		{
			timer.stop();
		}
	}

	private void update()
	{
		boolean maxLevel = shownLevel >= MonsterInstance.MAX_LEVEL;
		int needed = maxLevel ? 1 : MonsterInstance.xpForLevel(shownLevel + 1) - MonsterInstance.xpForLevel(shownLevel);
		int into = maxLevel ? 1 : (int) Math.max(0, shownXp - MonsterInstance.xpForLevel(shownLevel));
		setValue((int) (Math.min(1.0, (double) into / needed) * STEPS));
		boolean flashing = System.currentTimeMillis() < flashEnd;
		setString(flashing ? "LEVEL UP!  Lv. " + shownLevel : maxLevel ? "MAX LEVEL" : "XP " + into + " / " + needed);
		setForeground(flashing ? FLASH : BLUE);
	}
}
