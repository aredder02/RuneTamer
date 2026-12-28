package com.runetamer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum StatType
{
	HP("HP", "HP"),
	ATK("Attack", "Atk"),
	DEF("Defence", "Def"),
	MAG_ATK("Magic Atk", "M.Atk"),
	MAG_DEF("Magic Def", "M.Def"),
	SPEED("Speed", "Spd");

	@Getter
	private final String displayName;
	@Getter
	private final String shortName;
}
