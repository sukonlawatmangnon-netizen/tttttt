package com.herogolem;

import com.herogolem.registry.ModRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(HeroGolemMod.MODID)
public class HeroGolemMod {
    public static final String MODID = "herogolem";

    public HeroGolemMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRegistry.register(modBus);
        modBus.addListener(ModRegistry::onEntityAttributes);
        MinecraftForge.EVENT_BUS.register(com.herogolem.entity.HeroGolemTracker.class);
    }
}
