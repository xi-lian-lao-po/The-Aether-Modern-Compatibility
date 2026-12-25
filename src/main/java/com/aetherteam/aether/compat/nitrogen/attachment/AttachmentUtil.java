// 内置 Nitrogen 世界附件同步隔离工具（避免服务端加载客户端类）
package com.aetherteam.aether.compat.nitrogen.attachment;

import com.aetherteam.aether.compat.nitrogen.client.NitrogenClientCompat;
import com.aetherteam.aether.compat.nitrogen.network.packet.SyncLevelPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class AttachmentUtil {
    private AttachmentUtil() {}

    public static void sendToServer(CustomPacketPayload payload) {
        NitrogenClientCompat.sendToServer(payload);
    }

    public static void syncLevelCapability(SyncLevelPacket<?> syncLevelPacket, Player playerEntity, String key, Object value, boolean isClientSide) {
        if (isClientSide) {
            NitrogenClientCompat.syncLevelCapability(syncLevelPacket, key, value);
            return;
        }
        Level level = playerEntity.level();
        if (level != null) {
            level.getData(syncLevelPacket.getAttachment()).getSynchableFunctions().get(key).getMiddle().accept(value);
        }
    }
}
