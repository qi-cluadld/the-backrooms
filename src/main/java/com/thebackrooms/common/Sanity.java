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

/**
 * Player sanity. Full is {@link Sanity#MAX}; zero means the Backrooms have claimed you.
 */
public interface Sanity {
    int MAX = 1000;

    int getSanity();

    /** Clamped to $[0, MAX]$. */
    void setSanity(int value);

    void addSanity(int delta);

    /** true when the value changed since the last sync. */
    boolean isDirty();

    void clearDirty();
}
