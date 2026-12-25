// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/RemountAerbunnyPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RemountAerbunnyPacket(int vehicleID, int aerbunnyID) implements CustomPacketPayload {
    public static final Type<RemountAerbunnyPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "remount_aerbunny"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RemountAerbunnyPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        RemountAerbunnyPacket::vehicleID,
        ByteBufCodecs.INT,
        RemountAerbunnyPacket::aerbunnyID,
        RemountAerbunnyPacket::new);

    @Override
    public Type<RemountAerbunnyPacket> type() {
        return TYPE;
    }

    public static void execute(RemountAerbunnyPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleRemountAerbunny(payload, context);
        }
    }
}
