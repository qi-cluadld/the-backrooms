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

package com.thebackrooms.common.block;

import com.thebackrooms.common.item.ModItems;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * A supply crate: whatever someone else left behind. Breaking it gives a small random handful
 * of survival gear, which is how you re-stock before going deeper.
 */
public class SupplyCrateBlock extends Block {
    public SupplyCrateBlock(Properties properties) {
        super(properties);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        Vec3 origin = params.getOptionalParameter(LootContextParams.ORIGIN);
        java.util.Random random = new java.util.Random((long) (origin == null ? 0
                : origin.x * 31 + origin.y * 17 + origin.z * 13));

        List<ItemStack> drops = new java.util.ArrayList<>();
        int rolls = 1 + random.nextInt(3);
        for (int i = 0; i < rolls; i++) {
            switch (random.nextInt(7)) {
                case 0, 1 -> drops.add(new ItemStack(ModItems.ALMOND_WATER.get(), 1 + random.nextInt(2)));
                case 2 -> drops.add(new ItemStack(random.nextInt(4) == 0
                        ? ModItems.FLASHLIGHT.get() : ModItems.GLOWSTICK.get(), 1 + random.nextInt(3)));
                case 3 -> drops.add(new ItemStack(ModItems.BACKROOMS_ECHO.get()));
                case 4 -> drops.add(new ItemStack(net.minecraft.world.item.Items.BREAD, 1 + random.nextInt(2)));
                case 5 -> drops.add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
                default -> drops.add(new ItemStack(net.minecraft.world.item.Items.ROTTEN_FLESH));
            }
        }
        return drops;
    }
}
