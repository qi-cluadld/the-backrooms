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

package com.thebackrooms.world.shapes;

import com.thebackrooms.common.block.LevelDoorBlock;
import com.thebackrooms.common.block.ModBlocks;
import com.thebackrooms.world.LevelDef;
import com.thebackrooms.world.LevelShape;
import com.thebackrooms.world.Levels;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Builds the shape object for a level style. */
public final class Shapes {
    private Shapes() {
    }

    public static LevelShape create(String style) {
        return switch (style) {
            case "warehouse" -> new GridShape(warehouse());
            case "pipes" -> new GridShape(pipes());
            case "office" -> new OfficeShape(office(), Blocks.GLASS.defaultBlockState(),
                    ModBlocks.CUBICLE_PANEL.get().defaultBlockState());
            case "hotel" -> new GridShape(hotel());
            case "electrical" -> new GridShape(electrical());
            case "lights_out" -> new GridShape(lightsOut());
            case "suburbs" -> new SuburbShape(Levels.LEVEL_9, doorState(true), doorState(false));
            case "ocean" -> new OceanShape(Levels.LEVEL_7, doorState(true), doorState(false));
            case "hub" -> new GridShape(hub());
            case "windows" -> new GridShape(windows());
            case "poolrooms" -> new PoolShape(poolrooms());
            case "run" -> new RunShape(Levels.LEVEL_RUN,
                    ModBlocks.CONCRETE_FLOOR.get().defaultBlockState(),
                    ModBlocks.RUN_WALL.get().defaultBlockState(),
                    ModBlocks.FLUORESCENT_LAMP.get().defaultBlockState(),
                    doorState(true), doorState(false));
            case "crt" -> new CrtShape(crt(),
                    ModBlocks.DESK_BEIGE.get().defaultBlockState(),
                    ModBlocks.CRT_MONITOR.get().defaultBlockState(),
                    ModBlocks.KEYBOARD.get().defaultBlockState());
            case "the_end" -> new EndShape(Levels.LEVEL_END,
                    ModBlocks.VOID_WHITE.get().defaultBlockState(),
                    ModBlocks.VOID_BLACK.get().defaultBlockState(),
                    ModBlocks.SUNLAMP.get().defaultBlockState(), doorState(false));
            default -> new GridShape(yellowMaze());
        };
    }

    private static GridShape.Spec yellowMaze() {
        return base(Levels.LEVEL_0, 8, 55, 3, 20,
                ModBlocks.MUSTY_CARPET.get(), ModBlocks.DAMP_CARPET.get(), 9,
                ModBlocks.YELLOW_WALLPAPER.get(), ModBlocks.DAMP_WALLPAPER.get(), 7,
                ModBlocks.CEILING_TILE.get(), 8)
                .beacon(beacon(true), 2)
                .build();
    }

    private static GridShape.Spec warehouse() {
        return base(Levels.LEVEL_1, 16, 40, 4, 30,
                ModBlocks.CONCRETE_FLOOR.get(), ModBlocks.DAMP_CARPET.get(), 6,
                ModBlocks.CONCRETE_WALL.get(), ModBlocks.RUSTY_WALL.get(), 6,
                ModBlocks.CONCRETE_WALL.get(), 6)
                .accent(ModBlocks.SUPPLY_CRATE.get().defaultBlockState(), 5)
                .beacon(beacon(true), 3)
                .build();
    }

    private static GridShape.Spec pipes() {
        return base(Levels.LEVEL_2, 6, 70, 6, 10,
                ModBlocks.CONCRETE_FLOOR.get(), null, 0,
                ModBlocks.RUSTY_WALL.get(), ModBlocks.METAL_PIPE.get(), 4,
                ModBlocks.RUSTY_WALL.get(), 5)
                .pipe(ModBlocks.METAL_PIPE.get().defaultBlockState(), 2)
                .beacon(beacon(false), 2)
                .build();
    }

    private static GridShape.Spec office() {
        return base(Levels.LEVEL_4, 12, 45, 2, 25,
                ModBlocks.OFFICE_CARPET.get(), null, 0,
                ModBlocks.OFFICE_WALL.get(), null, 0,
                ModBlocks.OFFICE_WALL.get(), 7)
                .build();
    }

    private static GridShape.Spec hotel() {
        return base(Levels.LEVEL_5, 10, 60, 3, 20,
                ModBlocks.HOTEL_CARPET.get(), null, 0,
                ModBlocks.HOTEL_WALL.get(), null, 0,
                ModBlocks.HOTEL_PANEL.get(), 10)
                .beacon(beacon(false), 2)
                .build();
    }

    private static GridShape.Spec electrical() {
        return base(Levels.LEVEL_3, 8, 55, 2, 15,
                ModBlocks.CONCRETE_FLOOR.get(), null, 0,
                ModBlocks.STEEL_WALL.get(), ModBlocks.CABLE.get(), 7,
                ModBlocks.STEEL_WALL.get(), 9)
                .pipe(ModBlocks.CABLE.get().defaultBlockState(), 1)
                .beacon(beacon(true), 2)
                .build();
    }

    private static GridShape.Spec lightsOut() {
        return base(Levels.LEVEL_6, 8, 55, 0, 20,
                ModBlocks.CONCRETE_FLOOR.get(), null, 0,
                ModBlocks.RUN_WALL.get(), null, 0,
                ModBlocks.RUN_WALL.get(), 6)
                .build();
    }

    private static GridShape.Spec hub() {
        return base(Levels.LEVEL_11, 16, 35, 2, 30,
                ModBlocks.CONCRETE_FLOOR.get(), ModBlocks.OFFICE_CARPET.get(), 10,
                ModBlocks.OFFICE_WALL.get(), ModBlocks.CONCRETE_WALL.get(), 25,
                ModBlocks.CONCRETE_WALL.get(), 30)
                .beacon(beacon(true), 6)
                .build();
    }

    private static GridShape.Spec windows() {
        return base(Levels.LEVEL_188, 12, 45, 3, 20,
                ModBlocks.OFFICE_CARPET.get(), null, 0,
                Blocks.GLASS, ModBlocks.VOID_BLACK.get(), 55,
                ModBlocks.VOID_BLACK.get(), 6)
                .build();
    }

    /** Level 2015: no ceiling lights at all, the monitors are the light source. */
    private static GridShape.Spec crt() {
        return base(Levels.LEVEL_2015, 10, 46, 0, 24,
                ModBlocks.CRT_FLOOR.get(), null, 0,
                ModBlocks.CRT_WALL.get(), ModBlocks.CRT_SCREEN.get(), 10,
                ModBlocks.CEILING_TILE.get(), 8)
                .build();
    }

    private static GridShape.Spec poolrooms() {
        return base(Levels.LEVEL_37, 10, 60, 2, 15,
                ModBlocks.POOL_TILE.get(), null, 0,
                ModBlocks.POOL_TILE.get(), null, 0,
                ModBlocks.POOL_TILE.get(), 4)
                .light(ModBlocks.SUNLAMP.get().defaultBlockState())
                .build();
    }

    private static GridShape.Spec.Builder base(
            LevelDef level, int cell, int wallPercent, int lightPeriod, int pillarOpen,
            Block floor, Block floorAlt, int floorAltPercent,
            Block wall, Block wallAlt, int wallAltPercent,
            Block ceiling, int doorPercent) {
        return GridShape.Spec.builder()
                .level(level)
                .cell(cell)
                .wallPercent(wallPercent)
                .height(level.ceilingY() - level.floorY())
                .lightCellPeriod(lightPeriod)
                .pillarOpenPercent(pillarOpen)
                .floor(floor.defaultBlockState())
                .floorAlt(floorAlt == null ? null : floorAlt.defaultBlockState())
                .floorAltPercent(floorAltPercent)
                .wall(wall.defaultBlockState())
                .wallAlt(wallAlt == null ? null : wallAlt.defaultBlockState())
                .wallAltPercent(wallAltPercent)
                .ceiling(ceiling.defaultBlockState())
                .light(ModBlocks.FLUORESCENT_LAMP.get().defaultBlockState())
                .doorPercent(doorPercent)
                .doorDeep(doorState(true))
                .doorBack(doorState(false))
                .salt(level.depth() * 1013L + 17L);
    }

    private static BlockState beacon(boolean meg) {
        return ModBlocks.OUTPOST_BEACON.get().defaultBlockState()
                .setValue(com.thebackrooms.common.block.OutpostBeaconBlock.MINERS, meg);
    }

    private static BlockState doorState(boolean deeper) {
        return ModBlocks.LEVEL_DOOR.get().defaultBlockState()
                .setValue(LevelDoorBlock.DEEPER, deeper);
    }
}
