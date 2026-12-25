// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/CloudMinionPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CloudMinionPacket(int entityID, int rightCloudMinionID, int leftCloudMinionID) implements CustomPacketPayload {
    public static final Type<CloudMinionPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "add_cloud_minions"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CloudMinionPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        CloudMinionPacket::entityID,
        ByteBufCodecs.INT,
        CloudMinionPacket::rightCloudMinionID,
        ByteBufCodecs.INT,
        CloudMinionPacket::leftCloudMinionID,
        CloudMinionPacket::new);

    @Override
    public Type<CloudMinionPacket> type() {
        return TYPE;
    }

    public static void execute(CloudMinionPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleCloudMinion(payload, context);
        }
    }
}
