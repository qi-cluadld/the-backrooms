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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Entity 10 — the Skin-Stealer. It looks like another survivor until it is close enough to
 * be one. While you look at it, it stands perfectly still and pretends to be a person.
 */
public class SkinStealer extends Monster {
    public SkinStealer(EntityType<? extends SkinStealer> type, Level level) {
        super(type, level);
        this.xpReward = 25;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 34.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.FOLLOW_RANGE, 56.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new PretendAndStrikeGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }

    /** Freezes while observed, closes in while not, strikes hard once it is close. */
    private static final class PretendAndStrikeGoal extends Goal {
        private final SkinStealer stealer;
        private int strikeCooldown;

        private PretendAndStrikeGoal(SkinStealer stealer) {
            this.stealer = stealer;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.stealer.getTarget();
            return target instanceof Player && target.isAlive() && this.stealer.distanceToSqr(target) < 48.0D * 48.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.stealer.getTarget();
            if (!(target instanceof Player player)) {
                return;
            }
            this.stealer.getLookControl().setLookAt(player, 50.0F, 50.0F);
            if (this.strikeCooldown > 0) {
                this.strikeCooldown--;
            }
            boolean watched = watchedBy(player);
            double distance = this.stealer.distanceTo(player);

            if (watched) {
                // stand very still and look like a person
                this.stealer.getNavigation().stop();
                this.stealer.setDeltaMovement(0.0D, this.stealer.getDeltaMovement().y, 0.0D);
                return;
            }
            if (distance < 2.3D) {
                if (this.strikeCooldown == 0) {
                    this.stealer.doHurtTarget(player);
                    this.stealer.level().playSound(null, this.stealer.blockPosition(),
                            SoundEvents.PLAYER_ATTACK_CRIT, this.stealer.getSoundSource(), 1.0F, 0.6F);
                    this.strikeCooldown = 20;
                }
                return;
            }
            Vec3 delta = player.position().subtract(this.stealer.position());
            Vec3 step = new Vec3(delta.x, 0.0D, delta.z).normalize().scale(0.19D);
            if (this.stealer.level().noCollision(this.stealer,
                    this.stealer.getBoundingBox().move(step.x, 0.0D, step.z))) {
                this.stealer.setPos(this.stealer.getX() + step.x, this.stealer.getY(),
                        this.stealer.getZ() + step.z);
            }
            float yaw = (float) (Math.atan2(step.z, step.x) * (180.0D / Math.PI)) - 90.0F;
            this.stealer.setYRot(yaw);
            this.stealer.setYHeadRot(yaw);
        }

        private boolean watchedBy(Player player) {
            Vec3 toMe = this.stealer.getEyePosition().subtract(player.getEyePosition()).normalize();
            return toMe.dot(player.getViewVector(1.0F).normalize()) > 0.92D;
        }
    }
}
