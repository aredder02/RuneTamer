package com.runetamer.model;

public class MoveSlot
{
	private String moveId;
	private int currentPp;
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

	public String getMoveId()
	{
		return moveId;
	}

	public void setMoveId(String moveId)
	{
		this.moveId = moveId;
	}

	public int getCurrentPp()
	{
		return currentPp;
	}

	public void setCurrentPp(int currentPp)
	{
		this.currentPp = Math.max(0, Math.min(maxPp, currentPp));
	}

	public int getMaxPp()
	{
		return maxPp;
	}

	public void setMaxPp(int maxPp)
	{
		this.maxPp = maxPp;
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
