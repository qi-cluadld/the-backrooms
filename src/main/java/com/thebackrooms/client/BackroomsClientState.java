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

package com.thebackrooms.client;

import com.thebackrooms.common.Sanity;

/** Client-side mirror of the local player's sanity. */
public final class BackroomsClientState {
    private static int sanity = Sanity.MAX;
    private static boolean redDusk;
    private static int glitch;

    private BackroomsClientState() {
    }

    public static int getSanity() {
        return sanity;
    }

    public static void setSanity(int value) {
        sanity = Math.max(0, Math.min(Sanity.MAX, value));
    }

    public static void setRedDusk(boolean active) {
        redDusk = active;
    }

    public static boolean isRedDusk() {
        return redDusk;
    }

    /** Ticks left until reality finishes letting go. 0 means nothing is happening. */
    public static int glitchTicks() {
        return glitch;
    }

    public static void setGlitch(int ticks) {
        glitch = Math.max(0, ticks);
    }

    public static void tickGlitch() {
        if (glitch > 0) {
            glitch--;
        }
    }

    /** 0.0 (lucid) .. 1.0 (gone). */
    public static float madness() {
        return 1.0F - (sanity / (float) Sanity.MAX);
    }
}
