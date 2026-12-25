// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/hooks/PerkHooks.java）
package com.aetherteam.aether.event.hooks;

import com.aetherteam.aether.perk.data.ServerPerkData;
import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public class PerkHooks {

    public static void refreshPerks(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (!UserData.Server.getStoredUsers().containsKey(serverPlayer.getGameProfile().id())) {
                ServerPerkData.MOA_SKIN_INSTANCE.removePerk(serverPlayer.level().getServer(), serverPlayer.getGameProfile().id());
                ServerPerkData.HALO_INSTANCE.removePerk(serverPlayer.level().getServer(), serverPlayer.getGameProfile().id());
                ServerPerkData.DEVELOPER_GLOW_INSTANCE.removePerk(serverPlayer.level().getServer(), serverPlayer.getGameProfile().id());
            }
        }
    }
}
