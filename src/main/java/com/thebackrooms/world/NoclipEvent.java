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

import com.thebackrooms.network.BackroomsNetwork;
import com.thebackrooms.network.NoclipGlitchMessage;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.NetworkDirection;

/**
 * How people get into the Backrooms: they do not choose to.
 *
 * <p>Stand in the dark, shove yourself into a wall, or fall out of the world for long
 * enough and reality loses its grip. There is a warning — the sound goes flat, the heart
 * speeds up, the edges of the screen turn yellow — but no way to stop it. The first time
 * always happens; after that the threshold is higher and the moment is random.</p>
 *
 * <p>The rift cutter is deliberately <em>not</em> an entrance. You cannot buy your way in.</p>
 */
public class NoclipEvent {
    /** Exposure gained per tick while standing inside blocks. */
    private static final double SOLID_GAIN = 2.5;
    /** Exposure gained per tick while sprinting into a wall. */
    private static final double WALL_GAIN = 1.0;
    /** Exposure gained per tick while it is dark and the sky is out of sight. */
    private static final double DARK_GAIN = 0.35;
    /** Exposure decays away when you stop feeding it. */
    private static final double DECAY = 0.995;
    /** Random chance per tick once the threshold is reached. */
    private static final float TRIGGER_CHANCE = 0.012F;
    /** How long the warning lasts before you are gone. */
    private static final int WARN_TICKS = 70;
    /** Nothing pulls you back in for this long after you escaped. */
    private static final long ESCAPE_GRACE = 20L * 300L;
    /** Falling this far below the world floor means you already left. */
    private static final int VOID_MARGIN = 20;

    private static final String ENTERED_TAG = "thebackrooms_entered";
    private static final String ESCAPE_TAG = "thebackrooms_escape_time";
    private static final String ANCHOR_TAG = "thebackrooms_anchor";

    private static final Map<UUID, State> STATE = new HashMap<>();

    /** Per-player exposure bookkeeping. */
    private static final class State {
        double exposure;
        double threshold;
        int warn;
    }

    public static void reset(ServerPlayer player) {
        STATE.remove(player.getUUID());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (!player.isAlive()) {
            STATE.remove(player.getUUID());
            return;
        }
        State state = STATE.computeIfAbsent(player.getUUID(), id -> newState(player));

        if (state.warn > 0) {
            tickWarning(player, state);
            return;
        }
        if (BackroomsWorld.isInside(player.level()) || player.isCreative() || player.isSpectator()
                || isAnchored(player) || recentlyEscaped(player)) {
            state.exposure = 0.0D;
            return;
        }

        // fell out of the world: there is nothing left to hold on to
        Level level = player.level();
        if (player.getY() < level.getMinBuildHeight() - VOID_MARGIN) {
            pull(player, state);
            return;
        }

        double gain = exposureGain(player);
        if (gain > 0.0D) {
            state.exposure = Math.min(state.threshold * 1.15D, state.exposure + gain);
        } else {
            state.exposure = Math.max(0.0D, state.exposure * DECAY - 0.02D);
        }
        if (state.exposure >= state.threshold
                && player.getRandom().nextFloat() < TRIGGER_CHANCE) {
            startWarning(player, state);
        }
    }

    private static State newState(ServerPlayer player) {
        State state = new State();
        Random random = new Random(player.getUUID().hashCode() ^ 0x5DEECE66DL);
        boolean first = !tag(player).getBoolean(ENTERED_TAG);
        // the first one always comes; afterwards you have to be unlucky
        state.threshold = first ? 220.0D + random.nextDouble() * 160.0D
                : 620.0D + random.nextDouble() * 480.0D;
        return state;
    }

    private static double exposureGain(ServerPlayer player) {
        Level level = player.level();
        BlockPos feet = player.blockPosition();
        double gain = 0.0D;
        if (suffocating(level, feet)) {
            gain += SOLID_GAIN;
        } else if (player.horizontalCollision && player.isSprinting()
                && player.getDeltaMovement().horizontalDistanceSqr() > 0.01D) {
            gain += WALL_GAIN;
        }
        if (level.getMaxLocalRawBrightness(feet) <= 3 && !level.canSeeSky(feet)) {
            gain += DARK_GAIN;
        }
        return gain;
    }

    private static boolean suffocating(Level level, BlockPos feet) {
        BlockState low = level.getBlockState(feet);
        BlockState high = level.getBlockState(feet.above());
        return low.isSuffocating(level, feet) || high.isSuffocating(level, feet.above());
    }

    private static void startWarning(ServerPlayer player, State state) {
        state.warn = WARN_TICKS;
        state.exposure = 0.0D;
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, WARN_TICKS + 20, 0, false, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, WARN_TICKS, 0, false, false, false));
        BackroomsNetwork.CHANNEL.sendTo(new NoclipGlitchMessage(WARN_TICKS),
                player.connection.connection, NetworkDirection.PLAY_TO_CLIENT);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.AMBIENT, 0.6F, 0.45F);
    }

    private static void tickWarning(ServerPlayer player, State state) {
        state.warn--;
        if (state.warn % 14 == 0) {
            float progress = 1.0F - state.warn / (float) WARN_TICKS;
            player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT,
                    SoundSource.AMBIENT, 0.9F, 0.6F + 0.5F * progress);
            player.level().playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE.value(),
                    SoundSource.AMBIENT, 0.7F, 0.3F);
        }
        if (state.warn <= 0) {
            pull(player, state);
        }
    }

    /** The moment the wall gives. */
    private static void pull(ServerPlayer player, State state) {
        state.warn = 0;
        state.exposure = 0.0D;
        tag(player).putBoolean(ENTERED_TAG, true);
        if (!LevelTravel.enter(player, Levels.LEVEL_0)) {
            // no dimension loaded: put the player back where nothing happened
            state.exposure = 0.0D;
            return;
        }
        HiddenCloset.ensure(player);
        player.displayClientMessage(Component.translatable("message.thebackrooms.noclip")
                .withStyle(ChatFormatting.DARK_GRAY), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRAVEL,
                SoundSource.AMBIENT, 0.4F, 0.2F);
    }

    private static boolean isAnchored(ServerPlayer player) {
        return tag(player).getBoolean(ANCHOR_TAG);
    }

    private static boolean recentlyEscaped(ServerPlayer player) {
        CompoundTag data = tag(player);
        if (!data.contains(ESCAPE_TAG)) {
            return false;
        }
        long escaped = data.getLong(ESCAPE_TAG);
        return player.server.overworld().getGameTime() - escaped < ESCAPE_GRACE;
    }

    /** Called from {@link BackroomsTravel} whenever someone gets back out. */
    public static void markEscaped(ServerPlayer player) {
        tag(player).putLong(ESCAPE_TAG, player.server.overworld().getGameTime());
        STATE.remove(player.getUUID());
    }

    public static boolean toggleAnchor(ServerPlayer player) {
        CompoundTag data = tag(player);
        boolean anchored = !data.getBoolean(ANCHOR_TAG);
        data.putBoolean(ANCHOR_TAG, anchored);
        STATE.remove(player.getUUID());
        return anchored;
    }

    private static CompoundTag tag(ServerPlayer player) {
        return player.getPersistentData();
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            STATE.remove(player.getUUID());
        }
    }
}
