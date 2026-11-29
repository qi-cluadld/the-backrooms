"""Builds docs/levels.png: a palette sheet of every level."""
import os
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "thebackrooms", "textures", "block")
OUT = os.path.join(ROOT, "docs", "levels.png")

# (level label, [(texture name or RGB fallback, caption)])
ROWS = [
    ("Level 0  The Backrooms", [("musty_carpet", "carpet"), ("yellow_wallpaper", "wallpaper"),
                                ("ceiling_tile", "ceiling"), ("fluorescent_lamp", "lamp")]),
    ("Level 1  Habitable Zone", [("concrete_floor", "concrete"), ("concrete_wall", "wall"),
                                 ("rusty_wall", "damp wall"), ("supply_crate", "crate")]),
    ("Level 2  Pipe Dreams", [("concrete_floor", "concrete"), ("rusty_wall", "rust"),
                              ("metal_pipe", "pipes"), ("fluorescent_lamp", "lamp")]),
    ("Level 3  Electrical Station", [("concrete_floor", "concrete"), ("steel_wall", "steel"),
                                     ("cable", "cables"), ("fluorescent_lamp", "lamp")]),
    ("Level 4  Abandoned Office", [("office_carpet", "carpet"), ("office_wall", "wall"),
                                   ("cubicle_panel", "cubicles"), ("fluorescent_lamp", "lamp")]),
    ("Level 5  Terror Hotel", [("hotel_carpet", "carpet"), ("hotel_wall", "wallpaper"),
                               ("hotel_panel", "panelling"), ("fluorescent_lamp", "lamp")]),
    ("Level 6  Lights Out", [("concrete_floor", "concrete"), ("run_wall", "dark wall"),
                             ("run_wall", "dark ceiling"), ((0, 0, 0), "no light")]),
    ("Level 7  Thalassophobia", [((110, 110, 120), "gravel bed"), ((38, 86, 148), "water"),
                                 ((216, 200, 150), "sandbar"), ((140, 170, 210), "open sky")]),
    ("Level 9  Suburbs", [((106, 150, 72), "grass"), ((164, 132, 84), "planks"),
                          ((96, 96, 100), "gravel road"), ((150, 180, 220), "dusk sky")]),
    ("Level 11  The Hub", [("concrete_floor", "concrete"), ("office_wall", "wall"),
                           ("concrete_wall", "pillars"), ("level_door", "many doors")]),
    ("Level 37  The Poolrooms", [("pool_tile", "tile"), ("pool_tile", "tile"),
                                 ("sunlamp", "sunlamp"), ((38, 86, 148), "shallow water")]),
    ("Level 188  The Windows", [("office_carpet", "carpet"), ((150, 190, 214), "glass"),
                                ("void_black", "void"), ("fluorescent_lamp", "lamp")]),
    ("Level !  Run For Your Life", [("concrete_floor", "concrete"), ("run_wall", "corridor"),
                                    ((160, 160, 166), "bars"), ("fluorescent_lamp", "lamp")]),
    ("Level 9223...807  The End", [("void_white", "white"), ("void_black", "void"),
                                   ("void_black", "void"), ("sunlamp", "light")]),
]

SCALE = 4
SWATCH = 16 * SCALE
PAD = 14
LABEL_W = 250
W = LABEL_W + 4 * (SWATCH + PAD) + PAD
H = PAD + len(ROWS) * (SWATCH + PAD) + PAD

img = Image.new("RGB", (W, H), (18, 18, 20))
draw = ImageDraw.Draw(img)
font = ImageFont.load_default(size=14)
small = ImageFont.load_default(size=10)

for row_index, (label, entries) in enumerate(ROWS):
    y = PAD + row_index * (SWATCH + PAD)
    draw.text((PAD, y + 4), label, font=font, fill=(235, 230, 210))
    for col, (value, caption) in enumerate(entries):
        x = LABEL_W + col * (SWATCH + PAD)
        if isinstance(value, str):
            path = os.path.join(ASSETS, value + ".png")
            tile = Image.open(path).convert("RGB").resize((SWATCH, SWATCH), Image.NEAREST)
        else:
            tile = Image.new("RGB", (SWATCH, SWATCH), value)
        img.paste(tile, (x, y))
        draw.rectangle([x - 1, y - 1, x + SWATCH, y + SWATCH], outline=(70, 70, 74))
        draw.text((x, y + SWATCH + 1), caption, font=small, fill=(150, 146, 136))

img.save(OUT)
print("wrote", OUT)
