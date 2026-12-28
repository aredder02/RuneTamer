package com.runetamer;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class RuneTamerPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(RuneTamerPlugin.class, RuneTamerDebugPlugin.class);
		RuneLite.main(args);
	}
}