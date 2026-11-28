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

package com.thebackrooms.client;

import com.thebackrooms.common.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** All client-only wiring, reached through DistExecutor so a server never loads it. */
@OnlyIn(Dist.CLIENT)
public final class BackroomsClient {
    private BackroomsClient() {
    }

    public static void bind(IEventBus modBus) {
        modBus.addListener(BackroomsClient::clientSetup);
        modBus.addListener(BackroomsMobRenderers::registerLayers);
        modBus.addListener(BackroomsMobRenderers::registerRenderers);
        modBus.addListener(BackroomsClient::registerPlaceholders);
        MinecraftForge.EVENT_BUS.register(new BackroomsOverlay());
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        BackroomsClientState.setSanity(com.thebackrooms.common.Sanity.MAX);
    }

    /** Wanderer and runner share the same humanoid sheet. */
    private static void registerPlaceholders(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.WANDERER.get(), WandererRenderer::new);
        event.registerEntityRenderer(ModEntities.RUNNER.get(), WandererRenderer::new);
    }
}
