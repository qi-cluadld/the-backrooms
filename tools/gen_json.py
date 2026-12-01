"""The Backrooms tooling.

Copyright (C) 2026 The Backrooms contributors

This program is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, version 3 of the License.  See <https://www.gnu.org/licenses/>.
"""
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src", "main", "resources")
NS = "thebackrooms"

files = {}

# ------------------------------------------------------------------ levels
# id, style, fixed_time, ambient_light
# id, style, fixed_time, ambient_light, has_skylight, has_ceiling
LEVELS = [
    ("level_0", "yellow_maze", 18000, 0.02, False, True),
    ("level_1", "warehouse", 6000, 0.06, False, True),
    ("level_2", "pipes", 18000, 0.03, False, True),
    ("level_3", "electrical", 18000, 0.05, False, True),
    ("level_4", "office", 6000, 0.10, False, True),
    ("level_5", "hotel", 18000, 0.05, False, True),
    ("level_6", "lights_out", 18000, 0.00, False, True),
    ("level_7", "ocean", 6000, 0.25, True, False),
    ("level_9", "suburbs", 13000, 0.20, True, False),
    ("level_11", "hub", 6000, 0.10, False, True),
    ("level_37", "poolrooms", 6000, 0.45, False, True),
    ("level_188", "windows", 6000, 0.04, False, True),
    ("level_run", "run", 18000, 0.02, False, True),
    ("level_end", "the_end", 6000, 0.85, False, True),
]

# cube_all blocks that also have an item form
CUBE_BLOCKS = [
    "yellow_wallpaper", "damp_wallpaper", "musty_carpet", "damp_carpet", "ceiling_tile",
    "concrete_floor", "concrete_wall", "supply_crate", "rusty_wall", "metal_pipe",
    "office_carpet", "office_wall", "cubicle_panel", "hotel_carpet", "hotel_wall", "hotel_panel",
    "pool_tile", "sunlamp", "run_wall", "void_white", "void_black", "fluorescent_lamp",
    "steel_wall", "cable",
]

for name in CUBE_BLOCKS:
    files[f"assets/{NS}/blockstates/{name}.json"] = {"variants": {"": {"model": f"{NS}:block/{name}"}}}
    files[f"assets/{NS}/models/block/{name}.json"] = {
        "parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/{name}"}}
    files[f"assets/{NS}/models/item/{name}.json"] = {"parent": f"{NS}:block/{name}"}

# blocks without item forms
files[f"assets/{NS}/blockstates/reality_tear.json"] = {"variants": {"": {"model": f"{NS}:block/reality_tear"}}}
files[f"assets/{NS}/models/block/reality_tear.json"] = {
    "parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/reality_tear"}}

# the glowstick light is a small stick standing on the floor, not a cube
files[f"assets/{NS}/blockstates/glowstick_light.json"] = {
    "variants": {"": {"model": f"{NS}:block/glowstick_light"}}}
files[f"assets/{NS}/models/block/glowstick_light.json"] = {
    "parent": "minecraft:block/cross", "textures": {"cross": f"{NS}:block/glowstick_light"}}

# outpost beacon: two faction variants
files[f"assets/{NS}/blockstates/outpost_beacon.json"] = {
    "variants": {
        "meg=true": {"model": f"{NS}:block/outpost_beacon_meg"},
        "meg=false": {"model": f"{NS}:block/outpost_beacon_bntg"},
    }
}
for suffix in ["meg", "bntg"]:
    files[f"assets/{NS}/models/block/outpost_beacon_{suffix}.json"] = {
        "parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/outpost_beacon_{suffix}"}}

# the level door has two variants
files[f"assets/{NS}/blockstates/level_door.json"] = {
    "variants": {
        "deeper=true": {"model": f"{NS}:block/level_door_deep"},
        "deeper=false": {"model": f"{NS}:block/level_door_back"},
    }
}
for suffix in ["deep", "back"]:
    files[f"assets/{NS}/models/block/level_door_{suffix}.json"] = {
        "parent": "minecraft:block/cube_all", "textures": {"all": f"{NS}:block/level_door"}}

# item sprites
for item in ["almond_water", "glowstick", "flashlight", "backrooms_echo", "rift_cutter",
             "wanderer_spawn_egg", "runner_spawn_egg", "meg_badge"]:
    files[f"assets/{NS}/models/item/{item}.json"] = {
        "parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{item}"}}

# ------------------------------------------------------------------ language
BLOCKS_EN = {
    "yellow_wallpaper": "Yellow Wallpaper", "damp_wallpaper": "Damp Wallpaper",
    "musty_carpet": "Musty Carpet", "damp_carpet": "Damp Carpet", "ceiling_tile": "Ceiling Tile",
    "concrete_floor": "Concrete Floor", "concrete_wall": "Concrete Wall", "supply_crate": "Supply Crate",
    "rusty_wall": "Rusted Wall", "metal_pipe": "Metal Pipe",
    "office_carpet": "Office Carpet", "office_wall": "Office Wall", "cubicle_panel": "Cubicle Panel",
    "hotel_carpet": "Hotel Carpet", "hotel_wall": "Hotel Wallpaper", "hotel_panel": "Hotel Panel",
    "steel_wall": "Steel Wall", "cable": "Cable Bundle",
    "pool_tile": "Pool Tile", "sunlamp": "Sun Lamp", "run_wall": "Corridor Wall",
    "void_white": "White Void", "void_black": "Black Void",
    "fluorescent_lamp": "Fluorescent Lamp", "glowstick_light": "Glowstick Light",
    "reality_tear": "Reality Tear", "level_door": "Level Door",
    "outpost_beacon": "Outpost Beacon",
}
BLOCKS_ZH = {
    "yellow_wallpaper": "黄色墙纸", "damp_wallpaper": "受潮的墙纸",
    "musty_carpet": "霉味地毯", "damp_carpet": "潮湿的地毯", "ceiling_tile": "天花板瓷砖",
    "concrete_floor": "混凝土地面", "concrete_wall": "混凝土墙", "supply_crate": "补给箱",
    "rusty_wall": "锈蚀的墙", "metal_pipe": "金属管道",
    "office_carpet": "办公地毯", "office_wall": "办公隔墙", "cubicle_panel": "隔间板",
    "hotel_carpet": "酒店地毯", "hotel_wall": "酒店墙纸", "hotel_panel": "酒店护墙板",
    "steel_wall": "钢制墙板", "cable": "线缆束",
    "pool_tile": "泳池瓷砖", "sunlamp": "日光灯", "run_wall": "走廊墙",
    "void_white": "白色虚空", "void_black": "黑色虚空",
    "fluorescent_lamp": "荧光灯", "glowstick_light": "荧光棒光源",
    "reality_tear": "现实裂缝", "level_door": "层级门",
    "outpost_beacon": "前哨站信标",
}
LEVELS_EN = {
    "level_0": "Level 0 — The Backrooms", "level_1": "Level 1 — Habitable Zone",
    "level_2": "Level 2 — Pipe Dreams", "level_3": "Level 3 — Electrical Station",
    "level_4": "Level 4 — Abandoned Office",
    "level_5": "Level 5 — Terror Hotel", "level_6": "Level 6 — Lights Out",
    "level_7": "Level 7 — Thalassophobia", "level_9": "Level 9 — Suburbs",
    "level_11": "Level 11 — The Hub", "level_37": "Level 37 — The Poolrooms",
    "level_188": "Level 188 — The Windows",
    "level_run": "Level ! — Run For Your Life",
    "level_end": "Level 9223372036854775807 — The End",
}
LEVELS_ZH = {
    "level_0": "Level 0 — 后室", "level_1": "Level 1 — 宜居地带",
    "level_2": "Level 2 — 管道之梦", "level_3": "Level 3 — 发电站",
    "level_4": "Level 4 — 废弃办公室",
    "level_5": "Level 5 — 恐怖旅馆", "level_6": "Level 6 — 关灯",
    "level_7": "Level 7 — 深海恐惧", "level_9": "Level 9 — 郊区",
    "level_11": "Level 11 — 枢纽", "level_37": "Level 37 — 泳池房",
    "level_188": "Level 188 — 窗",
    "level_run": "Level ! — 快跑",
    "level_end": "Level 9223372036854775807 — 终点",
}

ITEMS_EN = {
    "almond_water": "Almond Water", "glowstick": "Glowstick", "flashlight": "Flashlight",
    "backrooms_echo": "Backrooms Echo",
    "rift_cutter": "Rift Cutter", "wanderer_spawn_egg": "Wanderer Spawn Egg",
    "runner_spawn_egg": "Runner Spawn Egg", "meg_badge": "M.E.G. Badge",
}
ITEMS_ZH = {
    "almond_water": "杏仁水", "glowstick": "荧光棒", "flashlight": "手电筒",
    "backrooms_echo": "后室回响",
    "rift_cutter": "现实切割器", "wanderer_spawn_egg": "游荡者刷怪蛋",
    "runner_spawn_egg": "奔逃者刷怪蛋", "meg_badge": "M.E.G. 徽章",
}

MESSAGES_EN = {
    "entered": "You clip out. The wallpaper smells like rain that never fell.",
    "noclip": "Reality let go. You did not even get to scream.",
    "escaped": "The tear spits you back out. The sun is too loud.",
    "almond": "It tastes like almonds if you don't think about it.",
    "lost": "You blink and the room is different. You don't know how far you walked.",
    "echo_outside": "There is nothing to echo back to out here.",
    "cutter_outside": "Reality is too thick here. It will not cut.",
    "cutter_blocked": "There is nowhere to put the blade.",
    "cutter_tear": "The wall splits. The tear is breathing outward.",
    "anchor_on": "You nail yourself back to reality.",
    "anchor_off": "The nail slips.",
    "glowstick_blocked": "Something is in the way.",
    "no_dimension": "Level %s failed to load. Check the data pack.",
    "meg_hint": "\"Iron buys clean water. That is the whole deal.\" — M.E.G. operative",
    "meg_trade": "The operative counts the ingots, then hands you a care package.",
    "bntg_hint": "\"An echo for a way out. No refunds.\" — B.N.T.G. trader",
    "bntg_trade": "The trader bites the echo, and gives you a cutter.",
    "meg_quest_current": "Contract %3$s: bring me %2$s x %1$s.",
    "meg_quest_missing": "You are %s short.",
    "meg_quest_done": "Contract %s complete. M.E.G. remembers that.",
    "meg_done": "You have done every contract M.E.G. has for you.",
}
MESSAGES_ZH = {
    "entered": "你被卡了出去。墙纸的味道像一场从未下过的雨。",
    "noclip": "现实松手了。你甚至没来得及喊。",
    "escaped": "裂缝把你吐了出来。阳光太吵了。",
    "almond": "只要不去细想，它尝起来就是杏仁味。",
    "lost": "你眨了眨眼，房间就不一样了。你不知道自己走了多远。",
    "echo_outside": "这里没有任何东西可以回响。",
    "cutter_outside": "这里的现实太厚，割不开。",
    "cutter_blocked": "没有能下刀的地方。",
    "cutter_tear": "墙裂开了。裂缝在往前呼吸。",
    "anchor_on": "你把自己钉回了现实。",
    "anchor_off": "钉子松了。",
    "glowstick_blocked": "那里被什么东西挡住了。",
    "no_dimension": "层级 %s 加载失败，请检查数据包。",
    "meg_hint": "“铁锭换干净的水，就这一条规矩。”——M.E.G. 干员",
    "meg_trade": "干员数了数铁锭，递给你一个补给包。",
    "bntg_hint": "“一个回响换一条出路，概不退款。”——B.N.T.G. 商人",
    "bntg_trade": "商人咬了一口回响，塞给你一把切割器。",
    "meg_quest_current": "第 %3$s 号委托：带 %2$s 个 %1$s 回来。",
    "meg_quest_missing": "还差 %s 个。",
    "meg_quest_done": "第 %1$s 号委托完成。M.E.G. 会记住这件事。",
    "meg_done": "M.E.G. 的委托你已经全部办完了。",
}

def build_lang(blocks, items, levels, messages):
    lang = {"itemGroup.thebackrooms": "The Backrooms"}
    for key, value in blocks.items():
        lang[f"block.thebackrooms.{key}"] = value
    for key, value in items.items():
        lang[f"item.thebackrooms.{key}"] = value
    for key, value in levels.items():
        lang[f"level.thebackrooms.{key}"] = value
    lang.update({
        "entity.thebackrooms.wanderer": "Wanderer",
        "entity.thebackrooms.runner": "Runner",
        "entity.thebackrooms.smiler": "Smiler",
        "entity.thebackrooms.hound": "Hound",
        "entity.thebackrooms.faceling": "Faceling",
        "entity.thebackrooms.deathmoth": "Deathmoth",
        "entity.thebackrooms.crawler": "Crawler",
        "entity.thebackrooms.beast": "The Beast of Level 5",
        "entity.thebackrooms.howler": "Howler",
        "entity.thebackrooms.meg_operative": "M.E.G. Operative",
        "entity.thebackrooms.bntg_trader": "B.N.T.G. Trader",
        "entity.thebackrooms.skin_stealer": "Skin-Stealer",
    })
    for key, value in messages.items():
        lang[f"message.thebackrooms.{key}"] = value
    lang["tooltip.thebackrooms.glowstick"] = "Snap, drop, glow. Dark is not empty."
    lang["tooltip.thebackrooms.rift_cutter"] = "M.E.G. issue: opens a way back out, if you are already inside."
    lang["tooltip.thebackrooms.rift_cutter_uses"] = "Reality in the overworld is too thick. 8 cuts."
    lang["tooltip.thebackrooms.echo"] = "A recording of where you came from."
    lang["tooltip.thebackrooms.flashlight"] = "Right-click to switch the beam on."
    lang["tooltip.thebackrooms.flashlight_on"] = "On. The battery is draining."
    lang["tooltip.thebackrooms.flashlight_off"] = "Off."
    lang["message.thebackrooms.flashlight_on"] = "Flashlight on."
    lang["message.thebackrooms.flashlight_off"] = "Flashlight off."
    lang["message.thebackrooms.poolrooms_dusk"] = "The light turns red. The water stops being water."
    lang["message.thebackrooms.poolrooms_dawn"] = "The red drains away. The pools are calm again."
    lang["tooltip.thebackrooms.meg_badge"] = "Property of the Major Explorer Group. You are owed a favour."
    lang["advancements.thebackrooms.root.title"] = "The Backrooms"
    lang["advancements.thebackrooms.root.description"] = "Reality let go. You did not get a choice."
    lang["entity.thebackrooms.closet_zombie"] = "The Janitor"
    lang["advancements.thebackrooms.closet.title"] = "The Janitor"
    lang["advancements.thebackrooms.closet.description"] = \
        "Killed by a vanilla zombie inside the Backrooms. It should have been kept out."
    return lang

EN = build_lang(BLOCKS_EN, ITEMS_EN, LEVELS_EN, MESSAGES_EN)
ZH = build_lang(BLOCKS_ZH, ITEMS_ZH, LEVELS_ZH, MESSAGES_ZH)
ZH["itemGroup.thebackrooms"] = "后室"
ZH.update({
    "entity.thebackrooms.wanderer": "游荡者",
    "entity.thebackrooms.runner": "奔逃者",
    "entity.thebackrooms.smiler": "笑脸",
    "entity.thebackrooms.hound": "猎犬",
    "entity.thebackrooms.faceling": "无面人",
    "entity.thebackrooms.deathmoth": "死亡蛾",
    "entity.thebackrooms.crawler": "爬行者",
    "entity.thebackrooms.beast": "Level 5 的野兽",
    "entity.thebackrooms.howler": "嚎叫者",
    "entity.thebackrooms.meg_operative": "M.E.G. 干员",
    "entity.thebackrooms.bntg_trader": "B.N.T.G. 商人",
    "entity.thebackrooms.skin_stealer": "窃皮者",
})
ZH["tooltip.thebackrooms.glowstick"] = "掰一下，丢出去，它就会亮。黑暗并不是空的。"
ZH["tooltip.thebackrooms.rift_cutter"] = "M.E.G. 制式装备：只能在层级里撕开一道回去的裂缝。"
ZH["tooltip.thebackrooms.rift_cutter_uses"] = "主世界里的现实太厚。耐久 8 次。"
ZH["tooltip.thebackrooms.echo"] = "一段关于你从哪来的录音。"
ZH["tooltip.thebackrooms.flashlight"] = "右键开关手电。"
ZH["tooltip.thebackrooms.flashlight_on"] = "已开启。电池在消耗。"
ZH["tooltip.thebackrooms.flashlight_off"] = "已关闭。"
ZH["message.thebackrooms.flashlight_on"] = "手电筒：开"
ZH["message.thebackrooms.flashlight_off"] = "手电筒：关"
ZH["message.thebackrooms.poolrooms_dusk"] = "光变成了红色。水不再是水了。"
ZH["message.thebackrooms.poolrooms_dawn"] = "红色退去，池水重新平静下来。"
ZH["tooltip.thebackrooms.meg_badge"] = "M.E.G.（Major Explorer Group）的财产。你有一份人情没领。"
ZH["advancements.thebackrooms.root.title"] = "后室"
ZH["advancements.thebackrooms.root.description"] = "现实松开了手。你没有选择。"
ZH["entity.thebackrooms.closet_zombie"] = "维修工"
ZH["advancements.thebackrooms.closet.title"] = "维修工"
ZH["advancements.thebackrooms.closet.description"] = "在后室里被一只原版僵尸杀死。它本该被拦在门外。"

files[f"assets/{NS}/lang/en_us.json"] = EN
files[f"assets/{NS}/lang/zh_cn.json"] = ZH

# ------------------------------------------------------------------ biome
# One biome for every level: no spawners at all, so nothing natural ever spawns here.
# The mobs in these dimensions come from LevelSpawner, never from the biome table.
files[f"data/{NS}/worldgen/biome/backrooms_level.json"] = {
    "has_precipitation": False,
    "temperature": 0.8,
    "downfall": 0.0,
    "effects": {
        "fog_color": 12632256,
        "sky_color": 7907327,
        "water_color": 4159204,
        "water_fog_color": 329011,
        "mood_sound": {
            "sound": "minecraft:ambient.cave",
            "tick_delay": 6000,
            "block_search_extent": 8,
            "offset": 2.0,
        },
    },
    "spawners": {},
    "spawn_costs": {},
    "carvers": {"air": [], "liquid": []},
    "features": [[], [], [], [], [], [], [], [], [], []],
}

# ------------------------------------------------------------------ dimensions
for level_id, style, fixed_time, ambient, skylight, ceiling in LEVELS:
    files[f"data/{NS}/dimension_type/{level_id}.json"] = {
        "ultrawarm": False,
        "natural": False,
        "coordinate_scale": 1.0,
        "has_skylight": skylight,
        "has_ceiling": ceiling,
        "ambient_light": ambient,
        "fixed_time": fixed_time,
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": 0,
        "infiniburn": "#minecraft:infiniburn_overworld",
        "effects": "minecraft:the_nether",
        "min_y": 0,
        "height": 16,
        "logical_height": 16,
        "piglin_safe": False,
        "respawn_anchor_works": False,
        "bed_works": False,
        "has_raids": False,
    }
    files[f"data/{NS}/dimension/{level_id}.json"] = {
        "type": f"{NS}:{level_id}",
        "generator": {
            "type": f"{NS}:level",
            "biome_source": {"type": "minecraft:fixed", "biome": f"{NS}:backrooms_level"},
            "seed": 0,
            "style": style,
        },
    }

# ------------------------------------------------------------------ recipes
# No rift cutter and no echo recipe: the Backrooms cannot be entered on purpose, and
# the only way out has to be found inside. Both items are M.E.G./B.N.T.G. gear.
files[f"data/{NS}/recipes/almond_water.json"] = {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:potion", "nbt": "{Potion:\"minecraft:water\"}"},
                    {"item": "minecraft:sugar"}, {"item": "minecraft:sugar"}],
    "result": {"item": f"{NS}:almond_water"},
}
files[f"data/{NS}/recipes/glowstick.json"] = {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:glowstone_dust"}, {"item": "minecraft:glass_bottle"},
                    {"item": "minecraft:glow_ink_sac"}],
    "result": {"item": f"{NS}:glowstick", "count": 2},
}
files[f"data/{NS}/recipes/flashlight.json"] = {
    "type": "minecraft:crafting_shapeless", "category": "equipment",
    "ingredients": [{"item": "minecraft:iron_ingot"}, {"item": "minecraft:glass"},
                    {"item": "minecraft:glowstone_dust"}, {"item": "minecraft:redstone"}],
    "result": {"item": f"{NS}:flashlight"},
}
files[f"data/{NS}/recipes/leather_from_rotten_flesh.json"] = {
    "type": "minecraft:smelting", "category": "misc",
    "ingredient": {"item": "minecraft:rotten_flesh"},
    "result": {"item": "minecraft:leather"}, "experience": 0.1, "cookingtime": 200,
}

# ------------------------------------------------------------------ advancement
# Fires the first time reality pulls someone into Level 0: the "you are not in Kansas
# any more" beat, and the only in-game hint that the pull is not something you craft.
files[f"data/{NS}/advancements/root.json"] = {
    "display": {
        "icon": {"item": f"{NS}:yellow_wallpaper"},
        "title": {"translate": "advancements.thebackrooms.root.title"},
        "description": {"translate": "advancements.thebackrooms.root.description"},
        "frame": "task", "show_toast": True, "announce_to_chat": False,
        "background": "minecraft:textures/gui/advancements/backgrounds/stone.png",
    },
    "criteria": {"pulled_in": {
        "trigger": "minecraft:changed_dimension",
        "conditions": {"to": f"{NS}:level_0"},
    }},
}


files[f"data/{NS}/advancements/closet.json"] = {
    "parent": f"{NS}:root",
    "display": {
        "icon": {"item": "minecraft:zombie_head"},
        "title": {"translate": "advancements.thebackrooms.closet.title"},
        "description": {"translate": "advancements.thebackrooms.closet.description"},
        "frame": "challenge", "show_toast": True, "announce_to_chat": False, "hidden": True,
    },
    # the criterion is granted from HiddenCloset: the closet's zombie has to do it
    "criteria": {"killed": {"trigger": "minecraft:impossible"}},
}


def dump(path, obj):
    full = os.path.join(RES, path)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as handle:
        json.dump(obj, handle, indent=2, ensure_ascii=False)
        handle.write("\n")


for path, obj in files.items():
    dump(path, obj)
print(f"wrote {len(files)} json files")
