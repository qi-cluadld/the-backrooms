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

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Entity 3 — the Smiler. A grin in the dark. It only moves when you are not looking,
 * and it always faces you.
 */
public class Smiler extends Monster {
    public Smiler(EntityType<? extends Smiler> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D)
                .add(Attributes.ATTACK_DAMAGE, 9.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new FreezeWhenWatchedGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 24.0F, 0.5F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SCULK_BLOCK_SPREAD;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.SCULK_BLOCK_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SCULK_CATALYST_BLOOM;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    public static boolean checkSpawnRules(EntityType<? extends Smiler> type,
                                          net.minecraft.world.level.ServerLevelAccessor level,
                                          MobSpawnType spawnType, net.minecraft.core.BlockPos pos,
                                          net.minecraft.util.RandomSource random) {
        return level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL
                && checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    /** Stares you down while you look at it. Moves when you turn away. */
    private static final class FreezeWhenWatchedGoal extends Goal {
        private final Smiler smiler;
        private int stillTicks;

        private FreezeWhenWatchedGoal(Smiler smiler) {
            this.smiler = smiler;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.smiler.getTarget();
            return target instanceof Player && target.isAlive() && this.smiler.distanceToSqr(target) < 64.0D * 64.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.smiler.getTarget();
            if (!(target instanceof Player player)) {
                return;
            }
            // always turn the grin toward the player
            this.smiler.getLookControl().setLookAt(player, 60.0F, 60.0F);
            boolean watched = isWatchedBy(player);
            if (watched) {
                // frozen, but the smile widens (it just stares)
                this.stillTicks++;
                this.smiler.getNavigation().stop();
                if (this.stillTicks % 100 == 0) {
                    this.smiler.level().playSound(null, this.smiler.blockPosition(),
                            SoundEvents.SCULK_BLOCK_SPREAD, this.smiler.getSoundSource(), 1.0F, 0.6F);
                }
            } else {
                this.stillTicks = 0;
                this.smiler.getNavigation().moveTo(player, 1.0D);
            }
        }

        private boolean isWatchedBy(Player player) {
            net.minecraft.world.phys.Vec3 toMe = this.smiler.getEyePosition().subtract(player.getEyePosition()).normalize();
            net.minecraft.world.phys.Vec3 look = player.getViewVector(1.0F).normalize();
            return toMe.dot(look) > 0.86D;
        }
    }
}
