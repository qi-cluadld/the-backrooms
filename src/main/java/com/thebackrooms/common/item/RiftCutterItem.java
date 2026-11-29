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
import com.thebackrooms.common.block.RealityTearBlock;
import com.thebackrooms.world.BackroomsWorld;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

/**
 * M.E.G. issue. The reality of the overworld is too thick to cut — this only opens a
 * way <em>out</em>, from the inside, and it costs the tool a piece of itself every time.
 * It is not how you get in.
 */
public class RiftCutterItem extends Item {
    public RiftCutterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!BackroomsWorld.isInside(level)) {
            player.displayClientMessage(Component.translatable("message.thebackrooms.cutter_outside")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        BlockPos spot = tearSpot(player, level);
        if (spot == null) {
            player.displayClientMessage(Component.translatable("message.thebackrooms.cutter_blocked")
                    .withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        Direction facing = player.getDirection().getOpposite();
        level.setBlockAndUpdate(spot, ModBlocks.REALITY_TEAR.get().defaultBlockState()
                .setValue(RealityTearBlock.FACING, facing));
        level.playSound(null, spot, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8F, 0.4F);
        level.playSound(null, spot, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7F, 0.5F);
        player.displayClientMessage(Component.translatable("message.thebackrooms.cutter_tear")
                .withStyle(ChatFormatting.DARK_PURPLE), false);
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        return InteractionResultHolder.consume(stack);
    }

    /** A free block in front of the player, close to the floor, where a tear can hang. */
    @Nullable
    private static BlockPos tearSpot(Player player, Level level) {
        BlockPos origin = player.blockPosition();
        Direction dir = player.getDirection();
        for (int distance = 1; distance <= 2; distance++) {
            BlockPos ahead = origin.relative(dir, distance);
            for (int dy = 0; dy >= -1; dy--) {
                BlockPos candidate = ahead.offset(0, dy, 0);
                if (level.isEmptyBlock(candidate) && level.isEmptyBlock(candidate.above())) {
                    return candidate;
                }
            }
        }
        return null;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thebackrooms.rift_cutter").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.thebackrooms.rift_cutter_uses").withStyle(ChatFormatting.DARK_GRAY));
    }
}
