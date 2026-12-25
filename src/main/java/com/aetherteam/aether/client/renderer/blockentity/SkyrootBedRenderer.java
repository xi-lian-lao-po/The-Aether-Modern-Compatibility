// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/blockentity/SkyrootBedRenderer.java）
package com.aetherteam.aether.client.renderer.blockentity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.block.utility.SkyrootBedBlock;
import com.aetherteam.aether.blockentity.AetherBlockEntityTypes;
import com.aetherteam.aether.blockentity.SkyrootBedBlockEntity;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BrightnessCombiner;
import net.minecraft.client.renderer.blockentity.state.BedRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SkyrootBedRenderer implements BlockEntityRenderer<SkyrootBedBlockEntity, BedRenderState> {
    private static final Identifier BED_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/tiles/bed/skyroot_bed.png");
    private final Model.Simple headModel;
    private final Model.Simple footModel;

    public SkyrootBedRenderer(BlockEntityRendererProvider.Context context) {
        this.headModel = new Model.Simple(context.bakeLayer(AetherModelLayers.SKYROOT_BED_HEAD), RenderTypes::entitySolid);
        this.footModel = new Model.Simple(context.bakeLayer(AetherModelLayers.SKYROOT_BED_FOOT), RenderTypes::entitySolid);
    }

    @Override
    public BedRenderState createRenderState() {
        return new BedRenderState();
    }

    @Override
    public void extractRenderState(
            SkyrootBedBlockEntity bed,
            BedRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(bed, state, partialTicks, cameraPosition, breakProgress);
        Level level = bed.getLevel();
        if (level != null) {
            BlockState blockState = bed.getBlockState();
            state.part = blockState.getValue(SkyrootBedBlock.PART);
            state.facing = blockState.getValue(SkyrootBedBlock.FACING);
            DoubleBlockCombiner.NeighborCombineResult<? extends SkyrootBedBlockEntity> combineResult = DoubleBlockCombiner.combineWithNeigbour(
                    AetherBlockEntityTypes.SKYROOT_BED.get(),
                    SkyrootBedBlock::getBlockType,
                    SkyrootBedBlock::getConnectedDirection,
                    ChestBlock.FACING,
                    blockState,
                    level,
                    bed.getBlockPos(),
                    (levelAccessor, pos) -> false
            );
            state.lightCoords = combineResult.apply(new BrightnessCombiner<>()).get(state.lightCoords);
        } else {
            state.part = BedPart.HEAD;
            state.facing = Direction.SOUTH;
        }
    }

    @Override
    public void submit(BedRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        Model.Simple model = state.part == BedPart.HEAD ? this.headModel : this.footModel;
        this.submitPiece(poseStack, submitNodeCollector, model, state.facing, state.lightCoords, OverlayTexture.NO_OVERLAY, state.breakProgress, false);
    }

    private void submitPiece(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            Model.Simple model,
            Direction direction,
            int packedLight,
            int packedOverlay,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress,
            boolean foot
    ) {
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.5625F, foot ? -1.0F : 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F + direction.toYRot()));
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        submitNodeCollector.submitModel(model, Unit.INSTANCE, poseStack, RenderTypes.entitySolid(BED_LOCATION), packedLight, packedOverlay, -1, null, 0, breakProgress);
        poseStack.popPose();
    }
}
