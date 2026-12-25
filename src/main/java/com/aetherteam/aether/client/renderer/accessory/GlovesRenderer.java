// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/accessory/GlovesRenderer.java）
package com.aetherteam.aether.client.renderer.accessory;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.accessory.model.GlovesModel;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import com.aetherteam.aether.item.AetherItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class GlovesRenderer implements ICurioRenderer {
    private static final int DEFAULT_LEATHER_COLOR = -6265536;

    private final GlovesModel glovesModel;
    private final GlovesModel glovesTrimModel;
    private final GlovesModel glovesModelSlim;
    private final GlovesModel glovesTrimModelSlim;
    private final GlovesModel glovesFirstPerson;
    private final GlovesModel glovesTrimFirstPerson;
    private final TextureAtlas armorTrimAtlas;

    public GlovesRenderer() {
        var models = Minecraft.getInstance().getEntityModels();
        this.glovesModel = new GlovesModel(models.bakeLayer(AetherModelLayers.GLOVES));
        this.glovesTrimModel = new GlovesModel(models.bakeLayer(AetherModelLayers.GLOVES_TRIM));
        this.glovesModelSlim = new GlovesModel(models.bakeLayer(AetherModelLayers.GLOVES_SLIM));
        this.glovesTrimModelSlim = new GlovesModel(models.bakeLayer(AetherModelLayers.GLOVES_TRIM_SLIM));
        this.glovesFirstPerson = new GlovesModel(models.bakeLayer(AetherModelLayers.GLOVES_FIRST_PERSON));
        this.glovesTrimFirstPerson = new GlovesModel(models.bakeLayer(AetherModelLayers.GLOVES_TRIM_FIRST_PERSON));
        this.armorTrimAtlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.ARMOR_TRIMS);
    }

    @Override
    public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack,
            SlotContext slotContext,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int packedLight,
            S renderState,
            RenderLayerParent<S, M> renderLayerParent,
            EntityRendererProvider.Context context,
            float yRot,
            float xRot
    ) {
        if (!(stack.getItem() instanceof GlovesItem glovesItem)) {
            return;
        }
        boolean slim = renderState instanceof AvatarRenderState avatarState
                && avatarState.skin.model() == PlayerModelType.SLIM;
        GlovesModel model = slim ? this.glovesModelSlim : this.glovesModel;
        GlovesModel trimModel = slim ? this.glovesTrimModelSlim : this.glovesTrimModel;

        if (renderState instanceof HumanoidRenderState humanoidState) {
            model.setupAnim(humanoidState);
            trimModel.setupAnim(humanoidState);
        }
        if (renderLayerParent.getModel() instanceof HumanoidModel<?> parentHumanoid) {
            model.rightArm.loadPose(parentHumanoid.rightArm.storePose());
            model.leftArm.loadPose(parentHumanoid.leftArm.storePose());
            trimModel.rightArm.loadPose(parentHumanoid.rightArm.storePose());
            trimModel.leftArm.loadPose(parentHumanoid.leftArm.storePose());
        }

        Identifier texture = glovesItem.getGlovesTexture();
        int color = getGloveColor(stack);
        boolean hasFoil = stack.hasFoil();
        int outline = renderState.outlineColor;

        submitNodeCollector.submitModelPart(model.rightArm, poseStack, RenderTypes.armorCutoutNoCull(texture), packedLight, OverlayTexture.NO_OVERLAY, null, false, hasFoil, color, null, outline);
        submitNodeCollector.submitModelPart(model.leftArm, poseStack, RenderTypes.armorCutoutNoCull(texture), packedLight, OverlayTexture.NO_OVERLAY, null, false, hasFoil, color, null, outline);

        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim != null) {
            TextureAtlasSprite sprite = this.armorTrimAtlas.getSprite(trim.layerAssetId(EquipmentClientInfo.LayerType.HUMANOID.trimAssetPrefix(), glovesItem.getMaterial().assetId()));
            var trimRenderType = Sheets.armorTrimsSheet(trim.pattern().value().decal());
            submitNodeCollector.submitModelPart(trimModel.rightArm, poseStack, trimRenderType, packedLight, OverlayTexture.NO_OVERLAY, sprite, false, hasFoil, -1, null, outline);
            submitNodeCollector.submitModelPart(trimModel.leftArm, poseStack, trimRenderType, packedLight, OverlayTexture.NO_OVERLAY, sprite, false, hasFoil, -1, null, outline);
        }
    }

    @Override
    public void renderFirstPersonHand(
            ItemStack stack,
            SlotContext slotContext,
            HumanoidArm arm,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            AvatarRenderState avatarRenderState,
            AbstractClientPlayer player,
            int packedLight
    ) {
        if (!(stack.getItem() instanceof GlovesItem glovesItem)) {
            return;
        }
        if (player.hasData(AetherDataAttachments.AETHER_PLAYER) && player.getData(AetherDataAttachments.AETHER_PLAYER).isWearingInvisibilityCloak()) {
            return;
        }
        GlovesModel model = this.glovesFirstPerson;
        GlovesModel trimModel = this.glovesTrimFirstPerson;
        model.resetPose();
        trimModel.resetPose();

        ModelPart gloveArm = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        ModelPart gloveTrimArm = arm == HumanoidArm.RIGHT ? trimModel.rightArm : trimModel.leftArm;
        boolean isSlim = avatarRenderState.skin.model() == PlayerModelType.SLIM;
        float sideSign = arm != HumanoidArm.LEFT ? 1.0F : -1.0F;
        float offset = isSlim ? 0.0425F : 0.0F;

        poseStack.pushPose();
        poseStack.translate((sideSign * offset) - 0.0025, 0.0025, -0.0025);

        gloveArm.xRot = 0.0F;
        gloveArm.visible = true;
        int color = getGloveColor(stack);
        boolean hasFoil = stack.hasFoil();
        Identifier texture = glovesItem.getGlovesTexture();

        submitNodeCollector.submitModelPart(gloveArm, poseStack, RenderTypes.armorCutoutNoCull(texture), packedLight, OverlayTexture.NO_OVERLAY, null, false, hasFoil, color, null, 0);

        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim != null) {
            gloveTrimArm.loadPose(gloveArm.storePose());
            gloveTrimArm.visible = true;
            TextureAtlasSprite sprite = this.armorTrimAtlas.getSprite(trim.layerAssetId(EquipmentClientInfo.LayerType.HUMANOID.trimAssetPrefix(), glovesItem.getMaterial().assetId()));
            var trimRenderType = Sheets.armorTrimsSheet(trim.pattern().value().decal());
            submitNodeCollector.submitModelPart(gloveTrimArm, poseStack, trimRenderType, packedLight, OverlayTexture.NO_OVERLAY, sprite, false, hasFoil, -1, null, 0);
        }
        poseStack.popPose();
    }

    private static int getGloveColor(ItemStack stack) {
        if (stack.has(DataComponents.DYED_COLOR)) {
            return ARGB.opaque(DyedItemColor.getOrDefault(stack, DEFAULT_LEATHER_COLOR));
        }
        if (stack.is(AetherItems.LEATHER_GLOVES.get())) {
            return ARGB.opaque(DEFAULT_LEATHER_COLOR);
        }
        return -1;
    }
}
