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
import com.thebackrooms.world.HiddenCloset;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Keeps vanilla and other mods' mobs out of the Backrooms.
 *
 * <p>The levels already use a spawner-free biome and dimension types that switch natural
 * spawning off, but a world generated before that fix still carries the old plains biome in
 * its chunks, and other mods can inject mobs past the light check. So this is the hard
 * guarantee, twice over:</p>
 *
 * <ol>
 *   <li>every mob spawn in our dimensions that is not ours is cancelled before the entity
 *       is added, whatever the spawn reason is;</li>
 *   <li>a sweep every second threw the loaded levels throws out anything that still slipped
 *       through (old chunks, reinforcement spawns, mobs carried in by another mod).</li>
 * </ol>
 *
 * <p>Two exceptions: the closet zombie, which is placed by hand in Level 0 and is how the
 * hidden advancement is earned, and any mob another mod has tagged with
 * {@link #VISITOR_TAG} - that tag is the public opt-in for companion mods whose entities are
 * meant to walk into the levels (the tag is saved in NBT, so it survives dimension changes).</p>
 */
public class SpawnGuard {
    /** Public opt-in tag: mobs carrying it are treated as visitors and are never swept out. */
    public static final String VISITOR_TAG = "thebackrooms:visitor";

    /** True for a mob that is allowed to exist inside our dimensions. */
    public static boolean isAllowed(net.minecraft.world.entity.Entity entity) {
        return entity instanceof Mob mob
                && (ModEntities.isModMob(mob.getType())
                        || mob.getTags().contains(VISITOR_TAG)
                        || mob.getTags().contains(HiddenCloset.ZOMBIE_TAG));
    }

    /** Cheapest rejection: refuse the spawn position check before anything is created. */
    @SubscribeEvent
    public void onSpawnPlacement(MobSpawnEvent.SpawnPlacementCheck event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !BackroomsWorld.isInside(level)) {
            return;
        }
        if (!ModEntities.isModMob(event.getEntityType())) {
            event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!BackroomsWorld.isInside(level)) {
            return;
        }
        EntityType<?> type = event.getEntity().getType();
        if (ModEntities.isModMob(type)) {
            return;
        }
        // the closet zombie never comes through this event, but keep the exemption explicit
        if (event.getEntity().getTags().contains(HiddenCloset.ZOMBIE_TAG)) {
            return;
        }
        event.setSpawnCancelled(true);
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        if (!BackroomsWorld.isInside(level) || level.players().isEmpty()) {
            return;
        }
        if (level.getGameTime() % 20L != 0L) {
            return;
        }
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof Mob mob && !mob.isRemoved() && !isAllowed(mob)) {
                mob.discard();
            }
        }
    }
}
