// 内置 Cumulus 标题菜单切换与标语迁移辅助类
package com.aetherteam.aether.compat.cumulus.api;

import com.aetherteam.aether.compat.cumulus.CumulusConfig;
import com.aetherteam.aether.mixin.mixins.client.accessor.CumulusGameRendererAccessor;
import com.aetherteam.aether.mixin.mixins.client.accessor.CumulusGuiRendererAccessor;
import com.aetherteam.aether.mixin.mixins.client.accessor.CumulusSplashRendererAccessor;
import com.aetherteam.aether.mixin.mixins.client.accessor.CumulusTitleScreenAccessor;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.Panorama;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.Music;
import org.jetbrains.annotations.Nullable;

public class MenuHelper {
    @Nullable
    private Menu activeMenu = null;
    @Nullable
    private TitleScreen fallbackTitleScreen = null;
    @Nullable
    private Component lastSplash = null;
    private boolean shouldFade = true;

    @Nullable
    public Menu getActiveMenu() {
        return this.activeMenu;
    }

    public void setActiveMenu(@Nullable Menu activeMenu) {
        this.activeMenu = activeMenu;
    }

    @Nullable
    public TitleScreen applyMenu(Menu menu) {
        if (CumulusConfig.CLIENT.enable_menu_api.get()) {
            TitleScreen screen = this.checkFallbackScreen(menu, menu.screen());
            if (this.activeMenu == null || !this.activeMenu.getId().equals(menu.getId())) {
                this.setActiveMenu(menu);
                if (this.shouldFade()) {
                    CumulusTitleScreenAccessor defaultMenuAccessor = (CumulusTitleScreenAccessor) screen;
                    defaultMenuAccessor.cumulus$setFading(true);
                    defaultMenuAccessor.cumulus$setFadeInStart(0L);
                }
                CubeMap panorama = menu.panorama().get();
                if (panorama == null) {
                    panorama = ((CumulusGuiRendererAccessor) ((CumulusGameRendererAccessor) Minecraft.getInstance().gameRenderer).cumulus$getGuiRenderer()).cumulus$getCubeMap();
                }
                ((CumulusGuiRendererAccessor) ((CumulusGameRendererAccessor) Minecraft.getInstance().gameRenderer).cumulus$getGuiRenderer()).cumulus$setCubeMap(panorama);
                ((CumulusGameRendererAccessor) Minecraft.getInstance().gameRenderer).cumulus$setPanorama(new Panorama());
                if (this.getLastSplash() != null) {
                    this.migrateSplash(this.getLastSplash(), screen);
                }
                menu.apply().run();
            }
            return screen;
        }
        return this.getFallbackTitleScreen();
    }

    private TitleScreen checkFallbackScreen(Menu menu, TitleScreen screen) {
        if ((screen.getClass() == TitleScreen.class || menu == Menus.MINECRAFT) && this.getFallbackTitleScreen() != null) {
            return this.getFallbackTitleScreen();
        }
        return screen;
    }

    public void clearActiveMenu() {
        this.activeMenu = Menus.MINECRAFT;
    }

    @Nullable
    public TitleScreen getActiveScreen() {
        return this.getActiveMenu() != null ? this.getActiveMenu().screen() : null;
    }

    @Nullable
    public Music getActiveMusic() {
        return this.getActiveMenu() != null ? this.getActiveMenu().music() : null;
    }

    @Nullable
    public TitleScreen getFallbackTitleScreen() {
        return this.fallbackTitleScreen;
    }

    public void setFallbackTitleScreen(@Nullable TitleScreen fallbackTitleScreen) {
        this.fallbackTitleScreen = fallbackTitleScreen;
    }

    @Nullable
    public Component getLastSplash() {
        return this.lastSplash;
    }

    public void setLastSplash(@Nullable Component lastSplash) {
        this.lastSplash = lastSplash;
    }

    public void migrateSplash(Component originalSplash, TitleScreen newScreen) {
        CumulusTitleScreenAccessor newScreenAccessor = (CumulusTitleScreenAccessor) newScreen;
        if (newScreenAccessor.cumulus$getSplash() == null) {
            newScreenAccessor.cumulus$setSplash(Minecraft.getInstance().getSplashManager().getSplash());
        }
        CumulusSplashRendererAccessor splashRendererAccessor = (CumulusSplashRendererAccessor) newScreenAccessor.cumulus$getSplash();
        if (splashRendererAccessor != null) {
            splashRendererAccessor.cumulus$setSplash(originalSplash);
        }
    }

    public void setCustomSplash(TitleScreen screen, Predicate<Calendar> condition, String splash) {
        this.setCustomSplash(screen, condition, Component.literal(splash));
    }

    public void setCustomSplash(TitleScreen screen, Predicate<Calendar> condition, Component splash) {
        CumulusTitleScreenAccessor screenAccessor = (CumulusTitleScreenAccessor) screen;
        CumulusSplashRendererAccessor splashRendererAccessor = (CumulusSplashRendererAccessor) screenAccessor.cumulus$getSplash();
        if (splashRendererAccessor != null) {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());
            if (condition.test(calendar)) {
                splashRendererAccessor.cumulus$setSplash(splash);
            }
        }
    }

    public boolean doesScreenMatchMenu(TitleScreen titleScreen) {
        List<Screen> menuScreens = Menus.getMenuScreens();
        for (Screen screen : menuScreens) {
            if (titleScreen.getClass().equals(screen.getClass())) {
                return true;
            }
        }
        return false;
    }

    public boolean shouldFade() {
        return this.shouldFade;
    }

    public void setShouldFade(boolean shouldFade) {
        this.shouldFade = shouldFade;
    }
}
