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

package com.thebackrooms.world;

import com.thebackrooms.TheBackrooms;
import com.thebackrooms.common.block.ModBlocks;
import com.thebackrooms.common.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * A headless smoke test for every level. Active only with {@code -Dthebackrooms.selftest=true};
 * forces chunk generation in each dimension, verifies the palette, then shuts the server down.
 */
public final class BackroomsSelfTest {
    public static boolean enabled() {
        return Boolean.getBoolean("thebackrooms.selftest");
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        int failures = 0;
        int levelsOk = 0;

        for (LevelDef def : Levels.ALL) {
            ServerLevel level = server.getLevel(def.dimension());
            if (level == null) {
                TheBackrooms.LOGGER.error("SELFTEST FAIL {}: dimension not registered", def.id());
                failures++;
                continue;
            }
            int levelFailures = checkLevel(level, def);
            if (levelFailures == 0) {
                levelsOk++;
            }
            failures += levelFailures;
        }

        boolean entities = true;
        for (var type : new net.minecraft.world.entity.EntityType<?>[]{
                ModEntities.WANDERER.get(), ModEntities.RUNNER.get(), ModEntities.SMILER.get(),
                ModEntities.HOUND.get(), ModEntities.FACELING.get(), ModEntities.DEATHMOTH.get(),
                ModEntities.CRAWLER.get(), ModEntities.BEAST.get(), ModEntities.HOWLER.get(),
                ModEntities.MEG_OPERATIVE.get(), ModEntities.BNTG_TRADER.get(),
                ModEntities.SKIN_STEALER.get()}) {
            Entity created = type.create(server.overworld());
            if (created == null) {
                TheBackrooms.LOGGER.error("SELFTEST FAIL: cannot create {}", type);
                entities = false;
            }
        }
        failures += check("all 12 entity types can be constructed", entities);
        ServerLevel warehouse = server.getLevel(Levels.LEVEL_1.dimension());
        boolean beacon = false;
        if (warehouse != null) {
            for (int x = -96; x <= 96 && !beacon; x++) {
                for (int z = -96; z <= 96 && !beacon; z++) {
                    beacon = warehouse.getBlockState(new BlockPos(x, 1, z))
                            .is(ModBlocks.OUTPOST_BEACON.get());
                }
            }
        }
        failures += check("found an M.E.G. outpost beacon on Level 1", beacon);
        failures += check("MEG badge item is registered",
                com.thebackrooms.common.item.ModItems.MEG_BADGE.get() != null);
        failures += check("every level has a mob table or is deliberately empty",
                com.thebackrooms.common.entity.LevelMobs.hasMobs("level_0")
                        && com.thebackrooms.common.entity.LevelMobs.hasMobs("level_5")
                        && !com.thebackrooms.common.entity.LevelMobs.hasMobs("level_37"));

        if (failures == 0) {
            TheBackrooms.LOGGER.info("SELFTEST OK: {} levels generated correctly", levelsOk);
        } else {
            TheBackrooms.LOGGER.error("SELFTEST FAIL: {} checks failed", failures);
        }
        finish(server, failures == 0 ? 0 : 1);
    }

    private int checkLevel(ServerLevel level, LevelDef def) {
        int failures = 0;
        try {
            level.getChunk(0, 0);
            level.getChunk(1, 0);
            level.getChunk(0, 1);
        } catch (Throwable throwable) {
            TheBackrooms.LOGGER.error("SELFTEST FAIL {}: chunk generation threw", def.id(), throwable);
            return 1;
        }

        BlockState floor = level.getBlockState(new BlockPos(0, def.floorY(), 0));
        failures += check(def, "floor is solid", !floor.isAir());

        int columns = 0;
        int open = 0;
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                columns++;
                net.minecraft.world.level.block.state.BlockState sample =
                        level.getBlockState(new BlockPos(x, def.walkY(), z));
                if (sample.isAir() || sample.getFluidState()
                        .is(net.minecraft.tags.FluidTags.WATER)) {
                    open++;
                }
            }
        }
        failures += check(def, "walk space open (" + open + "/" + columns + ")",
                open > columns / 5);

        if (def.hasCeiling()) {
            BlockState ceiling = level.getBlockState(new BlockPos(0, def.ceilingY(), 0));
            failures += check(def, "ceiling present", !ceiling.isAir());
        }

        net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> biome =
                level.getBiome(new BlockPos(0, def.walkY(), 0));
        boolean noSpawns = biome.value().getMobSettings()
                .getMobs(net.minecraft.world.entity.MobCategory.MONSTER).isEmpty()
                && biome.value().getMobSettings()
                .getMobs(net.minecraft.world.entity.MobCategory.CREATURE).isEmpty();
        failures += check(def, "biome has no natural spawners", noSpawns);

        if (def == Levels.LEVEL_0) {
            failures += check(def, "carpet floor", LevelChunkGenerator.isCarpet(floor));
        }
        if (def == Levels.LEVEL_37) {
            failures += check(def, "tile floor", floor.is(ModBlocks.POOL_TILE.get()));
        }
        if (def == Levels.LEVEL_1) {
            failures += check(def, "concrete floor", floor.is(ModBlocks.CONCRETE_FLOOR.get()));
        }
        if (def == Levels.LEVEL_5) {
            failures += check(def, "hotel carpet", floor.is(ModBlocks.HOTEL_CARPET.get()));
        }
        if (def == Levels.LEVEL_3) {
            failures += check(def, "concrete floor", floor.is(ModBlocks.CONCRETE_FLOOR.get()));
        }
        if (def == Levels.LEVEL_6) {
            failures += check(def, "concrete floor", floor.is(ModBlocks.CONCRETE_FLOOR.get()));
        }
        if (def == Levels.LEVEL_11) {
            failures += check(def, "concrete floor", floor.is(ModBlocks.CONCRETE_FLOOR.get()));
        }
        if (def == Levels.LEVEL_188) {
            failures += check(def, "office carpet", floor.is(ModBlocks.OFFICE_CARPET.get()));
        }
        if (def == Levels.LEVEL_7) {
            failures += check(def, "seabed is gravel or sand", floor.is(Blocks.GRAVEL)
                    || floor.is(Blocks.SAND));
        }
        if (def == Levels.LEVEL_9) {
            failures += check(def, "grass or gravel surface", floor.is(Blocks.GRASS_BLOCK)
                    || floor.is(Blocks.GRAVEL));
        }
        if (def == Levels.LEVEL_END) {
            failures += check(def, "white void floor", floor.is(ModBlocks.VOID_WHITE.get()));
        }
        {
            boolean door = false;
            for (int x = -64; x <= 64 && !door; x++) {
                for (int z = -64; z <= 64 && !door; z++) {
                    for (int y = def.walkY(); y <= def.walkY() + 1; y++) {
                        if (level.getBlockState(new BlockPos(x, y, z)).is(ModBlocks.LEVEL_DOOR.get())) {
                            door = true;
                            break;
                        }
                    }
                }
            }
            failures += check(def, "found a level door", door);
        }
        return failures;
    }

    private int check(LevelDef def, String name, boolean ok) {
        if (ok) {
            TheBackrooms.LOGGER.info("SELFTEST  ok   {}: {}", def.id(), name);
            return 0;
        }
        TheBackrooms.LOGGER.error("SELFTEST  FAIL {}: {}", def.id(), name);
        return 1;
    }

    private int check(String name, boolean ok) {
        if (ok) {
            TheBackrooms.LOGGER.info("SELFTEST  ok   {}", name);
            return 0;
        }
        TheBackrooms.LOGGER.error("SELFTEST  FAIL {}", name);
        return 1;
    }

    private static void finish(MinecraftServer server, int code) {
        if (Boolean.getBoolean("thebackrooms.selftest.exit")) {
            new Thread(() -> {
                try {
                    Thread.sleep(500L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                server.halt(false);
                Runtime.getRuntime().halt(code);
            }, "backrooms-selftest-exit").start();
        }
    }
}
