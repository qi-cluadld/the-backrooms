"""Renders the mod icon by ray casting a textured Backrooms corridor.

Uses the mod's own 16x16 textures (wallpaper, carpet, ceiling tile, lamp) so the icon
matches the in-game look. Outputs docs/icon.png (512), docs/icon-1024.png, and the
128x128 logo shipped in the jar.
"""
import os
import numpy as np
from PIL import Image, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src", "main", "resources")
DOCS = os.path.join(ROOT, "docs")
TEX = os.path.join(RES, "assets", "thebackrooms", "textures", "block")

# corridor dimensions in blocks
WIDTH = 2.6
HEIGHT = 2.75
DEPTH = 9.5
EYE = 1.62
PITCH = np.radians(0.5)
FOV = np.radians(74.0)

LAMPS = [(0.0, HEIGHT - 0.06, z) for z in (2.9, 5.4, 7.9)]


def load(name):
    img = Image.open(os.path.join(TEX, name)).convert("RGB")
    arr = np.asarray(img, dtype=np.float32) / 255.0
    return arr


def sample(tex, u, v):
    h, w = tex.shape[:2]
    i = np.floor(u * w).astype(np.int64) % w
    j = np.floor(v * h).astype(np.int64) % h
    return tex[j, i]


def render(size):
    tex_wall = load("yellow_wallpaper.png")
    tex_floor = load("musty_carpet.png")
    tex_ceil = load("ceiling_tile.png")
    tex_lamp = load("fluorescent_lamp.png")

    xs = np.linspace(-1.0, 1.0, size, dtype=np.float32)
    ys = np.linspace(1.0, -1.0, size, dtype=np.float32)
    gx, gy = np.meshgrid(xs, ys)

    tan_half = np.tan(FOV / 2.0)
    dx = gx * tan_half
    dy = gy * tan_half
    roll = np.radians(0.9)
    cr, sr = np.cos(roll), np.sin(roll)
    dx, dy = dx * cr - dy * sr, dx * sr + dy * cr
    dz = np.ones_like(dx)
    # pitch the camera up a little
    cp, sp = np.cos(PITCH), np.sin(PITCH)
    ry = dy * cp - dz * sp
    rz = dy * sp + dz * cp
    dirs = np.stack([dx, ry, rz], axis=-1)
    norm = np.linalg.norm(dirs, axis=-1, keepdims=True)
    dirs = dirs / norm

    # candidate planes: floor, ceiling, left wall, right wall, back wall
    t = np.full((size, size, 5), np.inf, dtype=np.float32)
    with np.errstate(divide="ignore", invalid="ignore"):
        t[:, :, 0] = np.where(dirs[:, :, 1] < -1e-6, (0.0 - EYE) / dirs[:, :, 1], np.inf)
        t[:, :, 1] = np.where(dirs[:, :, 1] > 1e-6, (HEIGHT - EYE) / dirs[:, :, 1], np.inf)
        t[:, :, 2] = np.where(dirs[:, :, 0] < -1e-6, (-WIDTH / 2) / dirs[:, :, 0], np.inf)
        t[:, :, 3] = np.where(dirs[:, :, 0] > 1e-6, (WIDTH / 2) / dirs[:, :, 0], np.inf)
        t[:, :, 4] = np.where(dirs[:, :, 2] > 1e-6, DEPTH / dirs[:, :, 2], np.inf)

    # keep only hits inside the corridor box
    for k in range(5):
        p = dirs * t[:, :, k:k + 1]
        x, y, z = p[:, :, 0], EYE + p[:, :, 1], p[:, :, 2]
        inside = (np.abs(x) <= WIDTH / 2 + 1e-4) & (y >= -1e-4) & (y <= HEIGHT + 1e-4) \
                 & (z >= 0) & (z <= DEPTH + 1e-4)
        t[:, :, k] = np.where(inside & (t[:, :, k] > 0.02), t[:, :, k], np.inf)

    which = np.argmin(t, axis=-1)
    best = np.take_along_axis(t, which[:, :, None], axis=-1)[:, :, 0]
    best = np.where(np.isfinite(best), best, DEPTH * 3)

    p = dirs * best[:, :, None]
    px_ = p[:, :, 0]
    py_ = EYE + p[:, :, 1]
    pz_ = p[:, :, 2]

    # ---- albedo per surface
    albedo = np.zeros((size, size, 3), dtype=np.float32)
    normal = np.zeros((size, size, 3), dtype=np.float32)
    emissive = np.zeros((size, size, 3), dtype=np.float32)

    floor = which == 0
    ceil = which == 1
    left = which == 2
    right = which == 3
    back = which == 4

    def put(mask, tex, u, v):
        albedo[mask] = sample(tex, u, v)

    put(floor, tex_floor, (px_[floor] + WIDTH / 2) / 0.95, pz_[floor] / 0.95)
    albedo[floor] *= 0.80
    normal[floor] = (0, 1, 0)
    put(ceil, tex_ceil, (px_[ceil] + WIDTH / 2) / 2.4, pz_[ceil] / 2.4)
    normal[ceil] = (0, -1, 0)
    put(left, tex_wall, pz_[left] / 1.15, (HEIGHT - py_[left]) / 1.15)
    normal[left] = (1, 0, 0)
    put(right, tex_wall, pz_[right] / 1.15, (HEIGHT - py_[right]) / 1.15)
    normal[right] = (-1, 0, 0)
    put(back, tex_wall, (px_[back] + WIDTH / 2) / 1.15, (HEIGHT - py_[back]) / 1.15)
    normal[back] = (0, 0, -1)

    # ---- ceiling light fixtures: emissive quads
    for lx, ly, lz in LAMPS:
        half_w, half_d = 0.50, 0.62
        on_lamp = ceil & (np.abs(px_ - lx) < half_w) & (np.abs(pz_ - lz) < half_d)
        albedo[on_lamp] = sample(tex_lamp, (px_[on_lamp] + half_w) / (2 * half_w),
                                 (pz_[on_lamp] - (lz - half_d)) / (2 * half_d))
        emissive[on_lamp] = np.float32(1.6)

    # ---- the doorway at the end of the corridor
    in_door = back & (np.abs(px_) < 0.56) & (py_ < 2.12)
    albedo[in_door] = np.float32(0.010)
    # a little light bleeding out of the doorway, strongest at the bottom
    door_glow = np.clip(1.0 - py_[in_door] / 2.12, 0.0, 1.0) ** 2
    emissive[in_door] = (door_glow[:, None] * np.array([0.055, 0.048, 0.030], dtype=np.float32))
    # faint warm spill around the door frame
    frame = back & (np.abs(px_) < 0.64) & (py_ < 2.20) & ~in_door
    albedo[frame] *= 0.85

    # ---- low-frequency grime/staining
    rng_grime = np.random.default_rng(1919)
    small = rng_grime.random((7, 7)).astype(np.float32)
    grime_img = Image.fromarray((small * 255).astype(np.uint8)).resize((size, size), Image.BICUBIC)
    grime = np.asarray(grime_img, dtype=np.float32) / 255.0
    small2 = rng_grime.random((13, 13)).astype(np.float32)
    grime2_img = Image.fromarray((small2 * 255).astype(np.uint8)).resize((size, size), Image.BICUBIC)
    grime2 = np.asarray(grime2_img, dtype=np.float32) / 255.0
    field = (0.86 + 0.16 * grime + 0.06 * grime2)[:, :, None]
    albedo = albedo * field

    # ---- lighting
    light = np.full((size, size, 3), 0.085, dtype=np.float32)
    for lx, ly, lz in LAMPS:
        lvec = np.stack([lx - px_, ly - py_, lz - pz_], axis=-1)
        d2 = np.einsum("ijk,ijk->ij", lvec, lvec)
        d = np.sqrt(np.maximum(d2, 1e-4))
        ndotl = np.clip(np.einsum("ijk,ijk->ij", normal, lvec / d[:, :, None]), 0.0, 1.0)
        # soften the falloff and give the lamp a warm white colour
        contrib = (2.6 * ndotl / (1.0 + 0.55 * d2))[:, :, None] * np.array([1.0, 0.97, 0.86])
        light += contrib
    # lamps themselves are emissive
    color = albedo * light + emissive * np.array([1.30, 1.24, 1.02])

    # ---- distance fog
    fog = 0.055
    fog_color = np.array([0.045, 0.040, 0.030], dtype=np.float32)
    f = (1.0 - np.exp(-fog * best))[:, :, None]
    color = color * (1.0 - f) + fog_color * f

    # ---- ACES-ish tonemap + gamma
    x = color * 1.02
    color = (x * (2.51 * x + 0.03)) / (x * (2.43 * x + 0.59) + 0.14)
    color = np.clip(color, 0.0, 1.0) ** (1.0 / 2.2)

    # ---- bloom
    lum = color @ np.array([0.2126, 0.7152, 0.0722], dtype=np.float32)
    bright = np.clip(lum - 0.72, 0.0, None)
    bloom_src = (color * bright[:, :, None] * 3.0)
    bloom_img = Image.fromarray(np.clip(bloom_src * 255, 0, 255).astype(np.uint8))
    bloom_img = bloom_img.filter(ImageFilter.GaussianBlur(size * 0.012))
    bloom = np.asarray(bloom_img, dtype=np.float32) / 255.0
    color = np.clip(color + bloom * 0.40, 0.0, 1.0)

    # ---- vignette
    yy, xx = np.mgrid[0:size, 0:size].astype(np.float32)
    cx = cy = size / 2.0
    r = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2) / (size * 0.72)
    vig = np.clip(1.0 - 0.72 * np.clip(r, 0, 1) ** 2.0, 0.0, 1.0)[:, :, None]
    color *= vig

    # ---- grain
    rng = np.random.default_rng(20260101)
    color += rng.normal(0.0, 0.012, color.shape).astype(np.float32)
    color = np.clip(color, 0.0, 1.0)

    return Image.fromarray((color * 255).astype(np.uint8))


def main():
    big = render(1024)
    big.save(os.path.join(DOCS, "icon-1024.png"))
    big.resize((512, 512), Image.LANCZOS).save(os.path.join(DOCS, "icon.png"))
    big.resize((128, 128), Image.LANCZOS).save(os.path.join(RES, "logo.png"))
    print("wrote docs/icon.png, docs/icon-1024.png, src/main/resources/logo.png")


if __name__ == "__main__":
    main()
