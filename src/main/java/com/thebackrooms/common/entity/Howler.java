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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Level 0's Howler — a tangle of wire forced into the shape of a person. No eyes, no mouth,
 * and it screams the whole time it comes at you.
 */
public class Howler extends Monster {
    private int screamCooldown;

    public Howler(EntityType<? extends Howler> type, Level level) {
        super(type, level);
        this.xpReward = 20;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new ScreamAndChargeGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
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
        return SoundEvents.WARDEN_LISTENING;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.WARDEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 1.1F;
    }

    /** Screams once when it finds you, then walks straight through the walls. */
    private static final class ScreamAndChargeGoal extends Goal {
        private final Howler howler;

        private ScreamAndChargeGoal(Howler howler) {
            this.howler = howler;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.howler.getTarget();
            return target != null && target.isAlive() && this.howler.distanceToSqr(target) < 40.0D * 40.0D;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.howler.getTarget();
            if (!(target instanceof Player player)) {
                return;
            }
            this.howler.getLookControl().setLookAt(player, 60.0F, 60.0F);
            if (this.howler.screamCooldown > 0) {
                this.howler.screamCooldown--;
            }
            if (this.howler.screamCooldown == 0) {
                this.howler.level().playSound(null, this.howler.blockPosition(), SoundEvents.WARDEN_ROAR,
                        this.howler.getSoundSource(), 1.4F, 0.45F);
                this.howler.screamCooldown = 20 * 6;
            }
            if (this.howler.distanceTo(player) < 2.2D) {
                return; // let the melee goal land the hit
            }
            Vec3 delta = new Vec3(player.getX() - this.howler.getX(), 0.0D, player.getZ() - this.howler.getZ());
            double length = delta.length();
            if (length < 0.01D) {
                return;
            }
            double speed = 0.24D;
            double dx = delta.x / length * speed;
            double dz = delta.z / length * speed;
            if (this.howler.level().noCollision(this.howler, this.howler.getBoundingBox().move(dx, 0.0D, dz))) {
                this.howler.setPos(this.howler.getX() + dx, this.howler.getY(), this.howler.getZ() + dz);
            } else if (this.howler.level().noCollision(this.howler,
                    this.howler.getBoundingBox().move(dx, 0.0D, 0.0D))) {
                this.howler.setPos(this.howler.getX() + dx, this.howler.getY(), this.howler.getZ());
            } else if (this.howler.level().noCollision(this.howler,
                    this.howler.getBoundingBox().move(0.0D, 0.0D, dz))) {
                this.howler.setPos(this.howler.getX(), this.howler.getY(), this.howler.getZ() + dz);
            } else if (this.howler.onGround()) {
                this.howler.getJumpControl().jump();
            }
            float yaw = (float) (Math.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
            this.howler.setYRot(yaw);
            this.howler.setYHeadRot(yaw);
        }
    }
}
