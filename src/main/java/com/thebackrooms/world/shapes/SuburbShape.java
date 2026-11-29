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

import com.thebackrooms.world.LevelDef;
import com.thebackrooms.world.LevelShape;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Level 9 — Suburbs. Streets on a 16-block grid, one-storey wooden houses on the lots,
 * fences, and an open dusk sky instead of a ceiling.
 */
public class SuburbShape implements LevelShape {
    private static final int LOT = 16;
    private final LevelDef level;
    private final BlockState doorDeep;
    private final BlockState doorBack;

    public SuburbShape(LevelDef level, BlockState doorDeep, BlockState doorBack) {
        this.level = level;
        this.doorDeep = doorDeep;
        this.doorBack = doorBack;
    }

    @Override
    public int floorY() {
        return level.floorY();
    }

    @Override
    public int ceilingY() {
        return level.ceilingY();
    }

    private boolean isRoad(int x, int z) {
        return Math.floorMod(x, LOT) < 3 || Math.floorMod(z, LOT) < 3;
    }

    private boolean hasHouse(int gx, int gz) {
        return GridShape.hash(level.depth() * 7919L, gx, gz, 91) % 100 < 70;
    }

    @Override
    @Nullable
    public BlockState stateAt(int x, int y, int z) {
        if (y == floorY()) {
            return isRoad(x, z) ? Blocks.GRAVEL.defaultBlockState()
                    : Blocks.GRASS_BLOCK.defaultBlockState();
        }
        if (isRoad(x, z)) {
            return null;
        }
        int gx = Math.floorDiv(x, LOT);
        int gz = Math.floorDiv(z, LOT);
        if (!hasHouse(gx, gz)) {
            return null;
        }
        // house occupies the middle of the lot: 9x7, walls 3 high, roof over the top
        int lx = Math.floorMod(x, LOT);
        int lz = Math.floorMod(z, LOT);
        int houseX0 = 4;
        int houseZ0 = 4;
        int houseX1 = houseX0 + 8;
        int houseZ1 = houseZ0 + 6;
        if (lx < houseX0 || lx > houseX1 || lz < houseZ0 || lz > houseZ1) {
            return null;
        }
        int localY = y - floorY();
        boolean edge = lx == houseX0 || lx == houseX1 || lz == houseZ0 || lz == houseZ1;
        if (localY == 0) {
            return Blocks.OAK_PLANKS.defaultBlockState();      // floor
        }
        if (localY >= 1 && localY <= 3) {
            if (edge) {
                // a level door set into the east wall of some houses
                if (lx == houseX1 && lz == houseZ0 + 3 && localY <= 2
                        && GridShape.hash(level.depth() * 7919L, gx, gz, 92) % 100 < 45) {
                    return localY == 1 ? doorBack : doorDeep;
                }
                // doorway on the south wall
                if (lz == houseZ0 && lx >= houseX0 + 3 && lx <= houseX0 + 4 && localY <= 2) {
                    return null;
                }
                return Blocks.OAK_PLANKS.defaultBlockState();
            }
            if (localY == 2 && lx == houseX0 + 5 && lz == houseZ0 + 2) {
                return Blocks.GLASS_PANE.defaultBlockState();  // one window
            }
            return null;
        }
        if (localY == 4) {
            return Blocks.OAK_SLAB.defaultBlockState();        // roof
        }
        return null;
    }
}
