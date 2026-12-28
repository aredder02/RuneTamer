# RuneTamer

**RuneTamer** is a monster-catching, crafting, and turn-based battle plugin for **Old School RuneScape (RuneLite)**. Start with a Level 5 partner, bank wild encounters from your regular OSRS combat kills, craft catching orbs from skilling drops, and build your team to conquer Arenas and the Grandmasters.

---

## Key Features

* **Banked Encounters:** Defeating a monster in regular OSRS combat grants **1 banked encounter** for that monster, letting you safely fight and catch creatures whenever you're ready without risking your character in-game. Encounter levels scale with the NPC's combat level, up to Lv. 85 (Lv. 100 for Elites). The Battle tab shows the possible levels, and sorts encounters by level, by when you got them or with bosses first.
* **900+ Monsters:** Covers the OSRS monsters that can be fought outside of a one-time quest fight. Monster data comes from the [OSRS Wiki](https://oldschool.runescape.wiki) (CC BY-NC-SA 3.0).
* **Bosses:** Every boss has a **1/5 chance** per kill to bank an encounter, announced by a banner, a sound and a notification. Raid bosses, including those before the final fight, are always encountered at Lv. 90.
* **Radiant Monsters:** Every species has its own radiant colour, listed in `shinies.tsv`. They also have more Talent (20-31 per stat instead of 0-31), sparkle in battle, have a shimmering frame everywhere, and are announced by a banner, a ribbon and a sound.
* **Storage Box:** Keep monsters beyond your party of 6 in a paged grid. Open it from the sidebar while banking, or right-click a bank booth, bank chest or banker and pick **RuneTamer Storage** from within 3 tiles. It closes when you walk away.
* **Tamers:** About 140 kinds of townsfolk, with teams from Lv. 5 to Lv. 90, battle you when you stand next to them. They rest for 10 minutes after losing (`trainers.tsv`). The **Tamer Cooldown** and **Arena Cooldown** settings change how long, and Slayer masters never rest.
* **NPC Markers:** Colored pins above shopkeepers, healers, tamers, arena leaders, Slayer masters and champions. Each kind can be turned off.
* **Healers:** Right-click an altar, priest, monk or nurse and pick **RuneTamer Heal** to restore your party. You can hold 3 free heals and earn one back with every 10 OSRS kills. Without one, healing costs coins, scaled by your highest level party member. Cities without an altar have another local who heals. You need to be within 3 tiles. The **Heal Anywhere** setting turns the sidebar heal button back on.
* **Level 5 Starter & Evolutions:** Begin your journey with a Level 5 starter monster and evolve it by levelling up. Many monsters also have hidden evolutions: use a Gilded Shard under the right conditions, such as a place, the time of day or a held item. Their info shows a hint for each.
* **Full RPG Stats, Temperaments & Abilities:** Every monster features 6 core stats (`HP`, `Attack`, `Defence`, `Magic Attack`, `Magic Defence`, `Speed`), stat-modifying Temperaments, learnable movesets, and one of 43 OSRS-themed abilities. Many species belong to a family, such as dragons, the undead or the bosses of a raid, with abilities of its own (`families.tsv`). Defeating a monster trains the stat that its species is known for.
* **Stat Changes:** Moves and abilities can raise or lower stats for the rest of a monster's stay in battle. Labels under each monster show the changes.
* **Special Moves:** Some moves charge for a turn, hurt their user, drain the foe, hit several times or block the foe's move. Others leave an effect on one side of the field, such as parasitic seeds, thin ice, caltrops, a battle banner or an arcane ward.
* **Combo Moves:** Weak by themselves, but much stronger under a condition, such as a frozen foe or a critical hit. Set them up with another move or a held item.
* **Status Conditions:** Poison, burn, freeze, sleep and stun each have their own cure, and the rare Sanfew Serum cures them all. They stay after the battle: poison and burns slowly cost HP while you play, and all but poison wear off after a few minutes. The chat tells you when one appears, costs HP or wears off.
* **Food & Potions:** Use them in battle, or from the Bag tab at any other time. Battle potions raise stats until the monster leaves the battle.
* **Battle Effects:** Most moves have one of over 60 animations with their own OSRS sounds, such as ice that closes around the foe or a rain of arrows, and the others use the animation of their type. Moves, hits and deaths have fitting OSRS sounds, thrown orbs and drops are animated, and each boss has its own decorated card (`boss_frames.tsv`).
* **10-Type Rune System:** Strategic type matchups based on OSRS Runes (**Normal, Air, Water, Earth, Fire, Nature, Mind, Chaos, Death, Blood**).
* **Skilling-Based Crafting & Shop:** Gather logs, ores, and monster drops to craft tiered catching orbs and consumables, or right-click a shopkeeper and pick the RuneTamer shop option. What a shop sells depends on the kind of shop, and better stock unlocks as you earn arena crests. You need to be within 3 tiles. Buy 1, 5, 10 or 50 at once. Every shop also buys anything in your bag. The list can be filtered by kind, and sorted by cost or crests.
* **Nicknames & Releasing:** Click a monster in the Party tab to rename it, or to release it forever.
* **Moves:** There are over 400 moves. Each species has its own moveset, spread over its levels and shaped by its family, and every boss has a unique move. Click a monster in the Runepedia to see its move table, stats and evolutions. Click one in your party to change its moves.
* **Held Items:** Give a monster one of about 150 items that work in battle. Some are sold in shops. None raises damage, defences or Speed by more than 20%. The strongest only drop from wild Elites (50% chance), including items that boost one type and only drop from Elites of that type. Drag the held item of a party member onto another monster in the Party tab to hand it over, or click it for more options.
* **Elite Encounters, Radiant Monsters & Runepedia:** Hunt rare Radiant variants, take on Elite Encounters, about 65% stronger than usual, for exclusive items, and complete your **Runepedia**.
* **Arenas & Grandmasters:** Earn 18 crests from city Arenas, each with a held item for the first win. Leaders raise their stats, weaken yours and use field effects, so bring types that counter theirs, held items, food and potions. The Grandmasters also take about 50 points of Training per stat and a strategy of your own. The Grandmasters only battle you once you have beaten all 18 arena leaders. Beat the four of them in order: Harrallak Menarous, Archmage Sedridor, Oziach and the Wise Old Man, and face Death as the champion. The Battle tab lists every leader on its own page, and shows ??? for those you haven't unlocked yet.
* **Slayer Masters:** They only battle you if you meet their normal combat and Slayer requirements. They are a little easier than arenas, and give Slayer points instead of coins and crests. Right-click one and pick **RuneTamer Rewards** to spend the points, for example on a Beer of Wisdom, which gives a monster 25% of the XP between its level and the next.
* **Wilderness Roamers:** Off by default, and meant for hardcore characters. Defeating a non-boss of combat level 50 or higher then has a 1/100 chance (**Roamer Odds**) to make a random Wilderness boss roam in the Battle tab instead of giving a token.
* **Alerts, Sounds & Animations:** Every kind of chat message, banner, notification, sound and animation has its own setting, and all sounds share one volume. Bosses have their own OSRS music in battle, at the music volume of the game. By default you are told when a caught monster goes to storage because your party is full.
* **Debug Commands:** Turn on **Debug Commands** in the settings and type `::rt help` in the chat. The commands give tokens, XP, coins, orbs, items and crests, and start battles from anywhere, such as `::rt arena 3`, `::rt slayer vannaka` or `::rt champion 1`. They change your real save.
* **Guide:** The **More** tab explains catch rates, talent, training, types, abilities, items and everything else. It also has a searchable list of where every shopkeeper and healer is.
* **Save Slots:** Keep several saves next to each other and switch between them from the **More** tab. Starting a challenge always makes a new save.
* **Challenge Modes:** Pick a preset, or combine rules under **Advanced / Custom Rules**:
  * **Permadeath:** Knocked out monsters are gone forever, and are listed in the Memorial.
  * **Level Caps:** Monsters stop gaining XP at the highest level of the next arena until you earn its crest.
  * **Item Drop:** Items unlock with crests, and endgame items with the Grandmasters and their champion. An Unlock Scroll, which every wild Elite drops, unlocks any one item early. This covers RuneTamer items and tradeable OSRS items, by their store value. Locked OSRS items show a lock, and clicks that would equip, eat or use them are ignored unless **Block Locked Items** is turned off. The **Item Unlocks** window lists every item and what unlocks it.
  * **UIM:** No storage box, and only one encounter token at a time, which you can discard.
  * **Yama's Arena:** A leader only battles you once your Runepedia has every evolution that can be completed by the level of that arena. The Runepedia then only shows what the next arena asks for, and which monsters to catch for it.
  * **Randomizer:** Kills give tokens for random monsters at the level of what you killed. 1 in 200 is for a random boss once you have the first crest, and fleeing always works.
* **Challenge Presets:** The Hardcore Run, Chaos Mode, The Ultimate UIM, Yama's Trial and Extreme Yama's Trial.
* **Run Card & Run Overlay:** Copy or save a picture of your run with its rules, team, crests, champions, deaths and Runepedia. A small overlay shows the next battle, crests and champions of any save over the game, and what its challenge rules make important, such as monsters lost and items unlocked.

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

| Attacking Type | Strong (`2.0x`) | Weak (`0.5x`) | Immune (`0.0x`) |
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
* **HP:** `floor(((2 * Base + Talent + Training) * Level) / 100) + Level + 10`
* **Other Stats:** `floor((floor(((2 * Base + Talent + Training) * Level) / 100) + 5) * NatureModifier)`

### Battle Damage
```text
Damage = (((2 * Level / 5 + 2) * Power * (Atk / Def)) / 50 + 2) * SameType * TypeMult * Crit * Random(0.85..1.00) * Ability
```
* **SameType:** `1.5x` when the move's Rune Type matches one of the attacker's types.
* **Crit:** `1.5x` damage (`1/16` base chance).

### Catch Rate
```text
CatchScore = ((3 * MaxHP - 2 * CurrentHP) * SpeciesCatchRate * OrbBonus * StatusBonus) / (3 * MaxHP)
```

| Orb Tier | How to get it | OrbBonus | OrbBonus vs the rarest species |
| :--- | :--- | :--- | :--- |
| **Bronze Orb** | 1 bar or 2 ores of that metal | `1.0x` | `0.35x` |
| **Iron Orb** | 1 bar or 2 ores of that metal | `1.25x` | `0.5x` |
| **Silver Orb** | 1 bar or 2 ores of that metal | `1.4x` | `0.63x` |
| **Steel Orb** | 1 bar or 2 ores of that metal | `1.6x` | `0.8x` |
| **Gold Orb** | 1 bar or 2 ores of that metal | `1.8x` | `0.99x` |
| **Mithril Orb** | 1 bar or 2 ores of that metal | `2.0x` | `1.3x` |
| **Adamantite Orb** | 1 bar or 2 ores of that metal | `2.3x` | `1.73x` |
| **Cupronickel Orb** | 1 bar or 2 ores of that metal | `2.6x` | `2.21x` |
| **Runite Orb** | 1 bar or 2 ores of that metal | `3.0x` | `3.0x` |
| **Slayer Orb** | 50% drop from superior slayer monsters | `10x` vs Slayer monsters, otherwise `1.0x` | `10x` vs Slayer monsters, otherwise `0.35x` |
| **Gilded Orb** | Clue rewards: 1/500 (beginner) up to 1/75 (master) | `3.8x` | `3.8x` |
| **3rd Age Orb** | Boss drop: 1/75 at combat level 750+, rarer for lower levels | Guaranteed catch | Guaranteed catch |

The bonus starts to drop below a catch rate of 60 and is lowest at 15 (raid bosses).

---

## Disclaimer
RuneTamer is an unofficial fan-made RuneLite plugin project for Old School RuneScape and is not affiliated with Jagex Ltd. or any other company. All custom sprites, icons, and audio assets are original creations.
