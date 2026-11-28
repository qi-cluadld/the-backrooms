# The Backrooms 1.0.0

First public release. Minecraft 1.20.1 Forge.

## Download

- **Mod**: `thebackrooms-1.0.0.jar` (below)
- **Source** (GPL-3.0): `thebackrooms-1.0.0-src.zip`, or clone the repository

## What's inside

**Eight levels** — 0 (yellow rooms), 1 (Habitable Zone warehouse), 2 (Pipe Dreams),
4 (Abandoned Office), 5 (Terror Hotel), 37 (Poolrooms), ! (Run For Your Life) and
The End. Each is its own dimension with its own palette, ceiling height, lighting,
sanity drain and mob table.

**Twelve entities** — wanderer, runner, smiler, hound, faceling, deathmoth, crawler,
beast, howler, skin-stealer, M.E.G. operative, B.N.T.G. trader.

**Two factions** — M.E.G. outposts on Levels 0 and 1 (iron for supplies, three-stage
contract line ending in the badge) and B.N.T.G. outposts on Levels 2 and 5 (an echo
for a rift cutter).

**Systems** — sanity with per-level drain and hallucinations, level doors inside walls,
rift cutter, backrooms echo, almond water, glowsticks, supply crates. English and
Simplified Chinese.

## Requirements

- Minecraft 1.20.1
- Forge 47.x
- Client and server both need the mod

## Verified

Headless smoke test over all eight dimensions: palettes, level doors, outpost beacon,
and all twelve entity types — 44 checks, 0 failures.

## Known issues

- Client-side rendering of the custom mob models is still being verified on real
  hardware. Purple/black mobs or misplaced textures: please open an issue with a log.
- Poolrooms water is vanilla water (flows, one block deep).

## License

GNU General Public License v3.0. The repository is the corresponding source.

---

If you run a server, `/backrooms level <id>` is the quickest way to show players around.
