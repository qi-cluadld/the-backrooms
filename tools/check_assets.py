"""Validates that every block/item model references a texture that ships in the jar.

Scans src/main/resources/assets/<ns> and reports:
  - model JSON whose "textures" point at a missing PNG
  - blockstate JSON whose model does not exist
  - item model whose layer0 texture is missing
Exits non-zero when anything is missing (handy in CI).
"""
import json
import os
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets")
NS = "thebackrooms"
BASE = os.path.join(ASSETS, NS)

problems = []


def tex_path(ref):
    if ":" in ref:
        namespace, path = ref.split(":", 1)
        if namespace != NS:
            return None  # vanilla textures are not our problem
        return os.path.join(BASE, "textures", path + ".png")
    return os.path.join(BASE, "textures", ref + ".png")


def model_path(ref):
    if ":" in ref:
        namespace, path = ref.split(":", 1)
        if namespace != NS:
            return None
        return os.path.join(BASE, "models", path + ".json")
    return os.path.join(BASE, "models", ref + ".json")


def walk(folder):
    for root, _dirs, files in os.walk(folder):
        for name in files:
            if name.endswith(".json"):
                yield os.path.join(root, name)


# ---- models: check every texture reference
for path in walk(os.path.join(BASE, "models")):
    with open(path, encoding="utf-8") as handle:
        data = json.load(handle)
    for key, ref in (data.get("textures") or {}).items():
        target = tex_path(ref)
        if target and not os.path.isfile(target):
            problems.append(f"{os.path.relpath(path, ROOT)}: texture {key}={ref} -> missing {os.path.relpath(target, ROOT)}")
    parent = data.get("parent")
    if parent:
        target = model_path(parent)
        if target and not os.path.isfile(target):
            problems.append(f"{os.path.relpath(path, ROOT)}: parent {parent} is missing")

# ---- blockstates: check the referenced models exist
for path in walk(os.path.join(BASE, "blockstates")):
    with open(path, encoding="utf-8") as handle:
        data = json.load(handle)
    for variant in (data.get("variants") or {}).values():
        entries = variant if isinstance(variant, list) else [variant]
        for entry in entries:
            ref = entry.get("model")
            if not ref:
                continue
            target = model_path(ref)
            if target and not os.path.isfile(target):
                problems.append(f"{os.path.relpath(path, ROOT)}: model {ref} is missing")

# ---- block textures: anything not 16x16 must ship a .mcmeta (animated strip)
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

if problems:
    print(f"{len(problems)} problem(s):")
    for problem in problems:
        print("  -", problem)
    sys.exit(1)

print("assets OK: every model texture and blockstate model resolves")
