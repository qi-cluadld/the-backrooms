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

import com.thebackrooms.world.BackroomsWorld;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Keeps vanilla and other mods' mobs out of the Backrooms.
 *
 * <p>The levels already use a spawner-free biome and dimension types that switch natural
 * spawning off, but another mod can inject spawns into a biome or bypass the light check.
 * This handler is the hard guarantee: a mob that is not ours, spawning naturally (or from a
 * spawner or chunk generation) inside our dimensions, is cancelled.</p>
 */
public class SpawnGuard {
    @SubscribeEvent
    public void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!BackroomsWorld.isInside(level)) {
            return;
        }
        MobSpawnType type = event.getSpawnType();
        if (type != MobSpawnType.NATURAL && type != MobSpawnType.CHUNK_GENERATION
                && type != MobSpawnType.SPAWNER) {
            return;
        }
        EntityType<?> entityType = event.getEntity().getType();
        if (!ModEntities.isModMob(entityType)) {
            event.setSpawnCancelled(true);
        }
    }
}
