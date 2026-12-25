// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：network/packet/clientbound/ClientMoaSkinPacket.java）
package com.aetherteam.aether.network.packet.clientbound;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.AetherClientPacketHandlers;
import com.aetherteam.aether.perk.types.MoaData;
import com.google.common.collect.Maps;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.UUID;

public abstract class ClientMoaSkinPacket {

    public record Apply(UUID playerUUID, MoaData moaSkinData) implements CustomPacketPayload {
        public static final Type<ClientMoaSkinPacket.Apply> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "apply_moa_skin"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ClientMoaSkinPacket.Apply> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            ClientMoaSkinPacket.Apply::playerUUID,
            MoaData.STREAM_CODEC,
            ClientMoaSkinPacket.Apply::moaSkinData,
            ClientMoaSkinPacket.Apply::new);

        @Override
        public Type<ClientMoaSkinPacket.Apply> type() {
            return TYPE;
        }

        public static void execute(ClientMoaSkinPacket.Apply payload, IPayloadContext context) {
            if (context.flow().isClientbound()) {
                AetherClientPacketHandlers.handleMoaSkinApply(payload, context);
            }
        }
    }

    public record Remove(UUID playerUUID) implements CustomPacketPayload {
        public static final Type<ClientMoaSkinPacket.Remove> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "remove_moa_skin"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ClientMoaSkinPacket.Remove> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            ClientMoaSkinPacket.Remove::playerUUID,
            ClientMoaSkinPacket.Remove::new);

        @Override
        public Type<?> type() {
            return TYPE;
        }

        public static void execute(ClientMoaSkinPacket.Remove payload, IPayloadContext context) {
            if (context.flow().isClientbound()) {
                AetherClientPacketHandlers.handleMoaSkinRemove(payload, context);
            }
        }
    }

    public record Sync(Map<UUID, MoaData> moaSkinsData) implements CustomPacketPayload {
        public static final Type<ClientMoaSkinPacket.Sync> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Aether.MODID, "sync_moa_skin"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ClientMoaSkinPacket.Sync> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(Maps::newHashMapWithExpectedSize, UUIDUtil.STREAM_CODEC, MoaData.STREAM_CODEC),
            ClientMoaSkinPacket.Sync::moaSkinsData,
            ClientMoaSkinPacket.Sync::new);

        @Override
        public Type<?> type() {
            return TYPE;
        }

        public static void execute(ClientMoaSkinPacket.Sync payload, IPayloadContext context) {
            if (context.flow().isClientbound()) {
                AetherClientPacketHandlers.handleMoaSkinSync(payload, context);
            }
        }
    }
}
