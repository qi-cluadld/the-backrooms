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
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Something that walks between the walls. It does not path around them — it walks
 * straight at you and the wallpaper folds out of its way.
 */
public class Wanderer extends Monster {
    public Wanderer(EntityType<? extends Wanderer> type, Level level) {
        super(type, level);
        this.xpReward = 12;
        this.setNoGravity(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new StalkGoal(this));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 40.0F, 0.2F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WARDEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        // It does not make footsteps. That is the point.
    }

    @Override
    protected float getSoundVolume() {
        return 0.7F;
    }

    @Override
    public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader level) {
        return level.isUnobstructed(this);
    }

    public static <T extends Wanderer> boolean checkSpawnRules(EntityType<T> type, ServerLevelAccessor level,
                                                               MobSpawnType spawnType, BlockPos pos,
                                                               RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    /** How fast it closes in, in blocks per tick. Level ! overrides this. */
    protected double pursuitSpeed() {
        return 0.21D;
    }

    /** Full-bright eyes: visible in the dark, which is the only place it hunts. */
    public static boolean glowingEyes() {
        return true;
    }

    /**
     * Walks toward the target in a straight line, ignoring collision. Stops and
     * stares before it strikes.
     */
    private static final class StalkGoal extends Goal {
        private final Wanderer wanderer;
        private int strikeCooldown;
        private int stareTicks;

        private StalkGoal(Wanderer wanderer) {
            this.wanderer = wanderer;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.wanderer.getTarget();
            return target != null && target.isAlive() && this.wanderer.distanceToSqr(target) < 64.0D * 64.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void start() {
            this.stareTicks = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.wanderer.getTarget();
            if (target == null) {
                return;
            }
            this.wanderer.getLookControl().setLookAt(target, 40.0F, 40.0F);
            this.wanderer.getNavigation().stop();

            double distance = this.wanderer.distanceTo(target);
            if (distance < 2.4D) {
                if (this.stareTicks <= 0) {
                    this.stareTicks = 8;
                    this.wanderer.level().playSound(null, this.wanderer.blockPosition(),
                            SoundEvents.WARDEN_LISTENING, this.wanderer.getSoundSource(), 1.2F, 0.5F);
                }
                if (this.stareTicks-- <= 0 && this.strikeCooldown <= 0) {
                    this.wanderer.doHurtTarget(target);
                    this.strikeCooldown = 20;
                }
                return;
            }

            // Straight-line, collision-ignoring pursuit.
            Vec3 delta = new Vec3(target.getX() - this.wanderer.getX(), 0.0D,
                    target.getZ() - this.wanderer.getZ());
            double length = delta.length();
            if (length < 0.001D) {
                return;
            }
            double speed = this.wanderer.pursuitSpeed();
            double dx = delta.x / length * speed;
            double dz = delta.z / length * speed;

            Vec3 next = this.wanderer.position().add(dx, 0.0D, dz);
            if (!this.wanderer.level().noCollision(this.wanderer,
                    this.wanderer.getBoundingBox().move(dx, 0.0D, dz))) {
                // squeeze through: keep trying x and z separately
                if (this.wanderer.level().noCollision(this.wanderer,
                        this.wanderer.getBoundingBox().move(dx, 0.0D, 0.0D))) {
                    next = this.wanderer.position().add(dx, 0.0D, 0.0D);
                } else if (this.wanderer.level().noCollision(this.wanderer,
                        this.wanderer.getBoundingBox().move(0.0D, 0.0D, dz))) {
                    next = this.wanderer.position().add(0.0D, 0.0D, dz);
                } else {
                    // last resort: hop the obstruction
                    if (this.wanderer.onGround()) {
                        this.wanderer.getJumpControl().jump();
                    }
                    return;
                }
            }
            this.wanderer.setPos(next.x, this.wanderer.getY(), next.z);
            float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            this.wanderer.setYRot(yaw);
            this.wanderer.setYHeadRot(yaw);
            this.wanderer.setDeltaMovement(0.0D, this.wanderer.getDeltaMovement().y, 0.0D);
        }
    }
}
