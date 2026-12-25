// 内置 Nitrogen 26.1.2 客户端专属桥接入口（避免独立服务端加载任何客户端类）
package com.aetherteam.aether.compat.nitrogen.client;

import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import com.aetherteam.aether.compat.nitrogen.client.renderer.BlockStateRenderer;
import com.aetherteam.aether.compat.nitrogen.client.renderer.FluidStateRenderer;
import com.aetherteam.aether.compat.nitrogen.client.renderer.state.BlockStateRenderState;
import com.aetherteam.aether.compat.nitrogen.client.renderer.state.FluidStateRenderState;
import com.aetherteam.aether.compat.nitrogen.network.packet.SyncEntityPacket;
import com.aetherteam.aether.compat.nitrogen.network.packet.SyncLevelPacket;
import com.aetherteam.aether.compat.nitrogen.network.packet.clientbound.UpdateUserInfoPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class NitrogenClientCompat {
    private NitrogenClientCompat() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(RegisterPictureInPictureRenderersEvent.class, event -> {
            event.register(BlockStateRenderState.class, BlockStateRenderer::new);
            event.register(FluidStateRenderState.class, FluidStateRenderer::new);
        });
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    public static <T extends INBTSynchable> void syncEntityCapability(SyncEntityPacket<T> payload, int entityID, String key, Object value) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && value != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(entityID);
            if (entity != null && entity.level().isClientSide()) {
                entity.getData(payload.getAttachment()).getSynchableFunctions().get(key).getMiddle().accept(value);
            }
        }
    }

    public static <T extends INBTSynchable> void syncLevelCapability(SyncLevelPacket<T> payload, String key, Object value) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && value != null) {
            Level level = Minecraft.getInstance().level;
            level.getData(payload.getAttachment()).getSynchableFunctions().get(key).getMiddle().accept(value);
        }
    }

    public static void handleUpdateUserInfo(UpdateUserInfoPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
                UserData.Client.setClientUser(payload.user());
            }
        });
    }
}
