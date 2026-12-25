// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：perk/types/DeveloperGlow.java）
package com.aetherteam.aether.perk.types;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record DeveloperGlow(String hexColor) {
    public static final StreamCodec<FriendlyByteBuf, DeveloperGlow> STREAM_CODEC = new StreamCodec<>() {

        @Override
        public DeveloperGlow decode(FriendlyByteBuf buffer) {
            String hexColor = buffer.readUtf();
            return new DeveloperGlow(hexColor);
        }

        @Override
        public void encode(FriendlyByteBuf buffer, DeveloperGlow developerGlow) {
            buffer.writeUtf(developerGlow.hexColor());
        }
    };
}
