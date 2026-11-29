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

import com.thebackrooms.TheBackrooms;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * One Backrooms level: a dimension, a generation style and its survival rules.
 *
 * @param id            resource id, e.g. {@code level_0}
 * @param depth         progression order; doors step to {@code depth + 1}
 * @param style         generator style passed to {@code thebackrooms:level}
 * @param titleKey      translation key for the level title shown on entry
 * @param floorY        Y of the floor layer
 * @param ceilingY      Y of the ceiling layer (also the top of the generated volume)
 * @param hasCeiling    false for the open-sky levels (7, 9)
 * @param sanityDrain   sanity lost per second while inside
 * @param hostile       whether our mobs may spawn here
 * @param spawnChance   chance per spawn attempt
 * @param maxWanderers  cap of nearby mobs
 * @param danger        rough danger label, shown by /backrooms list
 */
public record LevelDef(String id, int depth, String style, String titleKey,
                       int floorY, int ceilingY, boolean hasCeiling, int sanityDrain,
                       boolean hostile, float spawnChance, int maxWanderers, String danger) {

    public ResourceKey<Level> dimension() {
        return ResourceKey.create(Registries.DIMENSION,
                new ResourceLocation(TheBackrooms.MOD_ID, id));
    }

    public int walkY() {
        return floorY + 1;
    }

    public String title() {
        return titleKey;
    }
}
