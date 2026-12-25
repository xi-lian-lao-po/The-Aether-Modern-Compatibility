// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/hooks/CapabilityHooks.java）
package com.aetherteam.aether.event.hooks;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.attachment.AetherPlayerAttachment;
import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public class CapabilityHooks {
    public static class AetherPlayerHooks {

        public static void login(Player player) {
            player.getData(AetherDataAttachments.AETHER_PLAYER).onLogin(player);
        }

        public static void logout(Player player) {
            player.getData(AetherDataAttachments.AETHER_PLAYER).onLogout(player);
        }

        public static void joinLevel(Entity entity) {
            if (entity instanceof Player player) {
                player.getData(AetherDataAttachments.AETHER_PLAYER).onJoinLevel(player);
            }
        }

        public static void update(LivingEntity entity) {
            if (entity instanceof Player player) {
                player.getData(AetherDataAttachments.AETHER_PLAYER).onUpdate(player);
            }
        }

        public static void clone(Player player, boolean wasDeath) {
            player.getData(AetherDataAttachments.AETHER_PLAYER).handleRespawn(wasDeath);
        }

        public static void changeDimension(Player player) {
            if (!player.level().isClientSide()) {
                player.getData(AetherDataAttachments.AETHER_PLAYER).forceSync(player.getId(), INBTSynchable.Direction.CLIENT);
            }
        }
    }

    public static class AetherTimeHooks {

        public static void login(Player player) {
            syncAetherTime(player);
        }

        public static void changeDimension(Player player) {
            syncAetherTime(player);
        }

        public static void respawn(Player player) {
            syncAetherTime(player);
        }

        private static void syncAetherTime(Player player) {
            if (player instanceof ServerPlayer serverPlayer) {
                if (player.level().dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
                    player.level().getData(AetherDataAttachments.AETHER_TIME).updateEternalDay(serverPlayer);
                }
            }
        }
    }
}
