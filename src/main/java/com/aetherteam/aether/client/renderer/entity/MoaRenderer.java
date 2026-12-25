// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/MoaRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.api.registers.MoaType;
import com.aetherteam.aether.client.gui.screen.perks.MoaSkinsScreen;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.MoaEmissiveLayer;
import com.aetherteam.aether.client.renderer.entity.layers.MoaHatEmissiveLayer;
import com.aetherteam.aether.client.renderer.entity.layers.MoaHatLayer;
import com.aetherteam.aether.client.renderer.entity.layers.MoaSaddleEmissiveLayer;
import com.aetherteam.aether.client.renderer.entity.layers.MoaSaddleLayer;
import com.aetherteam.aether.client.renderer.entity.model.BipedBirdModel;
import com.aetherteam.aether.client.renderer.entity.model.MoaModel;
import com.aetherteam.aether.client.renderer.entity.state.MoaRenderState;
import com.aetherteam.aether.data.resources.registries.AetherMoaTypes;
import com.aetherteam.aether.entity.passive.Moa;
import com.aetherteam.aether.perk.data.ClientMoaSkinPerkData;
import com.aetherteam.aether.perk.types.MoaData;
import com.aetherteam.aether.perk.types.MoaSkins;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;

public class MoaRenderer extends MobRenderer<Moa, MoaRenderState, MoaModel> {
    private static final Identifier DEFAULT_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/moa/white_moa.png");
    private static final Identifier MOS_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/moa/mos.png");
    private static final Identifier RAPTOR_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/moa/raptor.png");

    public MoaRenderer(EntityRendererProvider.Context context) {
        super(context, new MoaModel(context.bakeLayer(AetherModelLayers.MOA)), 0.7F);
        this.addLayer(new MoaEmissiveLayer(this));
        this.addLayer(new MoaHatLayer(this, new MoaModel(context.bakeLayer(AetherModelLayers.MOA_HAT))));
        this.addLayer(new MoaHatEmissiveLayer(this, new MoaModel(context.bakeLayer(AetherModelLayers.MOA_HAT))));
        this.addLayer(new MoaSaddleLayer(this, new MoaModel(context.bakeLayer(AetherModelLayers.MOA_SADDLE))));
        this.addLayer(new MoaSaddleEmissiveLayer(this, new MoaModel(context.bakeLayer(AetherModelLayers.MOA_SADDLE))));
    }

    @Override
    public MoaRenderState createRenderState() {
        return new MoaRenderState();
    }

    @Override
    public void extractRenderState(Moa entity, MoaRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isEntityOnGround = entity.isEntityOnGround();
        state.ageInTicks = BipedBirdModel.setupWingsAnimation(entity, partialTicks);
        state.isSitting = entity.isSitting();
        state.isSaddled = entity.isSaddled();
        state.renderLegs = !entity.isSitting() || (!entity.isEntityOnGround() && entity.isSitting());
        MoaSkins.MoaSkin skin = getMoaSkin(entity);
        state.emissiveTexture = skin != null ? skin.getEmissiveLocation() : null;
        state.hatTexture = skin != null ? skin.getHatLocation() : null;
        state.hatEmissiveTexture = skin != null ? skin.getHatEmissiveLocation() : null;
        state.saddleTexture = skin != null && skin.getSaddleLocation() != null
                ? skin.getSaddleLocation()
                : (entity.getMoaType() != null ? entity.getMoaType().saddleTexture() : null);
        state.saddleEmissiveTexture = skin != null ? skin.getSaddleEmissiveLocation() : null;
        state.texture = resolveTexture(entity, skin);
    }

    @Override
    protected void scale(MoaRenderState state, PoseStack poseStack) {
        float moaScale = state.isBaby ? 1.0F : 1.8F;
        poseStack.scale(moaScale, moaScale, moaScale);
        if (state.isSitting) {
            poseStack.translate(0.0F, 0.5F, 0.0F);
        }
    }

    @Override
    public Identifier getTextureLocation(MoaRenderState state) {
        return state.texture != null ? state.texture : DEFAULT_TEXTURE;
    }

    public static Identifier getTexture(Moa moa) {
        return resolveTexture(moa, getMoaSkin(moa));
    }

    private static Identifier resolveTexture(Moa moa, @Nullable MoaSkins.MoaSkin skin) {
        if (skin != null && skin.getSkinLocation() != null) {
            return skin.getSkinLocation();
        }
        if (moa.hasCustomName() && moa.getName().getString().equals("Mos")) {
            return MOS_TEXTURE;
        }
        if ((moa.hasCustomName() && moa.getName().getString().equals("Raptor__") && moa.getMoaTypeKey() == AetherMoaTypes.BLUE)
                || (moa.getRider() != null && moa.getRider().equals(UUID.fromString("c3e6871e-8e60-490a-8a8d-2bbe35ad1604")))) {
            return RAPTOR_TEXTURE;
        }
        MoaType moaType = moa.getMoaType();
        return moaType == null ? DEFAULT_TEXTURE : moaType.moaTexture();
    }

    @Nullable
    private static MoaSkins.MoaSkin getMoaSkin(Moa moa) {
        UUID lastRiderUUID = moa.getLastRider();
        UUID moaUUID = moa.getMoaUUID();
        Map<UUID, MoaData> userSkinsData = ClientMoaSkinPerkData.INSTANCE.getClientPerkData();
        if (Minecraft.getInstance().screen instanceof MoaSkinsScreen moaSkinsScreen
                && moaSkinsScreen.getSelectedSkin() != null
                && moaSkinsScreen.getPreviewMoa() != null
                && moaSkinsScreen.getPreviewMoa().getMoaUUID() != null
                && moaSkinsScreen.getPreviewMoa().getMoaUUID().equals(moaUUID)) {
            return moaSkinsScreen.getSelectedSkin();
        } else if (userSkinsData.containsKey(lastRiderUUID)
                && userSkinsData.get(lastRiderUUID).moaSkin() != null
                && userSkinsData.get(lastRiderUUID).moaUUID() != null
                && userSkinsData.get(lastRiderUUID).moaUUID().equals(moaUUID)) {
            return userSkinsData.get(lastRiderUUID).moaSkin();
        }
        return null;
    }
}
