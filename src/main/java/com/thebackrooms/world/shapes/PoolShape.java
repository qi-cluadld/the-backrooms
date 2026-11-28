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

/** Poolrooms: tile everywhere, warm light, and one block of still water in most rooms. */
public class PoolShape extends GridShape {
    private final BlockState water;

    public PoolShape(Spec spec) {
        super(spec);
        this.water = Blocks.WATER.defaultBlockState();
    }

    private boolean poolCell(int gx, int gz) {
        return cellRoll(gx, gz, 51) < 62;
    }

    @Override
    public BlockState stateAt(int x, int y, int z) {
        int cell = spec.cell;
        int gx = Math.floorDiv(x, cell);
        int gz = Math.floorDiv(z, cell);
        int lx = Math.floorMod(x, cell);
        int lz = Math.floorMod(z, cell);

        if (y == walkY() && poolCell(gx, gz) && lx >= 2 && lx <= cell - 2 && lz >= 2 && lz <= cell - 2) {
            return water;
        }
        return super.stateAt(x, y, z);
    }
}
