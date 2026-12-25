// 内置 Cumulus 标题菜单定义记录
package com.aetherteam.aether.compat.cumulus.api;

import java.util.function.Supplier;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;

public record Menu(Identifier icon, Component name, TitleScreen screen, Runnable apply, Music music, Supplier<CubeMap> panorama) {
    public Menu(Identifier icon, Component name, TitleScreen screen) {
        this(icon, name, screen, new Properties());
    }

    public Menu(Identifier icon, Component name, TitleScreen screen, Properties properties) {
        this(icon, name, screen, properties.apply, properties.music, properties.panorama);
    }

    public Identifier getId() {
        return Menus.getKey(this);
    }

    @Override
    public String toString() {
        Identifier id = this.getId();
        return id != null ? id.toString() : "minecraft:minecraft";
    }

    public static class Properties {
        private Runnable apply = () -> {};
        private Music music = Musics.MENU;
        private Supplier<CubeMap> panorama = () -> new CubeMap(Identifier.withDefaultNamespace("textures/gui/title/background/panorama"));

        public Properties apply(Runnable apply) {
            this.apply = apply;
            return this;
        }

        public Properties music(Music music) {
            this.music = music;
            return this;
        }

        public Properties panorama(Supplier<CubeMap> panorama) {
            this.panorama = panorama;
            return this;
        }

        public Properties panorama(CubeMap panorama) {
            this.panorama = () -> panorama;
            return this;
        }

        public static Properties propertiesFromType(Menu menu) {
            Properties props = new Properties();
            props.apply = menu.apply;
            props.music = menu.music;
            props.panorama = menu.panorama;
            return props;
        }
    }
}
