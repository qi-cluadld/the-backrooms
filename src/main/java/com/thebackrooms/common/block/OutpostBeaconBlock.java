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

import com.thebackrooms.common.entity.BntgTrader;
import com.thebackrooms.common.entity.MegOperative;
import com.thebackrooms.common.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

/**
 * An outpost marker: M.E.G. or B.N.T.G. The block entity quietly spawns the faction's
 * trader next to it once a player comes close, so worldgen never has to know about entities.
 */
public class OutpostBeaconBlock extends BaseEntityBlock {
    /** true = M.E.G., false = B.N.T.G. */
    public static final BooleanProperty MINERS = BooleanProperty.create("meg");

    public OutpostBeaconBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(MINERS, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MINERS);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OutpostBeaconBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.OUTPOST_BEACON.get()) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (!(tickLevel instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
                return;
            }
            if (tickLevel.getGameTime() % 60 != 0) {
                return;
            }
            if (serverLevel.getNearestPlayer(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                    40.0D, false) == null) {
                return;
            }
            boolean meg = tickState.getValue(MINERS);
            BlockPos spawnPos = pos.above();
            if (!serverLevel.isEmptyBlock(spawnPos)) {
                return;
            }
            if (meg) {
                if (!serverLevel.getEntitiesOfClass(MegOperative.class,
                        new net.minecraft.world.phys.AABB(pos).inflate(16.0D)).isEmpty()) {
                    return;
                }
                MegOperative operative = ModEntities.MEG_OPERATIVE.get().create(serverLevel);
                if (operative != null) {
                    operative.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
                    operative.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos),
                            MobSpawnType.STRUCTURE, null, null);
                    serverLevel.addFreshEntity(operative);
                    serverLevel.playSound(null, spawnPos, net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT,
                            net.minecraft.sounds.SoundSource.NEUTRAL, 0.8F, 1.0F);
                }
            } else {
                if (!serverLevel.getEntitiesOfClass(BntgTrader.class,
                        new net.minecraft.world.phys.AABB(pos).inflate(16.0D)).isEmpty()) {
                    return;
                }
                BntgTrader trader = ModEntities.BNTG_TRADER.get().create(serverLevel);
                if (trader != null) {
                    trader.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, 0.0F, 0.0F);
                    trader.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos),
                            MobSpawnType.STRUCTURE, null, null);
                    serverLevel.addFreshEntity(trader);
                    serverLevel.playSound(null, spawnPos, net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT,
                            net.minecraft.sounds.SoundSource.NEUTRAL, 0.8F, 0.85F);
                }
            }
        };
    }
}
