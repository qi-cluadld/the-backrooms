"""The Backrooms tooling.

Copyright (C) 2026 The Backrooms contributors

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, version 3 of the License.  See <https://www.gnu.org/licenses/>.
"""
import os
from PIL import Image, ImageDraw

CELL = 8
FLOOR_Y = 0
CEILING_Y = 7
SIZE = 192  # blocks per side

PALETTE = {
    "wall": (198, 178, 74),        # yellow wallpaper
    "damp_wall": (150, 134, 58),
    "pillar": (168, 150, 60),
    "floor": (96, 74, 40),         # musty carpet
    "damp_floor": (63, 50, 28),
    "lamp": (248, 246, 232),
}


def hashv(x, z, salt):
    h = 0x9E3779B97F4A7C15
    h ^= (x * 0xC2B2AE3D27D4EB4F) & 0xFFFFFFFFFFFFFFFF
    h ^= (z * 0x165667B19E3779F9) & 0xFFFFFFFFFFFFFFFF
    h ^= (salt * 0x27D4EB2F165667C5) & 0xFFFFFFFFFFFFFFFF
    h &= 0xFFFFFFFFFFFFFFFF
    h ^= h >> 33
    h = (h * 0xFF51AFD7ED558CCD) & 0xFFFFFFFFFFFFFFFF
    h ^= h >> 33
    h = (h * 0xC4CEB9FE1A85EC53) & 0xFFFFFFFFFFFFFFFF
    h ^= h >> 33
    return h & 0xFFFFFFFFFFFFFFFF


def chance(x, z, salt):
    return hashv(x, z, salt) % 100


def is_wall(x, z):
    gx, gz = x // CELL, z // CELL
    lx, lz = x % CELL, z % CELL
    if lx == 0 and lz == 0:
        return chance(gx, gz, 5) >= 20
    if lx == 0:
        if chance(gx, gz, 2) >= 55:
            return False
        return lz not in (3, 4)
    if lz == 0:
        if chance(gx, gz, 4) >= 55:
            return False
        return lx not in (3, 4)
    if lx == 4 and 2 <= lz <= 5 and chance(gx, gz, 7) < 22:
        return True
    if lz == 4 and 2 <= lx <= 5 and chance(gx, gz, 8) < 22:
        return True
    return False


def is_lamp(x, z):
    return (x - 4) % 24 == 0 and (z - 4) % 24 == 0


def main():
    img = Image.new("RGB", (SIZE, SIZE), PALETTE["floor"])
    px = img.load()
    for z in range(SIZE):
        for x in range(SIZE):
            if is_lamp(x, z):
                px[x, z] = PALETTE["lamp"]
            elif is_wall(x, z):
                gx, gz = x // CELL, z // CELL
                if x % CELL == 0 and z % CELL == 0:
                    px[x, z] = PALETTE["pillar"]
                elif chance(x, z, 13) < 25:
                    px[x, z] = PALETTE["damp_wall"]
                else:
                    px[x, z] = PALETTE["wall"]
            elif chance(x >> 2, z >> 2, 11) % 100 < 9:
                px[x, z] = PALETTE["damp_floor"]

    # a small "you" marker and a lamp glow for scale
    d = ImageDraw.Draw(img)
    d.ellipse([70, 70, 74, 74], outline=(255, 80, 80), width=1)
    os.makedirs(os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "docs"),
                exist_ok=True)
    out = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                       "docs", "preview_maze.png")
    img.resize((SIZE * 3, SIZE * 3), Image.NEAREST).save(out)
    print("wrote", out)


if __name__ == "__main__":
    main()
