package com.runetamer.data;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the tab separated data files of the plugin.
 */
final class TsvResource
{
	private TsvResource()
	{
	}

	/**
	 * All rows of a file next to this class, without empty lines and comments (#).
	 */
	static List<String[]> read(String fileName)
	{
		List<String[]> rows = new ArrayList<>();
		try (InputStream in = TsvResource.class.getResourceAsStream(fileName);
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
		{
			String line;
			while ((line = reader.readLine()) != null)
			{
				if (!line.isEmpty() && line.charAt(0) != '#')
				{
					rows.add(line.split("\t", -1));
				}
			}
		}
		catch (IOException e)
		{
			throw new UncheckedIOException(e);
		}
		return rows;
	}
}
