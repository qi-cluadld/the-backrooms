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

/** Offices: cubicles, glass interior windows, water coolers made of carpet. */
public class OfficeShape extends GridShape {
    private final BlockState glass;
    private final BlockState cubicle;

    public OfficeShape(Spec spec, BlockState glass, BlockState cubicle) {
        super(spec);
        this.glass = glass;
        this.cubicle = cubicle;
    }

    @Override
    @Nullable
    protected BlockState interiorAt(int x, int y, int z) {
        int cell = spec.cell;
        int lx = Math.floorMod(x, cell);
        int lz = Math.floorMod(z, cell);
        int gx = Math.floorDiv(x, cell);
        int gz = Math.floorDiv(z, cell);
        int walk = walkY();

        // two-block-high cubicle partitions inside the room
        if (y == walk || y == walk + 1) {
            boolean vertical = lx == 3 && lz >= 2 && lz <= 5 && cellRoll(gx, gz, 41) < 45;
            boolean horizontal = lz == 3 && lx >= 2 && lx <= 5 && cellRoll(gx, gz, 42) < 45;
            if (vertical || horizontal) {
                return cubicle;
            }
        }
        // a desk-ish block of office wall in one corner
        if (y == walk && lx >= 5 && lx <= 6 && lz >= 5 && lz <= 6 && cellRoll(gx, gz, 43) < 35) {
            return cubicle;
        }
        return super.interiorAt(x, y, z);
    }

    @Override
    protected BlockState wallAt(int x, int y, int z) {
        // interior windows: the wall is only one block thick, so glass shows the room beyond
        if (y == walkY() || y == walkY() + 1) {
            int cell = spec.cell;
            int lx = Math.floorMod(x, cell);
            int lz = Math.floorMod(z, cell);
            int gx = Math.floorDiv(x, cell);
            int gz = Math.floorDiv(z, cell);
            if ((lx == 0 && lz >= 5 && cellRoll(gx, gz, 44) < 30)
                    || (lz == 0 && lx >= 5 && cellRoll(gx, gz, 45) < 30)) {
                return glass;
            }
        }
        return super.wallAt(x, y, z);
    }
}
