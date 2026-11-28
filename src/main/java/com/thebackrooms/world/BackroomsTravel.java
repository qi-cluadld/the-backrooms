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

import com.thebackrooms.common.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** Overworld <-> Backrooms: the rift cutter takes you to Level 0 and back. */
public final class BackroomsTravel {
    private BackroomsTravel() {
    }

    public static boolean enter(ServerPlayer player) {
        return LevelTravel.enter(player, Levels.LEVEL_0);
    }

    public static boolean escapeToOverworld(ServerPlayer player) {
        ServerLevel overworld = player.server.overworld();
        BlockPos respawn = player.getRespawnPosition();
        if (respawn != null && player.getRespawnDimension().equals(Level.OVERWORLD)) {
            player.teleportTo(overworld, respawn.getX() + 0.5, respawn.getY() + 0.1, respawn.getZ() + 0.5,
                    player.getYRot(), player.getXRot());
        } else {
            BlockPos spawn = overworld.getSharedSpawnPos();
            player.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY() + 0.1, spawn.getZ() + 0.5,
                    player.getYRot(), player.getXRot());
        }
        player.setDeltaMovement(0, 0, 0);
        player.sendSystemMessage(Component.translatable("message.thebackrooms.escaped")
                .withStyle(net.minecraft.ChatFormatting.GOLD));
        return true;
    }

    /** Drops the reality tear at the player's feet when they land in Level 0. */
    public static void leaveTear(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos tear = player.blockPosition().offset(0, 0, 1);
        if (level.isEmptyBlock(tear)) {
            level.setBlockAndUpdate(tear, ModBlocks.REALITY_TEAR.get().defaultBlockState());
        }
    }
}
