# RuneTamer

**RuneTamer** is a monster-catching, crafting, and turn-based battle plugin for **Old School RuneScape (RuneLite)**. Start with a Level 5 partner, bank wild encounters from your regular OSRS combat kills, craft catching balls from skilling drops, and build your team to conquer Gyms and the Elite Four.

---

## Key Features

* **Banked Encounters:** Defeating a monster in regular OSRS combat grants **1 banked encounter** for that monster, letting you safely fight and catch creatures whenever you're ready without risking your character in-game. Encounter levels scale with the NPC's combat level, up to Lv. 85 (Lv. 100 for Elites).
* **900+ Monsters:** Covers the OSRS monsters that can be fought outside of a one-time quest fight. Monster data comes from the [OSRS Wiki](https://oldschool.runescape.wiki) (CC BY-NC-SA 3.0).
* **Bosses:** Every boss has a **1/5 chance** per kill to bank an encounter. Raid bosses, including those before the final fight, are always encountered at Lv. 90.
* **Shiny Monsters:** Every species has its own shiny colour, listed in `shinies.tsv`. Shinies also roll better IVs (10-15 per stat instead of 0-15).
* **Storage Box:** Keep monsters beyond your party of 6 in a paged grid. Open it from the sidebar while banking, or right-click a bank booth, bank chest or banker and pick **RuneTamer Storage** from within 3 tiles. It closes when you walk away.
* **Healers:** Right-click an altar, priest, monk or nurse and pick **RuneTamer Heal** to restore your party. Cities without an altar have another local who heals. You need to be within 3 tiles. The **Heal Anywhere** setting turns the sidebar heal button back on.
* **Level 5 Starter & Evolutions:** Begin your journey with a Level 5 starter monster and evolve it by levelling up. Many monsters also have hidden evolutions: use a Gilded Shard under the right conditions, such as a place, the time of day or a held item. Their info shows a hint for each.
* **Full RPG Stats, Natures & Abilities:** Every monster features 6 core stats (`HP`, `Attack`, `Defence`, `Magic Attack`, `Magic Defence`, `Speed`), stat-modifying Natures, learnable movesets, and one of 43 OSRS-themed abilities. Many species belong to a family, such as dragons, the undead or the bosses of a raid, with abilities of its own (`families.tsv`). Defeating a monster trains the stat that its species is known for.
* **Stat Changes:** Moves and abilities can raise or lower stats for the rest of a monster's stay in battle. Labels under each monster show the changes.
* **Battle Effects:** Every type has its own animation for physical and magic moves, effective and ineffective hits sound different, and each boss has its own decorated card (`boss_frames.tsv`).
* **10-Type Rune System:** Strategic type matchups based on OSRS Runes (**Normal, Air, Water, Earth, Fire, Nature, Mind, Chaos, Death, Blood**).
* **Skilling-Based Crafting & Shop:** Gather logs, ores, and monster drops to craft tiered catching balls and consumables, or right-click a shopkeeper and pick the RuneTamer shop option. What a shop sells depends on the kind of shop, and better stock unlocks as you earn gym badges. You need to be within 3 tiles. Every shop also buys anything in your bag.
* **Nicknames:** Click a monster in the Party tab and choose Rename.
* **Moves:** Each species has its own moveset, and every boss has a unique move. Click a monster in the Runepedia to see its move table, stats and evolutions. Click one in your party to change its moves.
* **Held Items:** Give a monster an item that works in battle. Some are sold in shops. The strongest only drop from wild Elites (50% chance), including items that boost one type and only drop from Elites of that type. Drag the held item of a party member onto another monster in the Party tab to hand it over, or click it for more options.
* **Elite Encounters, Shinies & Runepedia:** Hunt rare Shiny variants, take on high-risk Elite Encounters for exclusive items, and complete your **Runepedia**.
* **Gyms, Elite Four & Legendaries:** Earn 27 badges: 17 from city Gyms and 10 from Slayer Masters, who only battle you if you meet their normal combat and Slayer requirements. Leaders have trained monsters, held items and healing, so bring good IVs, EVs and items of your own. Then beat the Elite Four in order: Harrallak Menarous, Archmage Sedridor, Oziach and the Wise Old Man.
* **Roamers:** Each kill has a 1/100 chance to make a roaming Black Dragon, Chaos Elemental or Kraken appear.
* **Guide:** The **More** tab explains catch rates, IVs, EVs, types, abilities, items and everything else. It also has a searchable list of where every shopkeeper and healer is.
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
Damage = (((2 * Level / 5 + 2) * Power * (Atk / Def)) / 50 + 2) * STAB * TypeMult * Crit * Random(0.85..1.00) * Ability
```
* **STAB:** `1.5x` when the move's Rune Type matches one of the attacker's types.
* **Crit:** `1.5x` damage (`1/16` base chance).

### Catch Rate
```text
CatchScore = ((3 * MaxHP - 2 * CurrentHP) * SpeciesCatchRate * BallBonus * StatusBonus) / (3 * MaxHP)
```

| Ball Tier | How to get it | BallBonus | BallBonus vs the rarest species |
| :--- | :--- | :--- | :--- |
| **Bronze Ball** | 1 bar or 2 ores of that metal | `1.0x` | `0.35x` |
| **Iron Ball** | 1 bar or 2 ores of that metal | `1.25x` | `0.5x` |
| **Silver Ball** | 1 bar or 2 ores of that metal | `1.4x` | `0.63x` |
| **Steel Ball** | 1 bar or 2 ores of that metal | `1.6x` | `0.8x` |
| **Gold Ball** | 1 bar or 2 ores of that metal | `1.8x` | `0.99x` |
| **Mithril Ball** | 1 bar or 2 ores of that metal | `2.0x` | `1.3x` |
| **Adamantite Ball** | 1 bar or 2 ores of that metal | `2.3x` | `1.73x` |
| **Cupronickel Ball** | 1 bar or 2 ores of that metal | `2.6x` | `2.21x` |
| **Runite Ball** | 1 bar or 2 ores of that metal | `3.0x` | `3.0x` |
| **Slayer Ball** | 50% drop from superior slayer monsters | `10x` vs Slayer monsters, otherwise `1.0x` | `10x` vs Slayer monsters, otherwise `0.35x` |
| **Gilded Ball** | Clue rewards: 1/500 (beginner) up to 1/75 (master) | `3.8x` | `3.8x` |
| **3rd Age Ball** | Boss drop: 1/75 at combat level 750+, rarer for lower levels | Guaranteed catch | Guaranteed catch |

The bonus starts to drop below a catch rate of 60 and is lowest at 15 (raid bosses).

---

## Disclaimer
RuneTamer is an unofficial fan-made RuneLite plugin project for Old School RuneScape and is not affiliated with Jagex Ltd., Nintendo, or The Pokémon Company. All custom sprites, icons, and audio assets are original creations.
