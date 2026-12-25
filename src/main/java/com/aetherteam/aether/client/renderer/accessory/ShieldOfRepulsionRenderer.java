// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/accessory/ShieldOfRepulsionRenderer.java）
package com.aetherteam.aether.client.renderer.accessory;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.compat.nitrogen.ConstantsUtil;
import com.aetherteam.aether.item.accessories.miscellaneous.ShieldOfRepulsionItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class ShieldOfRepulsionRenderer implements ICurioRenderer {
    private final HumanoidModel<HumanoidRenderState> shieldModel;
    private final HumanoidModel<HumanoidRenderState> shieldModelSlim;
    public final HumanoidModel<HumanoidRenderState> shieldModelArm;

    public ShieldOfRepulsionRenderer() {
        var models = Minecraft.getInstance().getEntityModels();
        this.shieldModel = new HumanoidModel<>(models.bakeLayer(AetherModelLayers.SHIELD_OF_REPULSION), RenderTypes::entityTranslucent);
        this.shieldModelSlim = new HumanoidModel<>(models.bakeLayer(AetherModelLayers.SHIELD_OF_REPULSION_SLIM), RenderTypes::entityTranslucent);
        this.shieldModelArm = new HumanoidModel<>(models.bakeLayer(AetherModelLayers.SHIELD_OF_REPULSION_ARM), RenderTypes::entityTranslucent);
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
        if (!(stack.getItem() instanceof ShieldOfRepulsionItem shield)) {
            return;
        }
        LivingEntity livingEntity = slotContext.entity();
        boolean slim = renderState instanceof AvatarRenderState avatarState
                && avatarState.skin.model() == PlayerModelType.SLIM;
        HumanoidModel<HumanoidRenderState> model = slim ? this.shieldModelSlim : this.shieldModel;
        Identifier texture = resolveShieldTexture(shield, livingEntity, slim);

        if (renderState instanceof HumanoidRenderState humanoidState) {
            model.setupAnim(humanoidState);
        }
        if (renderLayerParent.getModel() instanceof HumanoidModel<?> parentHumanoid) {
            copyHumanoidPose(parentHumanoid, model);
        }

        RenderType renderType = shieldOfRepulsionRenderType(texture);
        submitNodeCollector.order(2).submitModel(
                model,
                renderState instanceof HumanoidRenderState hs ? hs : new HumanoidRenderState(),
                poseStack,
                renderType,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                -1,
                null,
                renderState.outlineColor,
                null
        );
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
        if (!(stack.getItem() instanceof ShieldOfRepulsionItem shield)) {
            return;
        }
        if (player.hasData(AetherDataAttachments.AETHER_PLAYER) && player.getData(AetherDataAttachments.AETHER_PLAYER).isWearingInvisibilityCloak()) {
            return;
        }
        boolean isSlim = avatarRenderState.skin.model() == PlayerModelType.SLIM;
        Identifier texture = resolveShieldTexture(shield, player, false);

        this.shieldModelArm.resetPose();
        ModelPart shieldArm = arm == HumanoidArm.RIGHT ? this.shieldModelArm.rightArm : this.shieldModelArm.leftArm;
        shieldArm.visible = true;
        shieldArm.xRot = 0.0F;

        float sideSign = arm != HumanoidArm.LEFT ? 1.0F : -1.0F;
        float offset = isSlim ? 0.0425F : 0.0F;

        poseStack.pushPose();
        poseStack.translate((sideSign * offset) - 0.0025, 0.0025, -0.0025);
        submitNodeCollector.submitModelPart(
                shieldArm,
                poseStack,
                RenderTypes.entityTranslucent(texture),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                null,
                false,
                stack.hasFoil(),
                -1,
                null,
                0
        );
        poseStack.popPose();
    }

    private static Identifier resolveShieldTexture(ShieldOfRepulsionItem shield, LivingEntity entity, boolean slim) {
        Vec3 motion = entity.getDeltaMovement();
        boolean stationary;
        if (entity instanceof Player player && player.hasData(AetherDataAttachments.AETHER_PLAYER)) {
            var data = player.getData(AetherDataAttachments.AETHER_PLAYER);
            stationary = !data.isMoving()
                    || (motion.x() == 0.0 && (motion.y() == ConstantsUtil.DEFAULT_DELTA_MOVEMENT_Y || motion.y() == 0.0) && motion.z() == 0.0);
        } else {
            stationary = motion.x() == 0.0 && (motion.y() == ConstantsUtil.DEFAULT_DELTA_MOVEMENT_Y || motion.y() == 0.0) && motion.z() == 0.0;
        }
        if (stationary) {
            return slim ? shield.getShieldOfRepulsionSlimTexture() : shield.getShieldOfRepulsionTexture();
        }
        return slim ? shield.getShieldOfRepulsionSlimInactiveTexture() : shield.getShieldOfRepulsionInactiveTexture();
    }

    private static void copyHumanoidPose(HumanoidModel<?> src, HumanoidModel<?> dst) {
        dst.head.loadPose(src.head.storePose());
        dst.hat.loadPose(src.hat.storePose());
        dst.body.loadPose(src.body.storePose());
        dst.rightArm.loadPose(src.rightArm.storePose());
        dst.leftArm.loadPose(src.leftArm.storePose());
        dst.rightLeg.loadPose(src.rightLeg.storePose());
        dst.leftLeg.loadPose(src.leftLeg.storePose());
    }

    public static RenderType shieldOfRepulsionRenderType(Identifier location) {
        return RenderTypes.entityTranslucent(location);
    }
}
