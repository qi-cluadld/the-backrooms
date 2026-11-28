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

package com.thebackrooms.world;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Level geometry constants and lookups. */
public final class BackroomsWorld {
    /** The level the rift cutter drops you into. */
    public static final ResourceKey<Level> LEVEL = Levels.LEVEL_0.dimension();

    public static final int FLOOR_Y = 0;
    public static final int WALK_Y = 1;
    public static final int CEILING_Y = 7;

    private BackroomsWorld() {
    }

    public static ResourceKey<Level> dimensionKey() {
        return LEVEL;
    }

    public static LevelDef levelOf(Level level) {
        return Levels.byDimension(level).orElse(null);
    }

    public static boolean isInside(Level level) {
        return Levels.byDimension(level).isPresent();
    }
}
