// 内置 Cumulus 菜单注册回调接口
package com.aetherteam.aether.compat.cumulus.api;

import net.minecraft.resources.Identifier;

@FunctionalInterface
public interface MenuRegisterCallback {
    void registerMenu(Identifier id, Menu menu);
}
