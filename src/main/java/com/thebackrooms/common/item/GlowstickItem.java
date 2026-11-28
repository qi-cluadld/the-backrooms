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

import com.thebackrooms.common.block.ModBlocks;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Snap it, drop it, and it glows for a while. The dark is not empty. */
public class GlowstickItem extends Item {
    public GlowstickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockPos target = BlockPos.containing(player.getLookAngle().scale(2.0).add(player.getEyePosition()));
        if (level.isEmptyBlock(target)) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(target, ModBlocks.GLOWSTICK_LIGHT.get().defaultBlockState());
                level.playSound(null, target, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.6F);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResultHolder.consume(stack);
        }
        if (!level.isClientSide) {
            player.sendSystemMessage(Component.translatable("message.thebackrooms.glowstick_blocked")
                    .withStyle(ChatFormatting.GRAY));
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thebackrooms.glowstick").withStyle(ChatFormatting.DARK_AQUA));
    }
}
