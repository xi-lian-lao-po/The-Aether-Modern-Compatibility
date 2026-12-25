// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：perk/types/MoaData.java）
package com.aetherteam.aether.perk.types;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import javax.annotation.Nullable;
import java.util.UUID;

public record MoaData(@Nullable UUID moaUUID, @Nullable MoaSkins.MoaSkin moaSkin) {
    public static final StreamCodec<FriendlyByteBuf, MoaData> STREAM_CODEC = new StreamCodec<>() {

        @Override
        public MoaData decode(FriendlyByteBuf buffer) {
            UUID uuid = null;
            if (buffer.readBoolean()) {
                uuid = buffer.readUUID();
            }
            MoaSkins.MoaSkin moaSkin = MoaSkins.MoaSkin.STREAM_CODEC.decode(buffer);
            return new MoaData(uuid, moaSkin);
        }

        @Override
        public void encode(FriendlyByteBuf buffer, MoaData moaData) {
            if (moaData.moaUUID() == null) {
                buffer.writeBoolean(false);
            } else {
                buffer.writeBoolean(true);
                buffer.writeUUID(moaData.moaUUID());
            }
            MoaSkins.MoaSkin.STREAM_CODEC.encode(buffer, moaData.moaSkin());
        }
    };
}
