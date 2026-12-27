# RuneTamer

**RuneTamer** is a monster-catching, crafting, and turn-based battle plugin for **Old School RuneScape (RuneLite)**. Start with a Level 5 partner, bank wild encounters from your regular OSRS combat kills, craft catching balls from skilling drops, and build your team to conquer Gyms and the Elite Four.

---

## Key Features

* **Banked Encounters:** Defeating an NPC in regular OSRS combat grants **1 banked encounter** for that monster, letting you safely fight and catch creatures whenever you're ready without risking your character in-game.
* **Level 5 Starter & Evolutions:** Begin your journey with a Level 5 starter monster and unlock standard evolutions, hidden evolutions, and alternate forms.
* **Full RPG Stats, Natures & Abilities:** Every monster features 6 core stats (`HP`, `Attack`, `Defence`, `Magic Attack`, `Magic Defence`, `Speed`), stat-modifying Natures, learnable movesets, and OSRS-themed passive abilities (*Protect from Melee/Magic*, *Smite*, *Vengeance*, *Venomous*).
* **10-Type Rune System:** Strategic type matchups based on OSRS Runes (**Normal, Air, Water, Earth, Fire, Nature, Mind, Chaos, Death, Blood**).
* **Skilling-Based Crafting & Shop:** Gather logs, ores, and monster drops to craft tiered catching balls and consumables, or spend earned coins in the RuneTamer shop.
* **Elite Encounters, Shinies & RuneDex:** Hunt rare Shiny variants, take on high-risk Elite Encounters for exclusive items, and complete your **RuneDex**.
* **Gyms, Elite Four & Legendaries:** Earn badges across Gielinor's Gyms, challenge the Elite Four, and hunt rare roaming or boss-drop Mythic encounters.
* **Challenge Mode Locks:** Built-in ruleset toggles designed for Ironman-style, region-locked, or chunk-locked content creator runs.

---

## The 10-Type Rune Chart

| Type | Theme | Example OSRS Monsters |
| :--- | :--- | :--- |
| **Normal** | Standard / Melee | Goblin, Cow, Guard, Hill Giant, Barbarian |
| **Air** | Wind / Flight | Imp, Terrorbird, Bat, Aviansie, Black Dragon |
| **Water** | Sea / Ice | Giant Frog, Lobster, Mogre, Kraken, Ice Warrior |
| **Earth** | Rock / Ground | Rock Crab, Moss Giant, Gargoyle, TzHaar-Ket |
| **Fire** | Flame / Lava | Pyrefiend, Fire Giant, Hellhound, TzTok-Jad |
| **Nature** | Poison / Plant | Giant Spider, Moss Giant, Hespori, Zygomite |
| **Mind** | Psychic / Magic | Dark Wizard, Chaos Druid, Abyssal Leech, Banshee |
| **Chaos** | Wild / Demonic | Lesser Demon, Greater Demon, Chaos Elemental |
| **Death** | Undead / Shadow | Skeleton, Zombie, Ghost, Ankou, Barrows Brothers |
| **Blood** | Vampiric / Beast | Vyrewatch, Bloodveld, Werewolf, Leech |

### Type Effectiveness

| Attacking Type | Super Effective (`2.0x`) | Not Very Effective (`0.5x`) | Immune (`0.0x`) |
| :--- | :--- | :--- | :--- |
| **Normal** | — | Earth, Death | Mind |
| **Air** | Nature, Mind | Earth, Air | — |
| **Water** | Fire, Earth | Water, Nature | — |
| **Earth** | Fire, Chaos | Water, Nature | Air |
| **Fire** | Nature, Death | Water, Earth, Fire | — |
| **Nature** | Water, Earth, Blood | Fire, Air, Nature | — |
| **Mind** | Chaos, Normal | Mind, Death | — |
| **Chaos** | Mind, Air | Earth, Chaos | — |
| **Death** | Mind, Blood | Fire, Death | Normal |
| **Blood** | Normal, Water | Death, Nature, Blood | — |

---

## Core Formulas

### Stats
* **HP:** `floor(((2 * Base + IV + EV) * Level) / 100) + Level + 10`
* **Other Stats:** `floor((floor(((2 * Base + IV + EV) * Level) / 100) + 5) * NatureModifier)`

### Battle Damage
```text
Damage = (((2 * Level / 5 + 2) * Power * (Atk / Def)) / 50 + 2) * STAB * TypeMult * Crit * Random(0.85..1.00)
```
* **STAB:** `1.5x` when the move's Rune Type matches one of the attacker's types.
* **Crit:** `1.5x` damage (`1/16` base chance).

### Catch Rate
```text
CatchScore = ((3 * MaxHP - 2 * CurrentHP) * SpeciesCatchRate * BallBonus * StatusBonus) / (3 * MaxHP)
```

| Ball Tier | Example Crafting Materials | BallBonus |
| :--- | :--- | :--- |
| **Wooden / Bronze Ball** | 1 Regular Log + 1 Copper/Tin Ore | `1.0x` |
| **Iron / Steel Ball** | 1 Oak/Willow Log + 1 Iron/Coal Ore | `1.5x` |
| **Mithril / Adamant Ball** | 1 Maple/Yew Log + 1 Mithril/Adamantite Ore | `2.0x` |
| **Rune Ball** | 1 Magic Log + 1 Runite Ore | `2.5x` |
| **Elite / Gilded Jar** | Elite Encounter Drop / Rare Crafting | `3.5x` |

---

## Disclaimer
RuneTamer is an unofficial fan-made RuneLite plugin project for Old School RuneScape and is not affiliated with Jagex Ltd., Nintendo, or The Pokémon Company. All custom sprites, icons, and audio assets are original creations.
