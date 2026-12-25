// 内置 Nitrogen 世界附件同步基类包
package com.aetherteam.aether.compat.nitrogen.network.packet;

import com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import java.util.function.Supplier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import org.apache.commons.lang3.tuple.Triple;

public abstract class SyncLevelPacket<T extends INBTSynchable> extends SyncPacket {
    public SyncLevelPacket(Triple<String, INBTSynchable.Type, Object> values) {
        super(values);
    }

    public SyncLevelPacket(String key, INBTSynchable.Type type, Object value) {
        super(key, type, value);
    }

    public static <T extends INBTSynchable> void execute(SyncLevelPacket<T> payload, Player playerEntity) {
        if (playerEntity != null && playerEntity.level().getServer() != null && payload.value != null) {
            AttachmentUtil.syncLevelCapability(payload, playerEntity, payload.key, payload.value, false);
        } else {
            AttachmentUtil.syncLevelCapability(payload, playerEntity, payload.key, payload.value, true);
        }
    }

    public abstract Supplier<AttachmentType<T>> getAttachment();
}
