// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/ClientGrabItemPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ClientGrabItemPacket(ItemStack stack) implements CustomPacketPayload {
    public static final Type<ClientGrabItemPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "grab_from_accessories_inventory"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientGrabItemPacket> STREAM_CODEC = StreamCodec.composite(
        ItemStack.OPTIONAL_STREAM_CODEC,
        ClientGrabItemPacket::stack,
        ClientGrabItemPacket::new);

    @Override
    public Type<ClientGrabItemPacket> type() {
        return TYPE;
    }

    public static void execute(ClientGrabItemPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleClientGrabItem(payload, context);
        }
    }
}
