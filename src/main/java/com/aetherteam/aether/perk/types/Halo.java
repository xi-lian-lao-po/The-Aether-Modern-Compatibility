// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：perk/types/Halo.java）
package com.aetherteam.aether.perk.types;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record Halo(String hexColor) {
    public static final StreamCodec<FriendlyByteBuf, Halo> STREAM_CODEC = new StreamCodec<>() {

        @Override
        public Halo decode(FriendlyByteBuf buffer) {
            String hexColor = buffer.readUtf();
            return new Halo(hexColor);
        }

        @Override
        public void encode(FriendlyByteBuf buffer, Halo halo) {
            buffer.writeUtf(halo.hexColor());
        }
    };
}
