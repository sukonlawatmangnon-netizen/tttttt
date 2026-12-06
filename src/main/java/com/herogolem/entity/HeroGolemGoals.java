package com.herogolem.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public final class HeroGolemGoals {
    /** Follows the owner at NORMAL iron golem speed, teleporting only when left far behind. */
    public static final class FollowOwnerGoal extends Goal {
        private final HeroGolemEntity golem;

        public FollowOwnerGoal(HeroGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean active() {
            LivingEntity owner = golem.getOwner();
            HeroGolemEntity.Order order = golem.getOrder();
            return owner != null && owner.isAlive() && !golem.isOrderedToSit()
                    && (order == HeroGolemEntity.Order.FOLLOW || order == HeroGolemEntity.Order.GUARD_OWNER || golem.isEmergency());
        }

        @Override
        public boolean canUse() { return active(); }

        @Override
        public boolean canContinueToUse() { return active(); }

        @Override
        public void tick() {
            LivingEntity owner = golem.getOwner();
            if (owner == null) {
                return;
            }
            double distance = golem.distanceToSqr(owner);
            if (distance > 45.0D * 45.0D) {
                golem.teleportTo(owner.getX() + 1.0D, owner.getY(), owner.getZ() + 1.0D);
            } else if (distance > 4.0D) {
                golem.getNavigation().moveTo(owner, 1.0D);
            } else {
                golem.getNavigation().stop();
            }
            if (golem.isEmergency() && owner.getHealth() < 8.0F && distance < 6.0D * 6.0D) {
                golem.getLookControl().setLookAt(owner, 30.0F, 30.0F);
            }
        }

        @Override
        public void stop() { golem.getNavigation().stop(); }
    }

    /** Stand still / guard the house: hold a 12 block perimeter around the guarded spot. */
    public static final class GuardHomeGoal extends Goal {
        private final HeroGolemEntity golem;

        public GuardHomeGoal(HeroGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean active() {
            HeroGolemEntity.Order order = golem.getOrder();
            return (order == HeroGolemEntity.Order.GUARD_HOME || order == HeroGolemEntity.Order.STAY)
                    && !golem.isEmergency() && !golem.isLastStand();
        }

        @Override
        public boolean canUse() { return active(); }

        @Override
        public boolean canContinueToUse() { return active(); }

        @Override
        public void tick() {
            HeroGolemEntity.Order order = golem.getOrder();
            if (order == HeroGolemEntity.Order.STAY) {
                golem.getNavigation().stop();
                return;
            }
            double dx = golem.getX() - golem.getHome().getX();
            double dz = golem.getZ() - golem.getHome().getZ();
            if (dx * dx + dz * dz > 12.0D * 12.0D) {
                golem.getNavigation().moveTo(golem.getHome().getX() + 0.5D, golem.getHome().getY(), golem.getHome().getZ() + 0.5D, 1.0D);
            }
        }
    }

    /** The suicide charge: same speed as always, but he never stops pathing into his target. */
    public static final class LastStandChargeGoal extends Goal {
        private final HeroGolemEntity golem;

        public LastStandChargeGoal(HeroGolemEntity golem) {
            this.golem = golem;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() { return golem.isLastStand(); }

        @Override
        public boolean canContinueToUse() { return golem.isLastStand(); }

        @Override
        public void tick() {
            LivingEntity target = golem.getTarget();
            if (target == null) {
                LivingEntity attacker = golem.getLastHurtByMob();
                if (attacker != null && attacker.isAlive()) {
                    golem.setTarget(attacker);
                    target = attacker;
                }
            }
            if (target != null && target.isAlive()) {
                golem.getNavigation().moveTo(target, 1.0D);
                golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }
    }

    private HeroGolemGoals() {
    }
}
