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

import com.thebackrooms.TheBackrooms;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Registers the player {@link Sanity} capability. */
public final class BackroomsCapabilities {
    public static final Capability<Sanity> SANITY = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static final ResourceLocation SANITY_ID =
            new ResourceLocation(TheBackrooms.MOD_ID, "sanity");

    private BackroomsCapabilities() {
    }

    public static void onRegister(RegisterCapabilitiesEvent event) {
        event.register(Sanity.class);
    }

    public static void onAttach(AttachCapabilitiesEvent<net.minecraft.world.entity.Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(SANITY_ID, new Provider());
        }
    }

    public static LazyOptional<Sanity> get(Player player) {
        return player.getCapability(SANITY);
    }

    public static final class Provider implements ICapabilitySerializable<CompoundTag> {
        private final SanityImpl impl = new SanityImpl();
        private final LazyOptional<Sanity> lazy = LazyOptional.of(() -> impl);

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return cap == SANITY ? lazy.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            return impl.serialize();
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            impl.deserialize(nbt);
        }
    }
}
