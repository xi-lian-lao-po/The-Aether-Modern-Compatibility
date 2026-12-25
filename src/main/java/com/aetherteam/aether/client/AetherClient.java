// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/AetherClient.java）
package com.aetherteam.aether.client;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.api.AetherMenus;
import com.aetherteam.aether.compat.cumulus.CumulusCompat;
import com.aetherteam.aether.compat.cumulus.api.Menus;
import com.aetherteam.aether.client.event.listeners.*;
import com.aetherteam.aether.client.event.listeners.abilities.AccessoryAbilityClientListener;
import com.aetherteam.aether.client.event.listeners.capability.AetherPlayerClientListener;
import com.aetherteam.aether.client.gui.screen.inventory.*;
import com.aetherteam.aether.client.gui.screen.menu.AetherReceivingLevelScreen;
import com.aetherteam.aether.client.particle.*;
import com.aetherteam.aether.client.renderer.AetherOverlays;
import com.aetherteam.aether.client.renderer.AetherRenderers;
import com.aetherteam.aether.client.renderer.level.AetherRenderEffects;
import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.aetherteam.aether.entity.AetherEntityTypes;
import com.aetherteam.aether.event.hooks.AbilityHooks;
import com.aetherteam.aether.integration.jei.AetherJEIPlugin;
import com.aetherteam.aether.inventory.menu.AetherMenuTypes;
import com.aetherteam.aether.inventory.menu.LoreBookMenu;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.network.packet.AetherPlayerSyncPacket;
import com.aetherteam.aether.network.packet.AetherTimeSyncPacket;
import com.aetherteam.aether.network.packet.PhoenixArrowSyncPacket;
import com.aetherteam.aether.perk.CustomizationsOptions;
import com.aetherteam.aether.compat.nitrogen.event.listeners.TooltipListeners;
import com.google.common.reflect.Reflection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.SnowflakeParticle;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.event.RegisterDimensionTransitionScreenEvent;
import net.neoforged.neoforge.client.event.RegisterEntitySpectatorShadersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;

public class AetherClient {
    public static void clientInit(ModContainer mod, IEventBus bus) {
        mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        clientInit(bus);
    }

    public static void clientInit(IEventBus bus) {
        bus.addListener(AetherClient::clientSetup);
        bus.addListener(AetherClient::registerSpectatorShaders);
        bus.addListener(AetherClient::registerDimensionTransitionScreens);

        AetherClient.eventSetup(bus);
    }

    public static void clientSetup(FMLClientSetupEvent event) {
        Reflection.initialize(CustomizationsOptions.class);
        AetherRenderers.registerAccessoryRenderers();
        event.enqueueWork(() -> {
            AetherAtlases.registerTreasureChestAtlases();
            AetherAtlases.registerWoodTypeAtlases();
            registerTooltipOverrides();
            CumulusCompat.registerInitializer(new AetherMenus());
            Menus.init();
        });
        registerLoreOverrides();
    }

    public static void registerTooltipOverrides() {
        TooltipListeners.PREDICATES.put(AetherItems.BLUE_GUMMY_SWET, (player, stack, components, context, component) -> {
            if (AetherConfig.SERVER.healing_gummy_swets.get() && component.getContents() instanceof TranslatableContents contents && contents.getKey().endsWith(".1")) {
                return Component.translatable(contents.getKey() + ".health");
            } else {
                return component;
            }
        });
        TooltipListeners.PREDICATES.put(AetherItems.GOLDEN_GUMMY_SWET, (player, stack, components, context, component) -> {
            if (AetherConfig.SERVER.healing_gummy_swets.get() && component.getContents() instanceof TranslatableContents contents && contents.getKey().endsWith(".1")) {
                return Component.translatable(contents.getKey() + ".health");
            } else {
                return component;
            }
        });
        TooltipListeners.PREDICATES.put(AetherItems.LIFE_SHARD, (player, stack, components, context, component) -> {
            if (component.getContents() instanceof TranslatableContents contents && contents.getKey().endsWith(".1")) {
                return Component.translatable(contents.getKey(), AetherConfig.SERVER.maximum_life_shards.get());
            } else {
                return component;
            }
        });
    }

    public static void registerLoreOverrides() {
        LoreBookMenu.addLoreEntryOverride(registryAccess -> stack -> stack.is(AetherItems.HAMMER_OF_KINGBDOGZ.get()) && stack.getHoverName().getString().equalsIgnoreCase("hammer of jeb"), "lore.item.aether.hammer_of_jeb");
        LoreBookMenu.addLoreEntryOverride(registryAccess -> stack -> ItemStack.isSameItemSameComponents(stack, AetherItems.createSwetBannerItemStack(registryAccess.lookupOrThrow(Registries.BANNER_PATTERN))), "lore.item.aether.swet_banner");
    }

    public static void eventSetup(IEventBus neoBus) {
        IEventBus bus = NeoForge.EVENT_BUS;

        AccessoryAbilityClientListener.listen(bus);
        AetherPlayerClientListener.listen(bus);
        AudioListener.listen(bus);
        DimensionClientListener.listen(bus);
        GuiListener.listen(bus);
        LevelClientListener.listen(bus);
        MenuListener.listen(bus);

        bus.addListener((RecipesReceivedEvent event) -> AetherJEIPlugin.setClientRecipes(event.getRecipeMap()));
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            AbilityHooks.ToolHooks.resetDebuffToolsState();
            AetherJEIPlugin.clearClientRecipes();
        });

        neoBus.addListener(AetherClient::registerMenuScreens);
        neoBus.addListener(AetherClient::registerClientPayloadHandlers);
        neoBus.addListener(AetherColorResolvers::registerBlockColor);
        neoBus.addListener(AetherKeys::registerKeyMappings);
        neoBus.addListener(AetherRecipeCategories::registerRecipeCategories);
        neoBus.addListener(AetherClient::registerParticleFactories);
        neoBus.addListener(AetherOverlays::registerOverlays);
        neoBus.addListener(AetherRenderers::registerEntityRenderers);
        neoBus.addListener(AetherRenderers::registerLayerDefinitions);
        neoBus.addListener(AetherRenderers::addEntityLayers);
        neoBus.addListener(AetherRenderers::registerRenderStateModifiers);
        neoBus.addListener(AetherRenderers::bakeModels);
        neoBus.addListener(AetherRenderEffects::registerRenderEffects);
    }

    public static void registerSpectatorShaders(RegisterEntitySpectatorShadersEvent event) {
        event.register(AetherEntityTypes.SUN_SPIRIT.get(), Identifier.fromNamespaceAndPath(Aether.MODID, "shaders/post/sun_spirit.json"));
    }

    public static void registerDimensionTransitionScreens(RegisterDimensionTransitionScreenEvent event) {
        event.registerIncomingEffect(AetherDimensions.AETHER_LEVEL, AetherReceivingLevelScreen::new);
        event.registerOutgoingEffect(AetherDimensions.AETHER_LEVEL, AetherReceivingLevelScreen::new);
    }

    public static void registerClientPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(AetherPlayerSyncPacket.TYPE, AetherPlayerSyncPacket::execute);
        event.register(AetherTimeSyncPacket.TYPE, AetherTimeSyncPacket::execute);
        event.register(PhoenixArrowSyncPacket.TYPE, PhoenixArrowSyncPacket::execute);
    }

    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AetherMenuTypes.ACCESSORIES.get(), AetherAccessoriesScreen::new);
        event.register(AetherMenuTypes.BOOK_OF_LORE.get(), LoreBookScreen::new);
        event.register(AetherMenuTypes.ALTAR.get(), AltarScreen::new);
        event.register(AetherMenuTypes.FREEZER.get(), FreezerScreen::new);
        event.register(AetherMenuTypes.INCUBATOR.get(), IncubatorScreen::new);
    }

    public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(AetherParticleTypes.AETHER_PORTAL.get(), AetherPortalParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.CRYSTAL_LEAVES.get(), CrystalLeavesParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.BOSS_DOORWAY_BLOCK.get(), DungeonBlockOverlayParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.EVIL_WHIRLWIND.get(), EvilWhirlwindParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.FROZEN.get(), FrozenParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.GOLDEN_OAK_LEAVES.get(), GoldenOakLeavesParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.HOLIDAY_LEAVES.get(), HolidayLeavesParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.PASSIVE_WHIRLWIND.get(), PassiveWhirlwindParticle.Factory::new);
        event.registerSpriteSet(AetherParticleTypes.ZEPHYR_SNOWFLAKE.get(), SnowflakeParticle.Provider::new);
    }

    public static void setToSunAltarScreen(Component name, int timeScale) {
        Minecraft.getInstance().setScreen(new SunAltarScreen(name, timeScale));
    }
}
