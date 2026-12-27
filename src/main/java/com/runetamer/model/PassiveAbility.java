package com.runetamer.model;

public enum PassiveAbility
{
	PROTECT_MELEE("Protect from Melee", "Reduces incoming Physical move damage by 25%."),
	PROTECT_MAGIC("Protect from Magic", "Reduces incoming Magic move damage by 25%."),
	SMITE("Smite", "Every attack drains 1 PP from the opponent's last-used move."),
	DRAGONHIDE("Dragonhide / Thick Fat", "Halves incoming Fire and Water damage."),
	VENOMOUS("Venomous", "20% chance on contact moves to inflict Poison (1/8 Max HP/turn)."),
	VENGEANCE("Vengeance", "Reflects 25% of damage taken back at the attacker once per battle."),

	// Common abilities
	BRUTE_FORCE("Brute Force", "Physical moves deal 15% more damage."),
	ARCANE_FOCUS("Arcane Focus", "Magic moves deal 15% more damage."),
	ELEMENTAL_SURGE("Elemental Surge", "Moves of its own type deal 30% more damage below a third of its HP."),
	FLEET_FOOTED("Fleet-footed", "Raises Speed by 20%."),
	INTIMIDATING("Intimidating", "Lowers the foe's Attack by 1 stage when it enters the battle."),
	IRON_WILL("Iron Will", "Can't be poisoned, burned, stunned, frozen or put to sleep."),
	STEADFAST("Steadfast", "Foes can't lower its stats."),
	KEEN_EYE("Keen Eye", "Doubles its critical hit chance to 1/8."),
	SPIKED_HIDE("Spiked Hide", "Attackers that touch it take 15% of the damage they deal."),
	REGENERATION("Regeneration", "Restores 1/16 of its HP every turn."),
	BURNING_BODY("Burning Body", "Attackers that touch it have a 25% chance to be burned."),
	CHILLING_TOUCH("Chilling Touch", "Attackers that touch it have a 10% chance to freeze."),
	EVASIVE("Evasive", "Dodges 10% of all moves."),

	// Abilities of a family of monsters
	DRAGON_SCALES("Dragon Scales", "Halves Fire damage and takes 10% less from everything else."),
	DEMONIC_FURY("Demonic Fury", "Super effective hits raise its Attack and Magic Atk by 1 stage."),
	UNDYING("Undying", "The first blow that would defeat it leaves it at 10% HP, once per battle."),
	GIANT_STRENGTH("Giant Strength", "Physical moves deal 20% more damage."),
	OBSIDIAN_SKIN("Obsidian Skin", "Takes 20% less Physical damage and can't be burned."),
	CHITIN_SHELL("Chitin Shell", "Can't be hit critically and takes 10% less Physical damage."),
	BLOODTHIRST("Bloodthirst", "Heals for 20% of the damage it deals."),
	CRYSTAL_BODY("Crystal Body", "Takes 15% less damage."),
	STICKY_WEB("Sticky Web", "Its hits have a 30% chance to lower the foe's Speed by 1 stage."),
	PETRIFYING_GAZE("Petrifying Gaze", "Lowers the foe's Speed by 1 stage when it enters the battle."),
	TERRIBLE_WAIL("Terrible Wail", "Lowers the foe's Magic Def by 1 stage when it enters the battle."),
	VILE_STENCH("Vile Stench", "Attackers that touch it have a 30% chance to be poisoned."),
	DISCIPLINE("Discipline", "Raises its own Defence by 1 stage when it enters the battle."),
	PACK_HUNTER("Pack Hunter", "Deals 20% more damage to foes below half HP."),

	// Abilities of bosses
	OVERWHELMING_PRESENCE("Overwhelming Presence", "Lowers the foe's Attack and Magic Atk by 1 stage when it enters the battle."),
	GODS_CHAMPION("God's Champion", "Deals 10% more damage, and foes can't lower its stats."),
	ANCIENT_POWER("Ancient Power", "Deals more damage the lower its HP is, up to 30%."),
	BARROWS_CURSE("Barrows Curse", "Its hits have a 25% chance to lower a random stat of the foe by 1 stage."),
	LUNAR_BLESSING("Lunar Blessing", "Restores 1/12 of its HP every turn."),
	WAKING_NIGHTMARE("Waking Nightmare", "Its hits have a 15% chance to put the foe to sleep."),

	// Abilities of raid bosses
	XERICS_CRYSTAL("Xeric's Crystal", "Takes 25% less damage while above half HP."),
	BLOOD_THEATRE("Blood Theatre", "Heals for 15% of the damage it deals and takes 10% less."),
	INVOCATION("Invocation", "Has a 30% chance every turn to raise its best attacking stat by 1 stage."),
	FRACTURED_POWER("Fractured Power", "Takes 25% less damage from super effective hits.");

	private final String displayName;
	private final String description;

	PassiveAbility(String displayName, String description)
	{
		this.displayName = displayName;
		this.description = description;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getDescription()
	{
		return description;
	}
}
