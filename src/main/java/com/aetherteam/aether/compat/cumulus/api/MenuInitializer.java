// 内置 Cumulus 菜单初始化接口
package com.aetherteam.aether.compat.cumulus.api;

public interface MenuInitializer {
    void registerMenus(MenuRegisterCallback menuRegisterCallback);
}
