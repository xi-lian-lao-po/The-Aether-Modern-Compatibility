// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/OpenSunAltarPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record OpenSunAltarPacket(Component name, int timeScale) implements CustomPacketPayload {
    public static final Type<OpenSunAltarPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "open_sun_altar"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSunAltarPacket> STREAM_CODEC = StreamCodec.composite(
        ComponentSerialization.STREAM_CODEC,
        OpenSunAltarPacket::name,
        ByteBufCodecs.INT,
        OpenSunAltarPacket::timeScale,
        OpenSunAltarPacket::new);

    @Override
    public Type<OpenSunAltarPacket> type() {
        return TYPE;
    }

    public static void execute(OpenSunAltarPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleOpenSunAltar(payload, context);
        }
    }
}
