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

import com.thebackrooms.TheBackrooms;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TheBackrooms.MOD_ID);

    public static final RegistryObject<BlockEntityType<RealityTearBlockEntity>> REALITY_TEAR =
            BLOCK_ENTITIES.register("reality_tear",
                    () -> BlockEntityType.Builder.of(RealityTearBlockEntity::new,
                            ModBlocks.REALITY_TEAR.get()).build(null));

    public static final RegistryObject<BlockEntityType<OutpostBeaconBlockEntity>> OUTPOST_BEACON =
            BLOCK_ENTITIES.register("outpost_beacon",
                    () -> BlockEntityType.Builder.of(OutpostBeaconBlockEntity::new,
                            ModBlocks.OUTPOST_BEACON.get()).build(null));

    private ModBlockEntities() {
    }
}
