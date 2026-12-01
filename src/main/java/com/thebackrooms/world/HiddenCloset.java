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
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * One sealed stone-brick closet in Level 0, holding one zombie that has no business here.
 *
 * <p>The level guards against vanilla mobs spawning, so this one is placed by hand: a
 * 3x3x3 cube of stone bricks standing in the middle of a wallpaper room, with something
 * moving inside it. Break in, and it is exactly what you were afraid it was. The hidden
 * advancement fires if it kills you.</p>
 */
public class HiddenCloset {
    /** Marks the one zombie that belongs to the closet. */
    public static final String ZOMBIE_TAG = "thebackrooms_closet_zombie";
    private static final String BUILT_TAG = "thebackrooms_closet_built";
    private static final ResourceLocation ADVANCEMENT =
            new ResourceLocation(TheBackrooms.MOD_ID, "closet");
    private static final int CELL = 8;
    private static final int[][] DIRS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    /** Builds the closet the first time a player is pulled into Level 0. */
    public static void ensure(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || !isLevelZero(level)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(BUILT_TAG)) {
            return;
        }
        data.putBoolean(BUILT_TAG, true);

        Random random = new Random(player.getUUID().hashCode() * 31L + 0x5EED5EEDL);
        int[] dir = DIRS[random.nextInt(DIRS.length)];
        int distance = 3 + random.nextInt(3);
        int cx = Math.floorDiv(player.blockPosition().getX(), CELL) + dir[0] * distance;
        int cz = Math.floorDiv(player.blockPosition().getZ(), CELL) + dir[1] * distance;
        build(level, cx, cz, random);
    }

    /** Manual placement for testing: a few rooms away from where the player stands. */
    public static boolean buildNear(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || !isLevelZero(level)) {
            return false;
        }
        Random random = new Random(player.getUUID().hashCode() ^ player.blockPosition().asLong());
        int[] dir = DIRS[random.nextInt(DIRS.length)];
        int distance = 2 + random.nextInt(3);
        int cx = Math.floorDiv(player.blockPosition().getX(), CELL) + dir[0] * distance;
        int cz = Math.floorDiv(player.blockPosition().getZ(), CELL) + dir[1] * distance;
        return build(level, cx, cz, random);
    }

    private static boolean isLevelZero(ServerLevel level) {
        return Levels.byDimension(level).orElse(null) == Levels.LEVEL_0;
    }

    private static boolean build(ServerLevel level, int cellX, int cellZ, Random random) {
        int x = cellX * CELL + CELL / 2;
        int z = cellZ * CELL + CELL / 2;
        int y = Levels.LEVEL_0.walkY();
        BlockPos center = new BlockPos(x, y, z);
        if (!level.isEmptyBlock(center) || !level.isEmptyBlock(center.above())) {
            return false; // an outpost beacon or something else already sits in this room
        }

        BlockState[] palette = {
                Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
        };
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean shell = Math.abs(dx) == 1 || Math.abs(dz) == 1;
                for (int dy = 0; dy <= 2; dy++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (shell || dy == 2) {
                        level.setBlock(pos, palette[random.nextInt(palette.length)], 3);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }

        Zombie zombie = EntityType.ZOMBIE.create(level);
        if (zombie == null) {
            return true;
        }
        zombie.moveTo(x + 0.5D, y, z + 0.5D, random.nextFloat() * 360.0F, 0.0F);
        zombie.setPersistenceRequired();
        zombie.setCustomName(Component.translatable("entity.thebackrooms.closet_zombie"));
        zombie.setCustomNameVisible(false);
        zombie.getPersistentData().putBoolean(ZOMBIE_TAG, true);
        zombie.addTag(ZOMBIE_TAG);
        level.addFreshEntity(zombie);
        return true;
    }

    /** Award the hidden advancement when the closet's tenant does the job. */
    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Entity killer = event.getSource().getEntity();
        if (killer == null || !killer.getTags().contains(ZOMBIE_TAG)) {
            return;
        }
        var advancement = player.server.getAdvancements().getAdvancement(ADVANCEMENT);
        if (advancement != null) {
            player.getAdvancements().award(advancement, "killed");
        }
    }
}
