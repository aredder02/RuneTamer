package com.runetamer.model;

/**
 * An OSRS NPC that trades with the player or heals their party, and where to find it.
 */
public class ServiceNpc
{
	private final String name;
	private final String service;
	private final String location;

	public ServiceNpc(String name, String service, String location)
	{
		this.name = name;
		this.service = service;
		this.location = location;
	}

	public String getName()
	{
		return name;
	}

	public String getService()
	{
		return service;
	}

	public String getLocation()
	{
		return location;
	}
}
