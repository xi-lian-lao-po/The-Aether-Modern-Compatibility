// 天境 I 客户端网络包统一处理器（将所有 S2C 网络包对客户端类的引用收敛至 client 包下）
package com.aetherteam.aether.client;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.block.portal.PortalClientUtil;
import com.aetherteam.aether.client.event.hooks.GuiHooks;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import com.aetherteam.aether.entity.miscellaneous.CloudMinion;
import com.aetherteam.aether.entity.monster.dungeon.boss.ValkyrieQueen;
import com.aetherteam.aether.entity.passive.Aerbunny;
import com.aetherteam.aether.event.hooks.AbilityHooks;
import com.aetherteam.aether.event.hooks.DimensionHooks;
import com.aetherteam.aether.network.packet.clientbound.*;
import com.aetherteam.aether.perk.data.ClientDeveloperGlowPerkData;
import com.aetherteam.aether.perk.data.ClientHaloPerkData;
import com.aetherteam.aether.perk.data.ClientMoaSkinPerkData;
import com.aetherteam.aether.perk.types.DeveloperGlow;
import com.aetherteam.aether.perk.types.Halo;
import com.aetherteam.aether.perk.types.MoaData;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class AetherClientPacketHandlers {
    private AetherClientPacketHandlers() {}

    public static void handleAetherTravel(AetherTravelPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            DimensionHooks.displayAetherTravel = payload.displayAetherTravel();
        }
    }

    public static void handleBossInfoDisplay(BossInfoPacket.Display payload, IPayloadContext context) {
        GuiHooks.BOSS_EVENTS.put(payload.getBossEvent(), payload.getEntityID());
    }

    public static void handleBossInfoRemove(BossInfoPacket.Remove payload, IPayloadContext context) {
        GuiHooks.BOSS_EVENTS.remove(payload.getBossEvent());
    }

    public static void handleDeveloperGlowApply(ClientDeveloperGlowPacket.Apply payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.playerUUID() != null && payload.developerGlow() != null) {
            ClientDeveloperGlowPerkData.INSTANCE.applyPerk(payload.playerUUID(), payload.developerGlow());
        }
    }

    public static void handleDeveloperGlowRemove(ClientDeveloperGlowPacket.Remove payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.playerUUID() != null) {
            ClientDeveloperGlowPerkData.INSTANCE.removePerk(payload.playerUUID());
        }
    }

    public static void handleDeveloperGlowSync(ClientDeveloperGlowPacket.Sync payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.developerGlows() != null && !payload.developerGlows().isEmpty()) {
            for (Map.Entry<UUID, DeveloperGlow> entry : payload.developerGlows().entrySet()) {
                ClientDeveloperGlowPerkData.INSTANCE.applyPerk(entry.getKey(), entry.getValue());
            }
        }
    }

    public static void handleClientGrabItem(ClientGrabItemPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            Minecraft.getInstance().player.containerMenu.setCarried(payload.stack());
        }
    }

    public static void handleHaloApply(ClientHaloPacket.Apply payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.playerUUID() != null && payload.halo() != null) {
            ClientHaloPerkData.INSTANCE.applyPerk(payload.playerUUID(), payload.halo());
        }
    }

    public static void handleHaloRemove(ClientHaloPacket.Remove payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.playerUUID() != null) {
            ClientHaloPerkData.INSTANCE.removePerk(payload.playerUUID());
        }
    }

    public static void handleHaloSync(ClientHaloPacket.Sync payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.halos() != null && !payload.halos().isEmpty()) {
            for (Map.Entry<UUID, Halo> entry : payload.halos().entrySet()) {
                ClientHaloPerkData.INSTANCE.applyPerk(entry.getKey(), entry.getValue());
            }
        }
    }

    public static void handleMoaSkinApply(ClientMoaSkinPacket.Apply payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.playerUUID() != null && payload.moaSkinData() != null) {
            ClientMoaSkinPerkData.INSTANCE.applyPerk(payload.playerUUID(), payload.moaSkinData());
        }
    }

    public static void handleMoaSkinRemove(ClientMoaSkinPacket.Remove payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.playerUUID() != null) {
            ClientMoaSkinPerkData.INSTANCE.removePerk(payload.playerUUID());
        }
    }

    public static void handleMoaSkinSync(ClientMoaSkinPacket.Sync payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && payload.moaSkinsData() != null && !payload.moaSkinsData().isEmpty()) {
            for (Map.Entry<UUID, MoaData> entry : payload.moaSkinsData().entrySet()) {
                ClientMoaSkinPerkData.INSTANCE.applyPerk(entry.getKey(), entry.getValue());
            }
        }
    }

    public static void handleCloudMinion(CloudMinionPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            Level level = Minecraft.getInstance().player.level();
            if (level.getEntity(payload.entityID()) instanceof Player player
                    && level.getEntity(payload.rightCloudMinionID()) instanceof CloudMinion cloudMinionRight
                    && level.getEntity(payload.leftCloudMinionID()) instanceof CloudMinion cloudMinionLeft) {
                var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
                if (data.getCloudMinions().isEmpty()) {
                    data.setCloudMinions(player, cloudMinionRight, cloudMinionLeft);
                }
            }
        }
    }

    public static void handleHealthReset(HealthResetPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && Minecraft.getInstance().player.level().getEntity(payload.entityID()) instanceof Player player) {
            var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
            data.setSynched(player.getId(), INBTSynchable.Direction.SERVER, "setLifeShardCount", payload.value());
            AttributeInstance attribute = player.getAttribute(Attributes.MAX_HEALTH);
            if (attribute != null) {
                attribute.removeModifier(data.getLifeShardHealthAttributeModifier().id());
            }
            player.setHealth(player.getMaxHealth());
        }
    }

    public static void handleLeavingAether(LeavingAetherPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            DimensionHooks.playerLeavingAether = payload.playerLeavingAether();
        }
    }

    public static void handleMoaInteract(MoaInteractPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().player.level().getEntity(payload.playerID());
            if (entity instanceof Player player) {
                player.swing(payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            }
        }
    }

    public static void handleOpenSunAltar(OpenSunAltarPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            AetherClient.setToSunAltarScreen(payload.name(), payload.timeScale());
        }
    }

    public static void handlePortalInteract(PortalInteractPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().player.level().getEntity(payload.playerID());
            if (entity instanceof Player player) {
                player.swing(payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                player.playSound(SoundEvents.BUCKET_EMPTY, 1.0F, 1.0F);
            }
        }
    }

    public static void handlePortalTravelSound(PortalTravelSoundPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            PortalClientUtil.playTravelSound();
        }
    }

    public static void handleQueenDialogue(QueenDialoguePacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            if (Minecraft.getInstance().level.getEntity(payload.queenID()) instanceof ValkyrieQueen valkyrieQueen) {
                valkyrieQueen.openDialogueScreen();
            }
        }
    }

    public static void handleRemountAerbunny(RemountAerbunnyPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            Level world = Minecraft.getInstance().player.level();
            if (world.getEntity(payload.vehicleID()) instanceof Player player && world.getEntity(payload.aerbunnyID()) instanceof Aerbunny aerbunny) {
                aerbunny.startRiding(player);
                player.getData(AetherDataAttachments.AETHER_PLAYER).setMountedAerbunny(aerbunny);
            }
        }
    }

    public static void handleSetInvisibility(SetInvisibilityPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            if (Minecraft.getInstance().level.getEntity(payload.playerID()) instanceof Player player) {
                player.setInvisible(payload.invisible());
            }
        }
    }

    public static void handleToolDebuff(ToolDebuffPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null) {
            AbilityHooks.ToolHooks.debuffTools = payload.debuffTools();
        }
    }

    public static void handleZephyrSnowballHit(ZephyrSnowballHitPacket payload, IPayloadContext context) {
        if (Minecraft.getInstance().player != null && Minecraft.getInstance().level != null && Minecraft.getInstance().player.level().getEntity(payload.entityID()) instanceof LocalPlayer localPlayer) {
            if (!localPlayer.isBlocking()) {
                localPlayer.setDeltaMovement(localPlayer.getDeltaMovement().x(), localPlayer.getDeltaMovement().y() + 0.5, localPlayer.getDeltaMovement().z());
            }
            localPlayer.setDeltaMovement(localPlayer.getDeltaMovement().x() + (payload.xSpeed() * 1.5F), localPlayer.getDeltaMovement().y(), localPlayer.getDeltaMovement().z() + (payload.zSpeed() * 1.5F));
        }
    }
}
