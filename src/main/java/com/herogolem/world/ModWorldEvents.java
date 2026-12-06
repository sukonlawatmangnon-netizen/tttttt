package com.herogolem.world;

import com.herogolem.HeroGolemMod;
import com.herogolem.entity.HeroGolemTracker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HeroGolemMod.MODID)
public final class ModWorldEvents {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player) || player.isDeadOrDying()) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        // Physically discovering a village is what spawns its hidden grotto.
        if (player.tickCount % 100 == 0) {
            HeroGrottoGenerator.tryGenerate(level, player);
        }
        // ANY near-death cause (lava, fall, void, mobs) overrides every order.
        if (player.tickCount % 20 == 0 && player.getHealth() <= 6.0F) {
            HeroGolemTracker.forOwner(player.getUUID(), golem -> golem.triggerEmergency(player));
        }
    }

    private ModWorldEvents() {
    }
}
