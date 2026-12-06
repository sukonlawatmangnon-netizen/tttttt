package com.herogolem.entity;

import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Keeps live knights reachable even when the owner is in danger far away from them. */
public final class HeroGolemTracker {
    private static final List<HeroGolemEntity> ACTIVE = new CopyOnWriteArrayList<>();

    public static void register(HeroGolemEntity golem) {
        if (!ACTIVE.contains(golem)) {
            ACTIVE.add(golem);
        }
    }

    public static void unregister(HeroGolemEntity golem) {
        ACTIVE.remove(golem);
    }

    public static void forOwner(UUID owner, Consumer<HeroGolemEntity> action) {
        for (HeroGolemEntity golem : ACTIVE) {
            if (golem.isAlive() && !golem.level().isClientSide && owner.equals(golem.getOwnerUUID())) {
                action.accept(golem);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof HeroGolemEntity killer) {
            killer.addKill();
        }
        if (event.getEntity() instanceof HeroGolemEntity dead) {
            unregister(dead);
        }
    }

    private HeroGolemTracker() {
    }
}
