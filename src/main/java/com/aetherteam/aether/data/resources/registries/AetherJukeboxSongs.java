// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：data/resources/registries/AetherJukeboxSongs.java）
package com.aetherteam.aether.data.resources.registries;

import com.aetherteam.aether.Aether;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.JukeboxSong;

public class AetherJukeboxSongs {
    public static final ResourceKey<JukeboxSong> AETHER_TUNE = create("aether_tune");
    public static final ResourceKey<JukeboxSong> ASCENDING_DAWN = create("ascending_dawn");
    public static final ResourceKey<JukeboxSong> CHINCHILLA = create("chinchilla");
    public static final ResourceKey<JukeboxSong> HIGH = create("high");
    public static final ResourceKey<JukeboxSong> KLEPTO = create("klepto");
    public static final ResourceKey<JukeboxSong> SLIDERS_WRATH = create("sliders_wrath");

    private static ResourceKey<JukeboxSong> create(String pName) {
        return ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(Aether.MODID, pName));
    }
}
