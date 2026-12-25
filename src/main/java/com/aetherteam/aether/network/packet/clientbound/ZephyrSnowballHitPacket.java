// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/ZephyrSnowballHitPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ZephyrSnowballHitPacket(int entityID, double xSpeed, double zSpeed) implements CustomPacketPayload {
    public static final Type<ZephyrSnowballHitPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "zephyr_snowball_knockback_player"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ZephyrSnowballHitPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        ZephyrSnowballHitPacket::entityID,
        ByteBufCodecs.DOUBLE,
        ZephyrSnowballHitPacket::xSpeed,
        ByteBufCodecs.DOUBLE,
        ZephyrSnowballHitPacket::zSpeed,
        ZephyrSnowballHitPacket::new);

    @Override
    public Type<ZephyrSnowballHitPacket> type() {
        return TYPE;
    }

    public static void execute(ZephyrSnowballHitPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleZephyrSnowballHit(payload, context);
        }
    }
}
