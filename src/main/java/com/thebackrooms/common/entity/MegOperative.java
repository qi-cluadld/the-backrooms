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

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * M.E.G. (Major Explorer Group) — the organisation that actually helps. Operatives man the
 * outposts, trade iron for water, and hand out three standing contracts.
 */
public class MegOperative extends PathfinderMob {
    private static final String QUEST_KEY = "thebackrooms_meg_stage";

    public MegOperative(EntityType<? extends MegOperative> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 12.0F, 0.4F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        int stage = stageOf(player);
        ItemStack held = player.getItemInHand(hand);

        if (stage >= 3) {
            player.sendSystemMessage(Component.translatable("message.thebackrooms.meg_done")
                    .withStyle(ChatFormatting.GOLD));
            return InteractionResult.PASS;
        }

        Item required = requiredItem(stage);
        int amount = requiredAmount(stage);

        if (!held.is(required)) {
            player.sendSystemMessage(Component.translatable("message.thebackrooms.meg_quest_current",
                    Component.translatable(itemKey(stage)), amount, stage + 1)
                    .withStyle(ChatFormatting.GRAY));
            if (held.isEmpty()) {
                player.sendSystemMessage(Component.translatable("message.thebackrooms.meg_hint")
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return InteractionResult.PASS;
        }
        if (countOf(player, required) < amount) {
            player.sendSystemMessage(Component.translatable("message.thebackrooms.meg_quest_missing",
                    amount - countOf(player, required)).withStyle(ChatFormatting.GRAY));
            return InteractionResult.PASS;
        }

        consume(player, required, amount);
        reward(player, stage);
        setStage(player, stage + 1);
        this.level().playSound(null, this.blockPosition(), SoundEvents.VILLAGER_YES,
                SoundSource.NEUTRAL, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("message.thebackrooms.meg_quest_done", stage + 1)
                .withStyle(ChatFormatting.YELLOW));
        return InteractionResult.CONSUME;
    }

    // ------------------------------------------------------------------ quest data
    public static int stageOf(Player player) {
        CompoundTag data = player.getPersistentData();
        return data.getInt(QUEST_KEY);
    }

    public static void setStage(Player player, int stage) {
        player.getPersistentData().putInt(QUEST_KEY, stage);
    }

    private static Item requiredItem(int stage) {
        return switch (stage) {
            case 0 -> Items.ROTTEN_FLESH;
            case 1 -> Items.IRON_INGOT;
            default -> Items.ENDER_PEARL;
        };
    }

    private static int requiredAmount(int stage) {
        return switch (stage) {
            case 0 -> 8;
            case 1 -> 4;
            default -> 1;
        };
    }

    private static String itemKey(int stage) {
        return switch (stage) {
            case 0 -> "item.minecraft.rotten_flesh";
            case 1 -> "item.minecraft.iron_ingot";
            default -> "item.minecraft.ender_pearl";
        };
    }

    private static void reward(Player player, int stage) {
        switch (stage) {
            case 0 -> {
                give(player, com.thebackrooms.common.item.ModItems.ALMOND_WATER.get(), 2);
                give(player, com.thebackrooms.common.item.ModItems.BACKROOMS_ECHO.get(), 1);
            }
            case 1 -> {
                give(player, com.thebackrooms.common.item.ModItems.RIFT_CUTTER.get(), 1);
                give(player, com.thebackrooms.common.item.ModItems.GLOWSTICK.get(), 3);
            }
            default -> {
                give(player, com.thebackrooms.common.item.ModItems.MEG_BADGE.get(), 1);
                give(player, com.thebackrooms.common.item.ModItems.ALMOND_WATER.get(), 2);
            }
        }
    }

    private static int countOf(Player player, Item item) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void consume(Player player, Item item, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(item)) {
                continue;
            }
            int take = Math.min(remaining, stack.getCount());
            stack.shrink(take);
            remaining -= take;
        }
    }

    private static void give(Player player, Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) {
            ItemEntity drop = player.drop(stack, false);
            if (drop != null) {
                drop.setNoPickUpDelay();
            }
        }
    }
}
