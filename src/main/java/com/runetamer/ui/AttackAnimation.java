package com.runetamer.ui;

import com.runetamer.model.Move;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * A see-through layer over the battle window that plays the animation of a move.
 */
class AttackAnimation extends JComponent
{
	private static final int FRAME_MS = 25;

	private final Timer timer = new Timer(FRAME_MS, e -> step());
	private Move move;
	private Point from;
	private Point to;
	private Runnable onImpact;
	private double durationMs;
	private long startedAt;

	/**
	 * Plays the animation and runs the given task at the moment the move reaches its target.
	 */
	void play(Move move, Point from, Point to, double durationMs, Runnable onImpact)
	{
		stop();
		this.move = move;
		this.from = from;
		this.to = to;
		this.durationMs = durationMs;
		this.onImpact = onImpact;
		startedAt = System.nanoTime();
		setVisible(true);
		timer.start();
	}

	/**
	 * Ends the animation at once. Its task does not run anymore.
	 */
	void stop()
	{
		timer.stop();
		onImpact = null;
		move = null;
		setVisible(false);
	}

	private double getTime()
	{
		return (System.nanoTime() - startedAt) / 1_000_000.0 / durationMs;
	}

	private void step()
	{
		if (getTime() >= AttackPainter.IMPACT && onImpact != null)
		{
			Runnable task = onImpact;
			onImpact = null;
			task.run();
		}
		if (move != null && getTime() >= 1.0)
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
		if (move == null)
		{
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		AttackPainter.paint(g2, move, from, to, Math.min(1.0, getTime()));
		g2.dispose();
	}
}
