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

package com.thebackrooms.common.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * A flashlight. Right-click to switch it on: while it is on and held, the player gets
 * night vision (that is what the beam is worth in the dark) and the battery, tracked as
 * durability, drains. Turning it off stops the drain.
 */
public class FlashlightItem extends Item {
    private static final String ON_TAG = "on";
    /** Ticks of night vision handed out per refresh. */
    private static final int REFRESH_TICKS = 300;
    /** How often the battery drains (2 ticks = 10 minutes of light from 240 durability). */
    private static final int DRAIN_INTERVAL = 20 * 10;

    public FlashlightItem(Properties properties) {
        super(properties);
    }

    public static boolean isOn(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(ON_TAG);
    }

    private static void setOn(ItemStack stack, boolean on) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean(ON_TAG, on);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean on = !isOn(stack);
        setOn(stack, on);
        level.playSound(null, player.blockPosition(),
                on ? SoundEvents.LEVER_CLICK : SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundSource.PLAYERS, 0.7F, on ? 1.4F : 1.0F);
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable(
                    on ? "message.thebackrooms.flashlight_on" : "message.thebackrooms.flashlight_off")
                    .withStyle(on ? ChatFormatting.YELLOW : ChatFormatting.GRAY), true);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        if (!isOn(stack)) {
            return;
        }
        boolean held = player.getMainHandItem() == stack || player.getOffhandItem() == stack;
        if (!held) {
            return;
        }
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, REFRESH_TICKS, 0,
                    true, false, false));
        }
        if (player.tickCount % DRAIN_INTERVAL == 0) {
            stack.hurtAndBreak(1, player, broken -> {
            });
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isOn(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thebackrooms.flashlight").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(isOn(stack) ? "tooltip.thebackrooms.flashlight_on"
                        : "tooltip.thebackrooms.flashlight_off")
                .withStyle(isOn(stack) ? ChatFormatting.YELLOW : ChatFormatting.DARK_GRAY));
    }
}
