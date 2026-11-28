# The Backrooms 1.0.3

Minecraft 1.20.1 Forge. Fixes the two texture bugs found in 1.0.0 and adds the flashlight.

## Download

- **Mod**: `thebackrooms-1.0.3.jar`
- **Source** (GPL-3.0): `thebackrooms-1.0.3-src.zip`, or clone this repository

## Changed since 1.0.0

- **Added the flashlight** — right-click to switch it on. While it is on and held it grants
  night vision and drains battery (durability 240). Crafted from iron, glass, glowstone dust
  and redstone; also drops from supply crates.
- **Fixed the glowstick light** — it rendered as a purple/black missing-texture cube. It is
  now a small glowing stick standing on the floor.
- **Redrew the reality tear** — the old texture was a yellow block sprinkled with magenta,
  which read as a broken texture, and it was a 16x64 animation strip with no `.mcmeta`, so
  all four frames were squashed into every face. It is now a dark block split by a glowing
  rift, single frame.
- `tools/check_assets.py` now validates model textures, model parents, blockstate models
  and rejects oversized block textures that lack a `.mcmeta`.

## What's inside

Eight levels (0, 1, 2, 4, 5, 37, !, The End), twelve entities, M.E.G. and B.N.T.G.
outposts with trades and a three-stage contract line, sanity, level doors, and the
rift cutter / backrooms echo / almond water / glowsticks / flashlight kit.

## Verified

Headless smoke test over all eight dimensions and all twelve entity types: 44 checks,
0 failures. Asset validation passes.

## Known issues

- Client-side rendering of the custom mob models is still being verified; report
  purple/black mobs or misplaced textures with a log.
- Poolrooms water is vanilla water (flows, one block deep).

## License

GNU General Public License v3.0. This repository is the corresponding source.
