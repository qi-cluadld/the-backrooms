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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Entity 9 — the Faceling. A person with no face. It will not hurt you. It will follow you,
 * and when you are not looking at it, it gets closer.
 */
public class Faceling extends Monster {
    public Faceling(EntityType<? extends Faceling> type, Level level) {
        super(type, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.21D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new StalkPlayerGoal(this));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.5D));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 24.0F, 0.2F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isPreventingPlayerRest(Player player) {
        return false;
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

    /** Follows at a distance, and teleports closer whenever it is out of your view. */
    private static final class StalkPlayerGoal extends Goal {
        private final Faceling faceling;
        private int cooldown;
        private int tpCooldown;

        private StalkPlayerGoal(Faceling faceling) {
            this.faceling = faceling;
        }

        @Override
        public boolean canUse() {
            Player player = this.faceling.level().getNearestPlayer(this.faceling, 40.0D);
            if (player == null || player.isCreative() || player.isSpectator()) {
                return false;
            }
            this.faceling.setTarget(player);
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.faceling.getTarget();
            return target != null && target.isAlive()
                    && this.faceling.distanceToSqr(target) < 48.0D * 48.0D;
        }

        @Override
        public void stop() {
            this.faceling.setTarget(null);
        }

        @Override
        public void tick() {
            LivingEntity target = this.faceling.getTarget();
            if (!(target instanceof Player player)) {
                return;
            }
            this.faceling.getLookControl().setLookAt(player, 30.0F, 30.0F);
            double distance = this.faceling.distanceTo(player);

            boolean watched = watchedBy(player);
            if (this.cooldown > 0) {
                this.cooldown--;
            }
            if (this.tpCooldown > 0) {
                this.tpCooldown--;
            }

            if (!watched && distance > 4.0D && this.tpCooldown == 0) {
                // creep three blocks closer while you are not looking
                Vec3 towards = player.position().subtract(this.faceling.position()).normalize().scale(3.0D);
                Vec3 destination = this.faceling.position().add(towards);
                if (this.faceling.level().noCollision(this.faceling,
                        this.faceling.getBoundingBox().move(towards))) {
                    this.faceling.setPos(destination.x, destination.y, destination.z);
                    this.tpCooldown = 60;
                    this.faceling.level().playSound(null, this.faceling.blockPosition(),
                            SoundEvents.ENDERMAN_TELEPORT, this.faceling.getSoundSource(), 0.15F, 1.6F);
                }
            } else if (distance > 5.5D) {
                if (this.cooldown <= 0) {
                    this.faceling.getNavigation().moveTo(player, 0.55D);
                    this.cooldown = 20;
                }
            } else {
                this.faceling.getNavigation().stop();
            }
        }

        private boolean watchedBy(Player player) {
            Vec3 toMe = this.faceling.getEyePosition().subtract(player.getEyePosition()).normalize();
            return toMe.dot(player.getViewVector(1.0F).normalize()) > 0.9D;
        }
    }
}
