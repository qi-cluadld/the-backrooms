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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Entity 4 — the Deathmoth. It drifts at head height, eats your light, and drinks your sanity.
 */
public class Deathmoth extends Monster {
    public Deathmoth(EntityType<? extends Deathmoth> type, Level level) {
        super(type, level);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.navigation = new FlyingPathNavigation(this, level);
        this.xpReward = 6;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.FLYING_SPEED, 0.35D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 2.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new HoverAtPlayerGoal(this));
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    protected boolean isSunBurnTick() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return SoundEvents.BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BAT_DEATH;
    }

    /** Drifts to eye height near the player and bites when it is right in front of them. */
    private static final class HoverAtPlayerGoal extends Goal {
        private final Deathmoth moth;
        private int attackCooldown;

        private HoverAtPlayerGoal(Deathmoth moth) {
            this.moth = moth;
        }

        @Override
        public boolean canUse() {
            Player player = this.moth.level().getNearestPlayer(this.moth, 24.0D);
            if (player == null || player.isCreative() || player.isSpectator()) {
                return false;
            }
            this.moth.setTarget(player);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.moth.getTarget();
            return target != null && target.isAlive() && this.moth.distanceToSqr(target) < 40.0D * 40.0D;
        }

        @Override
        public void stop() {
            this.moth.setTarget(null);
        }

        @Override
        public void tick() {
            LivingEntity target = this.moth.getTarget();
            if (!(target instanceof Player player)) {
                return;
            }
            this.moth.getLookControl().setLookAt(player, 40.0F, 40.0F);
            Vec3 direction = player.getEyePosition().subtract(this.moth.position());
            double distance = direction.length();
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }
            if (distance > 1.6D) {
                Vec3 velocity = direction.normalize().scale(0.09D);
                this.moth.setDeltaMovement(this.moth.getDeltaMovement().scale(0.6D).add(velocity));
            } else if (this.attackCooldown == 0) {
                this.moth.doHurtTarget(player);
                this.attackCooldown = 30;
            }
        }
    }
}
