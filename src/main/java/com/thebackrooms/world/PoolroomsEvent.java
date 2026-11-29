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

import com.thebackrooms.common.BackroomsCapabilities;
import com.thebackrooms.common.Sanity;
import com.thebackrooms.network.PoolroomsEventMessage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Level 37's red dusk: every few minutes the light in the Poolrooms turns the colour of a
 * sunset that never sets, and while it lasts the water is toxic. Standing in it burns,
 * poisons and eats sanity until the red drains away.
 */
public class PoolroomsEvent {
    private static final int DUSK_TICKS = 20 * 90;
    private static final int MIN_CALM = 20 * 60 * 4;
    private static final int CALM_SPREAD = 20 * 60 * 4;

    private static final Map<ResourceKey<Level>, State> STATES = new HashMap<>();

    private static final class State {
        boolean active;
        long endsAt;
        long nextAt;
    }

    private static State state(ServerLevel level) {
        return STATES.computeIfAbsent(level.dimension(), key -> new State());
    }

    /** For the command, so a player can see the effect without waiting. */
    public static void force(ServerLevel level, boolean active) {
        State state = state(level);
        long now = level.getGameTime();
        if (active) {
            state.active = true;
            state.endsAt = now + DUSK_TICKS;
        } else {
            state.active = false;
            state.nextAt = now + MIN_CALM;
        }
        announce(level, active);
    }

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.level.isClientSide()) {
            return;
        }
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        LevelDef def = BackroomsWorld.levelOf(level);
        if (def == null || !def.id().equals("level_37")) {
            return;
        }
        State state = state(level);
        long now = level.getGameTime();
        if (state.nextAt == 0) {
            state.nextAt = now + MIN_CALM + level.getRandom().nextInt(CALM_SPREAD);
        }
        if (!state.active && now >= state.nextAt) {
            state.active = true;
            state.endsAt = now + DUSK_TICKS;
            announce(level, true);
        } else if (state.active && now >= state.endsAt) {
            state.active = false;
            state.nextAt = now + MIN_CALM + level.getRandom().nextInt(CALM_SPREAD);
            announce(level, false);
        }
        if (!state.active) {
            return;
        }
        if (now % 20 != 0) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!player.isInWater()) {
                continue;
            }
            player.hurt(level.damageSources().magic(), 1.0F);
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 0, false, false, false));
            BackroomsCapabilities.get(player).ifPresent(sanity -> sanity.addSanity(-4));
            level.sendParticles(ParticleTypes.BUBBLE, player.getX(), player.getY() + 0.2D, player.getZ(),
                    6, 0.4D, 0.1D, 0.4D, 0.01D);
        }
        if (now % 60 == 0) {
            level.playSound(null, level.getSharedSpawnPos(), SoundEvents.LAVA_AMBIENT,
                    SoundSource.AMBIENT, 0.35F, 1.6F);
        }
    }

    private static void announce(ServerLevel level, boolean active) {
        Component message = Component.translatable(
                        active ? "message.thebackrooms.poolrooms_dusk" : "message.thebackrooms.poolrooms_dawn")
                .withStyle(active ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.AQUA);
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(message);
            sendTo(player, active);
        }
        level.playSound(null, level.getSharedSpawnPos(),
                active ? SoundEvents.CONDUIT_ACTIVATE : SoundEvents.CONDUIT_DEACTIVATE,
                SoundSource.AMBIENT, 1.0F, active ? 0.7F : 1.2F);
    }

    /** Keep a player who walks in mid-dusk in sync with the fog. */
    @SubscribeEvent
    public void onChangedDimension(net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!event.getTo().equals(Levels.LEVEL_37.dimension())) {
            sendTo(player, false);
            return;
        }
        ServerLevel target = player.server.getLevel(Levels.LEVEL_37.dimension());
        if (target != null) {
            sendTo(player, isDusk(target));
        }
    }

    private static void sendTo(ServerPlayer player, boolean active) {
        com.thebackrooms.network.BackroomsNetwork.CHANNEL.sendTo(new PoolroomsEventMessage(active),
                player.connection.connection, net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT);
    }

    /** Client-side fog needs to know whether the level is currently red. */
    public static boolean isDusk(ServerLevel level) {
        State state = STATES.get(level.dimension());
        return state != null && state.active;
    }
}
