// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/HealthResetPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record HealthResetPacket(int entityID, int value) implements CustomPacketPayload {
    public static final Type<HealthResetPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "reset_health"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HealthResetPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        HealthResetPacket::entityID,
        ByteBufCodecs.INT,
        HealthResetPacket::value,
        HealthResetPacket::new);

    @Override
    public Type<HealthResetPacket> type() {
        return TYPE;
    }

    public static void execute(HealthResetPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleHealthReset(payload, context);
        }
    }
}
