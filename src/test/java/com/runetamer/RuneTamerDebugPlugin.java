package com.runetamer;

import com.runetamer.battle.MonsterFactory;
import com.runetamer.data.SpeciesRegistry;
import com.runetamer.model.BallTier;
import com.runetamer.model.GameSound;
import com.runetamer.model.MonsterSpecies;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.events.CommandExecuted;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;

/**
 * The ::rt commands for testing RuneTamer. This plugin is only there in the development client and is not part of the release.
 */
@PluginDescriptor(
	name = "RuneTamer Debug",
	description = "Chat commands for testing RuneTamer. Type ::rt help to list them. They change your real RuneTamer save."
)
public class RuneTamerDebugPlugin extends Plugin
{
	private static final String COMMAND = "rt";

	@Inject
	private PluginManager pluginManager;

	@Inject
	private ClientThread clientThread;

	private RuneTamerPlugin runeTamer;

	@Subscribe
	public void onCommandExecuted(CommandExecuted event)
	{
		if (!COMMAND.equalsIgnoreCase(event.getCommand()))
		{
			return;
		}
		runeTamer = findRuneTamer();
		if (runeTamer == null)
		{
			return;
		}
		String[] words = event.getArguments();
		String first = words.length == 0 ? "" : words[0].toLowerCase(Locale.ROOT);
		if ("kill".equals(first) || "alert".equals(first) || "sound".equals(first))
		{
			String rest = String.join(" ", Arrays.copyOfRange(words, 1, words.length));
			runeTamer.sendMessage("kill".equals(first) ? simulateKill(rest) : "alert".equals(first) ? simulateAlert(rest) : testSound(rest));
			return;
		}
		SwingUtilities.invokeLater(() ->
		{
			if (runeTamer.panel == null)
			{
				return;
			}
			List<String> answers = new DebugCommands(runeTamer.gameState, runeTamer::openBattle, runeTamer.panel::showEvolution).run(words);
			clientThread.invoke(() -> answers.forEach(runeTamer::sendMessage));
		});
	}

	/** RuneTamer shares nothing with other plugins, so it cannot be a PluginDependency and is looked up instead. */
	private RuneTamerPlugin findRuneTamer()
	{
		return pluginManager.getPlugins().stream()
			.filter(plugin -> plugin instanceof RuneTamerPlugin && pluginManager.isPluginActive(plugin))
			.map(plugin -> (RuneTamerPlugin) plugin)
			.findFirst().orElse(null);
	}

	private String simulateKill(String nameAndLevel)
	{
		if (!runeTamer.isStarterChosen())
		{
			return "No kill was simulated.";
		}
		String name = nameAndLevel.replaceAll("\\s+\\d{1,4}$", "");
		MonsterSpecies species = DebugCommands.findSpecies(name);
		if (species == null)
		{
			return "There is no monster called " + name + ".";
		}
		int combatLevel = name.length() == nameAndLevel.length()
			? SpeciesRegistry.getCombatLevel(species.getId())
			: Integer.parseInt(nameAndLevel.substring(name.length()).trim());
		runeTamer.raidBossKillTicks.remove(species.getId());
		runeTamer.creditKill(species, combatLevel);
		return "Simulated a kill of " + species.getName() + " (level " + combatLevel + ").";
	}

	private String testSound(String id)
	{
		if (!id.matches("\\d{1,5}"))
		{
			return "Add the number of a sound, such as ::rt sound 2655.";
		}
		GameSound sound = GameSound.forDeath(Integer.parseInt(id));
		if (sound.isBlacklisted())
		{
			return "Sound " + id + " is on the blacklist and never plays.";
		}
		runeTamer.playSound(sound);
		return "Played sound " + id + ".";
	}

	private String simulateAlert(String kind)
	{
		MonsterSpecies example = SpeciesRegistry.get("king_black_dragon");
		switch (kind.toLowerCase(Locale.ROOT))
		{
			case "token":
				runeTamer.announceBossToken(example);
				break;
			case "elite":
				runeTamer.announceElite(MonsterFactory.create(example.getId(), 50, false, true), true);
				break;
			case "radiant":
				runeTamer.announceRadiant(MonsterFactory.create(example.getId(), 50, true, false));
				break;
			case "roamer":
				runeTamer.announceRoamer(example);
				break;
			case "storage":
				runeTamer.announceStored(MonsterFactory.create(example.getId(), 50, false, false));
				break;
			case "gilded":
				runeTamer.announceRareOrb(BallTier.GILDED, "your master clue");
				break;
			case "thirdage":
				runeTamer.announceRareOrb(BallTier.THIRD_AGE, example.getName());
				break;
			default:
				return "Choose token, elite, radiant, roamer, storage, gilded or thirdage.";
		}
		return "This was only a test.";
	}
}
