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

import com.thebackrooms.common.SanityEvents;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Moving between levels: doors, commands, and falling into the next one. */
public final class LevelTravel {
    private LevelTravel() {
    }

    /** Deterministic per player + level, so revisiting a level brings you back near your last spot. */
    public static BlockPos spawnFor(ServerPlayer player, LevelDef level) {
        Random random = new Random(player.getUUID().hashCode() * 31L + level.depth() * 7919L);
        int x = random.nextInt(20_000) - 10_000;
        int z = random.nextInt(20_000) - 10_000;
        return new BlockPos(x, level.walkY(), z);
    }

    public static boolean enter(ServerPlayer player, LevelDef level) {
        ServerLevel target = player.server.getLevel(level.dimension());
        if (target == null) {
            player.sendSystemMessage(Component.translatable("message.thebackrooms.no_dimension",
                    level.id()).withStyle(net.minecraft.ChatFormatting.RED));
            return false;
        }
        BlockPos spawn = spawnFor(player, level);
        player.teleportTo(target, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                player.getYRot(), player.getXRot());
        player.setDeltaMovement(0, 0, 0);
        nudgeOutOfWall(player, target);
        SanityEvents.markEntered(player);
        player.displayClientMessage(Component.translatable(level.titleKey())
                .withStyle(net.minecraft.ChatFormatting.YELLOW), true);
        target.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 0.7F, 1.4F);
        return true;
    }

    /** Called by a level door block. */
    public static void useDoor(ServerPlayer player, boolean deeper) {
        LevelDef current = Levels.byDimension(player.level()).orElse(null);
        if (current == null) {
            return;
        }
        LevelDef target;
        if (deeper) {
            target = current.depth() + 1 >= Levels.ALL.size() ? Levels.first() : Levels.next(current);
        } else {
            target = current.depth() == 0 ? Levels.LEVEL_0 : Levels.previous(current);
        }
        enter(player, target);
    }

    public static void nudgeOutOfWall(ServerPlayer player, ServerLevel level) {
        BlockPos origin = player.blockPosition();
        if (isStandable(level, origin)) {
            return;
        }
        for (int radius = 1; radius <= 14; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    BlockPos candidate = new BlockPos(origin.getX() + dx, origin.getY(), origin.getZ() + dz);
                    if (isStandable(level, candidate)) {
                        player.teleportTo(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5);
                        return;
                    }
                }
            }
        }
    }

    private static boolean isStandable(ServerLevel level, BlockPos feet) {
        return level.isEmptyBlock(feet)
                && level.isEmptyBlock(feet.above())
                && !level.getBlockState(feet.below()).isAir();
    }
}
