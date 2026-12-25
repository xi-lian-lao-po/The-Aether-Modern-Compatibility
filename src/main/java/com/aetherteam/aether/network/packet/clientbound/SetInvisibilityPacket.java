// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/SetInvisibilityPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SetInvisibilityPacket(int playerID, boolean invisible) implements CustomPacketPayload {
    public static final Type<SetInvisibilityPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "set_invisibility_status"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetInvisibilityPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        SetInvisibilityPacket::playerID,
        ByteBufCodecs.BOOL,
        SetInvisibilityPacket::invisible,
        SetInvisibilityPacket::new);

    @Override
    public Type<SetInvisibilityPacket> type() {
        return TYPE;
    }

    public static void execute(SetInvisibilityPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleSetInvisibility(payload, context);
        }
    }
}
