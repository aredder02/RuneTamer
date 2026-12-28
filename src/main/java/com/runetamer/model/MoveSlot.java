package com.runetamer.model;

import lombok.Getter;
import lombok.Setter;

public class MoveSlot
{
	@Getter
	@Setter
	private String moveId;
	@Getter
	private int currentPp;
	@Getter
	@Setter
	private int maxPp;

	public MoveSlot()
	{
	}

	public MoveSlot(String moveId, int maxPp)
	{
		this.moveId = moveId;
		this.maxPp = maxPp;
		this.currentPp = maxPp;
	}

	public void setCurrentPp(int currentPp)
	{
		this.currentPp = Math.max(0, Math.min(maxPp, currentPp));
	}

	public void restore()
	{
		this.currentPp = this.maxPp;
	}

	public void drain(int amount)
	{
		this.currentPp = Math.max(0, this.currentPp - amount);
	}
}
