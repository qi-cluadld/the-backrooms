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
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The shared layout engine: a grid of rooms, walls on the grid lines with guaranteed
 * doorways, pillars at the crossings, a ceiling with lights, and level doors.
 *
 * <p>Every level differs only by its palette, dimensions, densities and a few overrides,
 * so the whole "level" concept stays in one place.</p>
 */
public class GridShape implements LevelShape {

    /** Everything that makes one level look different from another. */
    public static final class Spec {
        public final LevelDef level;
        public final int cell;
        public final int wallPercent;
        public final int height;
        public final int lightCellPeriod;
        public final int pillarOpenPercent;
        public final BlockState floor;
        public final BlockState floorAlt;
        public final int floorAltPercent;
        public final BlockState wall;
        public final BlockState wallAlt;
        public final int wallAltPercent;
        public final BlockState ceiling;
        public final BlockState light;
        public final BlockState pipe;
        public final int pipeCellPeriod;
        public final BlockState accent;
        public final int accentPercent;
        public final int doorPercent;
        public final BlockState beacon;
        public final int beaconPercent;
        public final BlockState doorDeep;
        public final BlockState doorBack;
        public final long salt;

        private Spec(Builder builder) {
            this.level = builder.level;
            this.cell = builder.cell;
            this.wallPercent = builder.wallPercent;
            this.height = builder.height;
            this.lightCellPeriod = builder.lightCellPeriod;
            this.pillarOpenPercent = builder.pillarOpenPercent;
            this.floor = builder.floor;
            this.floorAlt = builder.floorAlt;
            this.floorAltPercent = builder.floorAltPercent;
            this.wall = builder.wall;
            this.wallAlt = builder.wallAlt;
            this.wallAltPercent = builder.wallAltPercent;
            this.ceiling = builder.ceiling;
            this.light = builder.light;
            this.pipe = builder.pipe;
            this.pipeCellPeriod = builder.pipeCellPeriod;
            this.accent = builder.accent;
            this.accentPercent = builder.accentPercent;
            this.doorPercent = builder.doorPercent;
            this.beacon = builder.beacon;
            this.beaconPercent = builder.beaconPercent;
            this.doorDeep = builder.doorDeep;
            this.doorBack = builder.doorBack;
            this.salt = builder.salt;
        }

        public static Builder builder() {
            return new Builder();
        }

        public LevelDef level() {
            return level;
        }

        public static final class Builder {
            private LevelDef level;
            private int cell = 8;
            private int wallPercent = 50;
            private int height = 7;
            private int lightCellPeriod = 3;
            private int pillarOpenPercent = 20;
            private BlockState floor;
            private BlockState floorAlt;
            private int floorAltPercent;
            private BlockState wall;
            private BlockState wallAlt;
            private int wallAltPercent;
            private BlockState ceiling;
            private BlockState light;
            private BlockState pipe;
            private int pipeCellPeriod;
            private BlockState accent;
            private int accentPercent;
            private int doorPercent = 6;
            private BlockState beacon;
            private int beaconPercent;
            private BlockState doorDeep;
            private BlockState doorBack;
            private long salt;

            public Builder level(LevelDef value) {
                this.level = value;
                return this;
            }

            public Builder cell(int value) {
                this.cell = value;
                return this;
            }

            public Builder wallPercent(int value) {
                this.wallPercent = value;
                return this;
            }

            public Builder height(int value) {
                this.height = value;
                return this;
            }

            public Builder lightCellPeriod(int value) {
                this.lightCellPeriod = value;
                return this;
            }

            public Builder pillarOpenPercent(int value) {
                this.pillarOpenPercent = value;
                return this;
            }

            public Builder floor(BlockState value) {
                this.floor = value;
                return this;
            }

            public Builder floorAlt(BlockState value) {
                this.floorAlt = value;
                return this;
            }

            public Builder floorAltPercent(int value) {
                this.floorAltPercent = value;
                return this;
            }

            public Builder wall(BlockState value) {
                this.wall = value;
                return this;
            }

            public Builder wallAlt(@Nullable BlockState value) {
                this.wallAlt = value;
                return this;
            }

            public Builder wallAltPercent(int value) {
                this.wallAltPercent = value;
                return this;
            }

            public Builder ceiling(BlockState value) {
                this.ceiling = value;
                return this;
            }

            public Builder light(BlockState value) {
                this.light = value;
                return this;
            }

            public Builder pipe(BlockState value, int period) {
                this.pipe = value;
                this.pipeCellPeriod = period;
                return this;
            }

            public Builder accent(BlockState value, int percent) {
                this.accent = value;
                this.accentPercent = percent;
                return this;
            }

            public Builder beacon(BlockState value, int percent) {
                this.beacon = value;
                this.beaconPercent = percent;
                return this;
            }

            public Builder doorPercent(int value) {
                this.doorPercent = value;
                return this;
            }

            public Builder doorDeep(BlockState value) {
                this.doorDeep = value;
                return this;
            }

            public Builder doorBack(BlockState value) {
                this.doorBack = value;
                return this;
            }

            public Builder salt(long value) {
                this.salt = value;
                return this;
            }

            public Spec build() {
                return new Spec(this);
            }
        }
    }

    protected final Spec spec;

    public GridShape(Spec spec) {
        this.spec = spec;
    }

    public Spec spec() {
        return spec;
    }

    @Override
    public int floorY() {
        return spec.level().floorY();
    }

    @Override
    public int ceilingY() {
        return spec.level().ceilingY();
    }

    protected int walkY() {
        return spec.level().walkY();
    }

    // ------------------------------------------------------------------ noise
    public static long hash(long seed, int x, int z, int salt) {
        long h = seed ^ 0x9E3779B97F4A7C15L;
        h ^= (long) x * 0xC2B2AE3D27D4EB4FL;
        h ^= (long) z * 0x165667B19E3779F9L;
        h ^= salt * 0x27D4EB2F165667C5L;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return h;
    }

    protected long roll(int x, int z, int salt) {
        return Long.remainderUnsigned(hash(spec.salt, x, z, salt), 100);
    }

    protected long cellRoll(int gx, int gz, int salt) {
        return Long.remainderUnsigned(hash(spec.salt, gx, gz, salt), 100);
    }

    // ------------------------------------------------------------------ layout
    protected boolean isWall(int x, int z) {
        int cell = spec.cell;
        int gx = Math.floorDiv(x, cell);
        int gz = Math.floorDiv(z, cell);
        int lx = Math.floorMod(x, cell);
        int lz = Math.floorMod(z, cell);

        if (lx == 0 && lz == 0) {
            return cellRoll(gx, gz, 5) >= spec.pillarOpenPercent;
        }
        if (lx == 0) {
            if (cellRoll(gx, gz, 2) >= spec.wallPercent) {
                return false;
            }
            return lz != 3 && lz != 4;
        }
        if (lz == 0) {
            if (cellRoll(gx, gz, 4) >= spec.wallPercent) {
                return false;
            }
            return lx != 3 && lx != 4;
        }
        return false;
    }

    /** Doors sit in a wall segment, one block wide, two blocks tall. */
    protected boolean isDoorSite(int x, int z) {
        int cell = spec.cell;
        int lx = Math.floorMod(x, cell);
        int lz = Math.floorMod(z, cell);
        int gx = Math.floorDiv(x, cell);
        int gz = Math.floorDiv(z, cell);
        if (lx == 0 && lz == 1) {
            return cellRoll(gx, gz, 21) < spec.doorPercent;
        }
        if (lz == 0 && lx == 1) {
            return cellRoll(gx, gz, 22) < spec.doorPercent;
        }
        return false;
    }

    protected boolean goesDeeper(int x, int z) {
        return roll(x, z, 23) < 55;
    }

    protected boolean isLight(int x, int z) {
        int period = spec.lightCellPeriod * spec.cell;
        if (period <= 0) {
            return false;
        }
        int mid = spec.cell / 2;
        return Math.floorMod(x - mid, period) == 0 && Math.floorMod(z - mid, period) == 0;
    }

    protected boolean isPipe(int x, int z) {
        if (spec.pipe == null || spec.pipeCellPeriod <= 0) {
            return false;
        }
        int period = spec.pipeCellPeriod * spec.cell;
        return Math.floorMod(x, period) == 2 || Math.floorMod(z, period) == 2;
    }

    @Nullable
    protected BlockState interiorAt(int x, int y, int z) {
        if (spec.beacon != null && spec.beaconPercent > 0 && y == walkY()
                && Math.floorMod(x, spec.cell) == spec.cell / 2
                && Math.floorMod(z, spec.cell) == spec.cell / 2) {
            int gx = Math.floorDiv(x, spec.cell);
            int gz = Math.floorDiv(z, spec.cell);
            if (cellRoll(gx, gz, 61) < spec.beaconPercent) {
                return spec.beacon;
            }
        }
        if (spec.accent == null || spec.accentPercent <= 0 || y != walkY()) {
            return null;
        }
        return roll(x, z, 31) < spec.accentPercent ? spec.accent : null;
    }

    protected BlockState floorAt(int x, int z) {
        if (spec.floorAlt != null && spec.floorAltPercent > 0
                && roll(x, z, 11) < spec.floorAltPercent) {
            return spec.floorAlt;
        }
        return spec.floor;
    }

    protected BlockState wallAt(int x, int y, int z) {
        if (spec.wallAlt != null && spec.wallAltPercent > 0
                && roll(x, y * 31 + z, 12) < spec.wallAltPercent) {
            return spec.wallAlt;
        }
        return spec.wall;
    }

    @Override
    @Nullable
    public BlockState stateAt(int x, int y, int z) {
        int floorY = floorY();
        int ceilingY = ceilingY();
        if (y < floorY || y > ceilingY) {
            return null;
        }
        if (y == floorY) {
            return floorAt(x, z);
        }
        if (y == ceilingY) {
            return isLight(x, z) ? spec.light : spec.ceiling;
        }
        if (y == ceilingY - 1 && isPipe(x, z)) {
            return spec.pipe;
        }
        if (isWall(x, z)) {
            if ((y == walkY() || y == walkY() + 1) && isDoorSite(x, z)) {
                return goesDeeper(x, z) ? spec.doorDeep : spec.doorBack;
            }
            return wallAt(x, y, z);
        }
        return interiorAt(x, y, z);
    }
}
