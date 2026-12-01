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

package com.thebackrooms;

import com.thebackrooms.client.BackroomsClient;
import com.thebackrooms.common.BackroomsCapabilities;
import com.thebackrooms.common.SanityEvents;
import com.thebackrooms.common.block.ModBlockEntities;
import com.thebackrooms.common.block.ModBlocks;
import com.thebackrooms.common.entity.ModEntities;
import com.thebackrooms.common.item.ModCreativeTabs;
import com.thebackrooms.common.item.ModItems;
import com.thebackrooms.network.BackroomsNetwork;
import com.thebackrooms.world.BackroomsCommands;
import com.thebackrooms.world.BackroomsSelfTest;
import com.thebackrooms.world.LevelChunkGenerator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The Backrooms — 后室.
 *
 * <p>Eight procedurally generated levels, connected by findable doors, with a sanity system
 * and things that walk between the walls.</p>
 */
@Mod(TheBackrooms.MOD_ID)
public final class TheBackrooms {
    public static final String MOD_ID = "thebackrooms";
    public static final Logger LOGGER = LoggerFactory.getLogger("TheBackrooms");

    public TheBackrooms() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.BLOCKS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModEntities.ENTITIES.register(modBus);
        LevelChunkGenerator.GENERATORS.register(modBus);

        modBus.addListener(this::commonSetup);
        modBus.addListener(BackroomsCapabilities::onRegister);
        modBus.addListener(ModEntities::onAttributes);
        modBus.addListener(ModEntities::onSpawnPlacements);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BackroomsClient.bind(modBus));

        MinecraftForge.EVENT_BUS.addGenericListener(net.minecraft.world.entity.Entity.class,
                BackroomsCapabilities::onAttach);
        MinecraftForge.EVENT_BUS.register(new SanityEvents());
        MinecraftForge.EVENT_BUS.register(new com.thebackrooms.common.entity.LevelSpawner());
        MinecraftForge.EVENT_BUS.register(new com.thebackrooms.common.entity.SpawnGuard());
        MinecraftForge.EVENT_BUS.register(new com.thebackrooms.world.PoolroomsEvent());
        MinecraftForge.EVENT_BUS.register(new com.thebackrooms.world.NoclipEvent());
        MinecraftForge.EVENT_BUS.register(new com.thebackrooms.world.HiddenCloset());
        MinecraftForge.EVENT_BUS.addListener(BackroomsCommands::register);
        if (BackroomsSelfTest.enabled()) {
            MinecraftForge.EVENT_BUS.register(new BackroomsSelfTest());
            LOGGER.info("Backrooms self-test armed.");
        }

        LOGGER.info("The Backrooms is waking up.");
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(BackroomsNetwork::register);
        LOGGER.info("The Backrooms loaded: {} levels. Do not look at the walls too long.",
                com.thebackrooms.world.Levels.ALL.size());
    }
}
