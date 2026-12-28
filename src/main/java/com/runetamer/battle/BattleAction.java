package com.runetamer.battle;

import com.runetamer.model.Move;

/**
 * A move that was used in battle, and how it went.
 */
public class BattleAction
{
	private final Move move;
	private final boolean byPlayer;
	private final boolean charging;
	private boolean hit;
	private double effectiveness = 1.0;
	private int hits = 1;

	BattleAction(Move move, boolean byPlayer, boolean charging)
	{
		this.move = move;
		this.byPlayer = byPlayer;
		this.charging = charging;
	}

	public Move getMove()
	{
		return move;
	}

	public boolean isByPlayer()
	{
		return byPlayer;
	}

	/**
	 * Whether the monster only gathered power for the move.
	 */
	public boolean isCharging()
	{
		return charging;
	}

	/**
	 * Whether the move dealt damage.
	 */
	public boolean isHit()
	{
		return hit;
	}

	/**
	 * The damage multiplier from the types of the move and its target.
	 */
	public double getEffectiveness()
	{
		return effectiveness;
	}

	/**
	 * How many times the move struck its target.
	 */
	public int getHits()
	{
		return hits;
	}

	void setHit(double effectiveness, int hits)
	{
		this.hit = true;
		this.effectiveness = effectiveness;
		this.hits = hits;
	}
}
