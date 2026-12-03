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

package com.thebackrooms.common.entity;

import com.thebackrooms.world.LevelDef;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * Which mobs live on which level, weighted. This table is the "per-level monsters" of the
 * mod; adding a level means adding its row here.
 */
public final class LevelMobs {
    public record Entry(EntityType<? extends Mob> type, int weight) {
    }

    private static final Map<String, List<Entry>> TABLE = new LinkedHashMap<>();

    static {
        // Level 0: the classic mix
        put("level_0",
                ModEntities.SMILER.get(), 30,
                ModEntities.HOUND.get(), 25,
                ModEntities.WANDERER.get(), 25,
                ModEntities.FACELING.get(), 15,
                ModEntities.HOWLER.get(), 5,
                ModEntities.SKIN_STEALER.get(), 4);
        // Level 1: safe zone, only facelings watching you
        put("level_1", ModEntities.FACELING.get(), 100);
        // Level 2: vents and pipes
        put("level_2",
                ModEntities.HOUND.get(), 30,
                ModEntities.CRAWLER.get(), 30,
                ModEntities.SMILER.get(), 20,
                ModEntities.DEATHMOTH.get(), 20);
        // Level 4: offices, facelings at the cubicles
        put("level_4",
                ModEntities.FACELING.get(), 40,
                ModEntities.SMILER.get(), 28,
                ModEntities.HOUND.get(), 22,
                ModEntities.SKIN_STEALER.get(), 10);
        // Level 5: deathmoths, and the Beast
        put("level_5",
                ModEntities.DEATHMOTH.get(), 38,
                ModEntities.SMILER.get(), 28,
                ModEntities.HOUND.get(), 18,
                ModEntities.SKIN_STEALER.get(), 8,
                ModEntities.BEAST.get(), 8);
        // Level 37: the wiki says there are no entities here. There are none.
        // Level !: hounds at a dead run
        put("level_run",
                ModEntities.HOUND.get(), 45,
                ModEntities.RUNNER.get(), 55);
        // Level 2015: things drawn to the last working screens
        put("level_2015",
                ModEntities.DEATHMOTH.get(), 40,
                ModEntities.FACELING.get(), 30,
                ModEntities.HOUND.get(), 20,
                ModEntities.CRAWLER.get(), 10);
        // The End: nothing follows you here.
    }

    private LevelMobs() {
    }

    private static void put(String level, Object... pairs) {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            @SuppressWarnings("unchecked")
            EntityType<? extends Mob> type = (EntityType<? extends Mob>) pairs[i];
            entries.add(new Entry(type, (Integer) pairs[i + 1]));
        }
        TABLE.put(level, entries);
    }

    public static boolean hasMobs(String levelId) {
        return !TABLE.getOrDefault(levelId, List.of()).isEmpty();
    }

    public static EntityType<? extends Mob> pick(LevelDef level, RandomSource random) {
        List<Entry> entries = TABLE.getOrDefault(level.id(), List.of());
        if (entries.isEmpty()) {
            return null;
        }
        int total = entries.stream().mapToInt(Entry::weight).sum();
        int roll = random.nextInt(Math.max(1, total));
        for (Entry entry : entries) {
            roll -= entry.weight();
            if (roll < 0) {
                return entry.type();
            }
        }
        return entries.get(0).type();
    }
}
