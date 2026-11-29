"""The Backrooms tooling.

Copyright (C) 2026 The Backrooms contributors

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, version 3 of the License.  See <https://www.gnu.org/licenses/>.
"""
import os
import random
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "thebackrooms")
BLOCKS = os.path.join(ASSETS, "textures", "block")
ITEMS = os.path.join(ASSETS, "textures", "item")
ENTITIES = os.path.join(ASSETS, "textures", "entity")
RES = os.path.join(ROOT, "src", "main", "resources")

for d in (BLOCKS, ITEMS, ENTITIES):
    os.makedirs(d, exist_ok=True)


def clamp(v, lo=0, hi=255):
    return max(lo, min(hi, int(round(v))))


def jitter(rgba, rnd, amount):
    return tuple(clamp(c + rnd.uniform(-amount, amount)) if i < 3 else c
                 for i, c in enumerate(rgba))


def new_img(color=(0, 0, 0, 0)):
    return Image.new("RGBA", (16, 16), color)


def save(img, folder, name):
    path = os.path.join(folder, name)
    img.save(path)
    return path


# ---------------------------------------------------------------- blocks

def wallpaper(damp=False):
    rnd = random.Random(1337 if not damp else 7331)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    base = (198, 178, 74, 255) if not damp else (150, 134, 58, 255)
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-7, 7)
            c = [base[i] + v for i in range(3)] + [255]
            # vertical wallpaper stripes every 4 px
            if x % 4 == 0:
                c = [c[i] * 0.90 for i in range(3)] + [255]
            elif x % 4 == 2:
                c = [c[i] * 1.04 for i in range(3)] + [255]
            # horizontal seam at the very bottom / top
            if y == 15:
                c = [c[i] * 0.82 for i in range(3)] + [255]
            px[x, y] = tuple(clamp(v2) if i < 3 else 255 for i, v2 in enumerate(c))
    if damp:
        # water stains: irregular dark brown blobs
        for _ in range(5):
            cx, cy = rnd.randrange(1, 15), rnd.randrange(1, 15)
            r = rnd.choice((1, 1, 2))
            for dy in range(-r, r + 1):
                for dx in range(-r, r + 1):
                    if dx * dx + dy * dy > r * r:
                        continue
                    x, y = cx + dx, cy + dy
                    if 0 <= x < 16 and 0 <= y < 16:
                        r2, g2, b2, a2 = px[x, y]
                        f = 0.72 if rnd.random() < 0.6 else 0.85
                        px[x, y] = (clamp(r2 * f), clamp(g2 * f * 0.92), clamp(b2 * f * 0.7), 255)
        # mold specks
        for _ in range(14):
            x, y = rnd.randrange(16), rnd.randrange(16)
            px[x, y] = (clamp(px[x, y][0] * 0.75), clamp(px[x, y][1] * 0.85),
                        clamp(px[x, y][2] * 0.6), 255)
    return img


def carpet(damp=False):
    rnd = random.Random(4242 if not damp else 9191)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    base = (96, 74, 40, 255) if not damp else (63, 50, 28, 255)
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-9, 9)
            c = [base[i] + v for i in range(3)] + [255]
            if y % 2 == 0:
                c = [c[i] * 0.94 for i in range(3)] + [255]
            if (x + y * 3) % 7 == 0:
                c = [c[i] * 1.06 for i in range(3)] + [255]
            px[x, y] = tuple(clamp(v2) if i < 3 else 255 for i, v2 in enumerate(c))
    if damp:
        for _ in range(6):
            cx, cy = rnd.randrange(16), rnd.randrange(16)
            for dy in range(-2, 3):
                for dx in range(-2, 3):
                    x, y = cx + dx, cy + dy
                    if 0 <= x < 16 and 0 <= y < 16 and abs(dx) + abs(dy) < 3:
                        r2, g2, b2, _ = px[x, y]
                        px[x, y] = (clamp(r2 * 0.8), clamp(g2 * 0.85), clamp(b2 * 1.15), 255)
    return img


def ceiling_tile():
    rnd = random.Random(777)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    base = (176, 172, 150, 255)
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-5, 5)
            c = [base[i] + v for i in range(3)] + [255]
            # tile seams on a 8px grid
            if x % 8 == 0 or y % 8 == 0:
                c = [c[i] * 0.72 for i in range(3)] + [255]
            px[x, y] = tuple(clamp(v2) if i < 3 else 255 for i, v2 in enumerate(c))
    # grime in the corners of each tile
    for (cx, cy) in ((2, 2), (11, 2), (2, 11), (11, 11)):
        for dy in range(-1, 2):
            for dx in range(-1, 2):
                x, y = cx + dx, cy + dy
                if 0 <= x < 16 and 0 <= y < 16 and rnd.random() < 0.6:
                    r2, g2, b2, _ = px[x, y]
                    px[x, y] = (clamp(r2 * 0.85), clamp(g2 * 0.85), clamp(b2 * 0.8), 255)
    return img


def lamp():
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            # metal frame 1px + inner glow panels in a 2x2 grid
            if x in (0, 15) or y in (0, 15):
                v = 96 if (x + y) % 3 else 110
                px[x, y] = (v, v, v, 255)
            elif x in (7, 8) or y in (7, 8):
                px[x, y] = (150, 150, 148, 255)
            else:
                glow = 248 - abs(x - 7.5) * 2 - abs(y - 7.5) * 2
                px[x, y] = (clamp(glow), clamp(glow * 0.99), clamp(glow * 0.92), 255)
    return img


def glitch_block(frame):
    """Animated 'reality failure' block: 4 frames of 16x16 stacked vertically."""
    rnd = random.Random(2020 + frame)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            n = rnd.random()
            if n < 0.06:
                px[x, y] = (clamp(190 + rnd.uniform(-30, 30)), clamp(30 + rnd.uniform(-20, 20)),
                            clamp(170 + rnd.uniform(-30, 30)), 255)  # magenta corruption
            elif n < 0.10:
                px[x, y] = (10, 10, 10, 255)
            else:
                v = 186 + rnd.uniform(-16, 16)
                px[x, y] = (clamp(v), clamp(v * 0.93), clamp(v * 0.45), 255)
    # horizontal scanline tearing
    for _ in range(3):
        y = rnd.randrange(16)
        shift = rnd.randrange(-12, 13)
        row = [px[x, y] for x in range(16)]
        for x in range(16):
            px[x, y] = row[(x + shift) % 16]
    # a few "void" pixels
    for _ in range(10):
        px[rnd.randrange(16), rnd.randrange(16)] = (0, 0, 0, 255)
    return img


def glitch_animated():
    frames = [glitch_block(i) for i in range(4)]
    tall = Image.new("RGBA", (16, 16 * len(frames)), (0, 0, 0, 0))
    for i, f in enumerate(frames):
        tall.paste(f, (0, i * 16))
    return tall


# ---------------------------------------------------------------- items

def almond_water():
    img = new_img()
    d = ImageDraw.Draw(img)
    glass = (226, 238, 240, 200)
    glass_dark = (150, 178, 184, 230)
    milk = (238, 236, 220, 255)
    label = (216, 194, 96, 255)
    # bottle body
    d.rectangle([5, 6, 10, 14], fill=glass, outline=glass_dark)
    d.rectangle([6, 8, 9, 13], fill=milk)
    # label band
    d.rectangle([5, 10, 10, 12], fill=label)
    d.point((7, 11), fill=(120, 96, 40, 255))
    # neck + cap
    d.rectangle([7, 3, 8, 5], fill=glass, outline=glass_dark)
    d.rectangle([6, 1, 9, 2], fill=(96, 72, 40, 255))
    # shine
    d.line([6, 6, 6, 13], fill=(255, 255, 255, 170))
    return img


def glowstick():
    img = new_img()
    d = ImageDraw.Draw(img)
    d.rectangle([7, 3, 8, 13], fill=(24, 236, 190, 255))
    d.rectangle([7, 3, 7, 13], fill=(180, 255, 240, 255))
    d.rectangle([7, 2, 8, 2], fill=(40, 60, 60, 255))
    d.rectangle([7, 14, 8, 14], fill=(40, 60, 60, 255))
    for y in (5, 8, 11):
        d.point((7, y), fill=(255, 255, 255, 255))
    # glow halo
    for (x, y) in ((6, 8), (9, 8), (6, 7), (9, 7), (6, 9), (9, 9)):
        img.putpixel((x, y), (24, 236, 190, 90))
    return img


def backrooms_echo():
    img = new_img()
    d = ImageDraw.Draw(img)
    d.ellipse([4, 4, 11, 11], fill=(28, 36, 74, 255), outline=(14, 18, 40, 255))
    d.ellipse([6, 6, 9, 9], fill=(120, 210, 255, 255))
    d.ellipse([7, 7, 8, 8], fill=(235, 255, 255, 255))
    for (x, y) in ((4, 4), (11, 4), (4, 11), (11, 11), (2, 7), (13, 8)):
        img.putpixel((x, y), (120, 210, 255, 110))
    return img


def rift_cutter():
    img = new_img()
    d = ImageDraw.Draw(img)
    # handle
    d.rectangle([3, 9, 6, 13], fill=(72, 52, 34, 255), outline=(44, 30, 18, 255))
    # blade with a ragged edge
    d.polygon([(6, 9), (12, 3), (13, 4), (8, 10)], fill=(196, 202, 210, 255), outline=(120, 128, 138, 255))
    for (x, y) in ((9, 6), (11, 4)):
        img.putpixel((x, y), (60, 66, 74, 255))
    # sparks of the tear
    d.point((13, 2), fill=(255, 240, 160, 255))
    d.point((14, 5), fill=(255, 120, 220, 255))
    d.point((10, 1), fill=(120, 240, 255, 255))
    return img


def spawn_egg():
    img = new_img()
    d = ImageDraw.Draw(img)
    d.ellipse([4, 2, 11, 14], fill=(38, 38, 44, 255), outline=(20, 20, 24, 255))
    for (x, y) in ((6, 5), (9, 6), (7, 9), (10, 10), (6, 12), (8, 7)):
        d.point((x, y), fill=(206, 196, 150, 255))
    for (x, y) in ((8, 5), (7, 8), (9, 11)):
        d.point((x, y), fill=(120, 224, 255, 255))
    return img


def humanoid_sheet():
    """64x64 humanoid texture in vanilla biped mapping.

    Skin regions: head 0,0-32,16 | body 16,16-40,32 | right arm 40,16-56,32
    left arm 32,48-48,64 | right leg 0,16-16,32 | left leg 16,48-32,64
    """
    rnd = random.Random(31337)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()
    skin = (44, 44, 50, 255)          # dark suit
    skin_dark = (30, 30, 36, 255)
    face = (222, 214, 196, 255)       # pale, wrong face
    face_shade = (188, 180, 164, 255)
    eye = (18, 18, 20, 255)
    glow = (150, 240, 255, 255)

    def fill(x0, y0, x1, y1, color, noise=6):
        for y in range(y0, y1):
            for x in range(x0, x1):
                v = rnd.uniform(-noise, noise)
                px[x, y] = (clamp(color[0] + v), clamp(color[1] + v), clamp(color[2] + v), 255)

    # ---- head (0,0 .. 32,16)
    fill(0, 0, 32, 16, skin)
    # face front: head-front occupies x8..16, y8..16
    fill(8, 8, 16, 16, face)
    for x in range(8, 16):
        px[x, 8] = face_shade       # brow line
    for y in range(9, 16):
        px[8, y] = face_shade
        px[15, y] = face_shade
    # eyes (2px each)
    for x in (10, 11, 13, 14):
        px[x, 10] = eye
        px[x, 11] = eye
    px[10, 10] = glow
    px[14, 10] = glow
    # mouth: a thin too-wide line
    for x in range(10, 14):
        px[x, 13] = (60, 20, 24, 255)
    px[10, 13] = (110, 30, 36, 255)
    # hair: head-top x8..16 y0..8, keep suit-coloured (shadowed)
    fill(8, 0, 16, 8, skin_dark, 4)
    # sides / back get a hint of collar
    fill(0, 8, 8, 16, skin_dark, 4)
    fill(24, 8, 32, 16, skin_dark, 4)

    # ---- body (16,16 .. 40,32)
    fill(16, 16, 40, 32, skin, 5)
    # tattered hem + chest tear, using the front face (20,20 .. 28,32)
    for x in range(20, 28):
        px[x, 31] = skin_dark
        if rnd.random() < 0.4:
            px[x, 30] = skin_dark
    for y in range(22, 30):
        if rnd.random() < 0.3:
            px[23, y] = skin_dark
            px[24, y] = skin_dark

    # ---- right arm (40,16 .. 56,32), left arm (32,48 .. 48,64)
    fill(40, 16, 56, 32, skin, 5)
    fill(32, 48, 48, 64, skin, 5)
    # hands: pale and long
    fill(40, 28, 56, 32, face, 4)
    fill(32, 60, 48, 64, face, 4)

    # ---- right leg (0,16 .. 16,32), left leg (16,48 .. 32,64)
    fill(0, 16, 16, 32, skin_dark, 5)
    fill(16, 48, 32, 64, skin_dark, 5)
    # feet: bare and pale
    fill(0, 30, 16, 32, face, 4)
    fill(16, 62, 32, 64, face, 4)
    # glowing pinprick on each foot back is unnecessary; eyes already glow
    return img


def wanderer_eyes():
    """Alpha layer containing only the glowing eyes (head front face 8..16 x 8..16)."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()
    for x in (10, 11, 13, 14):
        px[x, 10] = (200, 250, 255, 255)
        px[x, 11] = (150, 230, 255, 210)
    px[10, 9] = (120, 210, 255, 120)
    px[14, 9] = (120, 210, 255, 120)
    return img


def noise_block(base, amount, seed, stripes=0, seams=None, grout=None):
    """Generic 16x16 noisy block face with optional stripes/grout."""
    rnd = random.Random(seed)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-amount, amount)
            c = [base[i] + v for i in range(3)]
            if stripes and x % stripes == 0:
                c = [v2 * 0.92 for v2 in c]
            if seams and (x in (0, 15) or y in (0, 15)):
                c = [v2 * 0.8 for v2 in c]
            px[x, y] = (clamp(c[0]), clamp(c[1]), clamp(c[2]), 255)
    if grout:
        for y in range(16):
            for x in range(16):
                if x % grout == 0 or y % grout == 0:
                    r, g, b, _ = px[x, y]
                    px[x, y] = (clamp(r * 0.78), clamp(g * 0.78), clamp(b * 0.8), 255)
    return img


def supply_crate():
    img = noise_block((140, 106, 62), 8, 601, stripes=4)
    d = ImageDraw.Draw(img)
    # metal corners + a stencilled line
    for (x, y) in ((0, 0), (15, 0), (0, 15), (15, 15)):
        d.rectangle([x - 1, y - 1, x + 1, y + 1], fill=(90, 90, 96, 255))
    d.rectangle([2, 2, 13, 13], outline=(88, 64, 34, 255))
    d.line([3, 7, 12, 7], fill=(216, 200, 150, 255))
    d.line([3, 9, 12, 9], fill=(216, 200, 150, 255))
    d.text((4, 4), "?", fill=(240, 230, 190, 255))
    return img


def rusty_wall():
    rnd = random.Random(711)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-14, 14)
            r = 122 + v + (12 if rnd.random() < 0.12 else 0)
            g = 82 + v * 0.8
            b = 52 + v * 0.6
            px[x, y] = (clamp(r), clamp(g), clamp(b), 255)
    # rust drips
    for _ in range(6):
        x = rnd.randrange(16)
        length = rnd.randrange(4, 12)
        for y in range(length):
            r, g, b, _ = px[x, y]
            px[x, y] = (clamp(r * 0.82), clamp(g * 0.7), clamp(b * 0.65), 255)
    return img


def metal_pipe():
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            # two horizontal pipes
            if 2 <= y <= 6:
                base = 120 + (y - 2) * 8
                px[x, y] = (clamp(base), clamp(base + 6), clamp(base + 10), 255)
            elif 9 <= y <= 13:
                base = 96 + (y - 9) * 6
                px[x, y] = (clamp(base), clamp(base + 4), clamp(base + 8), 255)
            elif 7 <= y <= 8 or y == 14:
                px[x, y] = (44, 44, 48, 255)
            else:
                v = 70 + ((x * 7) % 13)
                px[x, y] = (clamp(v), clamp(v), clamp(v + 4), 255)
    return img


def office_wall():
    return noise_block((214, 212, 204), 5, 811, seams=True)


def office_carpet():
    return noise_block((118, 120, 124), 9, 812, stripes=2)


def cubicle_panel():
    return noise_block((146, 152, 158), 6, 813, grout=4)


def hotel_carpet():
    rnd = random.Random(921)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-8, 8)
            px[x, y] = (clamp(118 + v), clamp(30 + v * 0.5), clamp(38 + v * 0.5), 255)
    d = ImageDraw.Draw(img)
    # gold diamond motif
    for (cx, cy) in ((5, 5), (12, 12)):
        d.line([cx, cy - 2, cx + 2, cy, cx, cy + 2, cx - 2, cy, cx, cy - 2], fill=(196, 158, 76, 255))
    return img


def hotel_wall():
    rnd = random.Random(922)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-5, 5)
            c = [124 + v, 96 + v * 0.9, 62 + v * 0.8]
            if x % 4 == 0:
                c = [v2 * 0.86 for v2 in c]
            if y % 8 == 0:
                c = [v2 * 0.8 for v2 in c]
            px[x, y] = (clamp(c[0]), clamp(c[1]), clamp(c[2]), 255)
    d = ImageDraw.Draw(img)
    for y in (3, 11):
        d.line([1, y, 14, y], fill=(168, 140, 86, 255))
    return img


def hotel_panel():
    img = noise_block((120, 84, 48), 6, 923, stripes=4)
    d = ImageDraw.Draw(img)
    for y in range(0, 16, 4):
        d.line([0, y, 15, y], fill=(92, 62, 34, 255))
    return img


def pool_tile():
    rnd = random.Random(1001)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-4, 4)
            if x % 4 == 0 or y % 4 == 0:
                c = (176 + v, 194 + v, 198 + v)
            else:
                c = (222 + v, 236 + v, 238 + v)
            px[x, y] = (clamp(c[0]), clamp(c[1]), clamp(c[2]), 255)
    return img


def sunlamp():
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                px[x, y] = (206, 206, 198, 255)
            else:
                d = abs(x - 7.5) + abs(y - 7.5)
                v = 255 - int(d * 1.6)
                px[x, y] = (clamp(v), clamp(v), clamp(v - 6), 255)
    return img


def void_block(base):
    return noise_block(base, 2, 1101, seams=True)



def reality_tear():
    """A wound in reality: a dark block split by one jagged, glowing rift.

    Single frame on purpose - a stacked animation strip without a matching .mcmeta
    gets squashed into every face and reads as a broken texture.
    """
    rnd = random.Random(1717)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = 13 + rnd.uniform(-5, 7)
            px[x, y] = (clamp(v), clamp(v * 0.94), clamp(v * 0.88), 255)
    rift = [8, 7, 8, 9, 8, 7, 7, 8, 8, 9, 8, 7, 8, 8, 7, 8]
    for y, centre in enumerate(rift):
        for dx in (-2, -1, 0, 1, 2):
            x = centre + dx
            if not 0 <= x < 16:
                continue
            if dx == 0:
                px[x, y] = (255, 232, 158, 255)
            elif abs(dx) == 1:
                px[x, y] = (206, 152, 58, 255)
            elif abs(dx) == 2 and rnd.random() < 0.5:
                px[x, y] = (110, 74, 26, 255)
    for _ in range(7):
        x = rnd.choice(rift) + rnd.choice((-3, 3))
        y = rnd.randrange(16)
        if 0 <= x < 16:
            px[x, y] = (255, 244, 200, 255)
    return img


def level_door():
    img = noise_block((54, 52, 58), 5, 1201)
    d = ImageDraw.Draw(img)
    d.rectangle([2, 1, 13, 14], outline=(96, 96, 104, 255))
    d.rectangle([4, 3, 11, 12], fill=(36, 36, 42, 255))
    # glowing seam
    d.line([4, 8, 11, 8], fill=(255, 214, 94, 255))
    d.line([4, 7, 11, 7], fill=(180, 140, 50, 255))
    d.point((12, 9), fill=(255, 240, 170, 255))
    return img


def runner_egg():
    img = new_img()
    d = ImageDraw.Draw(img)
    d.ellipse([4, 2, 11, 14], fill=(42, 16, 16, 255), outline=(20, 8, 8, 255))
    for (x, y) in ((6, 5), (9, 6), (7, 9), (10, 10), (6, 12), (8, 7)):
        d.point((x, y), fill=(255, 96, 64, 255))
    for (x, y) in ((8, 5), (7, 8), (9, 11)):
        d.point((x, y), fill=(255, 220, 120, 255))
    return img



def smiler_face():
    """A grin in the dark: black void with two glowing eyes and a wide row of teeth."""
    rnd = random.Random(424242)
    img = Image.new("RGBA", (16, 16), (6, 6, 8, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = rnd.uniform(-3, 3)
            px[x, y] = (clamp(8 + v), clamp(8 + v), clamp(10 + v), 255)
    # eyes
    for (x, y) in ((4, 6), (5, 6), (4, 7), (5, 7), (10, 6), (11, 6), (10, 7), (11, 7)):
        img.putpixel((x, y), (230, 245, 255, 255))
    for (x, y) in ((4, 6), (11, 6)):
        img.putpixel((x, y), (255, 255, 255, 255))
    # grin: a wide arc of teeth
    teeth = [(3, 10), (4, 11), (5, 11), (6, 12), (7, 12), (8, 12), (9, 12), (10, 11), (11, 11), (12, 10)]
    for (x, y) in teeth:
        img.putpixel((x, y), (240, 240, 225, 255))
        img.putpixel((x, y - 1), (120, 20, 20, 255))
    for (x, y) in ((2, 9), (13, 9)):
        img.putpixel((x, y), (150, 30, 30, 255))
    return img


def hound_sheet():
    """64x32 mangy dark hide."""
    rnd = random.Random(5150)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 255))
    px = img.load()
    for y in range(32):
        for x in range(64):
            v = rnd.uniform(-10, 10)
            px[x, y] = (clamp(46 + v), clamp(36 + v * 0.8), clamp(32 + v * 0.7), 255)
    # pale spine stripe and a few scars so any UV lands somewhere plausible
    for x in range(0, 64, 2):
        px[x, 4] = (92, 78, 66, 255)
    for i in range(12):
        x, y = rnd.randrange(64), rnd.randrange(32)
        px[x, y] = (clamp(90 + rnd.uniform(-20, 20)), clamp(20 + rnd.uniform(-10, 10)), 20, 255)
    return img


def deathmoth_sheet():
    rnd = random.Random(6161)
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 255))
    px = img.load()
    for y in range(32):
        for x in range(32):
            v = rnd.uniform(-8, 8)
            px[x, y] = (clamp(148 + v), clamp(140 + v), clamp(120 + v), 255)
    # dark wing veins
    for i in range(4):
        x = 3 + i * 7
        for y in range(16, 32):
            px[x, y] = (74, 66, 54, 255)
    # skull-ish markings
    px[6, 4] = px[7, 4] = (250, 250, 240, 255)
    px[6, 20] = px[7, 20] = (250, 250, 240, 255)
    return img


def humanoid_variant(seed, skin, cloth, face_color, eye_color, height_shift=0):
    """Reuses the wanderer UV layout with different colours."""
    rnd = random.Random(seed)
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    px = img.load()

    def fill(x0, y0, x1, y1, color, noise=6):
        for y in range(y0, y1):
            for x in range(x0, x1):
                v = rnd.uniform(-noise, noise)
                px[x, y] = (clamp(color[0] + v), clamp(color[1] + v), clamp(color[2] + v), 255)

    def rect(x0, y0, x1, y1, color):
        for y in range(y0, y1):
            for x in range(x0, x1):
                px[x, y] = color

    fill(0, 0, 32, 16, cloth)          # head sides/back
    fill(8, 0, 16, 8, cloth)           # hair
    fill(8, 8, 16, 16, face_color)     # face
    fill(0, 8, 8, 16, cloth)
    fill(24, 8, 32, 16, cloth)
    # blank face: no mouth, two dots
    rect(10, 10, 12, 12, eye_color)
    rect(14, 10, 16, 12, eye_color)
    fill(16, 16, 40, 32, skin)         # body
    fill(40, 16, 56, 32, skin)         # right arm
    fill(32, 48, 48, 64, skin)         # left arm
    fill(0, 16, 16, 32, cloth)         # legs
    fill(16, 48, 32, 64, cloth)
    fill(40, 28, 56, 32, face_color)   # hands
    fill(32, 60, 48, 64, face_color)
    fill(0, 30, 16, 32, cloth)         # shoes
    fill(16, 62, 32, 64, cloth)
    return img


def faceling_sheet():
    return humanoid_variant(7001, (188, 182, 168, 255), (126, 122, 110, 255),
                            (222, 216, 202, 255), (40, 40, 44, 255))


def beast_sheet():
    return humanoid_variant(7002, (58, 78, 58, 255), (26, 26, 30, 255),
                            (108, 130, 96, 255), (226, 60, 40, 255))


def spider_sheet():
    rnd = random.Random(8181)
    img = Image.new("RGBA", (64, 32), (0, 0, 0, 255))
    px = img.load()
    for y in range(32):
        for x in range(64):
            v = rnd.uniform(-8, 8)
            px[x, y] = (clamp(60 + v), clamp(52 + v), clamp(54 + v), 255)
    for (x, y) in ((9, 9), (10, 9), (13, 9), (14, 9), (8, 10), (15, 10)):
        px[x, y] = (210, 40, 40, 255)
    return img



def howler_sheet():
    """A person made of wire: dark metal, seams, and no face at all."""
    rnd = random.Random(9091)
    img = humanoid_variant(9090, (74, 74, 80, 255), (54, 54, 60, 255),
                           (46, 46, 50, 255), (110, 110, 118, 255))
    px = img.load()
    for _ in range(90):
        x, y = rnd.randrange(64), rnd.randrange(64)
        if px[x, y][3] == 0:
            continue
        v = rnd.choice((150, 170, 190, 120))
        px[x, y] = (v, v, v + 8, 255)
    return img


def meg_operative_sheet():
    return humanoid_variant(9201, (44, 44, 50, 255), (196, 112, 32, 255),
                            (222, 194, 166, 255), (60, 48, 38, 255))


def bntg_trader_sheet():
    return humanoid_variant(9301, (48, 48, 54, 255), (32, 132, 142, 255),
                            (210, 190, 170, 255), (54, 46, 40, 255))


def outpost_sign(meg):
    img = new_img((0, 0, 0, 255))
    d = ImageDraw.Draw(img)
    base = (232, 196, 62) if meg else (46, 176, 188)
    d.rectangle([0, 0, 15, 15], fill=base, outline=(24, 24, 24, 255))
    d.rectangle([1, 1, 14, 14], outline=(60, 60, 60, 255))
    d.text((3, 4), "MEG" if meg else "BNTG", fill=(20, 20, 24, 255))
    # a little lamp glow at the bottom so it reads as a marker
    d.rectangle([6, 12, 9, 14], fill=(255, 250, 220, 255))
    return img


def skin_stealer_sheet():
    """Looks like a person until it doesn't: pale, stitched, red eyes."""
    img = humanoid_variant(9401, (92, 74, 70, 255), (58, 52, 50, 255),
                           (214, 196, 184, 255), (232, 48, 40, 255))
    px = img.load()
    # stitches across the face
    for x in range(8, 16):
        px[x, 12] = (60, 20, 20, 255) if x % 2 == 0 else (250, 240, 230, 255)
    # a seam down the chest
    for y in range(18, 30, 2):
        px[23, y] = (250, 240, 230, 255)
    return img


def meg_badge():
    img = new_img()
    d = ImageDraw.Draw(img)
    d.ellipse([3, 3, 12, 12], fill=(232, 196, 62, 255), outline=(90, 70, 20, 255))
    d.ellipse([5, 5, 10, 10], fill=(40, 36, 20, 255))
    d.text((6, 6), "M", fill=(240, 220, 120, 255))
    d.point((5, 14), fill=(255, 255, 255, 255))
    return img


def glowstick_light_tex():
    """A glowstick standing on the floor: small bright stick, faint halo."""
    img = new_img()
    px = img.load()
    # halo
    for (x, y) in ((5, 12), (6, 11), (9, 11), (10, 12), (6, 13), (9, 13), (7, 14), (8, 14)):
        px[x, y] = (60, 220, 200, 60)
    # stick body (bottom 7 px)
    for y in range(9, 16):
        px[7, y] = (120, 246, 226, 255)
        px[8, y] = (40, 200, 180, 255)
    # hot tip and cap
    for x in range(6, 10):
        px[x, 9] = (225, 255, 250, 255)
    px[7, 8] = (240, 255, 252, 255)
    px[8, 8] = (200, 255, 245, 255)
    return img


def flashlight():
    """A chunky handheld torch pointing up-right, with a bright lens."""
    img = new_img()
    d = ImageDraw.Draw(img)
    body = (58, 58, 64, 255)
    body_light = (92, 92, 100, 255)
    grip = (36, 36, 40, 255)
    lens = (250, 240, 190, 255)
    glow = (255, 252, 224, 255)

    # handle (bottom-left) up to the head
    d.polygon([(3, 13), (5, 15), (9, 11), (7, 9)], fill=body, outline=grip)
    d.polygon([(4, 13), (5, 14), (9, 10), (8, 9)], fill=body_light)
    # head
    d.polygon([(8, 9), (10, 11), (14, 7), (12, 5)], fill=body, outline=grip)
    # lens face
    d.polygon([(12, 5), (14, 7), (15, 6), (13, 4)], fill=lens, outline=glow)
    d.point((13, 5), fill=glow)
    # switch
    d.rectangle([5, 11, 6, 11], fill=(210, 60, 50, 255))
    # beam hint
    for (x, y) in ((15, 4), (14, 3), (15, 3)):
        img.putpixel((x, y), (255, 250, 210, 120))
    return img


def steel_wall():
    """Brushed steel panel with rivets and a weld seam."""
    rnd = random.Random(5501)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            v = 120 + rnd.uniform(-8, 8) + (y % 4) * 2
            px[x, y] = (clamp(v), clamp(v + 2), clamp(v + 6), 255)
    for y in range(16):
        px[7, y] = (86, 88, 94, 255)
    for (x, y) in ((2, 2), (13, 2), (2, 13), (13, 13), (2, 7), (13, 7)):
        px[x, y] = (168, 170, 178, 255)
    return img


def cable():
    """A bundle of dark cables taped together."""
    rnd = random.Random(5601)
    img = new_img((0, 0, 0, 255))
    px = img.load()
    for y in range(16):
        for x in range(16):
            strand = (x + y) % 5
            shade = 34 + strand * 10 + rnd.uniform(-4, 4)
            px[x, y] = (clamp(shade), clamp(shade + 2), clamp(shade + 8), 255)
    for x in (3, 8, 13):
        for y in range(16):
            px[x, y] = (168, 150, 60, 255)   # tape
    return img


def logo():
    """128x128 mod logo in the wallpaper palette."""
    img = Image.new("RGBA", (128, 128), (198, 178, 74, 255))
    px = img.load()
    rnd = random.Random(1)
    for y in range(128):
        for x in range(128):
            v = rnd.uniform(-8, 8)
            c = [198 + v, 178 + v, 74 + v]
            if (x // 8) % 2 == 0:
                c = [min(255, v2 * 1.03) for v2 in c]
            px[x, y] = (clamp(c[0]), clamp(c[1]), clamp(c[2]), 255)
    d = ImageDraw.Draw(img)
    f1 = ImageFont.load_default(size=26)
    f2 = ImageFont.load_default(size=13)
    d.text((64, 44), "THE", font=f2, fill=(40, 34, 10, 255), anchor="mm")
    d.text((64, 66), "BACKROOMS", font=f1, fill=(40, 34, 10, 255), anchor="mm")
    # a dark door-less void rectangle
    d.rectangle([52, 86, 76, 112], fill=(24, 22, 12, 255))
    return img


def main():
    save(wallpaper(), BLOCKS, "yellow_wallpaper.png")
    save(wallpaper(damp=True), BLOCKS, "damp_wallpaper.png")
    save(carpet(), BLOCKS, "musty_carpet.png")
    save(carpet(damp=True), BLOCKS, "damp_carpet.png")
    save(ceiling_tile(), BLOCKS, "ceiling_tile.png")
    save(lamp(), BLOCKS, "fluorescent_lamp.png")
    save(reality_tear(), BLOCKS, "reality_tear.png")

    save(noise_block((150, 150, 148), 8, 500, seams=True), BLOCKS, "concrete_floor.png")
    save(noise_block((164, 164, 160), 7, 501, stripes=8, seams=True), BLOCKS, "concrete_wall.png")
    save(supply_crate(), BLOCKS, "supply_crate.png")
    save(rusty_wall(), BLOCKS, "rusty_wall.png")
    save(metal_pipe(), BLOCKS, "metal_pipe.png")
    save(office_wall(), BLOCKS, "office_wall.png")
    save(office_carpet(), BLOCKS, "office_carpet.png")
    save(cubicle_panel(), BLOCKS, "cubicle_panel.png")
    save(hotel_carpet(), BLOCKS, "hotel_carpet.png")
    save(hotel_wall(), BLOCKS, "hotel_wall.png")
    save(hotel_panel(), BLOCKS, "hotel_panel.png")
    save(pool_tile(), BLOCKS, "pool_tile.png")
    save(sunlamp(), BLOCKS, "sunlamp.png")
    save(noise_block((48, 48, 50), 6, 1000, seams=True), BLOCKS, "run_wall.png")
    save(steel_wall(), BLOCKS, "steel_wall.png")
    save(cable(), BLOCKS, "cable.png")
    save(void_block((242, 242, 238)), BLOCKS, "void_white.png")
    save(void_block((16, 16, 18)), BLOCKS, "void_black.png")
    save(level_door(), BLOCKS, "level_door.png")
    save(glowstick_light_tex(), BLOCKS, "glowstick_light.png")

    save(almond_water(), ITEMS, "almond_water.png")
    save(glowstick(), ITEMS, "glowstick.png")
    save(flashlight(), ITEMS, "flashlight.png")
    save(backrooms_echo(), ITEMS, "backrooms_echo.png")
    save(rift_cutter(), ITEMS, "rift_cutter.png")
    save(spawn_egg(), ITEMS, "wanderer_spawn_egg.png")
    save(runner_egg(), ITEMS, "runner_spawn_egg.png")
    save(humanoid_sheet(), ENTITIES, "wanderer.png")
    save(wanderer_eyes(), ENTITIES, "wanderer_eyes.png")
    save(smiler_face(), ENTITIES, "smiler.png")
    save(hound_sheet(), ENTITIES, "hound.png")
    save(deathmoth_sheet(), ENTITIES, "deathmoth.png")
    save(faceling_sheet(), ENTITIES, "faceling.png")
    save(beast_sheet(), ENTITIES, "beast.png")
    save(spider_sheet(), ENTITIES, "crawler.png")
    save(howler_sheet(), ENTITIES, "howler.png")
    save(meg_operative_sheet(), ENTITIES, "meg_operative.png")
    save(bntg_trader_sheet(), ENTITIES, "bntg_trader.png")
    save(outpost_sign(True), BLOCKS, "outpost_beacon_meg.png")
    save(outpost_sign(False), BLOCKS, "outpost_beacon_bntg.png")
    save(skin_stealer_sheet(), ENTITIES, "skin_stealer.png")
    save(meg_badge(), ITEMS, "meg_badge.png")
    save(logo(), RES, "logo.png")
    print("textures written to", ASSETS)


if __name__ == "__main__":
    main()
