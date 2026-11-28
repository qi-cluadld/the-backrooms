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
 * Level 9223372036854775807 — the End. A white floor under a black sky, with nothing
 * anywhere except the pillars and one door back.
 */
public class EndShape implements com.thebackrooms.world.LevelShape {
    private final com.thebackrooms.world.LevelDef level;
    private final BlockState floor;
    private final BlockState voidBlock;
    private final BlockState light;
    private final BlockState doorBack;

    public EndShape(com.thebackrooms.world.LevelDef level, BlockState floor, BlockState voidBlock,
                    BlockState light, BlockState doorBack) {
        this.level = level;
        this.floor = floor;
        this.voidBlock = voidBlock;
        this.light = light;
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

    @Nullable
    @Override
    public BlockState stateAt(int x, int y, int z) {
        if (x == 0 && z == 0 && (y == floorY() + 1 || y == floorY() + 2)) {
            return doorBack;
        }
        if (y == floorY()) {
            return floor;
        }
        if (y == ceilingY()) {
            return voidBlock;
        }
        if (Math.floorMod(x, 24) < 2 && Math.floorMod(z, 24) < 2) {
            return voidBlock;
        }
        if (y == ceilingY() - 1 && Math.floorMod(x, 48) == 12 && Math.floorMod(z, 48) == 12) {
            return light;
        }
        return null;
    }
}
