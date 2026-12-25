// 内置 Cumulus 标题菜单注册表
package com.aetherteam.aether.compat.cumulus.api;

import com.aetherteam.aether.compat.cumulus.CumulusCompat;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class Menus {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Identifier MINECRAFT_ICON = Identifier.withDefaultNamespace("textures/block/grass_block_side.png");
    public static final Component MINECRAFT_NAME = Component.translatable("cumulus_menus.menu_title.minecraft");
    private static Map<Identifier, Menu> MENUS = new HashMap<>();
    public static Menu MINECRAFT;

    private Menus() {}

    public static void init() {
        Map<Identifier, Menu> menus = new HashMap<>();
        MINECRAFT = new Menu(MINECRAFT_ICON, MINECRAFT_NAME, new TitleScreen(true));
        menus.put(Identifier.withDefaultNamespace("minecraft"), MINECRAFT);
        for (MenuInitializer initializer : CumulusCompat.getInitializers()) {
            initializer.registerMenus((location, menu) -> {
                if (menus.containsKey(location)) {
                    LOGGER.error("Duplicate Cumulus menu registration skipped: {}", location);
                    return;
                }
                menus.put(location, menu);
            });
        }
        MENUS = menus;
    }

    @Nullable
    public static Identifier getKey(Menu menu) {
        for (Map.Entry<Identifier, Menu> entry : MENUS.entrySet()) {
            if (entry.getValue().equals(menu)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public static Menu get(Identifier type) {
        if (MINECRAFT == null) {
            init();
        }
        return MENUS.getOrDefault(type, MINECRAFT);
    }

    public static List<Menu> getMenus() {
        if (MINECRAFT == null) {
            init();
        }
        return List.copyOf(MENUS.values());
    }

    public static List<Screen> getMenuScreens() {
        return getMenus().stream().map(Menu::screen).collect(Collectors.toList());
    }
}
