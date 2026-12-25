// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：data/ReloadListeners.java）
package com.aetherteam.aether.data;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.FreezingBlock;
import com.aetherteam.aether.item.AetherItems;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;

public class ReloadListeners {

    public static void reloadListenerSetup(AddServerReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(Aether.MODID, "recipe_reload"), new RecipeReloadListener());
        event.addListener(Identifier.fromNamespaceAndPath(Aether.MODID, "banner_reload"), new BannerReloadListener());
    }

    public static class RecipeReloadListener extends SimplePreparableReloadListener<Void> {
        @Override
        protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
            return null;
        }

        @Override
        protected void apply(Void object, ResourceManager resourceManager, ProfilerFiller profiler) {
            FreezingBlock.cachedBlocks.clear();
            FreezingBlock.cachedResults.clear();
        }
    }

    public static class BannerReloadListener extends SimplePreparableReloadListener<Void> {
        @Override
        protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
            return null;
        }

        @Override
        protected void apply(Void object, ResourceManager resourceManager, ProfilerFiller profiler) {
            AetherItems.SWET_BANNER = null;
        }
    }
}
