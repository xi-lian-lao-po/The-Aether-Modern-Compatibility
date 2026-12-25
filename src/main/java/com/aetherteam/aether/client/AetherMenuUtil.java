// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/AetherMenuUtil.java）
package com.aetherteam.aether.client;

import com.aetherteam.aether.compat.cumulus.CumulusConfig;

public class AetherMenuUtil {

    public static boolean isAetherMenu() {
        return CumulusConfig.CLIENT.active_menu.get().equals("aether:the_aether") || CumulusConfig.CLIENT.active_menu.get().equals("aether:the_aether_left");
    }

    public static boolean isMinecraftMenu() {
        return CumulusConfig.CLIENT.active_menu.get().equals("minecraft:minecraft") || CumulusConfig.CLIENT.active_menu.get().equals("aether:minecraft_left");
    }
}
