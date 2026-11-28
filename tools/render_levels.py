"""The Backrooms tooling.

Copyright (C) 2026 The Backrooms contributors

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, version 3 of the License.  See <https://www.gnu.org/licenses/>.
"""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "thebackrooms", "textures", "block")
OUT = os.path.join(ROOT, "docs", "levels.png")

ROWS = [
    ("Level 0  The Backrooms", ["musty_carpet", "yellow_wallpaper", "ceiling_tile", "fluorescent_lamp"]),
    ("Level 1  Habitable Zone", ["concrete_floor", "concrete_wall", "rusty_wall", "supply_crate"]),
    ("Level 2  Pipe Dreams", ["concrete_floor", "rusty_wall", "metal_pipe", "fluorescent_lamp"]),
    ("Level 4  Abandoned Office", ["office_carpet", "office_wall", "cubicle_panel", "fluorescent_lamp"]),
    ("Level 5  Terror Hotel", ["hotel_carpet", "hotel_wall", "hotel_panel", "fluorescent_lamp"]),
    ("Level 37  The Poolrooms", ["pool_tile", "pool_tile", "sunlamp", "fluorescent_lamp"]),
    ("Level !  Run For Your Life", ["concrete_floor", "run_wall", "run_wall", "fluorescent_lamp"]),
    ("Level 9223...807  The End", ["void_white", "void_black", "void_black", "sunlamp"]),
]

SCALE = 4
SWATCH = 16 * SCALE
PAD = 16
LABEL_W = 240
W = LABEL_W + 4 * (SWATCH + PAD) + PAD
H = PAD + len(ROWS) * (SWATCH + PAD)

img = Image.new("RGB", (W, H), (18, 18, 20))
draw = ImageDraw.Draw(img)
font = ImageFont.load_default(size=15)
small = ImageFont.load_default(size=11)

for row_index, (label, textures) in enumerate(ROWS):
    y = PAD + row_index * (SWATCH + PAD)
    draw.text((PAD, y + 6), label, font=font, fill=(235, 230, 210))
    for col, name in enumerate(textures):
        path = os.path.join(ASSETS, name + ".png")
        tile = Image.open(path).convert("RGB").resize((SWATCH, SWATCH), Image.NEAREST)
        x = LABEL_W + col * (SWATCH + PAD)
        img.paste(tile, (x, y))
        draw.rectangle([x - 1, y - 1, x + SWATCH, y + SWATCH], outline=(70, 70, 74))
        draw.text((x, y + SWATCH + 2), name.replace("_", " "), font=small, fill=(150, 146, 136))

img.save(OUT)
print("wrote", OUT)
