/*
 * The Backrooms - a Minecraft mod about the endless yellow rooms.
 * Copyright (C) 2026 The Backrooms contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.thebackrooms.common.item;

import com.thebackrooms.TheBackrooms;
import com.thebackrooms.common.block.ModBlocks;
import com.thebackrooms.common.entity.ModEntities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TheBackrooms.MOD_ID);

    // --- level 0 -----------------------------------------------------------
    public static final RegistryObject<Item> YELLOW_WALLPAPER = block("yellow_wallpaper", ModBlocks.YELLOW_WALLPAPER);
    public static final RegistryObject<Item> DAMP_WALLPAPER = block("damp_wallpaper", ModBlocks.DAMP_WALLPAPER);
    public static final RegistryObject<Item> MUSTY_CARPET = block("musty_carpet", ModBlocks.MUSTY_CARPET);
    public static final RegistryObject<Item> DAMP_CARPET = block("damp_carpet", ModBlocks.DAMP_CARPET);
    public static final RegistryObject<Item> CEILING_TILE = block("ceiling_tile", ModBlocks.CEILING_TILE);

    // --- level 1 -----------------------------------------------------------
    public static final RegistryObject<Item> CONCRETE_FLOOR = block("concrete_floor", ModBlocks.CONCRETE_FLOOR);
    public static final RegistryObject<Item> CONCRETE_WALL = block("concrete_wall", ModBlocks.CONCRETE_WALL);
    public static final RegistryObject<Item> SUPPLY_CRATE = block("supply_crate", ModBlocks.SUPPLY_CRATE);

    // --- level 2 -----------------------------------------------------------
    public static final RegistryObject<Item> STEEL_WALL = block("steel_wall", ModBlocks.STEEL_WALL);
    public static final RegistryObject<Item> CABLE = block("cable", ModBlocks.CABLE);
    public static final RegistryObject<Item> RUSTY_WALL = block("rusty_wall", ModBlocks.RUSTY_WALL);
    public static final RegistryObject<Item> METAL_PIPE = block("metal_pipe", ModBlocks.METAL_PIPE);

    // --- level 4 -----------------------------------------------------------
    public static final RegistryObject<Item> OFFICE_CARPET = block("office_carpet", ModBlocks.OFFICE_CARPET);
    public static final RegistryObject<Item> OFFICE_WALL = block("office_wall", ModBlocks.OFFICE_WALL);
    public static final RegistryObject<Item> CUBICLE_PANEL = block("cubicle_panel", ModBlocks.CUBICLE_PANEL);

    // --- level 5 -----------------------------------------------------------
    public static final RegistryObject<Item> HOTEL_CARPET = block("hotel_carpet", ModBlocks.HOTEL_CARPET);
    public static final RegistryObject<Item> HOTEL_WALL = block("hotel_wall", ModBlocks.HOTEL_WALL);
    public static final RegistryObject<Item> HOTEL_PANEL = block("hotel_panel", ModBlocks.HOTEL_PANEL);

    // --- level 37 ----------------------------------------------------------
    public static final RegistryObject<Item> POOL_TILE = block("pool_tile", ModBlocks.POOL_TILE);
    public static final RegistryObject<Item> SUNLAMP = block("sunlamp", ModBlocks.SUNLAMP);

    // --- level ! -----------------------------------------------------------
    public static final RegistryObject<Item> RUN_WALL = block("run_wall", ModBlocks.RUN_WALL);

    // --- the end -----------------------------------------------------------
    public static final RegistryObject<Item> VOID_WHITE = block("void_white", ModBlocks.VOID_WHITE);
    public static final RegistryObject<Item> VOID_BLACK = block("void_black", ModBlocks.VOID_BLACK);

    // --- shared ------------------------------------------------------------
    public static final RegistryObject<Item> FLUORESCENT_LAMP = block("fluorescent_lamp", ModBlocks.FLUORESCENT_LAMP);

    public static final RegistryObject<Item> ALMOND_WATER = ITEMS.register("almond_water",
            () -> new AlmondWaterItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> FLASHLIGHT = ITEMS.register("flashlight",
            () -> new FlashlightItem(new Item.Properties().stacksTo(1).durability(240)));

    public static final RegistryObject<Item> GLOWSTICK = ITEMS.register("glowstick",
            () -> new GlowstickItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> BACKROOMS_ECHO = ITEMS.register("backrooms_echo",
            () -> new BackroomsEchoItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> RIFT_CUTTER = ITEMS.register("rift_cutter",
            () -> new RiftCutterItem(new Item.Properties().stacksTo(1).durability(8).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> WANDERER_SPAWN_EGG = ITEMS.register("wanderer_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.WANDERER, 0x26262C, 0x96F0FF, new Item.Properties()));

    public static final RegistryObject<Item> MEG_BADGE = ITEMS.register("meg_badge",
            () -> new MegBadgeItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> RUNNER_SPAWN_EGG = ITEMS.register("runner_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RUNNER, 0x2A1010, 0xFF6040, new Item.Properties()));

    // --- level 2015 ---------------------------------------------------------
    public static final RegistryObject<Item> CRT_WALL = block("crt_wall", ModBlocks.CRT_WALL);
    public static final RegistryObject<Item> CRT_SCREEN = block("crt_screen", ModBlocks.CRT_SCREEN);
    public static final RegistryObject<Item> CRT_FLOOR = block("crt_floor", ModBlocks.CRT_FLOOR);
    public static final RegistryObject<Item> DESK_BEIGE = block("desk_beige", ModBlocks.DESK_BEIGE);
    public static final RegistryObject<Item> CRT_MONITOR = block("crt_monitor", ModBlocks.CRT_MONITOR);
    public static final RegistryObject<Item> KEYBOARD = block("keyboard", ModBlocks.KEYBOARD);

    private static RegistryObject<Item> block(String name,
                                              RegistryObject<? extends net.minecraft.world.level.block.Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private ModItems() {
    }
}
