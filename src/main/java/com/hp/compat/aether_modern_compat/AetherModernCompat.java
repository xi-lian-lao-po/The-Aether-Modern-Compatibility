// 天境 I 26.1.2 NeoForge 兼容附属总入口（不重分发原包资产，装配兼容层与完整天境玩法）
package com.hp.compat.aether_modern_compat;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.compat.cumulus.CumulusConfig;
import com.aetherteam.aether.compat.nitrogen.NitrogenCompat;
import com.hp.compat.aether_modern_compat.pack.AetherArchivePack;
import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(AetherModernCompat.MOD_ID)
public final class AetherModernCompat {
    public static final String MOD_ID = "aether_modern_compat";
    public static final String CONTENT_NAMESPACE = "aether";
    private static final Logger LOGGER = LogUtils.getLogger();

    public AetherModernCompat(ModContainer mod, IEventBus modBus, Dist dist) {
        if (ModList.get().isLoaded(CONTENT_NAMESPACE)) {
            throw new IllegalStateException("Conflicting standalone mod '" + CONTENT_NAMESPACE
                    + "' is already loaded alongside " + MOD_ID);
        }
        modBus.addListener(AetherArchivePack::onAddPackFinders);
        NitrogenCompat.init(modBus, dist.isClient());
        if (dist.isClient()) {
            mod.registerConfig(ModConfig.Type.CLIENT, CumulusConfig.CLIENT_SPEC, "aether_modern_compat_menus-client.toml");
        }
        new Aether(mod, modBus, dist);
        LOGGER.info("aether_modern_compat initialized on Minecraft 26.1.2 NeoForge (Curios API enabled)");
    }
}
