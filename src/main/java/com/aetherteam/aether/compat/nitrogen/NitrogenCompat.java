// 内置 Nitrogen 26.1.2 兼容支撑入口（复用 LGPL-3.0 逻辑，避免与独立 Nitrogen 模组 ID 冲突）
package com.aetherteam.aether.compat.nitrogen;

import com.aetherteam.aether.compat.nitrogen.api.users.User;
import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import com.aetherteam.aether.compat.nitrogen.client.NitrogenClientCompat;
import com.aetherteam.aether.compat.nitrogen.network.packet.clientbound.UpdateUserInfoPacket;
import com.aetherteam.aether.compat.nitrogen.network.packet.serverbound.TriggerUpdateInfoPacket;
import com.hp.compat.aether_modern_compat.AetherModernCompat;
import com.mojang.logging.LogUtils;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

public final class NitrogenCompat {
    public static final String ASSET_MODID = "nitrogen_internals";
    public static final String MODID = AetherModernCompat.MOD_ID;
    public static final Logger LOGGER = LogUtils.getLogger();

    private NitrogenCompat() {}

    public static void init(IEventBus modBus, boolean isClient) {
        modBus.addListener(NitrogenCompat::registerPackets);
        if (isClient) {
            NitrogenClientCompat.init(modBus);
        }
        NeoForge.EVENT_BUS.addListener(NitrogenCompat::serverAboutToStart);
        NeoForge.EVENT_BUS.addListener(NitrogenCompat::playerLoggedIn);
    }

    private static void registerPackets(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MODID + "_nitrogen").versioned("1.0.0").optional();
        registrar.playToClient(UpdateUserInfoPacket.TYPE, UpdateUserInfoPacket.STREAM_CODEC, UpdateUserInfoPacket::execute);
        registrar.playToServer(TriggerUpdateInfoPacket.TYPE, TriggerUpdateInfoPacket.STREAM_CODEC, TriggerUpdateInfoPacket::execute);
    }

    private static void serverAboutToStart(ServerStartingEvent event) {
        UserData.Server.initializeFromCache(event.getServer());
    }

    private static void playerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer serverPlayer) {
            UUID uuid = serverPlayer.getGameProfile().id();
            Map<UUID, User> userData = UserData.Server.getStoredUsers();
            User user;
            if (userData.containsKey(uuid)) {
                user = userData.get(uuid);
                if (user != null && user.getRenewalDate() != null && isAfterRenewalTime(user)) {
                    UserData.Server.sendUserRequest(serverPlayer.level().getServer(), serverPlayer, uuid);
                } else if (user != null) {
                    PacketDistributor.sendToPlayer(serverPlayer, new UpdateUserInfoPacket(user));
                }
            } else {
                UserData.Server.sendUserRequest(serverPlayer.level().getServer(), serverPlayer, uuid);
            }
        }
    }

    private static boolean isAfterRenewalTime(User user) {
        ZonedDateTime renewalDateTime = LocalDateTime.parse(user.getRenewalDate(), User.DATE_FORMAT).atZone(ZoneId.of("UTC"));
        ZonedDateTime currentDateTime = ZonedDateTime.now(ZoneId.of("UTC"));
        return currentDateTime.isAfter(renewalDateTime);
    }
}
