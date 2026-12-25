// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/ParachuteRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.client.renderer.entity.state.ParachuteRenderState;
import com.aetherteam.aether.entity.miscellaneous.Parachute;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public class ParachuteRenderer extends EntityRenderer<Parachute, ParachuteRenderState> {
    private final Supplier<? extends Block> parachuteBlock;

    public ParachuteRenderer(EntityRendererProvider.Context context, Supplier<? extends Block> parachuteBlock) {
        super(context);
        this.parachuteBlock = parachuteBlock;
        this.shadowRadius = 0.0F;
    }

    @Override
    public ParachuteRenderState createRenderState() {
        return new ParachuteRenderState();
    }

    @Override
    public void extractRenderState(Parachute entity, ParachuteRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        Entity passenger = entity.getControllingPassenger();
        if (passenger != null) {
            state.hasPassenger = true;
            if (passenger instanceof Player player) {
                state.passengerYRot = -Mth.lerp(partialTicks, player.yHeadRotO, player.getYHeadRot());
            } else {
                state.passengerYRot = -Mth.lerp(partialTicks, passenger.yRotO, passenger.getYRot());
            }
        } else {
            state.hasPassenger = false;
            state.passengerYRot = 0.0F;
        }
        BlockPos pos = entity.blockPosition();
        state.movingBlockRenderState.randomSeedPos = pos;
        state.movingBlockRenderState.blockPos = pos;
        state.movingBlockRenderState.blockState = this.parachuteBlock.get().defaultBlockState();
        if (entity.level() instanceof ClientLevel clientLevel) {
            state.movingBlockRenderState.biome = clientLevel.getBiome(pos);
            state.movingBlockRenderState.cardinalLighting = clientLevel.cardinalLighting();
            state.movingBlockRenderState.lightEngine = clientLevel.getLightEngine();
        }
    }

    @Override
    public void submit(ParachuteRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        if (state.hasPassenger) {
            poseStack.mulPose(Axis.YP.rotationDegrees(state.passengerYRot));
        }
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        submitNodeCollector.submitMovingBlock(poseStack, state.movingBlockRenderState);
        poseStack.popPose();
        super.submit(state, poseStack, submitNodeCollector, camera);
    }
}
