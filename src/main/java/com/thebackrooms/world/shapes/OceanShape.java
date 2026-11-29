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
 * Level 7 — Thalassophobia. Open water two blocks deep, broken by sandbars and the odd
 * concrete island. Nothing between you and the surface except the sky.
 */
public class OceanShape implements LevelShape {
    private final LevelDef level;
    private final BlockState doorDeep;
    private final BlockState doorBack;

    public OceanShape(LevelDef level, BlockState doorDeep, BlockState doorBack) {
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

    private boolean isIsland(int x, int z) {
        // islands on a coarse 48-block grid, a few blocks across
        int gx = Math.floorDiv(x, 48);
        int gz = Math.floorDiv(z, 48);
        long h = GridShape.hash(level.depth() * 6151L, gx, gz, 71);
        if (Long.remainderUnsigned(h, 100) >= 55) {
            return false;
        }
        int lx = Math.floorMod(x, 48) - 24;
        int lz = Math.floorMod(z, 48) - 24;
        long h2 = GridShape.hash(level.depth() * 6151L, gx, gz, 72);
        int radius = 2 + (int) (Long.remainderUnsigned(h2, 4));
        return Math.abs(lx) <= radius && Math.abs(lz) <= radius;
    }

    @Override
    @Nullable
    public BlockState stateAt(int x, int y, int z) {
        int local = y - floorY();
        boolean island = isIsland(x, z);
        if (local == 0) {
            return island ? Blocks.SAND.defaultBlockState() : Blocks.GRAVEL.defaultBlockState();
        }
        if (island) {
            // a lone door standing on the bigger sandbars
            int lx = Math.floorMod(x, 48) - 24;
            int lz = Math.floorMod(z, 48) - 24;
            if (lx == 0 && lz == 0 && (local == 1 || local == 2)) {
                return local == 1 ? doorBack : doorDeep;
            }
            if (local == 1 || (local == 2 && Math.floorMod(x, 7) == 0 && Math.floorMod(z, 7) == 0)) {
                return Blocks.SAND.defaultBlockState();
            }
            return null;
        }
        if (local <= 2) {
            return Blocks.WATER.defaultBlockState();
        }
        return null;
    }
}
