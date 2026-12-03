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

import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Level 2015, the abandoned computer level.
 *
 * <p>A grid of rooms like the maze around it, but every room centre that rolled
 * furniture holds a beige desk with a monitor still running on top of it and a
 * keyboard on the floor beside it. The screens are the only real light source, so
 * the level is lit by whatever still has power.</p>
 */
public class CrtShape extends GridShape {
    /** How often a room centre gets a desk cluster, out of 100. */
    private static final int DESK_CHANCE = 45;

    private final BlockState desk;
    private final BlockState monitor;
    private final BlockState keyboard;

    public CrtShape(Spec spec, BlockState desk, BlockState monitor, BlockState keyboard) {
        super(spec);
        this.desk = desk;
        this.monitor = monitor;
        this.keyboard = keyboard;
    }

    @Override
    @Nullable
    protected BlockState interiorAt(int x, int y, int z) {
        BlockState base = super.interiorAt(x, y, z);
        if (base != null) {
            return base;
        }
        int cell = spec.cell;
        int mid = cell / 2;
        int gx = Math.floorDiv(x, cell);
        int gz = Math.floorDiv(z, cell);
        if (cellRoll(gx, gz, 71) >= DESK_CHANCE) {
            return null;
        }
        int walk = walkY();
        int lx = Math.floorMod(x, cell);
        int lz = Math.floorMod(z, cell);
        if (lx == mid && lz == mid) {
            if (y == walk) {
                return desk;
            }
            if (y == walk + 1) {
                return monitor;
            }
        } else if (lx == mid + 1 && lz == mid && y == walk) {
            return keyboard;
        }
        return null;
    }
}
