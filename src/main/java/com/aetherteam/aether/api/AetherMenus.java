// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：api/AetherMenus.java）
package com.aetherteam.aether.api;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.gui.screen.menu.AetherTitleScreen;
import com.aetherteam.aether.client.gui.screen.menu.VanillaLeftTitleScreen;
import com.aetherteam.aether.compat.cumulus.api.*;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

@CumulusEntrypoint
public class AetherMenus implements MenuInitializer {

    private static final Identifier THE_AETHER_ICON = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/menu_api/menu_icon_aether.png");

    private static final Component MINECRAFT_LEFT_NAME = Component.translatable("aether.menu_title.minecraft_left");
    private static final Component THE_AETHER_NAME = Component.translatable("aether.menu_title.the_aether");
    private static final Component THE_AETHER_LEFT_NAME = Component.translatable("aether.menu_title.the_aether_left");

    private static CubeMap aetherPanorama;

    // 26.1.2 CubeMap 构造依赖渲染线程创建 GPU 缓冲，采用懒加载并在首次进入标题界面时初始化
    private static CubeMap getAetherPanorama() {
        if (aetherPanorama == null) {
            aetherPanorama = new CubeMap(Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/title/panorama/panorama"));
        }
        return aetherPanorama;
    }

    public static final Menu MINECRAFT_LEFT = new Menu(Menus.MINECRAFT_ICON, MINECRAFT_LEFT_NAME, new VanillaLeftTitleScreen());
    public static final Menu THE_AETHER = new Menu(THE_AETHER_ICON, THE_AETHER_NAME, new AetherTitleScreen(), new Menu.Properties().music(AetherTitleScreen.MENU).panorama(AetherMenus::getAetherPanorama));
    public static final Menu THE_AETHER_LEFT = new Menu(THE_AETHER_ICON, THE_AETHER_LEFT_NAME, new AetherTitleScreen(true), new Menu.Properties().music(AetherTitleScreen.MENU).panorama(AetherMenus::getAetherPanorama));

    @Override
    public void registerMenus(MenuRegisterCallback menuRegisterCallback) {
        menuRegisterCallback.registerMenu(Identifier.fromNamespaceAndPath(Aether.MODID, "minecraft_left"), MINECRAFT_LEFT);
        menuRegisterCallback.registerMenu(Identifier.fromNamespaceAndPath(Aether.MODID, "the_aether"), THE_AETHER);
        menuRegisterCallback.registerMenu(Identifier.fromNamespaceAndPath(Aether.MODID, "the_aether_left"), THE_AETHER_LEFT);
    }
}
