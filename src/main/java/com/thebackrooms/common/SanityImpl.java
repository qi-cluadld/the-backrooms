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

package com.thebackrooms.common;

import net.minecraft.nbt.CompoundTag;

public class SanityImpl implements Sanity {
    private int sanity = MAX;
    private boolean dirty = true;

    @Override
    public int getSanity() {
        return sanity;
    }

    @Override
    public void setSanity(int value) {
        int clamped = Math.max(0, Math.min(MAX, value));
        if (clamped != sanity) {
            sanity = clamped;
            dirty = true;
        }
    }

    @Override
    public void addSanity(int delta) {
        setSanity(sanity + delta);
    }

    @Override
    public boolean isDirty() {
        return dirty;
    }

    @Override
    public void clearDirty() {
        dirty = false;
    }

    public CompoundTag serialize() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Sanity", sanity);
        return tag;
    }

    public void deserialize(CompoundTag tag) {
        sanity = Math.max(0, Math.min(MAX, tag.getInt("Sanity")));
        dirty = true;
    }
}
