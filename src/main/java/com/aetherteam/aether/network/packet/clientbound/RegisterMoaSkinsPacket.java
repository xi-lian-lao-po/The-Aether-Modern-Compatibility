// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/RegisterMoaSkinsPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.perk.types.MoaSkins;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record RegisterMoaSkinsPacket() implements CustomPacketPayload {
    public static final Type<RegisterMoaSkinsPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "register_moa_skin"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RegisterMoaSkinsPacket> STREAM_CODEC = StreamCodec.unit(new RegisterMoaSkinsPacket());

    @Override
    public Type<RegisterMoaSkinsPacket> type() {
        return TYPE;
    }

    public static void execute(RegisterMoaSkinsPacket payload, IPayloadContext context) {
        MoaSkins.registerClient();
    }
}
