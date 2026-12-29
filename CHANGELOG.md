# Changelog

## 2.4.5 — Readable logo

- New block lettering on the logo in the mod list. No more letters running into each other.
- Same lettering on every banner and button on GitHub, CurseForge and Modrinth, plus a Discord banner.

## 2.4.4 — Soul Steel armor, remade

- **Soul Steel armor** is now a real 3D set in dark purple: a horned hood with a skull mask and burning eyes, an open ribcage around a soul core, spiked shoulders, clawed gauntlets, bone knees, clawed boots and a torn coat that moves when you walk. The eyes, core, cracks and coat edges glow in the dark and pulse. It looks the same on armor stands and on mobs that wear it.
- New glowing, animated icons for all four armor pieces, Soul Steel, Soul Plating, the Soul Tether, the Wither Heart and Warden Heart (both beat) and both sigils.
- The sigils no longer have the enchantment shimmer, which hid their art. They glow on their own now.
- Smithing trims no longer fit the new 3D armor, so Soul Steel armor can't be trimmed anymore. A trim you already put on it comes off.

## 2.4.3 — New logo

- A new logo and description in the mod list.
- New banners, pictures and text on GitHub, CurseForge and Modrinth.

## 2.4.2 — Bug fixes

- Mobs that die from the Awakened Soul Scythe's Wither effect now fill Soul Cards and heal you, like any other scythe kill. Before, the effect could steal your kill.
- Breaking the Soul Forge itself during a ritual now drops the sigil. Before, it was lost.
- Both scythes: the sweep is weaker if you swing before the attack is recharged, like the main hit. Before, spam-clicking swept at full damage.
- The Soul Forge no longer turns dark when a ceiling sits right on top of it.
- Fixed flickering where parts touch on the Soul Forge rings, both Soulbound bosses and the scythes.
- EMI now has a translated name for the Soul Forge and generator fuel categories.
- The Awakened Soul Scythe's cutting edge is one clean glowing line, without notches.
- Your hand now holds the scythe's handle in third person instead of floating behind it.
- The config now says that Minecraft stops boss health at 1024.

## 2.4.1 — Soul Forge gears

- The four gears on the finished Soul Forge no longer float. Each one turns on an axle between two brackets that stand on the machine, and has a solid disc behind its teeth.
- Fixed faint flickering stripes at the base of the machine's arms.

## 2.4.0 — A living Soul Forge, scarier bosses and a legendary scythe

**New look**

- **Soul Forge:** when the cube is complete, the casings tumble together, melt down and build themselves into one big machine with four arms, spinning rings and a crystal core. The arms hammer the item you are forging, the basin shows how much Soul Essence is left, and rituals make the whole machine spin up.
- **Soulbound Wither:** three horned, fanged heads, open ribs around a burning core, a ragged shroud and a bladed tail.
- **Soulbound Warden:** a cracked glowing face, tusks, claws, bone spikes and a red heart you can see beating. It has a boss bar now. Both bosses are a quarter bigger than the normal mobs.
- **Soul Scythe:** a new 3D model with a shorter handle and a smooth curved blade, plus a new icon.
- **Awakened Soul Scythe:** gold trim, floating shards and an edge that glows and pulses. Its icon pulses too, and its name shimmers.

**Changed**

- **The Awakened Soul Scythe is much stronger:** 30 attack damage (was 13), 1.6 attacks per second (was 1.2), a wider and harder sweep, 3 hearts per kill, 5 data per kill for Soul Cards, and Wither II on everything it hits. The Soul Wave does 30 damage (was 12), reaches 16 blocks (was 12) and is ready again after 4 seconds (was 6).
- **The Soul Scythe** has 12 attack damage (was 10).

**For modpacks**

- New config sections `scythe` and `awakenedScythe`: attack damage, attack speed, sweep damage and range, healing, Soul Card data, Wither seconds, and the Soul Wave's damage, range and cooldown.
- New boss options: `ritual.witherHealth`, `ritual.wardenHealth`, `ritual.bossDamage` and `ritual.pulseDamage`.
- The bosses are their own mobs now, `grimsoul:soul_wither` and `grimsoul:soul_warden`, so loot tables, quests and scripts can use them. Kills still count for Wither and Warden Soul Cards. Quests that count `minecraft:wither` or `minecraft:warden` kills no longer count ritual bosses.
- If you set the scythe values in a pack, ship the same `config/grimsoul-common.toml` to servers and players, so tooltips show the right numbers.

## 2.3.0 — Soul Essence, boss rituals and Soul gear

**New**

- **Soul Essence:** every mob a Reaper Block kills leaves 2 mB for each point of its maximum health. The Reaper Block holds 16,000 mB and fills a Soul Forge it touches. Fluid pipes work too.
- **Boss rituals:** use a Wither Sigil or Warden Sigil on a finished Soul Forge to summon a stronger Wither or Warden. They drop a Wither Heart or Warden Heart, extra loot and 5 times the XP. Reaper Blocks can't hurt them.
- **Soul Scythe:** hits every hostile mob around the target, heals you on kills and gives Soul Cards double data. The Awakened Soul Scythe is stronger and throws a Soul Wave.
- **Soul Steel armor:** better than netherite, and the full set stops Wither and Darkness. All Soul gear is soulbound and keeps the enchantments of the netherite item it was forged from.
- **Soul Tether:** links Reaper Spawners and Fans to a Reaper Block, so they all work in the same area.
- **Farm stats:** a new screen on the Reaper Block with kills, items and XP per hour and in total, plus its 5 most killed mobs.
- **Soul Steel without a Nether Star:** one Netherite Ingot and 2,000 mB of Soul Essence in the Soul Forge.
- **Guide book:** translated into Spanish, Brazilian Portuguese, German and French, with new chapters and pictures of working farms.
- **Advancements:** six new ones, 33 in total.
- **FTB Quests chapter:** nine new quests, for everything since 2.2.0.

**For modpacks**

- Soul Forge recipes can use `essence`, a `catalyst` instead of Soul Steel, and `keep_components`. See `docs/SOUL_FORGE_RECIPES.md`.
- New config options for the essence per kill and for rituals.

**Changed**

- All machines are immune to the Wither's block breaking.
- Jade shows stored Soul Essence and linked machines.

## 2.2.1 — Lighter farms

- **Reaper Block, less lag:** loot, heads, harvested items and XP from its own kills go straight inside. They no longer land on the ground first. Filters and void rules work the same.
- **Soul Steel:** one Netherite Ingot and one Nether Star now make 2, so a full Soul Forge costs about half as much.
- **Stress test:** `./gradlew runGameTestServer` also prints what each machine costs the server.

## 2.2.0 — Mob filter, forge recipes and parallel runs

**New**

- **Reaper mob filter:** choose which mobs a Reaper Block attacks, or which it spares, from a searchable list of every mob in the game. Settings Cards copy it.
- **Soul Forge recipes:** nine new recipes, including Echo Shards, Dragon's Breath, Wither Skeleton Skulls, Totems of Undying and Enchanted Golden Apples. Data packs can add their own; see `docs/SOUL_FORGE_RECIPES.md`.
- **Soul Forge pipes:** pipes and hoppers can insert recipe items and Soul Steel and take results out, through any side of the cube.
- **Parallel Card:** each card rolls 1 more kill per Virtualization run, up to 5 at once, for a matching power cost. Made in the Soul Forge.
- **Soul Card tiers:** Restless, Wraithbound and Soulforged cards add Looting +1, +2 and +3 in the chamber. Wraithbound and Soulforged also have a 10% and 25% chance of double drops. Both can be changed in the config.
- **Sounds:** 11 new sounds, with subtitles, for the machines, the Lantern and Soul Cards.
- **Languages:** Spanish, Brazilian Portuguese, German and French. The guide book is still in English.
- **Advancements:** six more, for virtual kills, Soul Forge crafts and the Parallel Card. Full Deck now needs the Parallel Card too.

**Fixed**

- **Soul Forge and casing:** they dropped nothing when broken. They now drop themselves, and a pickaxe mines them properly.
- **Virtualization Chamber:** drops that didn't fit in a nearly full output were deleted. The chamber now keeps them and pauses until there's room.
- **EMI:** no more error in the log for every Soul Forge and generator fuel recipe.
- **Wording:** the chamber counts kills, not runs, in its totals and in the Loot Dossier.

## 2.1.30 — Lag fix and repairs

- **Soul Forge, less lag:** the forge used to check all 26 blocks of its cube every tick, even while idle. It now checks when a block in the cube changes, plus once every 5 seconds as a safety net.
- **Soul Forge power:** cables placed against a casing before the cube was finished now connect as soon as it's assembled.
- **Soul Forge screen:** shift-clicking Soul Steel puts it in the Soul Steel slot instead of the work slot.
- **Reaper Block, Auto area:** with 9 or 10 Range cards the area was pushed too far forward and left a gap right in front of the block. It now starts directly in front, up to 19x13x19.

## 2.1.29 — Guide fix

- **Guide:** the Advancements page lists the right challenges and counter rules.

## 2.1.28 — Advancement fix

- **Advancements:** the placed-block advancements (Building the Cage, Forged in Soul, The Reaper Awakens, Essence Made Flesh, Simulated Slaughter, Powering the Machine, Liquid Experience and Legendary Machinist) now check the exact block. Before, they could fire when any block was placed.

## 2.1.27 — Guide update

- **Guide:** the Codex matches the current game. The Soul Forge page covers the 3x3x3 cage build (24 casings with a shaft above) and power from any face. The Reaper Spawner, Reaper Block and Virtualization Chamber pages have the current timings and costs. New pages cover the Loot Dossier, the advancements and their counters, and the rate readouts on each screen.

## 2.1.26 — Fixes

- **Advancements:** the advancement page background is now a Grim Soul texture instead of a missing texture (purple and black squares).

## 2.1.25 — Advancement frames

- **Advancements:** Hundred Hunts is now a normal advancement. Thousand Hunts and Machine Builder are now challenge advancements.

## 2.1.24 — Counter advancements

- **Counters:** each player now has counters for kills and Grim Soul blocks placed. They're saved with the player and kept on death.
- **Advancements:** added Hundred Hunts (100 kills), Thousand Hunts (1000 kills, challenge), and Machine Builder (25 Grim Soul blocks placed). Kills by machines don't count toward Hundred and Thousand Hunts.

## 2.1.23 — Advancements

- **Advancements:** added two common advancements: First Blood (kill any mob) and Full Deck (obtain every upgrade card).

## 2.1.22 — Advancements

- **Advancements:** a new Grim Soul Industries tab with 16 advancements. The root is the guide book, then the progression runs through Soul Steel, the Data Core, the Soul Forge, the Reaper Block, the Essence Spawner, the Simulation Chamber, power, and the XP and loot machines.
- **Legendary challenges:** Wither Bane (defeat the Wither), Warden's Harvest (defeat a Warden), Dragon's Heir (defeat the Ender Dragon), and Legendary Machinist (place every machine). These are shown as challenges and announced in chat, with large XP rewards.

## 2.1.21 — Fixes

- **Rendering:** the Soul Forge casing, Soul Forge and every machine no longer make the view see-through from the top, bottom, or sides. Machine blocks now skip occlusion, so the faces of neighbouring blocks show through the lattice, lens and glass correctly.

## 2.1.20 — Maintenance

- **JEI:** the Fuel and Soul Forge categories no longer override the deprecated `getBackground()`; they size themselves with `getWidth()`/`getHeight()`, which removes the deprecation warnings.

## 2.1.19 — Fixes

- **Jade:** the Grim Soul machine info option has a name in the Jade settings, so it no longer logs a missing translation.

## 2.1.18 — Soul Forge power and inventory grid

- **Power from any side:** every casing of a formed Soul Forge passes power to the forge. Pipes and generators can connect to any face of the cube, top, bottom or sides.
- **Inventory grid:** the Soul Forge GUI now draws the background for the player inventory and hotbar slots.

## 2.1.17 — Layout fixes

- **Spawner:** the "Mobs/min" line moved up beside the spawn rate, so it no longer sits on the power and redstone buttons.
- **Virtualization Chamber:** the "FE" and "Run" labels moved left, clear of the progress bar.

## 2.1.16 — Dossier fix

- **Loot Dossier shows loot:** the dossier read the bound mob from a copy of the core that the client never receives, so it always said "Bind a Soul Card". It now reads the core from the synced menu slot.

## 2.1.15 — Spawn rules and spawner rate

- **Solid ground only:** an Essence Spawner mob only appears standing on a solid block. It never spawns over air, water or lava, in any mode.
- **Card overrides:** the default spawn rules (light level and the usual vanilla checks) still apply with no cards. The No Light and Ignore Spawn Conditions cards still skip those rules, as before.
- **Spawner rate line:** the Spawner screen shows mobs per minute under its nearby count.
- **Pipes:** the XP Tank drains as liquid XP and the Reaper's items can be extracted by pipes, as before.

## 2.1.14 — Dossier, layout and range fixes

- **Loot Dossier updates itself:** the preview is sampled automatically when the Soul Card, the core, or the Looting and Player Kill cards change. Re-sample still works.
- **Chamber layout:** the card row is tighter, so the Boss Core card no longer overlaps the "FE" and "Run" labels.
- **Range limit 20:** the Reaper Block and Essence Spawner areas (size and offset) and the Spawner's radius stop at 20 blocks, so spawns stay inside the Reaper's reach.
- **Slightly see-through GUIs:** every machine screen is drawn a little transparent (93% opacity).

## 2.1.13 — Reaper rate line

- **Reaper screen:** the info list shows the attacks per minute (for example "Attacks 60.0 per minute"), so the rate no longer needs a hover.

## 2.1.12 — Loot Dossier and farm rates

- **Loot Dossier:** the Virtualization Chamber has a Dossier button. It runs the bound mob's real death code 200 times with your Looting and Player Kill cards, then shows the average drops per run, the success chance and XP per run. Press Re-sample after changing cards or the core.
- **Reaper rate:** hover the Reaper's info lines to see how many attacks it makes per minute.
- **Spawner rate:** hover the spawn line to see spawn attempts and mobs per minute.

## 2.1.11 — Chamber rate readout

- **Live rate on the Virtualization Chamber:** hover the "FE/run" line to see estimated runs per minute, successful runs per minute and FE per minute, based on the current Speed cards, success chance and run cost.

## 2.1.10 — Balance: Reaper vs Virtualization Chamber

- **Reaper Block slowed:** base attack interval 20 → 30 ticks, fastest 4 → 12 ticks. Damage per card is unchanged.
- **Essence Spawner slowed:** base spawn interval 200 → 300 ticks, fastest 10 → 40 ticks.
- **Reaper Virtualization Chamber upgraded:** base simulation interval 200 → 120 ticks, fastest 20 → 6 ticks, run cost 16,000 → 10,000 FE, and each successful run gives 2 Data Core points (was 1).
- Changed defaults only apply to new config files. Existing `grimsoul-common.toml` keeps its values, so edit those lines to get the new balance.

## 2.1.9 — Per-item config

- **Stack size per item:** every mod item (cards, Soul Steel, Data Core, Reaper's Lantern, Guide Book and the block items) has `items.<name>.maxStackSize` in `grimsoul-common.toml`. 0 keeps the mod's default.

## 2.1.8 — Per-block config

- **Block tuning:** every mod block has its own `blocks.<name>.hardness` and `blocks.<name>.blastResistance` settings in `grimsoul-common.toml`, for all ten blocks. Harder blocks take longer to break, and blast resistance controls how they survive explosions.

## 2.1.7 — Clickable cage

- **Whole cube opens the forge:** right-click any casing of a completed Soul Forge to open its GUI. Sneak to place blocks against a casing instead.
- **Visible cage:** the open faces of the cage show a faint purple lattice that pulses. A completed cage also gives off light.

## 2.1.6 — The Soul Forge becomes a cage

- **Textures by position:** the casings in the cube each look different. Corners show bone with glowing runes, edges show chain links that scroll along, and faces are plain.
- **Transforms when complete:** once the cube is assembled, the faces vanish, leaving a cage of bone corners and chain edges around a much bigger floating skull. Totems and chains orbit inside the cage.

## 2.1.5 — The Soul Forge core

- **Floating skull:** an assembled Soul Forge has a skull floating in its shaft, bobbing and turning slowly.
- **Totems and chains:** two totems and two chains circle the skull, animated. They move faster while the forge is working.

## 2.1.4 — Soul Forge can be reached

- **Fixed:** the spots above the Soul Forge were fully enclosed, so you could not right-click it. Leave the two spots directly above the forge empty as a shaft, and the forge is reachable from above. The cube needs 24 casings now.

## 2.1.3 — Soul Forge is a 3x3x3 cube

- **3D multiblock:** the Soul Forge is now a 3x3x3 cube, not a flat ring. The forge sits in the bottom middle and 24 Soul Forge Casing fill the other spots. The two spots right above the forge stay empty as a shaft, so you can reach it. A cube needs 6 Soul Forge Casing crafts (4 per craft).
- **Assembly, alive look and GUI** work the same across the whole cube.

## 2.1.2 — The Soul Forge wakes up

- **Alive when assembled:** a completed ring wakes the forge. Its eye opens and blinks, and the casings grow veins that crawl across the ring.
- **Furious while forging:** the eye turns bright and its pupil widens, and soul fire rises faster.
- **Ambient effects:** soul motes rise off the ring, with a heartbeat now and then. Both are stronger while forging.

## 2.1.1 — Soul Forge rework

- **Soul Forge is a flat 3x3 ring:** the forge in the middle with 8 Soul Forge Casing around it (it was a 3x3x3 cube).
- **Assembly effect:** when the ring is complete the casings join into one machine, with a sound, particles and a message to nearby players. Breaking a casing or the forge splits it again.
- **Soul Forge GUI:** a larger window, shorter status text, and hovering the top line shows the build steps.
- **Animated textures:** the Soul Forge (idle and active), the Soul Forge Casing and the formed casing are animated, in the same steel and purple style as the other machines.
- **Soul Forge config:** the max FE input per tick is now `soulForge.maxInputPerTick`. Each craft has an on/off switch: `soulForge.eggEnabled`, `soulForge.bossEnabled` and `soulForge.soulboundEnabled`.
- **Guide and quests:** the Soul Forge page and quest describe the 3x3 build.

## 2.1.0 — Farming cards, Soul Forge and quality of life

- **Beheading card:** Reaper Block cards (up to 10). Each card adds a chance to drop the head of a zombie, skeleton, creeper or piglin when the Reaper kills it.
- **Harvest card:** a Reaper Block card (1 max) that takes wool from adult sheep, milk from adult cows and eggs from adult chickens without hurting them. Cows and chickens are ready again after 2 minutes. Harvested animals are not attacked, even in Hostile mode.
- **Settings Card:** right-click a machine to copy its settings (work area, whitelist, filter, auto-eject, magnet, redstone mode and on/off). Right-click another machine of the same kind to paste them. Sneak-right-click to clear the card. Items, upgrades and power are never copied.
- **Soul Steel and Soul Forge:** Soul Steel is made from Netherite and a Nether Star. The Soul Forge is a flat 3x3 multiblock: the forge in the middle with 8 Soul Forge Casing around it (4 per Soul Steel). When the ring is complete the casings join into one machine, with a sound, particles and a message. Open its GUI, put an item in the work slot and Soul Steel in the next slot, and it forges (using FE):
  - a Soulforged Data Core of a mob with a spawn egg makes that spawn egg;
  - a Soulforged Data Core of a boss makes a **Boss Core card**;
  - any single item makes a **soulbound** copy, kept in your inventory when you die.
- **Soul Forge in JEI and EMI:** the forge's spawn egg, Boss Core and soulbound crafts have their own pages, with their time and power cost.
- **Soul Forge GUI:** the window is larger, the text is shorter and no longer runs under the power bar. Hover the top line for the build steps.
- **Soul Forge settings:** the forge's power capacity, its max FE input per tick, each craft's time and power cost, and an on/off switch for each craft are in the config (`soulForge.*` in `grimsoul-common.toml`).
- **Boss Core card:** a fifth Virtualization Chamber card. It halves the power cost of running a boss (Wither, Ender Dragon, c:bosses). Max 1.
- **JEI, EMI and Jade support (optional):** the Reaper Generator's fuel values show in JEI and EMI, and Jade shows each machine's status (power, XP, mob, energy).
- **Smite and Bane of Arthropods cards removed:** they weren't needed. Any of these cards you had are gone when you load 2.1.0.
- **Guide:** a new Endgame & Utilities section covers the Settings Card, Soul Steel, Soul Forge and Boss Core card.
- **FTB Quests chapter:** `ftbquests/grimsoul.snbt` in the repo is a starter chapter that walks through the machines. Copy it into your pack's `config/ftbquests/quests/chapters/` folder.

## 2.0.0 — Apotheosis support, boss Soul Cards and smoother visuals

- **Apotheosis support:** with a **Player Kill** card, hostile mobs killed by the Reaper Block or simulated in the Virtualization Chamber can drop Apotheosis affix weapons, tools and armor. Rarity follows the nearest player's World Tier and luck. The chance is 5% per kill by default and can be changed with `compat.apotheosisGearChance` in the config. Apotheosis is optional.
- **Boss Soul Cards:** Soul Cards can now be bound to the **Ender Dragon** (click any part of it) and the **Wither**, so you can farm them in the Virtualization Chamber. Simulated dragons give 500 XP with a Player Kill card. The Reaper's Lantern still can't capture either of them.
- **No AI card fixed:** mobs from a spawner with a No AI card can no longer hurt you in any way (melee, touch damage, arrows, explosions), never target you and make no sound. They stay frozen even after converting (like a zombie drowning).
- **Reaper Block lasers fixed:** the lasers now show up reliably, with or without shaders (tested with Iris and Complementary). They fire out to the target, pulse along the beam and fade out smoothly.
- **See-through Reaper Block screen:** the screen is now about 70% transparent, so you can see the work area outline while changing it. Labels have a shadow so they stay readable.
- **Smoother animations:** spinning, bobbing and glowing parts on every machine now run on the client's own clock, so they no longer stutter when the server lags.
- **Machines no longer give off light:** the Reaper Spawner, Reaper Generator and Virtualization Chamber used to light up the area around them, which stopped mobs from spawning nearby. They still glow visually, but no longer light up blocks.
- **Every upgrade card has its own recipe:** no more clashes (No AI and Bane of Arthropods shared a recipe before). Each recipe uses a frame item that matches the card's machine: iron for shared cards, amethyst for the Reaper Block, gold for the Reaper Spawner and prismarine for the Virtualization Chamber. The Codex shows the new recipes.

## 1.1.0 — Spawn areas, No AI and the Grim Soul Codex

- **Grim Soul Codex:** a new in-game guide book covering every machine, card and recipe, in order from the basics to Virtualization. Recipes are drawn live from the game, so they always match your pack. Every player gets one the first time they join (can be turned off in the config), and you can craft another from a Book and a Bone.
- **Reaper Spawner spawn area:** move (offset) and resize the spawn area on each axis, like the Reaper Block's work area. Shrink it to a single block to spawn mobs on one exact spot. Range cards raise the limits, and Show Area draws it in the world.
- **No AI card:** a new Reaper Spawner card. Spawned mobs have no AI, so they stand still and never attack.
- The Reaper Spawner screen is taller to fit the new controls and the seventh card slot. Existing spawners keep their cards.

## 1.0.1 — Charge slots

- **Reaper Energy Cell** and **Reaper Generator** now have a **charge slot**. Put in any item that holds FE (tools, batteries, jetpacks, armor from other mods) and it charges from the machine's power, with a charge bar and percentage in the GUI.
- A picked-up **Energy Cell** now works as a **portable battery**: charge slots from Grim Soul Industries or other mods can fill it, and it keeps that charge when placed.
- The Energy Cell screen now shows your inventory, so you can shift-click items into the charge slot.

## 1.0.0 — First release

**Tier 1 – Reaping**
- Reaper Block: purple lasers kill mobs in a configurable work area. Target modes (Hostile, Friendly, Players, All), magnet on/off, item filter and void, 9–54 slots of storage, auto-eject, Soul Card slot. Starts switched off and set to Hostile mobs.
- Reaper's Lantern: capture a mob and carry it with you.
- Reaper Fan: pushes mobs with an adjustable push area.
- Reaper XP Tank: stores XP as Liquid Experience, with a magnet and pipe support.
- 15 upgrade cards, each with its own art and per-machine limits.

**Tier 2 – Spawning & Power**
- Reaper Spawner: spawns any captured mob, charging FE up to each spawn. Speed, Count, Range, No Player Needed, Ignore Light and Ignore Spawn Conditions cards.
- Reaper Generator: burns mob drops for FE (data-driven fuel values), per-side item and energy config, pass-through.
- Reaper Energy Cell: 10M FE storage with per-side In / Out / Off and a charge gauge; keeps its charge when broken.

**Tier 3 – Virtualization**
- Reaper Soul Card: bind it to a mob and level it through five tiers (Hollow → Soulforged).
- Reaper Virtualization Chamber: runs the mob's real death drops with no entity spawned. Speed, Looting, Efficiency and Player Kill cards.
- Reaper Output Crate: 54-slot storage with void overflow.

**Look & feel**
- Layered 3D models with per-machine animations, three GUI styles (Reaper, Vanilla, Dark).
