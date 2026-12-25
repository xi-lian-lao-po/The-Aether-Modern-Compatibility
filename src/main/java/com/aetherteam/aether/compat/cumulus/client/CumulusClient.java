// 内置 Cumulus 客户端单例入口
package com.aetherteam.aether.compat.cumulus.client;

import com.aetherteam.aether.compat.cumulus.api.MenuHelper;

public final class CumulusClient {
    public static final MenuHelper MENU_HELPER = new MenuHelper();

    private CumulusClient() {}
}
