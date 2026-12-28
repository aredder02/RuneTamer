package com.runetamer.model;

import net.runelite.api.gameval.SoundEffectID;

/**
 * An animation that fits certain moves better than the one of their type, with the sound that it starts with and the one of its hit.
 */
public enum MoveEffect
{
	PUNCH(Group.WEAPON, SoundEffectID.UNARMED_KICK, SoundEffectID.GODWARS_BANDOS_AVATAR_PUNCH),
	BITE(Group.WEAPON, SoundEffectID.WOLF_ATTACK, SoundEffectID.BITE),
	THRUST(Group.WEAPON, SoundEffectID.BONESPEAR_LUNGE, SoundEffectID.BONESPEAR_STAB),
	VOLLEY(Group.WEAPON, SoundEffectID.ARROW_LAUNCH, SoundEffectID.DARKBOW_IMPACT),
	HAMMER(Group.WEAPON, SoundEffectID.WARHAMMER_CRUSH, SoundEffectID.GODWARS_GODSWORD_CRUSH),
	GREATSWORD(Group.WEAPON, SoundEffectID.GODWARS_GODSWORD_SLASH, SoundEffectID.GODWARS_AVATAR_SWIPE),
	AXE(Group.WEAPON, SoundEffectID.THROWINGAXE, SoundEffectID.CLEAVE),
	LASH(Group.WEAPON, SoundEffectID.WHIP, SoundEffectID.HACKSWORD_SLASH),
	STOMP(Group.WEAPON, SoundEffectID.GIANT_ATTACK, SoundEffectID.GIANT_BASILISK_STOMP),
	CHARGE(Group.WEAPON, SoundEffectID.RAMPAGE, SoundEffectID.GODWARS_AVATAR_CLANG_AND_BANG),
	DIVE(Group.WEAPON, SoundEffectID.HUNTING_FALCON_SWOOP, SoundEffectID.GIANT_ROC_PECK_ATTACK),
	BATS(Group.WEAPON, SoundEffectID.CAVE_BATS, SoundEffectID.BAT_ATTACK),
	SWARM(Group.WEAPON, SoundEffectID.ROOTS_WASP_ATTACK, SoundEffectID.SMALL_SPIDER_ATTACK),
	TENTACLES(Group.WEAPON, SoundEffectID.POH_TENTACLE_APPEAR, SoundEffectID.POH_TENTACLE_HIT),
	SHIELD_BASH(Group.WEAPON, SoundEffectID.BLADE_SWING, SoundEffectID.GODWARS_AVATAR_CLANG),
	BURROW(Group.WEAPON, SoundEffectID.GODWARS_MOVE_BOULDER, SoundEffectID.EARTH_ELEMENTAL_ATTACK),
	ROCK_THROW(Group.WEAPON, SoundEffectID.TROLL_THROW_ROCK, SoundEffectID.ROCK_IMPACT),
	ROCKFALL(Group.WEAPON, SoundEffectID.BEAR_UNDEAD_ROCK_FALL, SoundEffectID.ROCK_IMPACT),

	MISSILES(Group.SPELL, SoundEffectID.GODWARS_ARMADYL_MAGIC_CAST, SoundEffectID.GODWARS_ARMADYL_MAGIC_IMPACT),
	BEAM(Group.SPELL, SoundEffectID.WHITE_LIGHT_BEAM_START, SoundEffectID.MAGIC_DART_HIT),
	ICE(Group.SPELL, SoundEffectID.ICE_CAST, SoundEffectID.ICE_BARRAGE_IMPACT),
	CLOUD(Group.SPELL, SoundEffectID.SMOKE_CAST2, SoundEffectID.SMOKE_BARRAGE_IMPACT),
	FIRE_BREATH(Group.SPELL, SoundEffectID.DRAGONBREATH, SoundEffectID.FIREWAVE_HIT),
	ICE_BREATH(Group.SPELL, SoundEffectID.KINGICEBREATH, SoundEffectID.ICE_BURST_IMPACT),
	TOXIC_BREATH(Group.SPELL, SoundEffectID.TOXICBREATH, SoundEffectID.SMOKE_BURST_IMPACT),
	ERUPTION(Group.SPELL, SoundEffectID.LAVA_LAUNCH, SoundEffectID.LAVA_HIT),
	METEOR(Group.SPELL, SoundEffectID.STAR_METEOR_FALLING, SoundEffectID.STAR_METEOR_LANDING),
	RIFT(Group.SPELL, SoundEffectID.NOA_RIFT_OPEN_1, SoundEffectID.TELEPORTBLOCK_IMPACT),
	GHOSTS(Group.SPELL, SoundEffectID.GHOST_ATTACK, SoundEffectID.GHOSTLY_GRASP_HIT),
	SKY_BOLT(Group.SPELL, SoundEffectID.GODWARS_LIGHTENING, SoundEffectID.LIGHTNING),
	WAVE(Group.SPELL, SoundEffectID.WATERSURGE_CAST_AND_FIRE, SoundEffectID.WATERSURGE_HIT),
	GAZE(Group.SPELL, SoundEffectID.GIANT_BASILISK_ATTACK_1, SoundEffectID.STUN_IMPACT),
	ROOTS(Group.SPELL, SoundEffectID.SNARE_CAST_AND_FIRE, SoundEffectID.SNARE_IMPACT),
	WEB(Group.SPELL, SoundEffectID.TOB_VERZIK_SPIDER_WEBSPIN_ATTACK, SoundEffectID.BIG_SPIDER_ATTACK),
	CRYSTALS(Group.SPELL, SoundEffectID.CRYSTAL_SWORD_1, SoundEffectID.GLASS_BREAK),
	ACID(Group.SPELL, SoundEffectID.SNAIL_SPIT, SoundEffectID.EXPLODING_VIAL),
	SCREAM(Group.SPELL, SoundEffectID.BANSHEE_ATTACK, SoundEffectID.CONFUSE_HIT),
	PAGES(Group.SPELL, SoundEffectID.PAPER_TURN, SoundEffectID.EXPLOSION),
	SPECTRAL_CLAWS(Group.SPELL, SoundEffectID.CLAWS_OF_GUTHIX, SoundEffectID.DRAGONCLAWS_NORMAL),
	FIRE_PILLAR(Group.SPELL, SoundEffectID.FLAMES_OF_ZAMORAK, SoundEffectID.FIREBLAST_HIT),
	BELL(Group.SPELL, SoundEffectID.GRAIL_BELL, SoundEffectID.SHADOW_BURST_IMPACT),

	HEAL(Group.AURA, SoundEffectID.LUNAR_HEAL),
	CLEANSE(Group.AURA, SoundEffectID.LUNAR_HUMIDIFY),
	ARMOUR(Group.AURA, SoundEffectID.ROCK_SKIN),
	PRAYER(Group.AURA, SoundEffectID.PROTECT_FROM_MELEE),
	ROAR(Group.AURA, SoundEffectID.HUMAN_ROAR),
	SLEEP(Group.AURA, SoundEffectID.LUNAR_SLEEP),
	CURSE(Group.AURA, SoundEffectID.CURSE_CAST_AND_FIRE),
	FOCUS(Group.AURA, SoundEffectID.SHARP_EYE),
	EMPOWER(Group.AURA, SoundEffectID.LUNAR_STRENGTH_SHARE),
	SHARPEN(Group.AURA, SoundEffectID.WHETSTONE_GRIND),
	RITUAL(Group.AURA, SoundEffectID.LUNAR_INITIAL_CASTING),
	GALE(Group.AURA, SoundEffectID.GODWARS_ARMADYL_WINGS),
	IGNITE(Group.AURA, SoundEffectID.FIRE_LIT),
	SNARE(Group.AURA, SoundEffectID.TBCU_SPIDER),

	FIRE_FIELD(Group.AURA, SoundEffectID.LAVA_FLAME),
	SPIKE_FIELD(Group.AURA, SoundEffectID.SPEARTRAP),
	DOME(Group.AURA, SoundEffectID.MAGICAL_BARRIER),
	BANNER(Group.AURA, SoundEffectID.FLAG_FLUTTER_1),
	MIST(Group.AURA, SoundEffectID.SHADOW_VEIL_CAST),
	VINE_FIELD(Group.AURA, SoundEffectID.ROOTS_PLANT_GROW),
	ICE_FIELD(Group.AURA, SoundEffectID.ICEGATE_OPEN),
	GRAVES(Group.AURA, SoundEffectID.SKELETON_RESURRECT);

	/**
	 * Which painter draws the animation.
	 */
	public enum Group
	{
		WEAPON,
		SPELL,
		/** Moves that don't deal damage. */
		AURA
	}

	private final Group group;
	private final int startSound;
	private final int hitSound;

	MoveEffect(Group group, int startSound)
	{
		this(group, startSound, startSound);
	}

	MoveEffect(Group group, int startSound, int hitSound)
	{
		this.group = group;
		this.startSound = startSound;
		this.hitSound = hitSound;
	}

	public Group getGroup()
	{
		return group;
	}

	public int getStartSound()
	{
		return startSound;
	}

	public int getHitSound()
	{
		return hitSound;
	}
}
