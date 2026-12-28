package com.runetamer.data;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Reads the data files of the plugin.
 */
public final class TsvResource
{
	private TsvResource()
	{
	}

	/**
	 * All rows of a tab separated file next to this class, without empty lines and comments (#).
	 */
	public static List<String[]> read(String fileName)
	{
		List<String[]> rows = new ArrayList<>();
		for (String line : readLines(fileName))
		{
			if (!line.isEmpty())
			{
				rows.add(line.split("\t", -1));
			}
		}
		return rows;
	}

	/**
	 * The parts of a cell that lists several things.
	 */
	static List<String> list(String cell)
	{
		return cell.isEmpty() ? Collections.emptyList() : Arrays.asList(cell.split(","));
	}

	/**
	 * All lines of a file next to this class, without comments (#).
	 */
	public static List<String> readLines(String fileName)
	{
		try (InputStream in = TsvResource.class.getResourceAsStream(fileName);
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
		{
			return reader.lines().filter(line -> !line.startsWith("#")).collect(Collectors.toList());
		}
		catch (IOException e)
		{
			throw new UncheckedIOException(e);
		}
	}
}
