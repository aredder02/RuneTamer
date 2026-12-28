package com.runetamer.battle;

import com.runetamer.model.BallTier;
import lombok.Value;

/**
 * A ball that was thrown at a monster, and how it went.
 */
@Value
public class BallThrow
{
	/** How often a ball shakes before it holds a monster. */
	public static final int MAX_SHAKES = 3;

	BallTier ball;
	/** How often the ball shook before it was decided. */
	int shakes;
	boolean caught;
}
