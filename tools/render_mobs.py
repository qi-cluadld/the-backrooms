"""The Backrooms tooling.

Copyright (C) 2026 The Backrooms contributors

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, version 3 of the License.  See <https://www.gnu.org/licenses/>.
"""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ENTITIES = os.path.join(ROOT, "src", "main", "resources", "assets", "thebackrooms", "textures", "entity")
OUT = os.path.join(ROOT, "docs", "mobs.png")

MOBS = [
    ("Wanderer  (L0/L2)", "wanderer.png", 64),
    ("Runner  (Level !)", "wanderer.png", 64),
    ("Smiler  (L0/L2/L4/L5)", "smiler.png", 16),
    ("Hound  (L0/L2/L4/L!/L5)", "hound.png", 64),
    ("Faceling  (L1/L4)", "faceling.png", 64),
    ("Deathmoth  (L2/L5)", "deathmoth.png", 32),
    ("Crawler  (L2)", "crawler.png", 64),
    ("The Beast  (L5)", "beast.png", 64),
    ("Howler  (L0)", "howler.png", 64),
    ("M.E.G. Operative  (L0/L1)", "meg_operative.png", 64),
    ("B.N.T.G. Trader  (L2/L5)", "bntg_trader.png", 64),
]

SCALE = 3
CELL = 200
img = Image.new("RGB", (CELL * 4, CELL * 3 + 10), (18, 18, 20))
draw = ImageDraw.Draw(img)
font = ImageFont.load_default(size=12)

for index, (label, file, size) in enumerate(MOBS):
    col, row = index % 4, index // 4
    x, y = col * CELL, row * CELL
    path = os.path.join(ENTITIES, file)
    sprite = Image.open(path).convert("RGBA").resize((size * SCALE, size * SCALE), Image.NEAREST)
    img.paste(sprite, (x + 10, y + 10), sprite)
    draw.text((x + 10, y + CELL - 40), label, font=font, fill=(230, 225, 205))

img.save(OUT)
print("wrote", OUT)
