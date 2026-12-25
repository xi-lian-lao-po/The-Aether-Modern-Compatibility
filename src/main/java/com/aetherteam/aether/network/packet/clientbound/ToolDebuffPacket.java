// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/ToolDebuffPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToolDebuffPacket(boolean debuffTools) implements CustomPacketPayload {
    public static final Type<ToolDebuffPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "apply_tool_debuff"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToolDebuffPacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL,
        ToolDebuffPacket::debuffTools,
        ToolDebuffPacket::new);

    @Override
    public Type<ToolDebuffPacket> type() {
        return TYPE;
    }

    public static void execute(ToolDebuffPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleToolDebuff(payload, context);
        }
    }
}
