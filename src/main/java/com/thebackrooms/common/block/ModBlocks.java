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

package com.thebackrooms.common.block;

import com.thebackrooms.TheBackrooms;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** All blocks of the mod. */
public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TheBackrooms.MOD_ID);

    private static BlockBehaviour.Properties wall(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .instrument(NoteBlockInstrument.BANJO)
                .strength(1.4F, 6.0F)
                .sound(sound);
    }

    private static BlockBehaviour.Properties stone(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(1.6F, 6.0F)
                .sound(SoundType.STONE);
    }

    // ---------------------------------------------------------------- level 0
    public static final RegistryObject<Block> YELLOW_WALLPAPER = BLOCKS.register("yellow_wallpaper",
            () -> new Block(wall(MapColor.COLOR_YELLOW, SoundType.WOOL)));
    public static final RegistryObject<Block> DAMP_WALLPAPER = BLOCKS.register("damp_wallpaper",
            () -> new Block(wall(MapColor.COLOR_BROWN, SoundType.WOOL)));
    public static final RegistryObject<Block> MUSTY_CARPET = BLOCKS.register("musty_carpet",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
                    .strength(0.6F).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> DAMP_CARPET = BLOCKS.register("damp_carpet",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
                    .strength(0.6F).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> CEILING_TILE = BLOCKS.register("ceiling_tile",
            () -> new Block(stone(MapColor.STONE)));

    // ---------------------------------------------------------------- level 1
    public static final RegistryObject<Block> CONCRETE_FLOOR = BLOCKS.register("concrete_floor",
            () -> new Block(stone(MapColor.STONE)));
    public static final RegistryObject<Block> CONCRETE_WALL = BLOCKS.register("concrete_wall",
            () -> new Block(stone(MapColor.STONE)));
    public static final RegistryObject<Block> SUPPLY_CRATE = BLOCKS.register("supply_crate",
            () -> new SupplyCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(0.8F).sound(SoundType.WOOD)));

    // ---------------------------------------------------------------- level 2
    public static final RegistryObject<Block> STEEL_WALL = BLOCKS.register("steel_wall",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(1.8F, 6.0F).sound(SoundType.METAL)));

    public static final RegistryObject<Block> CABLE = BLOCKS.register("cable",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .strength(0.6F).sound(SoundType.WOOL)));

    public static final RegistryObject<Block> RUSTY_WALL = BLOCKS.register("rusty_wall",
            () -> new Block(stone(MapColor.COLOR_ORANGE)));
    public static final RegistryObject<Block> METAL_PIPE = BLOCKS.register("metal_pipe",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL)
                    .strength(1.8F, 6.0F).sound(SoundType.METAL)));

    // ---------------------------------------------------------------- level 4
    public static final RegistryObject<Block> OFFICE_CARPET = BLOCKS.register("office_carpet",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                    .strength(0.6F).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> OFFICE_WALL = BLOCKS.register("office_wall",
            () -> new Block(wall(MapColor.TERRACOTTA_WHITE, SoundType.STONE)));
    public static final RegistryObject<Block> CUBICLE_PANEL = BLOCKS.register("cubicle_panel",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                    .strength(0.8F).sound(SoundType.WOOD)));

    // ---------------------------------------------------------------- level 5
    public static final RegistryObject<Block> HOTEL_CARPET = BLOCKS.register("hotel_carpet",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED)
                    .strength(0.6F).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> HOTEL_WALL = BLOCKS.register("hotel_wall",
            () -> new Block(wall(MapColor.COLOR_BROWN, SoundType.WOOD)));
    public static final RegistryObject<Block> HOTEL_PANEL = BLOCKS.register("hotel_panel",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(1.2F).sound(SoundType.WOOD)));

    // ---------------------------------------------------------------- level 37
    public static final RegistryObject<Block> POOL_TILE = BLOCKS.register("pool_tile",
            () -> new Block(stone(MapColor.QUARTZ)));
    public static final RegistryObject<Block> SUNLAMP = BLOCKS.register("sunlamp",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW)
                    .strength(0.3F).sound(SoundType.GLASS).lightLevel(state -> 15)));

    // ---------------------------------------------------------------- level !
    public static final RegistryObject<Block> RUN_WALL = BLOCKS.register("run_wall",
            () -> new Block(stone(MapColor.COLOR_BLACK)));

    // ---------------------------------------------------------------- level 2015
    public static final RegistryObject<Block> CRT_WALL = BLOCKS.register("crt_wall",
            () -> new Block(wall(MapColor.TERRACOTTA_WHITE, SoundType.STONE)));
    public static final RegistryObject<Block> CRT_SCREEN = BLOCKS.register("crt_screen",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE)
                    .strength(1.4F, 6.0F).sound(SoundType.GLASS).lightLevel(state -> 4)));
    public static final RegistryObject<Block> CRT_FLOOR = BLOCKS.register("crt_floor",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY)
                    .strength(0.8F).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> DESK_BEIGE = BLOCKS.register("desk_beige",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(0.9F).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> CRT_MONITOR = BLOCKS.register("crt_monitor",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(0.9F).sound(SoundType.GLASS).lightLevel(state -> 12)));
    public static final RegistryObject<Block> KEYBOARD = BLOCKS.register("keyboard",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK)
                    .strength(0.5F).sound(SoundType.WOOD)));

    // ---------------------------------------------------------------- the end
    public static final RegistryObject<Block> VOID_WHITE = BLOCKS.register("void_white",
            () -> new Block(stone(MapColor.SNOW)));
    public static final RegistryObject<Block> VOID_BLACK = BLOCKS.register("void_black",
            () -> new Block(stone(MapColor.COLOR_BLACK)));

    // ---------------------------------------------------------------- shared
    public static final RegistryObject<Block> FLUORESCENT_LAMP = BLOCKS.register("fluorescent_lamp",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ)
                    .strength(0.4F).sound(SoundType.GLASS).lightLevel(state -> 15)));

    public static final RegistryObject<Block> GLOWSTICK_LIGHT = BLOCKS.register("glowstick_light",
            () -> new GlowstickLightBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN).strength(0.0F).noCollission().noOcclusion()
                    .lightLevel(state -> 15).sound(SoundType.LANTERN).pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> REALITY_TEAR = BLOCKS.register("reality_tear",
            RealityTearBlock::new);

    /** M.E.G. / B.N.T.G. outpost marker. */
    public static final RegistryObject<OutpostBeaconBlock> OUTPOST_BEACON = BLOCKS.register("outpost_beacon",
            () -> new OutpostBeaconBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(1.0F, 6.0F)
                    .lightLevel(state -> 8)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<LevelDoorBlock> LEVEL_DOOR = BLOCKS.register("level_door",
            () -> new LevelDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(-1.0F, 3600000.0F)
                    .lightLevel(state -> 7)
                    .noLootTable()
                    .instrument(NoteBlockInstrument.BASS)));

    private ModBlocks() {
    }
}
