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

import com.thebackrooms.TheBackrooms;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheBackrooms.MOD_ID);

    public static final RegistryObject<EntityType<Wanderer>> WANDERER = monster("wanderer", Wanderer::new, 0.6F, 1.99F);
    public static final RegistryObject<EntityType<Runner>> RUNNER = monster("runner", Runner::new, 0.6F, 1.99F);
    public static final RegistryObject<EntityType<Smiler>> SMILER = monster("smiler", Smiler::new, 1.0F, 1.4F);
    public static final RegistryObject<EntityType<Hound>> HOUND = monster("hound", Hound::new, 0.8F, 1.0F);
    public static final RegistryObject<EntityType<Faceling>> FACELING = monster("faceling", Faceling::new, 0.6F, 1.8F);
    public static final RegistryObject<EntityType<Deathmoth>> DEATHMOTH = monster("deathmoth", Deathmoth::new, 0.9F, 0.5F);
    public static final RegistryObject<EntityType<Crawler>> CRAWLER = monster("crawler", Crawler::new, 1.2F, 0.7F);
    public static final RegistryObject<EntityType<Beast>> BEAST = monster("beast", Beast::new, 0.9F, 2.6F);
    public static final RegistryObject<EntityType<SkinStealer>> SKIN_STEALER =
            monster("skin_stealer", SkinStealer::new, 0.6F, 1.85F);
    public static final RegistryObject<EntityType<Howler>> HOWLER = monster("howler", Howler::new, 0.6F, 1.9F);
    public static final RegistryObject<EntityType<MegOperative>> MEG_OPERATIVE =
            monster("meg_operative", MegOperative::new, 0.6F, 1.8F);
    public static final RegistryObject<EntityType<BntgTrader>> BNTG_TRADER =
            monster("bntg_trader", BntgTrader::new, 0.6F, 1.8F);

    private static <T extends Mob> RegistryObject<EntityType<T>> monster(
            String name, EntityType.EntityFactory<T> factory, float width, float height) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, net.minecraft.world.entity.MobCategory.MONSTER)
                .sized(width, height)
                .clientTrackingRange(12)
                .build(TheBackrooms.MOD_ID + ":" + name));
    }

    /** True for every entity this mod registers. */
    public static boolean isModMob(net.minecraft.world.entity.EntityType<?> type) {
        return type == WANDERER.get() || type == RUNNER.get() || type == SMILER.get()
                || type == HOUND.get() || type == FACELING.get() || type == DEATHMOTH.get()
                || type == CRAWLER.get() || type == BEAST.get() || type == HOWLER.get()
                || type == SKIN_STEALER.get() || type == MEG_OPERATIVE.get()
                || type == BNTG_TRADER.get();
    }

    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(WANDERER.get(), Wanderer.createAttributes().build());
        event.put(RUNNER.get(), Runner.createAttributes().build());
        event.put(SMILER.get(), Smiler.createAttributes().build());
        event.put(HOUND.get(), Hound.createAttributes().build());
        event.put(FACELING.get(), Faceling.createAttributes().build());
        event.put(DEATHMOTH.get(), Deathmoth.createAttributes().build());
        event.put(CRAWLER.get(), Crawler.createAttributes().build());
        event.put(BEAST.get(), Beast.createAttributes().build());
        event.put(HOWLER.get(), Howler.createAttributes().build());
        event.put(MEG_OPERATIVE.get(), MegOperative.createAttributes().build());
        event.put(BNTG_TRADER.get(), BntgTrader.createAttributes().build());
        event.put(SKIN_STEALER.get(), SkinStealer.createAttributes().build());
    }

    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        SpawnPlacementRegisterEvent.Operation op = SpawnPlacementRegisterEvent.Operation.REPLACE;
        register(event, WANDERER, SpawnPlacements.Type.ON_GROUND, op);
        register(event, RUNNER, SpawnPlacements.Type.ON_GROUND, op);
        register(event, SMILER, SpawnPlacements.Type.ON_GROUND, op);
        register(event, HOUND, SpawnPlacements.Type.ON_GROUND, op);
        register(event, FACELING, SpawnPlacements.Type.ON_GROUND, op);
        register(event, CRAWLER, SpawnPlacements.Type.ON_GROUND, op);
        register(event, BEAST, SpawnPlacements.Type.ON_GROUND, op);
        register(event, HOWLER, SpawnPlacements.Type.ON_GROUND, op);
        register(event, MEG_OPERATIVE, SpawnPlacements.Type.ON_GROUND, op);
        register(event, BNTG_TRADER, SpawnPlacements.Type.ON_GROUND, op);
        register(event, SKIN_STEALER, SpawnPlacements.Type.ON_GROUND, op);
        register(event, DEATHMOTH, SpawnPlacements.Type.NO_RESTRICTIONS, op);
    }

    private static <T extends Mob> void register(SpawnPlacementRegisterEvent event,
                                                 RegistryObject<EntityType<T>> type,
                                                 SpawnPlacements.Type placement,
                                                 SpawnPlacementRegisterEvent.Operation op) {
        event.register(type.get(), placement, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ModEntities::allowSpawn, op);
    }

    private static <T extends Mob> boolean allowSpawn(EntityType<T> type, ServerLevelAccessor level,
                                                      MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL;
    }

    private ModEntities() {
    }
}
