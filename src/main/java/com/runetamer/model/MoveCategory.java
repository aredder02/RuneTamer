package com.runetamer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum MoveCategory
{
	PHYSICAL("Physical"),
	MAGIC("Magic"),
	STATUS("Status");

	@Getter
	private final String displayName;
}
