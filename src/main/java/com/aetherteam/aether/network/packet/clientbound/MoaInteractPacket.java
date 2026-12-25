// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/MoaInteractPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record MoaInteractPacket(int playerID, boolean mainHand) implements CustomPacketPayload {
    public static final Type<MoaInteractPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "interact_with_moa"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MoaInteractPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        MoaInteractPacket::playerID,
        ByteBufCodecs.BOOL,
        MoaInteractPacket::mainHand,
        MoaInteractPacket::new);

    @Override
    public Type<MoaInteractPacket> type() {
        return TYPE;
    }

    public static void execute(MoaInteractPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleMoaInteract(payload, context);
        }
    }
}
