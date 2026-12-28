package com.runetamer.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MonsterInstance
{
	public static final int MAX_LEVEL = 100;
	private static final int OUT_OF_BATTLE_DAMAGE_DIVISOR = 20;
	public static final int MAX_EV = 100;
	public static final int MAX_IV = 31;
	/** The highest IV of monsters from before MAX_IV was raised. */
	private static final int OLD_MAX_IV = 15;

	private String uid;
	private String speciesId;
	private String nickname;
	private int level;
	private int xp;
	private boolean shiny;
	private boolean elite;
	/** How much higher all stats are than those of others like it, in percent. */
	private int statBonus;
	private Nature nature;
	private PassiveAbility ability;
	private int[] ivs = new int[6]; // 0-31
	/** The maximum the IVs were rolled with, or 0 in saves that do not have it yet. */
	private int ivScale;
	private int[] evs = new int[6]; // 0-100
	private int currentHp;
	private StatusCondition status = StatusCondition.NONE;
	/** How long the monster has had its status condition outside of battle. */
	private int statusMinutes;
	private List<MoveSlot> moves = new ArrayList<>();
	private String heldItemId;
	private boolean evolutionStopped;
	private transient boolean vengeanceUsed;
	private transient String lastMoveUsedId;

	public MonsterInstance()
	{
	}

	public MonsterInstance(
		String speciesId,
		int level,
		boolean shiny,
		boolean elite,
		Nature nature,
		PassiveAbility ability,
		int[] ivs,
		List<MoveSlot> moves)
	{
		this.uid = UUID.randomUUID().toString();
		this.ivScale = MAX_IV;
		this.speciesId = speciesId;
		this.level = Math.max(1, Math.min(MAX_LEVEL, level));
		this.xp = xpForLevel(this.level);
		this.shiny = shiny;
		this.elite = elite;
		this.nature = nature == null ? Nature.BALANCED : nature;
		this.ability = ability == null ? PassiveAbility.PROTECT_MELEE : ability;
		if (ivs != null && ivs.length == 6)
		{
			for (int i = 0; i < 6; i++)
			{
				this.ivs[i] = Math.max(0, Math.min(MAX_IV, ivs[i]));
			}
		}
		this.moves = moves == null ? new ArrayList<>() : new ArrayList<>(moves);
		setStatus(StatusCondition.NONE);
	}

	/**
	 * Raises the IVs of a monster from an older save to the current maximum.
	 */
	void convertOldIvs()
	{
		if (ivScale == 0)
		{
			for (int i = 0; i < ivs.length; i++)
			{
				ivs[i] = Math.round((float) Math.min(OLD_MAX_IV, ivs[i]) * MAX_IV / OLD_MAX_IV);
			}
			ivScale = MAX_IV;
		}
	}

	/**
	 * Exact HP Formula from RuneTamer GDD:
	 * HP = floor(((2 * Base + IV + EV) * Level) / 100) + Level + 10
	 */
	public int getMaxHp(MonsterSpecies species)
	{
		int base = species.getBaseHp();
		int iv = ivs[StatType.HP.ordinal()];
		int ev = evs[StatType.HP.ordinal()];
		int eliteBonus = elite ? 10 : 0;
		return withBonus(Math.floor(((2.0 * (base + eliteBonus) + iv + ev) * level) / 100.0) + level + 10);
	}

	/**
	 * Exact Other Stat Formula from RuneTamer GDD:
	 * Stat = floor((floor(((2 * Base + IV + EV) * Level) / 100) + 5) * NatureModifier)
	 */
	public int getStat(MonsterSpecies species, StatType stat)
	{
		if (stat == StatType.HP)
		{
			return getMaxHp(species);
		}
		int base = species.getBaseStat(stat);
		int iv = ivs[stat.ordinal()];
		int ev = evs[stat.ordinal()];
		int eliteBonus = elite ? 10 : 0;
		double inner = Math.floor(((2.0 * (base + eliteBonus) + iv + ev) * level) / 100.0) + 5.0;
		double mod = nature == null ? 1.0 : nature.getModifier(stat);
		return Math.max(1, withBonus(Math.floor(inner * mod)));
	}

	private int withBonus(double stat)
	{
		return (int) Math.floor(stat * (100 + statBonus) / 100.0);
	}

	public void setStatBonus(int statBonus)
	{
		this.statBonus = statBonus;
	}

	public void addEv(StatType stat, int amount)
	{
		int idx = stat.ordinal();
		evs[idx] = Math.max(0, Math.min(MAX_EV, evs[idx] + amount));
	}

	/**
	 * Whether the monster lacks HP or PP or has a status condition.
	 */
	public boolean needsHealing(MonsterSpecies species)
	{
		return currentHp < getMaxHp(species) || status != StatusCondition.NONE || lacksPp();
	}

	public boolean lacksPp()
	{
		return moves != null && moves.stream().anyMatch(slot -> slot.getCurrentPp() < slot.getMaxPp());
	}

	public void healFull(MonsterSpecies species)
	{
		this.currentHp = getMaxHp(species);
		setStatus(StatusCondition.NONE);
		this.vengeanceUsed = false;
		if (moves != null)
		{
			for (MoveSlot slot : moves)
			{
				slot.restore();
			}
		}
	}

	public boolean isFainted()
	{
		return currentHp <= 0;
	}

	public String getDisplayName(MonsterSpecies species)
	{
		String base = (nickname != null && !nickname.isEmpty()) ? nickname : species.getName();
		StringBuilder sb = new StringBuilder();
		if (shiny)
		{
			sb.append("★ ");
		}
		if (elite)
		{
			sb.append("[Elite] ");
		}
		sb.append(base);
		return sb.toString();
	}

	public static int xpForLevel(int level)
	{
		return level * level * level;
	}

	public int getXpToNextLevel()
	{
		if (level >= MAX_LEVEL)
		{
			return 0;
		}
		return Math.max(0, xpForLevel(level + 1) - xp);
	}

	public int getXpIntoCurrentLevel()
	{
		if (level >= MAX_LEVEL)
		{
			return 1;
		}
		return Math.max(0, xp - xpForLevel(level));
	}

	public int getXpNeededForCurrentLevel()
	{
		if (level >= MAX_LEVEL)
		{
			return 1;
		}
		return Math.max(1, xpForLevel(level + 1) - xpForLevel(level));
	}

	public int getXpProgressPercent()
	{
		if (level >= MAX_LEVEL)
		{
			return 100;
		}
		return Math.max(0, Math.min(100, (int) Math.round((getXpIntoCurrentLevel() * 100.0) / getXpNeededForCurrentLevel())));
	}

	public String getUid()
	{
		return uid;
	}

	public String getSpeciesId()
	{
		return speciesId;
	}

	public void setSpeciesId(String speciesId)
	{
		this.speciesId = speciesId;
	}

	public String getNickname()
	{
		return nickname;
	}

	public void setNickname(String nickname)
	{
		this.nickname = nickname;
	}

	public int getLevel()
	{
		return level;
	}

	public void setLevel(int level)
	{
		this.level = Math.max(1, Math.min(MAX_LEVEL, level));
	}

	public int getXp()
	{
		return xp;
	}

	public void setXp(int xp)
	{
		this.xp = Math.max(0, xp);
	}

	/**
	 * Whether the player chose that this monster should not evolve by levelling up.
	 */
	public boolean isEvolutionStopped()
	{
		return evolutionStopped;
	}

	public void setEvolutionStopped(boolean evolutionStopped)
	{
		this.evolutionStopped = evolutionStopped;
	}

	public boolean isShiny()
	{
		return shiny;
	}

	public void setShiny(boolean shiny)
	{
		this.shiny = shiny;
	}

	public boolean isElite()
	{
		return elite;
	}

	public void setElite(boolean elite)
	{
		this.elite = elite;
	}

	public Nature getNature()
	{
		return nature;
	}

	public void setNature(Nature nature)
	{
		this.nature = nature;
	}

	public PassiveAbility getAbility()
	{
		return ability == null ? PassiveAbility.PROTECT_MELEE : ability;
	}

	public void setAbility(PassiveAbility ability)
	{
		this.ability = ability;
	}

	public int[] getIvs()
	{
		return ivs;
	}

	public int[] getEvs()
	{
		return evs;
	}

	public int getCurrentHp()
	{
		return currentHp;
	}

	public void setCurrentHp(int currentHp)
	{
		this.currentHp = Math.max(0, currentHp);
	}

	public StatusCondition getStatus()
	{
		return status == null ? StatusCondition.NONE : status;
	}

	public void setStatus(StatusCondition status)
	{
		this.status = status == null ? StatusCondition.NONE : status;
		this.statusMinutes = 0;
	}

	/**
	 * Lets a minute outside of battle pass. Poison and burns hurt, but never knock the monster out, and all conditions
	 * except poison wear off. Returns the condition that wore off, or NONE.
	 */
	public StatusCondition passMinute(MonsterSpecies species)
	{
		StatusCondition current = getStatus();
		if (current == StatusCondition.NONE || isFainted())
		{
			return StatusCondition.NONE;
		}
		if (current.isDamaging())
		{
			currentHp = Math.max(1, currentHp - Math.max(1, getMaxHp(species) / OUT_OF_BATTLE_DAMAGE_DIVISOR));
		}
		statusMinutes++;
		if (current.getMinutes() == 0 || statusMinutes < current.getMinutes())
		{
			return StatusCondition.NONE;
		}
		setStatus(StatusCondition.NONE);
		return current;
	}

	public List<MoveSlot> getMoves()
	{
		return moves;
	}

	public void setMoves(List<MoveSlot> moves)
	{
		this.moves = moves;
	}

	public String getHeldItemId()
	{
		return heldItemId;
	}

	public void setHeldItemId(String heldItemId)
	{
		this.heldItemId = heldItemId;
	}

	public boolean isVengeanceUsed()
	{
		return vengeanceUsed;
	}

	public void setVengeanceUsed(boolean vengeanceUsed)
	{
		this.vengeanceUsed = vengeanceUsed;
	}

	public String getLastMoveUsedId()
	{
		return lastMoveUsedId;
	}

	public void setLastMoveUsedId(String lastMoveUsedId)
	{
		this.lastMoveUsedId = lastMoveUsedId;
	}
}
