// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/LeavingAetherPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record LeavingAetherPacket(boolean playerLeavingAether) implements CustomPacketPayload {
    public static final Type<LeavingAetherPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "leave_aether"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LeavingAetherPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        LeavingAetherPacket::playerLeavingAether,
        LeavingAetherPacket::new);

    @Override
    public Type<LeavingAetherPacket> type() {
        return TYPE;
    }

    public static void execute(LeavingAetherPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleLeavingAether(payload, context);
        }
    }
}
