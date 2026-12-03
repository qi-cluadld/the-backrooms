"""Textures for Level 2015, the abandoned computer level.

Deliberately separate from gen_textures.py: that script rewrites every asset in
the mod (including the logo), and this level is new enough that it should not
force a full regeneration. Same output rules: 16x16 PNG, RGBA, deterministic.

Usage:  python tools/gen_level2015_textures.py
"""
import io
import os

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "thebackrooms",
                   "textures", "block")


def save(name, rgb):
    img = Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8), "RGB").convert("RGBA")
    img.save(os.path.join(OUT, name))
    print("wrote", name)


def noise(rng, size=16, amount=10.0):
    return rng.normal(0.0, amount, (size, size, 1))


def crt_wall():
    rng = np.random.default_rng(2015)
    base = np.zeros((16, 16, 3), np.float32)
    base[..., 0] = 196
    base[..., 1] = 184
    base[..., 2] = 158
    base += noise(rng, amount=7.0)
    # plastic panel seams
    base[0, :, :] -= 42
    base[:, 0, :] -= 34
    for x in (4, 8, 12):
        base[:, x, :] -= 6
    # vents in the lower half
    for y in range(11, 14):
        for x in range(3, 13, 2):
            base[y, x, :] -= 30
    # age stains
    for _ in range(5):
        x, y = rng.integers(0, 15), rng.integers(0, 15)
        for dx in range(2):
            for dy in range(2):
                if 0 <= x + dx < 16 and 0 <= y + dy < 16:
                    base[y + dy, x + dx, :] *= 0.86
    return base


def crt_screen():
    rng = np.random.default_rng(2016)
    img = np.zeros((16, 16, 3), np.float32)
    # CRT glass: dark with a blue glow, brighter in the middle
    for y in range(16):
        for x in range(16):
            glow = max(0.0, 1.0 - ((x - 8) ** 2 + (y - 8) ** 2) / 90.0)
            img[y, x] = (14 + 40 * glow, 26 + 70 * glow, 60 + 120 * glow)
    # a "window" title bar and two dialog lines, like an old desktop
    img[2, 3:13] = (90, 150, 235)
    img[3, 3] = (225, 235, 255)
    img[3, 12] = (225, 235, 255)
    img[7:9, 4:12] = (150, 190, 240)
    img[10, 4:10] = (120, 160, 220)
    img[11, 4:9] = (95, 135, 200)
    # scanlines
    img[1::2, :, :] *= 0.82
    img += noise(rng, amount=5.0)
    return img


def crt_floor():
    rng = np.random.default_rng(2017)
    base = np.zeros((16, 16, 3), np.float32)
    base[..., 0] = 118
    base[..., 1] = 112
    base[..., 2] = 100
    base += noise(rng, amount=9.0)
    for _ in range(70):
        x, y = rng.integers(0, 16), rng.integers(0, 16)
        base[y, x, :] += rng.normal(0, 22, 3)
    # dusty carpet seams every 8 blocks of the tile
    base[0, :, :] -= 20
    base[:, 0, :] -= 18
    base[8, :, :] -= 8
    return base


def desk_beige():
    rng = np.random.default_rng(2018)
    base = np.zeros((16, 16, 3), np.float32)
    base[..., 0] = 208
    base[..., 1] = 196
    base[..., 2] = 170
    base += noise(rng, amount=6.0)
    # fake wood grain
    for y in range(16):
        base[y, :, :] += np.sin(y * 0.9) * 5.0
    for _ in range(6):
        y = int(rng.integers(0, 16))
        base[y, :, :] -= 10
    # coffee ring on the corner
    for x, y in ((12, 12), (13, 12), (12, 13), (14, 13), (13, 14)):
        base[y, x] *= 0.72
    base[0, :, :] -= 16
    return base


def crt_monitor():
    rng = np.random.default_rng(2019)
    img = np.zeros((16, 16, 3), np.float32)
    # beige bezel
    img[:, :, 0] = 188
    img[:, :, 1] = 176
    img[:, :, 2] = 150
    img += noise(rng, amount=5.0)
    # screen area
    screen = np.zeros((12, 12, 3), np.float32)
    for y in range(12):
        for x in range(12):
            glow = max(0.0, 1.0 - ((x - 5.5) ** 2 + (y - 5.5) ** 2) / 44.0)
            screen[y, x] = (30 + 60 * glow, 70 + 110 * glow, 150 + 100 * glow)
    img[2:14, 2:14] = screen
    # taskbar and a cursor
    img[12, 2:14] = (220, 235, 255)
    img[13, 2:6] = (120, 170, 230)
    img[8, 6] = (250, 250, 255)
    # scanlines inside the screen
    img[3:14:2, 2:14] *= 0.85
    img[1, :, :] *= 0.8
    img[14, :, :] *= 0.8
    return img


def keyboard():
    rng = np.random.default_rng(2020)
    img = np.zeros((16, 16, 3), np.float32)
    img[:, :, :] = (46, 45, 50)
    img += noise(rng, amount=4.0)
    # key caps on a 4px grid
    for y in range(2, 14, 3):
        for x in range(1, 15, 3):
            img[y:y + 2, x:x + 2] = (86, 86, 94)
            img[y, x] = (108, 108, 116)
    img[14:, :, :] = (34, 34, 38)   # palm rest strip
    return img


def main():
    os.makedirs(OUT, exist_ok=True)
    save("crt_wall.png", crt_wall())
    save("crt_screen.png", crt_screen())
    save("crt_floor.png", crt_floor())
    save("desk_beige.png", desk_beige())
    save("crt_monitor.png", crt_monitor())
    save("keyboard.png", keyboard())


if __name__ == "__main__":
    main()
