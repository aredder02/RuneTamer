package com.runetamer.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * An OSRS NPC that trades with the player or heals their party, and where to find it.
 */
@RequiredArgsConstructor
public class ServiceNpc
{
	@Getter
	private final String name;
	@Getter
	private final String service;
	@Getter
	private final String location;
}
