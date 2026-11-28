import pathlib

# ---------- new reality tear texture ----------
p = pathlib.Path(r"D:\deepseek is mod\tools\gen_textures.py")
s = p.read_text(encoding="utf-8")

new_tex = '''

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

'''

s = s.replace("\ndef level_door():", new_tex + "\ndef level_door():")
s = s.replace('    save(glitch_animated(), BLOCKS, "reality_tear.png")',
              '    save(reality_tear(), BLOCKS, "reality_tear.png")')
p.write_text(s, encoding="utf-8")

# ---------- asset validator: catch squashed animation strips ----------
p = pathlib.Path(r"D:\deepseek is mod\tools\check_assets.py")
s = p.read_text(encoding="utf-8")
s = s.replace('''if problems:''', '''# ---- block textures: anything not 16x16 must ship a .mcmeta (animated strip)
try:
    from PIL import Image
    block_dir = os.path.join(BASE, "textures", "block")
    for name in sorted(os.listdir(block_dir)):
        if not name.endswith(".png"):
            continue
        path = os.path.join(block_dir, name)
        width, height = Image.open(path).size
        if (width, height) != (16, 16) and not os.path.isfile(path + ".mcmeta"):
            problems.append(f"{os.path.relpath(path, ROOT)}: {width}x{height} but has no .mcmeta "
                            f"(an animation strip will be squashed into every face)")
except ImportError:
    print("warning: Pillow not available, skipped texture size checks")

if problems:''')
p.write_text(s, encoding="utf-8")
print("patched")
