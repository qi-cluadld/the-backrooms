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

package com.thebackrooms.common;

import com.thebackrooms.network.BackroomsNetwork;
import com.thebackrooms.network.SanitySyncMessage;
import com.thebackrooms.world.BackroomsWorld;
import com.thebackrooms.world.LevelDef;
import com.thebackrooms.world.LevelTravel;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Drives the sanity clock. Each level declares its own drain: the Poolrooms are calm,
 * Level ! is lethal. Also throws the occasional hallucination at the player's ears.
 */
public class SanityEvents {
    private static final int GRACE_TICKS = 100;
    private static final Map<UUID, Integer> ENTERED = new HashMap<>();

    public static void markEntered(ServerPlayer player) {
        ENTERED.put(player.getUUID(), player.server.getTickCount());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Sanity sanity = BackroomsCapabilities.get(player).orElse(null);
        if (sanity == null || !player.isAlive()) {
            return;
        }
        LevelDef def = BackroomsWorld.levelOf(player.level());
        int grace = def == null ? 0
                : GRACE_TICKS - (player.server.getTickCount() - ENTERED.getOrDefault(player.getUUID(), -100000));

        if (def != null) {
            if (grace <= 0) {
                int drain = def.sanityDrain();
                if (drain > 0) {
                    BlockPos pos = player.blockPosition();
                    int light = player.level().getMaxLocalRawBrightness(pos);
                    boolean bright = light >= 10;
                    boolean holdingLight = player.getMainHandItem().is(com.thebackrooms.common.item.ModItems.GLOWSTICK.get())
                            || player.getOffhandItem().is(com.thebackrooms.common.item.ModItems.GLOWSTICK.get());
                    if (bright) {
                        drain--;
                    }
                    if (holdingLight) {
                        drain--;
                    }
                    if (player.isShiftKeyDown()) {
                        drain++;
                    }
                    if (player.getRemainingFireTicks() > 0) {
                        drain += 2;
                    }
                    if (player.tickCount % 20 == 0 && drain > 0) {
                        sanity.addSanity(-drain);
                    }
                } else if (sanity.getSanity() < Sanity.MAX && player.tickCount % 40 == 0) {
                    // calm levels slowly give it back
                    sanity.addSanity(1);
                }
                if (def.hostile()) {
                    applyMadness(player, sanity);
                }
                if (player.tickCount % 20 == 0) {
                    // something nearby eats at you even when the light is on
                    int watchers = player.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                            player.getBoundingBox().inflate(8.0D),
                            mob -> mob instanceof com.thebackrooms.common.entity.Smiler
                                    || mob instanceof com.thebackrooms.common.entity.Hound
                                    || mob instanceof com.thebackrooms.common.entity.Crawler
                                    || mob instanceof com.thebackrooms.common.entity.Beast).size();
                    if (watchers > 0) {
                        sanity.addSanity(-Math.min(3, watchers));
                        if (player.getRandom().nextInt(3) == 0) {
                            player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT,
                                    SoundSource.AMBIENT, 0.7F, 0.8F);
                        }
                    }
                }
            }
        } else if (sanity.getSanity() < Sanity.MAX && player.tickCount % 80 == 0) {
            sanity.addSanity(1);
        }

        if (player.tickCount % 2 == 0 && sanity.isDirty()) {
            BackroomsNetwork.CHANNEL.sendTo(new SanitySyncMessage(sanity.getSanity()),
                    player.connection.connection, net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT);
            sanity.clearDirty();
        }
    }

    private void applyMadness(ServerPlayer player, Sanity sanity) {
        int value = sanity.getSanity();
        RandomSource random = player.getRandom();
        Level level = player.level();

        if (value < 600 && random.nextInt(240) == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE.value(),
                    SoundSource.AMBIENT, 0.5F, 0.55F + random.nextFloat() * 0.2F);
        }
        if (value < 300 && random.nextInt(160) == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.SCULK_BLOCK_SPREAD,
                    SoundSource.AMBIENT, 0.8F, 0.6F);
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0, false, false, false));
        }
        if (value < 120 && random.nextInt(200) == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_STARE,
                    SoundSource.HOSTILE, 0.6F, 0.5F);
            level.playSound(null, player.blockPosition(), SoundEvents.SCULK_BLOCK_SPREAD,
                    SoundSource.AMBIENT, 0.9F, 0.45F);
        }
        if (value <= 0) {
            swallow(player, sanity);
        }
    }

    /** At zero sanity the level simply moves you somewhere else. */
    private void swallow(ServerPlayer player, Sanity sanity) {
        LevelDef def = BackroomsWorld.levelOf(player.level());
        ServerLevel level = (ServerLevel) player.level();
        RandomSource random = player.getRandom();
        Vec3 from = player.position();
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = 96 + random.nextDouble() * 96;
        int x = Mth.floor(from.x + Math.cos(angle) * dist);
        int z = Mth.floor(from.z + Math.sin(angle) * dist);
        int y = def == null ? BackroomsWorld.WALK_Y : def.walkY();

        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_DROWN,
                SoundSource.PLAYERS, 1.5F, 0.4F);
        player.teleportTo(x + 0.5, y, z + 0.5);
        LevelTravel.nudgeOutOfWall(player, level);
        sanity.setSanity(120);
        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.thebackrooms.lost")
                .withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC));
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ENTERED.remove(player.getUUID());
        }
    }
}
