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

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Level ! — a corridor that only goes one way. Bare concrete, flickering lamps and
 * bar-gates every so often. Something is always behind you.
 */
public class RunShape implements com.thebackrooms.world.LevelShape {
    private final com.thebackrooms.world.LevelDef level;
    private final BlockState floor;
    private final BlockState wall;
    private final BlockState light;
    private final BlockState doorDeep;
    private final BlockState doorBack;
    private final BlockState bars;

    public RunShape(com.thebackrooms.world.LevelDef level, BlockState floor, BlockState wall, BlockState light,
                    BlockState doorDeep, BlockState doorBack) {
        this.level = level;
        this.floor = floor;
        this.wall = wall;
        this.light = light;
        this.doorDeep = doorDeep;
        this.doorBack = doorBack;
        this.bars = Blocks.IRON_BARS.defaultBlockState();
    }

    @Override
    public int floorY() {
        return level.floorY();
    }

    @Override
    public int ceilingY() {
        return level.ceilingY();
    }

    @Nullable
    @Override
    public BlockState stateAt(int x, int y, int z) {
        int localZ = Math.floorMod(z, 9);
        boolean solid = localZ <= 1 || localZ >= 7;
        if (y == floorY()) {
            return floor;
        }
        if (y == ceilingY()) {
            return Math.floorMod(x, 20) == 0 ? light : this.wall;
        }
        if (solid) {
            // emergency door in the side wall every third gate
            if (Math.floorMod(x, 96) == 48 && (y == floorY() + 1 || y == floorY() + 2)
                    && (localZ == 1 || localZ == 7)) {
                return Math.floorMod(x, 192) == 48 ? doorDeep : doorBack;
            }
            return this.wall;
        }
        // bar gate every 96 blocks, with a two-block gap to squeeze through
        if (Math.floorMod(x, 96) == 0 && (y == floorY() + 1 || y == floorY() + 2) && localZ != 4) {
            return bars;
        }
        return null;
    }
}
