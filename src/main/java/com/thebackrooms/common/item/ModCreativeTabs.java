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

import com.thebackrooms.TheBackrooms;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheBackrooms.MOD_ID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.thebackrooms"))
                    .icon(() -> new ItemStack(ModItems.RIFT_CUTTER.get()))
                    .displayItems((params, output) -> {
                        output.accept(ModItems.RIFT_CUTTER.get());
                        output.accept(ModItems.BACKROOMS_ECHO.get());
                        output.accept(ModItems.ALMOND_WATER.get());
                        output.accept(ModItems.FLASHLIGHT.get());
                        output.accept(ModItems.GLOWSTICK.get());
                        output.accept(ModItems.WANDERER_SPAWN_EGG.get());
                        output.accept(ModItems.RUNNER_SPAWN_EGG.get());
                        output.accept(ModItems.YELLOW_WALLPAPER.get());
                        output.accept(ModItems.DAMP_WALLPAPER.get());
                        output.accept(ModItems.MUSTY_CARPET.get());
                        output.accept(ModItems.DAMP_CARPET.get());
                        output.accept(ModItems.CEILING_TILE.get());
                        output.accept(ModItems.FLUORESCENT_LAMP.get());
                        output.accept(ModItems.CONCRETE_FLOOR.get());
                        output.accept(ModItems.CONCRETE_WALL.get());
                        output.accept(ModItems.SUPPLY_CRATE.get());
                        output.accept(ModItems.STEEL_WALL.get());
                        output.accept(ModItems.CABLE.get());
                        output.accept(ModItems.RUSTY_WALL.get());
                        output.accept(ModItems.METAL_PIPE.get());
                        output.accept(ModItems.OFFICE_CARPET.get());
                        output.accept(ModItems.OFFICE_WALL.get());
                        output.accept(ModItems.CUBICLE_PANEL.get());
                        output.accept(ModItems.HOTEL_CARPET.get());
                        output.accept(ModItems.HOTEL_WALL.get());
                        output.accept(ModItems.HOTEL_PANEL.get());
                        output.accept(ModItems.POOL_TILE.get());
                        output.accept(ModItems.SUNLAMP.get());
                        output.accept(ModItems.RUN_WALL.get());
                        output.accept(ModItems.CRT_WALL.get());
                        output.accept(ModItems.CRT_SCREEN.get());
                        output.accept(ModItems.CRT_FLOOR.get());
                        output.accept(ModItems.DESK_BEIGE.get());
                        output.accept(ModItems.CRT_MONITOR.get());
                        output.accept(ModItems.KEYBOARD.get());
                        output.accept(ModItems.VOID_WHITE.get());
                        output.accept(ModItems.VOID_BLACK.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
