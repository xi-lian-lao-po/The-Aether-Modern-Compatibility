// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配：实体渲染状态扩展数据键）
package com.aetherteam.aether.client.renderer.entity.state;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.attachment.AetherPlayerAttachment;
import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import com.aetherteam.aether.compat.nitrogen.api.users.User;
import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.accessories.cape.CapeItem;
import com.aetherteam.aether.perk.PerkUtil;
import com.aetherteam.aether.perk.data.ClientDeveloperGlowPerkData;
import com.aetherteam.aether.perk.data.ClientHaloPerkData;
import com.aetherteam.aether.perk.types.DeveloperGlow;
import com.aetherteam.aether.perk.types.Halo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.apache.commons.lang3.tuple.Triple;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class AetherRenderStateData {
    private static final Identifier SWUFF_CAPE_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/models/accessory/capes/swuff_accessory.png");

    public static final ContextKey<PlayerAetherRenderData> PLAYER_DATA = new ContextKey<>(Identifier.fromNamespaceAndPath(Aether.MODID, "player_render_data"));
    public static final ContextKey<ArmorStandCapeData> ARMOR_STAND_CAPE = new ContextKey<>(Identifier.fromNamespaceAndPath(Aether.MODID, "armor_stand_cape"));

    private AetherRenderStateData() {
    }

    public record PlayerAetherRenderData(
            int goldenDartCount,
            int poisonDartCount,
            int enchantedDartCount,
            boolean hasDeveloperGlow,
            int developerGlowColor,
            boolean hasHalo,
            boolean hasHaloColor,
            int haloColor,
            boolean isCrouching,
            boolean hasFullValkyrieSet,
            float wingRotation,
            boolean wingOnGroundOrFluid,
            boolean wingVehicleGrounded
    ) {
    }

    public record ArmorStandCapeData(Identifier texture, boolean wearingChestArmor, boolean wearingElytra) {
    }

    public static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState renderState) {
                if (!(avatar instanceof Player player)) {
                    return;
                }
                int goldenDarts = 0;
                int poisonDarts = 0;
                int enchantedDarts = 0;
                float wingRotation = 0.0F;
                if (player.hasData(AetherDataAttachments.AETHER_PLAYER)) {
                    AetherPlayerAttachment data = player.getData(AetherDataAttachments.AETHER_PLAYER);
                    goldenDarts = data.getGoldenDartCount();
                    poisonDarts = data.getPoisonDartCount();
                    enchantedDarts = data.getEnchantedDartCount();
                    wingRotation = Mth.lerp(renderState.partialTick, data.getWingRotationO(), data.getWingRotation());
                }

                boolean hasDeveloperGlow = false;
                int developerGlowColor = -1;
                boolean hasHalo = false;
                boolean hasHaloColor = false;
                int haloColor = -1;

                if (avatar instanceof AbstractClientPlayer clientPlayer && !clientPlayer.isInvisible()) {
                    Minecraft minecraft = Minecraft.getInstance();
                    User user = UserData.Client.getClientUser();
                    UUID playerUUID = clientPlayer.getUUID();
                    boolean inCustomizations = minecraft.screen instanceof AetherCustomizationsScreen;

                    Map<UUID, DeveloperGlow> developerGlows = ClientDeveloperGlowPerkData.INSTANCE.getClientPerkData();
                    if ((minecraft.screen instanceof AetherCustomizationsScreen screen
                            && screen.developerGlowEnabled
                            && minecraft.player != null
                            && playerUUID.equals(minecraft.player.getUUID())
                            && user != null
                            && PerkUtil.hasDeveloperGlow().test(user))
                            || (!inCustomizations && developerGlows.containsKey(playerUUID))) {
                        hasDeveloperGlow = true;
                        Triple<Float, Float, Float> color = minecraft.screen instanceof AetherCustomizationsScreen screen
                                ? PerkUtil.getPerkColor(screen.developerGlowColor)
                                : PerkUtil.getPerkColor(developerGlows.get(playerUUID).hexColor());
                        if (color != null) {
                            developerGlowColor = ARGB.colorFromFloat(1.0F, color.getLeft(), color.getMiddle(), color.getRight());
                        }
                    }

                    Map<UUID, Halo> halos = ClientHaloPerkData.INSTANCE.getClientPerkData();
                    if ((minecraft.screen instanceof AetherCustomizationsScreen screen
                            && screen.haloEnabled
                            && minecraft.player != null
                            && playerUUID.equals(minecraft.player.getUUID())
                            && user != null
                            && PerkUtil.hasHalo().test(user))
                            || (!inCustomizations && halos.containsKey(playerUUID))) {
                        hasHalo = true;
                        Triple<Float, Float, Float> color = minecraft.screen instanceof AetherCustomizationsScreen screen
                                ? PerkUtil.getPerkColor(screen.haloColor)
                                : PerkUtil.getPerkColor(halos.get(playerUUID).hexColor());
                        if (color != null) {
                            hasHaloColor = true;
                            haloColor = ARGB.colorFromFloat(1.0F, color.getLeft(), color.getMiddle(), color.getRight());
                        }
                    }
                }

                boolean onGroundOrFluid = player.onGround() || player.isInFluidType();
                boolean vehicleGrounded = player.getVehicle() != null && !player.getVehicle().onGround();
                boolean hasValkyrieSet = EquipmentUtil.hasFullValkyrieSet(player);

                renderState.setRenderData(PLAYER_DATA, new PlayerAetherRenderData(
                        goldenDarts,
                        poisonDarts,
                        enchantedDarts,
                        hasDeveloperGlow,
                        developerGlowColor,
                        hasHalo,
                        hasHaloColor,
                        haloColor,
                        player.isCrouching(),
                        hasValkyrieSet,
                        wingRotation,
                        onGroundOrFluid,
                        vehicleGrounded
                ));
            }
        });

        event.registerEntityModifier(ArmorStandRenderer.class, (ArmorStand armorStand, ArmorStandRenderState renderState) -> {
            if (armorStand.isInvisible()) {
                return;
            }
            ItemStack chest = armorStand.getItemBySlot(EquipmentSlot.CHEST);
            boolean wearingElytra = chest.is(Items.ELYTRA);
            Optional<SlotResult> result = CuriosApi.getCuriosInventory(armorStand)
                    .flatMap(inv -> inv.findFirstCurio(stack -> stack.getItem() instanceof CapeItem, true, CapeItem.getStaticIdentifier()));
            if (result.isPresent()) {
                ItemStack capeStack = result.get().stack();
                if (capeStack.getItem() instanceof CapeItem capeItem) {
                    Identifier texture = capeItem.getCapeTexture();
                    if (capeStack.getHoverName().getString().equalsIgnoreCase("swuff_'s cape")) {
                        texture = SWUFF_CAPE_LOCATION;
                    }
                    if (texture != null) {
                        renderState.setRenderData(ARMOR_STAND_CAPE, new ArmorStandCapeData(texture, !chest.isEmpty(), wearingElytra));
                    }
                }
            }
        });
    }
}
