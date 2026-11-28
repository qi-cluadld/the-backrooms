"""Renders the mod icon: a one-point-perspective Backrooms corridor.

Outputs:
  docs/icon.png        512x512  (Modrinth project icon)
  docs/icon-1024.png  1024x1024 (source)
  src/main/resources/logo.png  128x128 (shown in the mod list)
"""
import os
import random
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src", "main", "resources")
DOCS = os.path.join(ROOT, "docs")

WALL = (201, 180, 76)
WALL_FAR = (176, 156, 62)
WALL_STRIPE = (162, 143, 52)
CARPET = (94, 72, 39)
CARPET_DARK = (66, 50, 27)
CEIL = (146, 142, 122)
CEIL_FAR = (120, 117, 100)
LIGHT = (253, 251, 240)
VOID = (8, 8, 9)


def lerp(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def corridor(size, vp_y_ratio=0.45):
    s = size
    img = Image.new("RGB", (s, s), VOID)
    draw = ImageDraw.Draw(img)
    vx, vy = s / 2, s * vp_y_ratio

    # ---- far wall rectangle (the end of the corridor)
    bw, bh = s * 0.30, s * 0.24
    bx0, bx1 = vx - bw / 2, vx + bw / 2
    by0, by1 = vy - bh / 2, vy + bh / 2
    draw.rectangle([bx0, by0, bx1, by1], fill=WALL_FAR)

    # ---- left and right walls
    draw.polygon([(0, 0), (bx0, by0), (bx0, by1), (0, s)], fill=WALL)
    draw.polygon([(s, 0), (bx1, by0), (bx1, by1), (s, s)], fill=WALL)

    # wallpaper stripes: vertical on screen, shrinking toward the far wall
    stripes = 11
    for i in range(stripes + 1):
        t = i / stripes
        if t in (0.0, 1.0):
            continue
        x_left = 0 + (bx0 - 0) * t
        y_top = 0 + (by0 - 0) * t
        y_bottom = s + (by1 - s) * t
        width = max(1, int(s * 0.005 * (1.0 - 0.45 * t)))
        draw.line([(x_left, y_top), (x_left, y_bottom)], fill=WALL_STRIPE, width=width)
        x_right = s + (bx1 - s) * t
        draw.line([(x_right, y_top), (x_right, y_bottom)], fill=WALL_STRIPE, width=width)

    # ---- floor: carpet with perspective seams
    draw.polygon([(0, s), (bx0, by1), (bx1, by1), (s, s)], fill=CARPET)
    for i in range(1, 9):
        t = i / 9
        x_out = 0 + (s - 0) * t
        x_in = bx0 + (bx1 - bx0) * t
        draw.line([(x_out, s), (x_in, by1)], fill=CARPET_DARK, width=max(1, int(s * 0.0035)))
    for t in (0.30, 0.55, 0.75, 0.88):
        y = s + (by1 - s) * t
        half = (s / 2) + (bw / 2 - s / 2) * t
        draw.line([(vx - half, y), (vx + half, y)], fill=CARPET_DARK, width=max(1, int(s * 0.0025)))

    # ---- ceiling
    draw.polygon([(0, 0), (bx0, by0), (bx1, by0), (s, 0)], fill=CEIL)
    # panel seams in perspective
    for t in (0.30, 0.55, 0.78):
        y = 0 + (by0 - 0) * t
        half = (s / 2) + (bw / 2 - s / 2) * t
        draw.line([(vx - half, y), (vx + half, y)], fill=CEIL_FAR, width=max(1, int(s * 0.0025)))

    # fluorescent panels: framed trapezoids running away from the viewer
    for t0, t1 in ((0.10, 0.20), (0.30, 0.38), (0.50, 0.56), (0.68, 0.72)):
        y0 = (by0) * t0
        y1 = (by0) * t1
        w0 = bw * (0.16 + 0.5 * t0)
        w1 = bw * (0.16 + 0.5 * t1)
        pad = max(1, int(s * 0.004))
        # metal frame
        draw.polygon([(vx - w0 - pad, y0 - pad), (vx + w0 + pad, y0 - pad),
                      (vx + w1 + pad, y1 + pad), (vx - w1 - pad, y1 + pad)], fill=(92, 90, 82))
        draw.polygon([(vx - w0, y0), (vx + w0, y0), (vx + w1, y1), (vx - w1, y1)], fill=LIGHT)
        # hot core
        draw.polygon([(vx - w0 * 0.7, y0 + pad), (vx + w0 * 0.7, y0 + pad),
                      (vx + w1 * 0.7, y1 - pad), (vx - w1 * 0.7, y1 - pad)], fill=(255, 255, 252))

    # ---- far doorway
    door_w, door_h = bw * 0.30, bh * 0.82
    dx0, dx1 = vx - door_w / 2, vx + door_w / 2
    dy0, dy1 = by1 - door_h, by1
    draw.rectangle([dx0, dy0, dx1, dy1], fill=VOID)
    frame = max(2, int(s * 0.005))
    draw.rectangle([dx0 - frame, dy0 - frame, dx1 + frame, by1],
                   outline=(240, 226, 158), width=frame)

    # light spilling from the doorway onto the carpet
    for i in range(10):
        t = i / 10
        y = by1 + (s - by1) * (t * 0.30)
        half = door_w * (0.5 + t * 2.6)
        draw.line([(vx - half, y), (vx + half, y)],
                  fill=lerp(CARPET, (168, 146, 92), 0.30 * (1 - t)), width=max(1, int(s * 0.004)))

    # ---- a little dirt along the wall/floor join
    for x in range(0, s, max(4, int(s * 0.02))):
        y = s + (by1 - s) * 0.02
        draw.point((x, y), fill=CARPET_DARK)

    return img


def add_grain(img, amount=5):
    rnd = random.Random(20260101)
    px = img.load()
    w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b = px[x, y]
            n = rnd.uniform(-amount, amount)
            px[x, y] = (max(0, min(255, int(r + n))), max(0, min(255, int(g + n))),
                        max(0, min(255, int(b + n))))
    return img


def add_vignette(img, strength=0.55):
    w, h = img.size
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.ellipse([-w * 0.30, -h * 0.30, w * 1.30, h * 1.30], fill=255)
    mask = mask.filter(ImageFilter.GaussianBlur(w * 0.09))
    dark = Image.new("RGB", (w, h), (0, 0, 0))
    return Image.composite(img, dark, mask.point(lambda v: 255 - int((255 - v) * strength)))


def main():
    big = corridor(1024)
    big = add_grain(big, 4)
    big = add_vignette(big, 0.40)
    big.save(os.path.join(DOCS, "icon-1024.png"))
    big.resize((512, 512), Image.LANCZOS).save(os.path.join(DOCS, "icon.png"))

    small = corridor(128)
    small = add_vignette(small, 0.30)
    small.save(os.path.join(RES, "logo.png"))
    print("wrote docs/icon.png, docs/icon-1024.png, src/main/resources/logo.png")


if __name__ == "__main__":
    main()
