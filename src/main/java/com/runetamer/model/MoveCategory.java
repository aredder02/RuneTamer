package com.runetamer.model;

public enum MoveCategory
{
	PHYSICAL("Physical"),
	MAGIC("Magic"),
	STATUS("Status");

	private final String displayName;

	MoveCategory(String displayName)
	{
		this.displayName = displayName;
	}

	public String getDisplayName()
	{
		return displayName;
	}
}
