// 内置 Cumulus 标题界面挂钩工具
package com.aetherteam.aether.compat.cumulus.client.event.hooks;

import com.aetherteam.aether.compat.cumulus.CumulusConfig;
import com.aetherteam.aether.compat.cumulus.api.MenuHelper;
import com.aetherteam.aether.compat.cumulus.api.Menus;
import com.aetherteam.aether.compat.cumulus.client.CumulusClient;
import com.aetherteam.aether.compat.cumulus.client.gui.screen.MenuSelectionScreen;
import com.aetherteam.aether.mixin.mixins.client.accessor.CumulusSplashRendererAccessor;
import com.aetherteam.aether.mixin.mixins.client.accessor.CumulusTitleScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public final class MenuHooks {
    private MenuHooks() {}

    public static void setLastSplash(Screen screen, MenuHelper menuHelper) {
        if (screen instanceof TitleScreen titleScreen) {
            CumulusTitleScreenAccessor screenAccessor = (CumulusTitleScreenAccessor) titleScreen;
            CumulusSplashRendererAccessor splashAccessor = (CumulusSplashRendererAccessor) screenAccessor.cumulus$getSplash();
            if (splashAccessor != null) {
                menuHelper.setLastSplash(splashAccessor.cumulus$getSplash());
            }
        }
    }

    public static void trackFallbacks(Screen screen) {
        if (screen instanceof TitleScreen titleScreen) {
            if (CumulusConfig.CLIENT.enable_menu_api.get()) {
                if (!CumulusClient.MENU_HELPER.doesScreenMatchMenu(titleScreen) || screen.getClass() == TitleScreen.class) {
                    CumulusClient.MENU_HELPER.setFallbackTitleScreen(titleScreen);
                }
            } else if (screen.getClass() == TitleScreen.class) {
                CumulusClient.MENU_HELPER.setFallbackTitleScreen(titleScreen);
            }
        }
    }

    @Nullable
    public static Screen setupCustomMenu(Screen screen, MenuHelper menuHelper) {
        if (screen instanceof TitleScreen && CumulusConfig.CLIENT.enable_menu_api.get()) {
            return menuHelper.applyMenu(Menus.get(Identifier.parse(CumulusConfig.CLIENT.active_menu.get())));
        }
        return null;
    }

    public static void resetFade(MenuHelper menuHelper) {
        menuHelper.setShouldFade(false);
    }

    @Nullable
    public static Button setupMenuScreenButton(Screen screen) {
        if (CumulusConfig.CLIENT.enable_menu_api.get() && CumulusConfig.CLIENT.enable_menu_list_button.get() && screen instanceof TitleScreen) {
            return Button.builder(Component.translatable("gui.cumulus_menus.button.menu_list"),
                    pressed -> Minecraft.getInstance().setScreen(new MenuSelectionScreen(screen)))
                    .bounds(screen.width - 62, 4, 58, 20).build();
        }
        return null;
    }
}
