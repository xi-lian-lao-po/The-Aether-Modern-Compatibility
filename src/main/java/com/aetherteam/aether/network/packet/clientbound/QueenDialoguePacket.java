// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/QueenDialoguePacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record QueenDialoguePacket(int queenID) implements CustomPacketPayload {
    public static final Type<QueenDialoguePacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "open_valkyrie_queen_dialogue"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QueenDialoguePacket> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        QueenDialoguePacket::queenID,
        QueenDialoguePacket::new);

    @Override
    public Type<QueenDialoguePacket> type() {
        return TYPE;
    }

    public static void execute(QueenDialoguePacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            AetherClientPacketHandlers.handleQueenDialogue(payload, context);
        }
    }
}
