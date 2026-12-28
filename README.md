# RuneTamer

**RuneTamer** is a monster-taming minigame for **Old School RuneScape**, played inside RuneLite. Your normal OSRS kills give you encounters with the monsters you defeat. Catch them, evolve them, and build a team that can beat 18 arenas and the Grandmasters.

Your monsters battle in a separate window and never act in OSRS for you.

<p align="center">
  <img src="docs/BossUI.png" width="560" alt="A battle against The Leviathan, with its own decorated card">
</p>

## Contents

- [Getting started](#getting-started)
- [Catching monsters](#catching-monsters)
- [Battles](#battles)
- [Raising your team](#raising-your-team)
- [The world](#the-world)
- [Arenas and Grandmasters](#arenas-and-grandmasters)
- [Saves and challenge modes](#saves-and-challenge-modes)
- [Settings](#settings)
- [Rune types](#rune-types)
- [Formulas](#formulas)
- [For developers](#for-developers)
- [Disclaimer](#disclaimer)

---

## Getting started

1. **Choose a starter.** Open the RuneTamer sidebar and pick your first monster at Lv. 5.
2. **Defeat monsters in OSRS.** Each kill banks one encounter with that monster.
3. **Fight or catch them.** Start your encounters from the **Battle** tab whenever you like.
4. **Get more orbs.** Craft them from bars and ores, or buy them from shopkeepers.
5. **Take on the arenas.** Win all 18 crests to unlock the Grandmasters.

> **Tip:** Pictures of monsters and leaders, as in the screenshots below, need the **Load OSRS Wiki Sprites** setting. It is off by default because it connects to the OSRS Wiki.

> **Playing a Hardcore character?** Turn on the **Wilderness Roamers** setting. Wilderness bosses can then come to you, so you don't have to risk your life in the Wilderness to catch them. See [Wilderness roamers](#wilderness-roamers).

Everything happens in the sidebar. The **More** tab has a full guide, with a searchable list of every shopkeeper and healer.

<table>
  <tr>
    <th>Encounters</th>
    <th>Runepedia</th>
    <th>Guide</th>
  </tr>
  <tr valign="top">
    <td><img src="docs/BankedEncounters.png" width="230" alt="The Battle tab with three banked encounters"></td>
    <td><img src="docs/Runepedia.png" width="230" alt="The Runepedia, listing caught and unseen monsters"></td>
    <td><img src="docs/GuideTab.png" width="230" alt="The guide in the More tab"></td>
  </tr>
</table>

---

## Catching monsters

There are **over 900 monsters** to find: the OSRS monsters that can be fought outside of a one-time quest fight. The **Runepedia** tracks the ones you have seen and caught, with their moves, stats and evolutions.

- **Encounter levels** follow the combat level of the NPC, up to Lv. 85.
- **Orbs** come in 12 tiers. Better orbs matter most against rare monsters. See [how to get each orb](#catch-rate).
- **Weaken it first.** Low HP and status conditions make a monster easier to catch.

### Bosses

Every boss kill has a **1/5 chance** to bank an encounter. Raid bosses, including those before the final fight, always appear at Lv. 90.

<p align="center">
  <img src="docs/BossBanner.png" alt="Banner: Boss encounter token! The Leviathan awaits you in the Battle tab">
</p>

### Radiant monsters

About 1 in 1,280 wild monsters is **Radiant**. Radiants have their own colour for every species, sparkle in battle, and have more Talent (20-31 per stat instead of 0-31).

<table>
  <tr valign="top">
    <td><img src="docs/RadiantEncounter.png" width="400" alt="A Radiant Imp appears, with a banner and a ribbon"></td>
    <td><img src="docs/RadiantCatching.png" width="400" alt="An orb thrown at the Radiant Imp"></td>
  </tr>
</table>

### Elites

About 1 in 75 wild monsters is an **Elite**. Elites are about 65% stronger, can reach Lv. 100, and can't be caught. Defeating one always gives a Gilded Shard, and has a 50% chance to drop a held item. The strongest held items only drop from Elites.

<p align="center">
  <img src="docs/EliteEncounter.png" width="520" alt="An Elite Barbarian with a red frame and outline">
</p>

---

## Battles

Battles are turn-based. Each monster knows up to 4 moves, and every use of a move costs 1 of its Rune Points (RP).

<table>
  <tr valign="top">
    <td><img src="docs/BattleUI.png" width="400" alt="The start of a battle against a Goblin"></td>
    <td><img src="docs/BattleUI2.png" width="400" alt="The Goblin is knocked out and drops coins"></td>
  </tr>
</table>

- **Moves:** Over 400 of them. Some charge for a turn, drain the foe, hit several times or block its move. Every boss has a unique move.
- **Combo moves:** Weak by themselves, but much stronger under a condition, such as a frozen foe or a critical hit.
- **Field effects:** Parasitic seeds, thin ice, caltrops, battle banners and arcane wards stay on one side of the field.
- **Stat changes:** Moves and abilities raise or lower stats until the monster leaves the battle. Labels under each monster show them.
- **Status conditions:** Poison, burn, freeze, sleep and stun each have their own cure, and the rare Sanfew Serum cures them all. They stay after the battle. Poison and burns slowly cost HP while you play, and all but poison wear off after a few minutes.
- **Food and potions:** Use them in battle, or from the Bag tab at any other time.
- **Animations and sounds:** Over 60 move animations with OSRS sounds. Each boss has its own card and its own OSRS music.

---

## Raising your team

<table>
  <tr>
    <th>Inspect a monster</th>
    <th>Evolution</th>
  </tr>
  <tr valign="top">
    <td><img src="docs/Inspect.png" width="380" alt="The stats, moves and evolution hints of a Cow"></td>
    <td><img src="docs/Evolution1.png" width="380" alt="A Goblin taking a new form"></td>
  </tr>
</table>

- **Stats:** Every monster has HP, Attack, Defence, Magic Attack, Magic Defence and Speed. Its Temperament raises one stat and lowers another.
- **Training:** Defeating a monster trains the stat that its species is known for.
- **Abilities:** Each monster has one of 43 OSRS-themed abilities. Families, such as dragons, the undead or the bosses of a raid, have abilities of their own.
- **Evolutions:** Many monsters evolve by levelling up.
- **Hidden evolutions:** Use a Gilded Shard under the right conditions, such as a place, the time of day or a held item. The monster's info gives a hint for each.
- **Nicknames, moves and releasing:** Click a monster in the Party tab to rename it, change its moves or release it forever.

### Held items

Give each monster one of about 150 items that work in battle. None raises damage, defences or Speed by more than 20%. Drag a held item onto another party member to hand it over, or click it for more options.

<p align="center">
  <img src="docs/HeldItems.png" width="230" alt="Held items in the Bag tab">
</p>

### Storage

Monsters beyond your party of 6 go to the storage box. Right-click a bank booth, bank chest or banker and pick **RuneTamer Storage**, or open it from the sidebar while banking.

<p align="center">
  <img src="docs/Storage.png" width="760" alt="The storage box next to the run overlay in the game">
</p>

---

## The world

Coloured pins mark the NPCs that do something in RuneTamer. You need to be **within 3 tiles** of shops, healers and banks to use them.

### Tamers

About 140 kinds of townsfolk will battle you, with teams from Lv. 5 to Lv. 90. Right-click one within 10 tiles and pick **Challenge**. You can't start while something is attacking you, so keep some distance from aggressive ones. They rest for 10 minutes after losing.

<p align="center">
  <img src="docs/ChallengeTamers.png" width="600" alt="The Challenge option in the right-click menu of a Guard">
</p>

### Shops

Right-click a shopkeeper and pick the RuneTamer shop option. The stock depends on the kind of shop, and better items unlock with arena crests. Every shop also buys anything in your bag.

<p align="center">
  <img src="docs/Shop.png" width="600" alt="The Apothecary's shop, with some items locked behind crests">
</p>

### Healers

Right-click an altar, priest, monk or nurse and pick **RuneTamer Heal** to restore your party. You can hold 3 free heals, and earn one back with every 10 OSRS kills. Without one, healing costs coins, scaled by your highest level party member. Cities without an altar have another local who heals.

### Slayer masters

Slayer masters only battle you if you meet their normal combat and Slayer requirements. They are a little easier than arenas and never rest. They give Slayer points instead of coins and crests. Right-click one and pick **RuneTamer Rewards** to spend them, for example on a Beer of Wisdom that gives a monster XP.

### Wilderness roamers

This setting is off by default. It is meant for Hardcore characters, who would rather not risk a death in the Wilderness.

With it on, defeating a non-boss of combat level 50 or higher has a 1/100 chance to make a random Wilderness boss roam in the Battle tab instead of giving a token. It stays there until you fight it, and only one roams at a time. You can change the chance with **Roamer Odds**.

---

## Arenas and Grandmasters

<img src="docs/ArenaMasters.png" width="200" align="right" alt="The list of arena leaders, with the unknown ones shown as question marks">

**Arenas:** Earn 18 crests from arenas across the cities. The first win at each also gives a held item. Leaders raise their stats, weaken yours and use field effects, so bring types that counter theirs, held items, food and potions.

**Grandmasters:** They only battle you once you have all 18 crests. Each has a strategy of their own. Beat the four in order, then face the champion:

1. Harrallak Menarous
2. Archmage Sedridor
3. Oziach
4. The Wise Old Man
5. **Death**, the champion

The Battle tab lists every leader, and shows ??? for those you haven't unlocked yet.

<br clear="right">

---

## Saves and challenge modes

Keep several saves next to each other and switch between them from the **More** tab. Starting a challenge always makes a new save, so your current one is safe.

<img src="docs/Gamemodes.png" width="230" align="right" alt="The challenge presets and saves in the More tab">

**Presets:** The Hardcore Run, Chaos Mode, The Ultimate UIM, Yama's Trial and Extreme Yama's Trial.

You can also combine the rules yourself under **Advanced / Custom Rules**:

- **Permadeath:** Knocked out monsters are gone forever, and are listed in the Memorial.
- **Level Caps:** Monsters stop gaining XP at the highest level of the next arena until you earn its crest.
- **Item Drop:** RuneTamer items and tradeable OSRS items unlock with crests, and endgame items with the Grandmasters and their champion. An Unlock Scroll, which every wild Elite drops under this rule, unlocks any one item early. The **Item Unlocks** window lists them all.
- **UIM:** No storage box, and only one encounter token at a time.
- **Yama's Arena:** A leader only battles you once your Runepedia has every evolution that can be completed by the level of that arena.
- **Randomizer:** Kills give tokens for random monsters at the level of what you killed. Once you have the first crest, 1 in 200 is for a random boss.

<br clear="right">

### Item Drop

Locked OSRS items are darkened and show a lock, and the run overlay counts what you have unlocked. Clicks that would equip, eat or use a locked item are ignored. Turn off **Block Locked Items** to only show the lock.

<table>
  <tr>
    <th>Locked items</th>
    <th>Unlock progress</th>
  </tr>
  <tr valign="top">
    <td><img src="docs/ItemDropLocks.png" width="346" alt="Three locked items in the inventory"></td>
    <td><img src="docs/ItemDropOverlay.png" width="346" alt="The run overlay with the number of unlocked items"></td>
  </tr>
</table>

### Run card and overlay

Copy or save a picture of your run to share it. A small overlay can also show your next battle, crests and champions over the game.

<p align="center">
  <img src="docs/Run%20card.png" width="640" alt="A run card with the team, crests, champions and statistics">
</p>

---

## Settings

- **Alerts:** Every kind of chat message, banner and notification can be turned on or off. Rare finds, such as a Gilded Orb from a clue or a 3rd Age Orb from a boss, have their own banner.
- **Sounds and animations:** Each kind has its own setting, and all sounds share one volume. Boss music follows the music volume of the game.
- **NPC markers:** Each kind of pin can be turned off.
- **Cooldowns:** Change how long tamers and arena leaders rest.
- **Heal Anywhere:** Adds a heal button to the sidebar.
- **Odds:** Change how rare Radiants, Elites, roamers and the rarest orbs are.

---

## Rune types

Every monster has one or two of the 10 types, and every move has one. They are based on OSRS runes.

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

### Type effectiveness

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

## Formulas

### Stats

- **HP:** `floor(((2 * Base + Talent + Training) * Level) / 100) + Level + 10`
- **Other stats:** `floor((floor(((2 * Base + Talent + Training) * Level) / 100) + 5) * Temperament)`

### Battle damage

```text
Damage = (((2 * Level / 5 + 2) * Power * (Atk / Def)) / 50 + 2)
         * SameType * TypeMult * Crit * Random(0.85..1.00) * Ability
```

- **SameType:** `1.5x` when the move's type matches one of the attacker's types.
- **Crit:** `1.5x` damage (`1/16` base chance).

### Catch rate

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

## For developers

Run `./gradlew run` to start RuneLite with the plugin. This also loads **RuneTamer Debug**, a small plugin from `src/test` that is not part of the release. Type `::rt help` in the chat for commands that give items, start battles or show alerts, such as `::rt arena 3`. **They change your real save.**

Monsters, moves, items, arenas and the guide are data files in `src/main/resources/com/runetamer/data`.

---

## Disclaimer

RuneTamer is an unofficial fan-made RuneLite plugin for Old School RuneScape and is not affiliated with Jagex Ltd. or any other company.

- The orbs, move animations, boss frames and other interface art are drawn by the plugin itself.
- Sounds, music and item pictures are played and shown from the OSRS game client. The plugin contains no copies of them.
- Monster data comes from the [OSRS Wiki](https://oldschool.runescape.wiki) (CC BY-NC-SA 3.0).
- Pictures of monsters and leaders come from the OSRS Wiki too. They are only downloaded if you turn on **Load OSRS Wiki Sprites**, which is off by default.
- Old School RuneScape, its names, sounds, music and pictures belong to Jagex Ltd.
