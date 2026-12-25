// 内置 Nitrogen 服务端向客户端同步用户信息网络包
package com.aetherteam.aether.compat.nitrogen.network.packet.clientbound;

import com.aetherteam.aether.compat.nitrogen.NitrogenCompat;
import com.aetherteam.aether.compat.nitrogen.api.users.User;
import com.aetherteam.aether.compat.nitrogen.client.NitrogenClientCompat;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateUserInfoPacket(User user) implements CustomPacketPayload {
    public static final Type<UpdateUserInfoPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(NitrogenCompat.MODID, "update_user_info"));
    public static final StreamCodec<RegistryFriendlyByteBuf, UpdateUserInfoPacket> STREAM_CODEC = StreamCodec.composite(
            User.STREAM_CODEC, UpdateUserInfoPacket::user, UpdateUserInfoPacket::new);

    @Override
    public Type<UpdateUserInfoPacket> type() {
        return TYPE;
    }

    public static void execute(UpdateUserInfoPacket payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            NitrogenClientCompat.handleUpdateUserInfo(payload, context);
        }
    }
}
