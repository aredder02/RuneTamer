package com.runetamer.ui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * A see-through layer over the battle window that plays the animations of a battle, several at once if needed.
 */
class BattleAnimation extends JComponent
{
	private static final int FRAME_MS = 25;

	interface Painter
	{
		/**
		 * Draws the animation at a time from 0 to 1.
		 */
		void paint(Graphics2D g, double time);
	}

	/**
	 * An animation that is playing, with the tasks to run at certain moments of it.
	 */
	static final class Clip
	{
		private static final class Event
		{
			private final double time;
			private final Runnable task;

			private Event(double time, Runnable task)
			{
				this.time = time;
				this.task = task;
			}
		}

		private final Painter painter;
		private final double durationMs;
		private final List<Event> events = new ArrayList<>();
		private long startedAt;

		Clip(double durationMs, Painter painter)
		{
			this.durationMs = durationMs;
			this.painter = painter;
		}

		/**
		 * Runs a task once the animation has come to the given time, from 0 to 1.
		 */
		Clip at(double time, Runnable task)
		{
			events.add(new Event(time, task));
			events.sort(Comparator.comparingDouble(event -> event.time));
			return this;
		}

		private double getTime()
		{
			return Math.min(1.0, (System.nanoTime() - startedAt) / 1_000_000.0 / durationMs);
		}
	}

	private final Timer timer = new Timer(FRAME_MS, e -> step());
	private final List<Clip> clips = new ArrayList<>();

	void play(Clip clip)
	{
		clip.startedAt = System.nanoTime();
		clips.add(clip);
		setVisible(true);
		timer.start();
	}

	/**
	 * Runs a task after a delay, unless the animations are stopped before that.
	 */
	void later(double delayMs, Runnable task)
	{
		play(new Clip(delayMs, null).at(1.0, task));
	}

	/**
	 * Ends all animations at once. Their remaining tasks do not run anymore.
	 */
	void stop()
	{
		timer.stop();
		clips.clear();
		setVisible(false);
	}

	private void step()
	{
		// Tasks may start or stop animations
		for (Clip clip : new ArrayList<>(clips))
		{
			double time = clip.getTime();
			while (clips.contains(clip) && !clip.events.isEmpty() && clip.events.get(0).time <= time)
			{
				clip.events.remove(0).task.run();
			}
			if (time >= 1.0)
			{
				clips.remove(clip);
			}
		}
		if (clips.isEmpty())
		{
			stop();
		}
		repaint();
	}

	/**
	 * Lets clicks through to the window below.
	 */
	@Override
	public boolean contains(int x, int y)
	{
		return false;
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		for (Clip clip : clips)
		{
			if (clip.painter != null)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				clip.painter.paint(g2, clip.getTime());
				g2.dispose();
			}
		}
	}
}
