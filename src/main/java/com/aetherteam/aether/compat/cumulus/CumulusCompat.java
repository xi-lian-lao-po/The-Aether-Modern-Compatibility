// 内置 Cumulus 26.1.2 标题菜单兼容层（独立于正式 Cumulus 模组 ID，兼容原包菜单资产）
package com.aetherteam.aether.compat.cumulus;

import com.aetherteam.aether.compat.cumulus.api.MenuInitializer;
import com.aetherteam.aether.compat.cumulus.api.Menus;
import com.hp.compat.aether_modern_compat.AetherModernCompat;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;

public final class CumulusCompat {
    public static final String ASSET_MODID = "cumulus_menus";
    public static final String MODID = AetherModernCompat.MOD_ID;
    private static final List<MenuInitializer> INITIALIZERS = new ArrayList<>();

    private CumulusCompat() {}

    public static void registerInitializer(MenuInitializer initializer) {
        INITIALIZERS.add(initializer);
    }

    public static List<MenuInitializer> getInitializers() {
        return List.copyOf(INITIALIZERS);
    }

    public static void initClient(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, CumulusConfig.CLIENT_SPEC, "aether_modern_compat_menus-client.toml");
        Menus.init();
    }
}
