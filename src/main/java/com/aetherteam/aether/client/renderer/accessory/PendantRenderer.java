// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/accessory/PendantRenderer.java）
package com.aetherteam.aether.client.renderer.accessory;

import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.accessory.model.PendantModel;
import com.aetherteam.aether.item.accessories.pendant.PendantItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class PendantRenderer implements ICurioRenderer {
    private final PendantModel pendant;

    public PendantRenderer() {
        this.pendant = new PendantModel(Minecraft.getInstance().getEntityModels().bakeLayer(AetherModelLayers.PENDANT));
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
        if (!(stack.getItem() instanceof PendantItem pendantItem)) {
            return;
        }
        if (renderState instanceof HumanoidRenderState humanoidState) {
            this.pendant.setupAnim(humanoidState);
        }
        if (renderLayerParent.getModel() instanceof HumanoidModel<?> parentHumanoid) {
            this.pendant.body.loadPose(parentHumanoid.body.storePose());
        }
        submitNodeCollector.submitModelPart(
                this.pendant.body,
                poseStack,
                RenderTypes.armorCutoutNoCull(pendantItem.getPendantTexture()),
                packedLight,
                OverlayTexture.NO_OVERLAY,
                null,
                false,
                stack.hasFoil(),
                -1,
                null,
                renderState.outlineColor
        );
    }
}
