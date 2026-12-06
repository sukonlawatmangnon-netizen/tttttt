package com.herogolem.client;

import com.herogolem.HeroGolemMod;
import com.herogolem.client.render.HeroGolemModel;
import com.herogolem.client.render.HeroGolemRenderer;
import com.herogolem.gui.HeroGolemScreen;
import com.herogolem.registry.ModRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = HeroGolemMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    /** Required: without this the entity has no baked geometry at all. */
    @SubscribeEvent
    public static void registerLayers(final EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HeroGolemModel.LAYER_LOCATION, HeroGolemModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModRegistry.HERO_GOLEM.get(), HeroGolemRenderer::new);
    }

    @SubscribeEvent
    public static void clientSetup(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(ModRegistry.HERO_GOLEM_MENU.get(), HeroGolemScreen::new));
    }

    private ClientSetup() {
    }
}
