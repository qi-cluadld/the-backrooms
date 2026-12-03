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

import java.util.List;
import java.util.Optional;

/** The levels of the mod, in progression order. */
public final class Levels {
    public static final LevelDef LEVEL_0 = new LevelDef("level_0", 0, "yellow_maze", "level.thebackrooms.level_0",
            0, 7, true, 1, true, 0.55F, 3, "safe-ish");
    public static final LevelDef LEVEL_1 = new LevelDef("level_1", 1, "warehouse", "level.thebackrooms.level_1",
            0, 9, true, 1, false, 0.35F, 2, "safe");
    public static final LevelDef LEVEL_2 = new LevelDef("level_2", 2, "pipes", "level.thebackrooms.level_2",
            0, 4, true, 2, true, 0.7F, 4, "dangerous");
    public static final LevelDef LEVEL_3 = new LevelDef("level_3", 3, "electrical", "level.thebackrooms.level_3",
            0, 7, true, 1, true, 0.5F, 3, "unsettling");
    public static final LevelDef LEVEL_4 = new LevelDef("level_4", 4, "office", "level.thebackrooms.level_4",
            0, 5, true, 1, true, 0.3F, 2, "unsettling");
    public static final LevelDef LEVEL_5 = new LevelDef("level_5", 5, "hotel", "level.thebackrooms.level_5",
            0, 5, true, 1, true, 0.35F, 3, "hostile");
    public static final LevelDef LEVEL_6 = new LevelDef("level_6", 6, "lights_out", "level.thebackrooms.level_6",
            0, 6, true, 4, true, 0.85F, 4, "lethal");
    public static final LevelDef LEVEL_7 = new LevelDef("level_7", 7, "ocean", "level.thebackrooms.level_7",
            0, 12, false, 2, true, 0.3F, 2, "dangerous");
    public static final LevelDef LEVEL_9 = new LevelDef("level_9", 8, "suburbs", "level.thebackrooms.level_9",
            0, 8, false, 1, true, 0.35F, 3, "unsettling");
    public static final LevelDef LEVEL_11 = new LevelDef("level_11", 9, "hub", "level.thebackrooms.level_11",
            0, 8, true, 0, false, 0.0F, 0, "safe");
    public static final LevelDef LEVEL_37 = new LevelDef("level_37", 10, "poolrooms", "level.thebackrooms.level_37",
            0, 8, true, 0, false, 0.0F, 0, "calm");
    public static final LevelDef LEVEL_188 = new LevelDef("level_188", 11, "windows", "level.thebackrooms.level_188",
            0, 6, true, 1, true, 0.4F, 3, "hostile");
    public static final LevelDef LEVEL_RUN = new LevelDef("level_run", 12, "run", "level.thebackrooms.level_run",
            0, 5, true, 3, true, 1.0F, 6, "lethal");
    public static final LevelDef LEVEL_2015 = new LevelDef("level_2015", 13, "crt", "level.thebackrooms.level_2015",
            0, 7, true, 2, true, 0.45F, 3, "unsettling");
    public static final LevelDef LEVEL_END = new LevelDef("level_end", 14, "the_end", "level.thebackrooms.level_end",
            0, 8, true, 0, false, 0.0F, 0, "finale");

    public static final List<LevelDef> ALL = List.of(
            LEVEL_0, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4, LEVEL_5, LEVEL_6, LEVEL_7,
            LEVEL_9, LEVEL_11, LEVEL_37, LEVEL_188, LEVEL_RUN, LEVEL_2015, LEVEL_END);

    private Levels() {
    }

    public static Optional<LevelDef> byId(String id) {
        return ALL.stream().filter(level -> level.id().equals(id)).findFirst();
    }

    public static Optional<LevelDef> byDimension(net.minecraft.world.level.Level level) {
        String path = level.dimension().location().getPath();
        return ALL.stream().filter(def -> def.id().equals(path)).findFirst();
    }

    public static LevelDef byDepth(int depth) {
        return ALL.get(Math.max(0, Math.min(ALL.size() - 1, depth)));
    }

    public static LevelDef next(LevelDef current) {
        return byDepth(current.depth() + 1);
    }

    public static LevelDef previous(LevelDef current) {
        return byDepth(current.depth() - 1);
    }

    public static LevelDef first() {
        return LEVEL_0;
    }
}
