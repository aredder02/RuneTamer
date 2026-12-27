package com.runetamer.battle;

import com.runetamer.model.Move;

/**
 * A move that was used in battle, and how it went.
 */
public class BattleAction
{
	private final Move move;
	private final boolean byPlayer;
	private boolean hit;
	private double effectiveness = 1.0;

	BattleAction(Move move, boolean byPlayer)
	{
		this.move = move;
		this.byPlayer = byPlayer;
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

	void setHit(double effectiveness)
	{
		this.hit = true;
		this.effectiveness = effectiveness;
	}
}
