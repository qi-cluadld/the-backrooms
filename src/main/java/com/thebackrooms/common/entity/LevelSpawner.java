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
import com.thebackrooms.world.LevelDef;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Spawns each level's own mob table, out of sight, up to a per-level cap.
 * The table itself lives in {@link LevelMobs}.
 */
public class LevelSpawner {
    private static final int SPAWN_INTERVAL = 20 * 20;

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide()) {
            return;
        }
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        LevelDef def = BackroomsWorld.levelOf(level);
        if (def == null || def.spawnChance() <= 0.0F || !LevelMobs.hasMobs(def.id())) {
            return;
        }
        if (level.getGameTime() % SPAWN_INTERVAL != 0) {
            return;
        }
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) {
            return;
        }
        RandomSource random = level.getRandom();
        ServerPlayer anchor = players.get(random.nextInt(players.size()));

        int nearby = level.getEntitiesOfClass(Mob.class, anchor.getBoundingBox().inflate(90.0D),
                mob -> mob instanceof Smiler || mob instanceof Hound || mob instanceof Wanderer
                        || mob instanceof Faceling || mob instanceof Deathmoth
                        || mob instanceof Crawler || mob instanceof Beast).size();
        if (nearby >= def.maxWanderers()) {
            return;
        }
        if (random.nextFloat() > def.spawnChance()) {
            return;
        }
        EntityType<? extends Mob> type = LevelMobs.pick(def, random);
        if (type == null) {
            return;
        }
        if (type == ModEntities.BEAST.get() && level.getEntitiesOfClass(Beast.class,
                anchor.getBoundingBox().inflate(96.0D)).size() >= 1) {
            return;
        }
        spawn(level, anchor, random, type);
    }

    private void spawn(ServerLevel level, ServerPlayer anchor, RandomSource random,
                       EntityType<? extends Mob> type) {
        LevelDef def = BackroomsWorld.levelOf(level);
        if (def == null) {
            return;
        }
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = 20.0D + random.nextDouble() * 26.0D;
            int x = anchor.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
            int z = anchor.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);
            BlockPos floor = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos(x, def.walkY(), z));
            BlockPos spawnPos = new BlockPos(x, floor.getY(), z);
            BlockState below = level.getBlockState(spawnPos.below());
            if (!level.isEmptyBlock(spawnPos) || !level.isEmptyBlock(spawnPos.above())
                    || !below.isFaceSturdy(level, spawnPos.below(), Direction.UP)) {
                continue;
            }
            if (anchor.distanceToSqr(x + 0.5D, spawnPos.getY(), z + 0.5D) < 16.0D * 16.0D) {
                continue;
            }
            Mob mob = type.create(level);
            if (mob == null) {
                return;
            }
            mob.moveTo(x + 0.5D, spawnPos.getY(), z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.EVENT, null, null);
            level.addFreshEntity(mob);
            level.playSound(null, spawnPos, net.minecraft.sounds.SoundEvents.WARDEN_LISTENING,
                    net.minecraft.sounds.SoundSource.HOSTILE, 0.3F, 0.5F);
            return;
        }
    }
}
