// 内置 Nitrogen 附件字段同步接口
package com.aetherteam.aether.compat.nitrogen.attachment;

import com.aetherteam.aether.compat.nitrogen.network.packet.SyncPacket;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.tuple.Triple;
import oshi.util.tuples.Quintet;

public interface INBTSynchable {
    default void setSynched(int entityID, Direction direction, String key, Object value) {
        this.setSynched(entityID, direction, key, value, null);
    }

    @SuppressWarnings("unchecked")
    default void setSynched(int entityID, Direction direction, String key, Object value, @Nullable Object extra) {
        switch (direction) {
            case SERVER -> AttachmentUtil.sendToServer(this.getSyncPacket(entityID, key, this.getSynchableFunctions().get(key).getLeft(), value));
            case CLIENT -> PacketDistributor.sendToAllPlayers(this.getSyncPacket(entityID, key, this.getSynchableFunctions().get(key).getLeft(), value));
            case NEAR -> {
                if (extra instanceof Quintet<?, ?, ?, ?, ?> quintet) {
                    Quintet<Double, Double, Double, Double, ServerLevel> nearValues = (Quintet<Double, Double, Double, Double, ServerLevel>) quintet;
                    PacketDistributor.sendToPlayersNear(nearValues.getE(), null, nearValues.getA(), nearValues.getB(), nearValues.getC(), nearValues.getD(),
                            this.getSyncPacket(entityID, key, this.getSynchableFunctions().get(key).getLeft(), value));
                }
            }
            case PLAYER -> {
                if (extra instanceof ServerPlayer serverPlayer) {
                    PacketDistributor.sendToPlayer(serverPlayer, this.getSyncPacket(entityID, key, this.getSynchableFunctions().get(key).getLeft(), value));
                }
            }
            case DIMENSION -> {
                if (extra instanceof ServerLevel serverLevel) {
                    PacketDistributor.sendToPlayersInDimension(serverLevel, this.getSyncPacket(entityID, key, this.getSynchableFunctions().get(key).getLeft(), value));
                }
            }
        }
        this.getSynchableFunctions().get(key).getMiddle().accept(value);
    }

    default void forceSync(int entityID, Direction direction) {
        this.forceSync(entityID, direction, null);
    }

    default void forceSync(int entityID, Direction direction, @Nullable Object extra) {
        for (Map.Entry<String, Triple<Type, Consumer<Object>, Supplier<Object>>> entry : this.getSynchableFunctions().entrySet()) {
            this.setSynched(entityID, direction, entry.getKey(), entry.getValue().getRight().get(), extra);
        }
    }

    Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> getSynchableFunctions();

    SyncPacket getSyncPacket(int entityID, String key, INBTSynchable.Type type, Object value);

    enum Direction {
        SERVER,
        CLIENT,
        NEAR,
        PLAYER,
        DIMENSION
    }

    enum Type {
        INT,
        FLOAT,
        DOUBLE,
        BOOLEAN,
        UUID,
        ITEM_STACK,
        COMPOUND_TAG
    }
}
