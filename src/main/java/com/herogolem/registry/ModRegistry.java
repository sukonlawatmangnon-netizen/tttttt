package com.herogolem.registry;

import com.herogolem.HeroGolemMod;
import com.herogolem.block.SealedRuneBlock;
import com.herogolem.block.SlumberingHeroBlock;
import com.herogolem.block.SoulPedestalBlock;
import com.herogolem.entity.HeroGolemEntity;
import com.herogolem.gui.HeroGolemMenu;
import com.herogolem.item.HeroCoreItem;
import com.herogolem.item.HeroSigilItem;
import com.herogolem.item.SoulOrbItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, HeroGolemMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HeroGolemMod.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HeroGolemMod.MODID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(ForgeRegistries.MENU_TYPES, HeroGolemMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HeroGolemMod.MODID);

    private static BlockBehaviour.Properties stone() {
        return BlockBehaviour.Properties.copy(Blocks.STONE).strength(5.0F, 1200.0F);
    }

    public static final RegistryObject<Block> SLUMBERING_HERO = BLOCKS.register("slumbering_hero", () -> new SlumberingHeroBlock(stone().lightLevel(s -> 3)));
    public static final RegistryObject<Block> SOUL_PEDESTAL = BLOCKS.register("soul_pedestal", () -> new SoulPedestalBlock(stone().lightLevel(s -> 9)));
    public static final RegistryObject<Block> SEALED_RUNE = BLOCKS.register("sealed_rune", () -> new SealedRuneBlock(stone().lightLevel(s -> 5)));

    public static final RegistryObject<Item> SLUMBERING_HERO_ITEM = ITEMS.register("slumbering_hero", () -> new BlockItem(SLUMBERING_HERO.get(), new Item.Properties()));
    public static final RegistryObject<Item> SOUL_PEDESTAL_ITEM = ITEMS.register("soul_pedestal", () -> new BlockItem(SOUL_PEDESTAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> SEALED_RUNE_ITEM = ITEMS.register("sealed_rune", () -> new BlockItem(SEALED_RUNE.get(), new Item.Properties()));

    public static final RegistryObject<Item> WARRIOR_SWORD = ITEMS.register("warrior_sword",
            () -> new SwordItem(Tiers.NETHERITE, 8, -2.4F, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> SOUL_ORB = ITEMS.register("soul_orb", SoulOrbItem::new);
    public static final RegistryObject<Item> HERO_SIGIL = ITEMS.register("hero_sigil", HeroSigilItem::new);
    public static final RegistryObject<Item> HERO_CORE = ITEMS.register("hero_core", HeroCoreItem::new);
    public static final RegistryObject<Item> HERO_FLOWER = ITEMS.register("hero_flower",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final RegistryObject<EntityType<HeroGolemEntity>> HERO_GOLEM = ENTITY_TYPES.register("hero_golem",
            () -> EntityType.Builder.of(HeroGolemEntity::new, MobCategory.CREATURE)
                    .sized(1.4F, 2.7F).clientTrackingRange(10).updateInterval(3)
                    .fireImmune().build("hero_golem"));

    public static final RegistryObject<MenuType<HeroGolemMenu>> HERO_GOLEM_MENU = MENU_TYPES.register("hero_golem_menu",
            () -> IForgeMenuType.create((IContainerFactory<HeroGolemMenu>) (windowId, inv, data) -> new HeroGolemMenu(windowId, inv, data.readInt())));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.herogolem"))
            .icon(() -> createWarriorSword())
            .displayItems((params, output) -> {
                output.accept(SLUMBERING_HERO_ITEM.get());
                output.accept(SOUL_PEDESTAL_ITEM.get());
                output.accept(SEALED_RUNE_ITEM.get());
                output.accept(WARRIOR_SWORD.get());
                output.accept(SOUL_ORB.get());
                output.accept(HERO_SIGIL.get());
                output.accept(HERO_CORE.get());
                output.accept(HERO_FLOWER.get());
            }).build());

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        ENTITY_TYPES.register(bus);
        MENU_TYPES.register(bus);
        TABS.register(bus);
    }

    public static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(HERO_GOLEM.get(), HeroGolemEntity.createAttributes().build());
    }

    public static ResourceLocation loc(String path) {
        return new ResourceLocation(HeroGolemMod.MODID, path);
    }

    /** The blade the knight carries, and the blade he throws to you before the last charge. */
    public static ItemStack createWarriorSword() {
        ItemStack stack = new ItemStack(WARRIOR_SWORD.get());
        stack.enchant(Enchantments.SHARPNESS, 5);
        stack.enchant(Enchantments.UNBREAKING, 3);
        stack.enchant(Enchantments.MENDING, 1);
        stack.enchant(Enchantments.KNOCKBACK, 2);
        stack.getOrCreateTag().putBoolean("Unbreakable", true);
        stack.getOrCreateTag().putInt("CustomModelData", 1);
        stack.setHoverName(Component.translatable("item.herogolem.warrior_sword"));
        return stack;
    }

    public static ItemStack createAscendedBlade() {
        ItemStack stack = createWarriorSword();
        stack.enchant(Enchantments.SHARPNESS, 10);
        stack.enchant(Enchantments.FIRE_ASPECT, 2);
        stack.getOrCreateTag().putInt("CustomModelData", 2);
        stack.setHoverName(Component.literal(" soulblade / \u0E14\u0E32\u0E1A\u0E41\u0E2B\u0E48\u0E07\u0E27\u0E34\u0E0D\u0E0D\u0E32\u0E13\u0E4C"));
        return stack;
    }

    public static ItemStack createHeroFlower() {
        ItemStack stack = new ItemStack(HERO_FLOWER.get());
        stack.setHoverName(Component.translatable("item.herogolem.hero_flower"));
        stack.getOrCreateTag().putBoolean("Unbreakable", true);
        return stack;
    }

    public static ItemStack createCore() {
        return new ItemStack(HERO_CORE.get());
    }

    public static boolean isIron(ItemStack stack) {
        return stack.is(Items.IRON_INGOT);
    }

    private ModRegistry() {
    }
}
