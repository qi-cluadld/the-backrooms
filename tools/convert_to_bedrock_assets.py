"""Builds the Bedrock (China Edition ModSDK) starter pack from the Java mod's assets.

What it does:
  * copies every block texture from src/main/resources into
    bedrock/resource_pack/textures/blocks/
  * writes bedrock/resource_pack/textures/terrain_texture.json
  * writes bedrock/resource_pack/blocks.json (sound + texture + light)
  * writes bedrock/behavior_pack/netease_blocks/<id>.json
  * writes the tile names into bedrock/resource_pack/texts/{zh_CN,en_US}.lang

The behaviour pack half of the port (netease_dimension, netease_features and the
Python scripts) is hand written; see docs/bedrock-port.md.

Usage:  python tools/convert_to_bedrock_assets.py
"""
import io
import json
import os
import struct
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA_RES = os.path.join(ROOT, "src", "main", "resources", "assets", "thebackrooms")
TEX_SRC = os.path.join(JAVA_RES, "textures", "block")
LANG_DIR = os.path.join(JAVA_RES, "lang")

BEDROCK = os.path.join(ROOT, "bedrock")
BEHAVIOUR = os.path.join(BEDROCK, "behavior_pack")
RESOURCE = os.path.join(BEDROCK, "resource_pack")
TEX_DST = os.path.join(RESOURCE, "textures", "blocks")

NS = "thebackrooms"

# Blocks that should emit light (level 0..15).
LIGHT = {
    "fluorescent_lamp": 15,
    "sunlamp": 15,
    "level_door": 7,
    "outpost_beacon": 12,
}

# Blocks that make no sense to carry over as plain full cubes.
SKIP = {"glowstick_light"}

# Sound is picked by material; stone for walls, cloth for carpets, wood for crates.
SOUND = {
    "musty_carpet": "cloth",
    "damp_carpet": "cloth",
    "office_carpet": "cloth",
    "hotel_carpet": "cloth",
    "supply_crate": "wood",
    "steel_wall": "metal",
    "metal_pipe": "metal",
    "cable": "metal",
}


def png_size(path):
    """Width/height from the IHDR chunk, so we do not need Pillow."""
    with open(path, "rb") as handle:
        head = handle.read(24)
    if head[12:16] != b"IHDR":
        raise ValueError("not a PNG: " + path)
    return struct.unpack(">II", head[16:24])


def average_color(path):
    """Cheap average colour: decode with zlib + the PNG's own filter rules."""
    data = open(path, "rb").read()
    pos = 8
    width = height = 0
    colour_type = 0
    idat = b""
    while pos < len(data):
        length = struct.unpack(">I", data[pos:pos + 4])[0]
        kind = data[pos + 4:pos + 8]
        chunk = data[pos + 8:pos + 8 + length]
        if kind == b"IHDR":
            width, height, _, colour_type = struct.unpack(">IIBB", chunk[:10])
        elif kind == b"IDAT":
            idat += chunk
        elif kind == b"IEND":
            break
        pos += 12 + length
    channels = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}.get(colour_type)
    if not channels or width == 0:
        return "#808080"
    raw = zlib.decompress(idat)
    stride = width * channels
    prev = bytearray(stride)
    total = [0, 0, 0, 0]
    offset = 0
    for _ in range(height):
        filter_type = raw[offset]
        offset += 1
        line = bytearray(raw[offset:offset + stride])
        offset += stride
        if filter_type == 1:
            for i in range(channels, stride):
                line[i] = (line[i] + line[i - channels]) & 0xFF
        elif filter_type == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 0xFF
        elif filter_type == 3:
            for i in range(stride):
                left = line[i - channels] if i >= channels else 0
                line[i] = (line[i] + ((left + prev[i]) >> 1)) & 0xFF
        elif filter_type == 4:
            for i in range(stride):
                left = line[i - channels] if i >= channels else 0
                up = prev[i]
                upleft = prev[i - channels] if i >= channels else 0
                p = left + up - upleft
                pa, pb, pc = abs(p - left), abs(p - up), abs(p - upleft)
                pred = left if pa <= pb and pa <= pc else (up if pb <= pc else upleft)
                line[i] = (line[i] + pred) & 0xFF
        prev = line
        for i in range(0, stride, channels):
            total[0] += line[i]
            if channels >= 3:
                total[1] += line[i + 1]
                total[2] += line[i + 2]
            else:
                total[1] += line[i]
                total[2] += line[i]
            total[3] += 1
    if total[3] == 0:
        return "#808080"
    rgb = [min(255, total[i] // total[3]) for i in range(3)]
    return "#%02X%02X%02X" % tuple(rgb)


def load_lang(name):
    with io.open(os.path.join(LANG_DIR, name), encoding="utf-8") as handle:
        return json.load(handle)


def main():
    zh = load_lang("zh_cn.json")
    en = load_lang("en_us.json")
    os.makedirs(TEX_DST, exist_ok=True)
    os.makedirs(os.path.join(BEHAVIOUR, "netease_blocks"), exist_ok=True)
    os.makedirs(os.path.join(RESOURCE, "textures"), exist_ok=True)
    os.makedirs(os.path.join(RESOURCE, "texts"), exist_ok=True)

    blocks = []
    for key, zh_name in sorted(zh.items()):
        prefix = "block.thebackrooms."
        if not key.startswith(prefix):
            continue
        block_id = key[len(prefix):]
        if block_id in SKIP:
            continue
        src = os.path.join(TEX_SRC, block_id + ".png")
        if not os.path.exists(src):
            print("skip (no texture):", block_id)
            continue
        width, height = png_size(src)
        if width != height:
            print("skip (not square):", block_id, width, height)
            continue
        with open(src, "rb") as handle:
            payload = handle.read()
        with open(os.path.join(TEX_DST, block_id + ".png"), "wb") as handle:
            handle.write(payload)
        blocks.append({
            "id": block_id,
            "zh": zh_name,
            "en": en.get(key, block_id),
            "colour": average_color(src),
            "light": LIGHT.get(block_id, 0),
            "sound": SOUND.get(block_id, "stone"),
        })

    # --- asset side, terrain atlas + blocks.json
    atlas = {
        "resource_pack_name": NS,
        "texture_name": "atlas.terrain",
        "padding": 8,
        "num_mip_levels": 4,
        "texture_data": {
            block["id"]: {"textures": "textures/blocks/" + block["id"]} for block in blocks
        },
    }
    with io.open(os.path.join(RESOURCE, "textures", "terrain_texture.json"), "w",
                 encoding="utf-8") as handle:
        json.dump(atlas, handle, indent=2, ensure_ascii=False)
        handle.write("\n")

    blocks_json = {"format_version": [1, 1, 0]}
    for block in blocks:
        entry = {"sound": block["sound"], "textures": block["id"]}
        blocks_json[NS + ":" + block["id"]] = entry
    with io.open(os.path.join(RESOURCE, "blocks.json"), "w", encoding="utf-8") as handle:
        json.dump(blocks_json, handle, indent=2, ensure_ascii=False)
        handle.write("\n")

    # --- behaviour side, one JSON per block
    for block in blocks:
        components = {
            "minecraft:destroy_time": {"value": 2.0 if block["sound"] == "stone" else 1.0},
            "minecraft:explosion_resistance": {"value": 6.0},
            "minecraft:map_color": block["colour"],
        }
        if block["light"] > 0:
            components["minecraft:block_light_emission"] = {
                "value": round(block["light"] / 15.0, 4)
            }
        definition = {
            "format_version": "1.10.0",
            "minecraft:block": {
                "description": {
                    "identifier": NS + ":" + block["id"],
                    "register_to_create_menu": True,
                    "category": "Construction" if block["sound"] == "stone" else "Nature",
                },
                "components": components,
            },
        }
        path = os.path.join(BEHAVIOUR, "netease_blocks", block["id"] + ".json")
        with io.open(path, "w", encoding="utf-8") as handle:
            json.dump(definition, handle, indent=2, ensure_ascii=False)
            handle.write("\n")

    # --- language files
    for name, index in (("zh_CN.lang", "zh"), ("en_US.lang", "en")):
        lines = []
        for block in blocks:
            lines.append("tile.%s:%s.name=%s" % (NS, block["id"], block[index]))
        with io.open(os.path.join(RESOURCE, "texts", name), "w", encoding="utf-8",
                     newline="\n") as handle:
            handle.write("\n".join(lines) + "\n")

    print("blocks converted:", len(blocks))
    for block in blocks:
        print("  %-24s %-16s light=%2d %s" % (block["id"], block["colour"], block["light"],
                                              block["zh"]))


if __name__ == "__main__":
    main()
