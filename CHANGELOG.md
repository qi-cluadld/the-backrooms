# Changelog

All notable changes to The Backrooms. Versions before 1.0.0 were internal milestones
during the initial build-out; 1.0.0 is the first public release.

## 1.3.1 — visitors allowed

- `SpawnGuard` now keeps any mob carrying the entity tag `thebackrooms:visitor` instead of
  sweeping it out of the levels. That is the cross-mod opt-in for companion mods whose mobs are
  meant to walk into the Backrooms — the SCP Foundation mod uses it for its guards and
  Nine-Tailed Fox teams, which used to be discarded on arrival. The tag is saved in entity NBT,
  so it survives dimension changes.

## 1.3.0 — Level 2015, the abandoned computer level

- **A fifteenth level**: Level 2015, a floor of offices from the 2014-2016 hardware
  graveyard. Beige plastic walls, dusty floors, and rows of old computers whose CRT
  monitors are still the only light source. It sits just before the End.
- Six new blocks: aged computer wall, dead monitor (faint blue glow), dusty computer
  floor, beige computer desk, still running monitor (light 12) and old keyboard.
- New `CrtShape`: room centres roll a desk cluster 45% of the time, with the monitor on
  the desk and the keyboard beside it. No ceiling lights at all.
- Level 2015 mob table: deathmoths and facelings, a few hounds and crawlers.
- `/backrooms list` and the smoke test now cover 15 levels.

## 1.2.2 — nobody else gets in

- Fixed vanilla hostiles appearing inside the levels. Two layers now: a
  `MobSpawnEvent.SpawnPlacementCheck` denial rejects the position before an entity is even
  created, and a once-a-second sweep discards any non-mod mob that still made it in
  (old chunks that still carry the pre-1.0.4 `minecraft:plains` biome, reinforcement
  spawns, mobs injected by another mod).
- The one exception is the closet zombie in Level 0: it carries the
  `thebackrooms_closet_zombie` tag, and it is the only mob that can earn the hidden
  advancement.

## 1.2.1 — something in a closet

- One sealed stone-brick box now exists somewhere in Level 0, built the first time a player
  is pulled in. It holds exactly one zombie, which the level's spawn guard would otherwise
  never allow in. Break in and it is waiting.
- A hidden advancement ("The Janitor") is awarded only if that zombie kills you.
- `/backrooms closet` builds one a few rooms away, for testing.

## 1.2.0 — you do not get to choose

- **The Backrooms now take you; you cannot craft your way in.** The rift cutter recipe is
  gone, and so is the echo recipe. Entering means reality losing its grip.
- New `NoclipEvent`: standing inside blocks, sprinting into walls, or staying in the dark
  (light <= 3 with no sky) builds up exposure. When it is full there is a 3.5 second warning
  — muffled cave sound, heartbeat, sick yellow screen edges, a crawling scan line, then a
  flat yellow flash — and then you are in Level 0. Nothing can cancel it.
- The **first** pull is guaranteed for every player (lower threshold, so the mod is reachable
  in a first session); after that the threshold roughly triples and the moment is random.
  Falling out of the world is caught as well. A 5 minute grace period follows every escape.
- The **rift cutter changed sides**: it no longer opens a way in. It is M.E.G. issue, works
  only inside a level, and tears a `reality tear` block open in front of you for you to step
  through. 8 uses instead of 24.
- `/backrooms anchor` pins a player to reality (builders/admins), and `/backrooms level` is
  still there for testing.
- No reality tear is left at your feet any more, and the entry/exit flow is documented in the
  README under "怎么进去 / 怎么出去".

## 1.1.0 — level expansion

- **Six new levels** (14 total): Level 3 Electrical Station (steel, ceiling cable runs),
  Level 6 Lights Out (no light source at all), Level 7 Thalassophobia (open water, sandbars),
  Level 9 Suburbs (open dusk sky, gravel streets, plank houses), Level 11 The Hub
  (a door-dense transit hall, safe) and Level 188 The Windows (glass walls onto the void).
- New blocks: steel wall, cable bundle. Levels 7 and 9 are the first open-sky dimensions
  (`has_skylight`, no ceiling).
- Level doors added to the two custom shapes, so every level remains traversable both ways.
- Smoke test now covers 14 dimensions and 86 checks.

## 1.0.5

- **Level 37 red dusk.** Every 4–8 minutes the Poolrooms light turns red for 90 seconds.
  While it lasts the water is toxic: standing in it deals magic damage, applies poison and
  drains 4 sanity per second, with bubbles and a low rumble. The client fog is tinted red
  for players in that level.
- `/backrooms dusk start|stop` triggers it on demand on Level 37, for testing.
- Dusk state is synced on level change, so walking in mid-event shows the right sky.

## 1.0.4

- **No more vanilla mobs in the Backrooms.** Three fixes:
  - `createBiomes` was a no-op, so chunk biomes were never populated. The generator now uses
    the vanilla implementation and fills them from its biome source.
  - The levels used `minecraft:plains` as their biome, which carries the full overworld
    monster spawn table. They now use `thebackrooms:backrooms_level`, a biome with no
    spawners, no spawn costs, no carvers and no features.
  - A `MobSpawnEvent.FinalizeSpawn` guard cancels any non-mod mob that spawns naturally,
    from a spawner or during chunk generation inside our dimensions, so other mods cannot
    inject mobs either.
- The smoke test now also asserts that every level's biome has no monster or creature
  spawners (52 checks).

## 1.0.3

- Added the **flashlight**: right-click to switch it on and off. While it is on and held it
  grants night vision and drains battery (durability). Crafted from iron, glass, glowstone
  dust and redstone; also found in supply crates.

## 1.0.2

- Redrew the reality tear: it is now a dark block split by a single jagged, glowing rift
  instead of a yellow block speckled with magenta and black. The old design read as a
  missing texture.
- The old texture was a 16x64 animation strip with no `.mcmeta`, so Minecraft squashed
  all four frames into every face. It is a single 16x16 frame now.
- `tools/check_assets.py` now also fails on any block texture that is not 16x16 without a
  matching `.mcmeta`.

## 1.0.1

- Fixed the glowstick light rendering as a purple/black missing-texture cube. It is now a
  small glowing stick standing on the floor (`minecraft:block/cross`), with its own
  `block/glowstick_light.png` texture.
- Added `tools/check_assets.py`, which verifies that every model texture, model parent and
  blockstate model actually exists; the 1.0.0 build failed this check.

## 1.0.0 — first public release

**Levels.** Eight procedurally generated dimensions: Level 0 (yellow rooms), Level 1
(Habitable Zone warehouse), Level 2 (Pipe Dreams), Level 4 (Abandoned Office), Level 5
(Terror Hotel), Level 37 (Poolrooms), Level ! (Run For Your Life) and
Level 9223372036854775807 (The End). Each has its own block palette, ceiling height,
lighting, wall density, sanity drain and mob table.

**Traversal.** Level doors generated inside walls connect adjacent levels in both
directions; the rift cutter enters Level 0 from the overworld; the Backrooms Echo
returns to the overworld from any level; `/backrooms level <id>` jumps for testing.

**Entities.** Twelve: wanderer, runner, smiler, hound, faceling, deathmoth, crawler,
beast, howler, skin-stealer, M.E.G. operative, B.N.T.G. trader. Each level has a
weighted spawn table; Level 37 and The End are deliberately empty.

**Organisations.** M.E.G. outposts on Levels 0 and 1 (iron for supplies, three-stage
contract line ending in the M.E.G. badge) and B.N.T.G. outposts on Levels 2 and 5
(an echo for a rift cutter). Outposts are marked by faction-coloured beacons that
summon their trader only when a player is nearby.

**Survival.** Sanity 0–1000 drained per level, modified by light, glowsticks, crouching
and fire; hallucinations and a vignette as it falls; being "swallowed" to a random spot
at zero. Almond water, glowsticks, supply crates.

**Licensing.** Released under GPL-3.0-only. Every source file carries a GPL header,
the licence ships inside the jar, and this repository is the corresponding source.

**Icon.** One-point-perspective corridor icon (`docs/icon.png`, 512x512, plus a 1024
source) and a matching 128x128 `logo.png` inside the jar for the mod list.

**Verification.** Headless smoke test (`-Dthebackrooms.selftest=true`) covers all eight
levels, palettes, level doors, the outpost beacon, and all twelve entity types.

## 0.4.0

- Added the Howler (the wire entity from Level 0) and the M.E.G. / B.N.T.G. outposts
  with faction beacons and barter trades.

## 0.3.0

- Added eight entity types with per-level spawn tables, models and textures.

## 0.2.0

- Turned the single dimension into eight levels with a parameterised generator
  (`thebackrooms:level`), level doors and `/backrooms` commands.

## 0.1.0

- Initial scaffold: Level 0 maze generator, sanity capability, rift cutter, almond
  water, glowsticks, reality tears, and a first wanderer entity.
