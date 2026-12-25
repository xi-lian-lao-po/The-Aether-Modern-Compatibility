// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/player/layer/DartLayer.java）
package com.aetherteam.aether.client.renderer.player.layer;

import com.aetherteam.aether.client.renderer.entity.state.AetherRenderStateData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.function.ToIntFunction;

public class DartLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final ArrowModel dartModel;
    private final ArrowRenderState dartState = new ArrowRenderState();
    private final Identifier texture;
    private final ToIntFunction<AetherRenderStateData.PlayerAetherRenderData> dartCount;
    private final float offset;

    public DartLayer(
            RenderLayerParent<AvatarRenderState, PlayerModel> renderer,
            EntityModelSet modelSet,
            Identifier texture,
            ToIntFunction<AetherRenderStateData.PlayerAetherRenderData> dartCount,
            float offset
    ) {
        super(renderer);
        this.dartModel = new ArrowModel(modelSet.bakeLayer(ModelLayers.ARROW));
        this.texture = texture;
        this.dartCount = dartCount;
        this.offset = offset;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        AetherRenderStateData.PlayerAetherRenderData data = state.getRenderData(AetherRenderStateData.PLAYER_DATA);
        if (data == null) {
            return;
        }
        int count = this.dartCount.applyAsInt(data);
        if (count <= 0) {
            return;
        }
        RandomSource randomSource = RandomSource.create((long) (state.id * (0.25 * this.offset)));
        for (int i = 0; i < count; i++) {
            poseStack.pushPose();
            ModelPart modelPart = this.getParentModel().getRandomBodyPart(randomSource);
            ModelPart.Cube cube = modelPart.getRandomCube(randomSource);
            modelPart.translateAndRotate(poseStack);
            float f = randomSource.nextFloat();
            float f1 = randomSource.nextFloat();
            float f2 = randomSource.nextFloat();
            float tx = Mth.lerp(f, cube.minX, cube.maxX) / 16.0F;
            float ty = Mth.lerp(f1, cube.minY, cube.maxY) / 16.0F;
            float tz = Mth.lerp(f2, cube.minZ, cube.maxZ) / 16.0F;
            poseStack.translate(tx, ty, tz);
            float dx = -1.0F * (f * 2.0F - 1.0F);
            float dy = -1.0F * (f1 * 2.0F - 1.0F);
            float dz = -1.0F * (f2 * 2.0F - 1.0F);
            float horizontal = Mth.sqrt(dx * dx + dz * dz);
            float yaw = (float) (Math.atan2(dx, dz) * Mth.RAD_TO_DEG);
            float pitch = (float) (Math.atan2(dy, horizontal) * Mth.RAD_TO_DEG);
            poseStack.mulPose(Axis.YP.rotationDegrees(yaw - 90.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(pitch));
            submitNodeCollector.submitModel(this.dartModel, this.dartState, poseStack, this.texture, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
            poseStack.popPose();
        }
    }
}
