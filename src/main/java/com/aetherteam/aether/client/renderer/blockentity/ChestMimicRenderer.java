// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/blockentity/ChestMimicRenderer.java）
package com.aetherteam.aether.client.renderer.blockentity;

import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.block.dungeon.ChestMimicBlock;
import com.aetherteam.aether.blockentity.ChestMimicBlockEntity;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import org.jspecify.annotations.Nullable;

import java.util.Calendar;

public class ChestMimicRenderer implements BlockEntityRenderer<ChestMimicBlockEntity, ChestRenderState> {
    private static final SpriteId LOOTR_SPRITE = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath("lootr", "chest"));
    private static final SpriteId OLD_LOOTR_SPRITE = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath("lootr", "old_chest"));
    private final SpriteGetter sprites;
    private final ChestModel model;
    private final boolean xmasTextures;

    public ChestMimicRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        Calendar calendar = Calendar.getInstance();
        this.xmasTextures = calendar.get(Calendar.MONTH) + 1 == 12
                && calendar.get(Calendar.DATE) >= 24
                && calendar.get(Calendar.DATE) <= 26;
        this.model = new ChestModel(context.bakeLayer(AetherModelLayers.CHEST_MIMIC));
    }

    @Override
    public ChestRenderState createRenderState() {
        return new ChestRenderState();
    }

    @Override
    public void extractRenderState(
            ChestMimicBlockEntity blockEntity,
            ChestRenderState state,
            float partialTicks,
            Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress
    ) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        BlockState blockState = blockEntity.getLevel() != null
                ? blockEntity.getBlockState()
                : AetherBlocks.CHEST_MIMIC.get().defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        if (blockState.getBlock() instanceof ChestMimicBlock) {
            state.facing = blockState.getValue(ChestBlock.FACING);
            state.type = ChestType.SINGLE;
            state.material = this.xmasTextures ? ChestRenderState.ChestMaterialType.CHRISTMAS : ChestRenderState.ChestMaterialType.REGULAR;
            state.open = 0.0F;
            state.customSprite = this.getSprite();
        } else {
            state.facing = Direction.SOUTH;
            state.type = ChestType.SINGLE;
            state.material = ChestRenderState.ChestMaterialType.REGULAR;
            state.open = 0.0F;
            state.customSprite = null;
        }
    }

    @Override
    public void submit(ChestRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(ChestRenderer.modelTransformation(state.facing));
        SpriteId spriteId = state.customSprite != null ? state.customSprite : Sheets.chooseSprite(state.material, state.type);
        submitNodeCollector.submitModel(
                this.model, state.open, poseStack, state.lightCoords, OverlayTexture.NO_OVERLAY, -1, spriteId, this.sprites, 0, state.breakProgress
        );
        poseStack.popPose();
    }

    @Nullable
    private SpriteId getSprite() {
        // 可选联动 Lootr 使用反射检查贴图配置，避免缺类崩溃
        if (ModList.get().isLoaded("lootr")) {
            try {
                Class<?> configClass = Class.forName("noobanidus.mods.lootr.neoforge.config.ConfigManager");
                boolean vanilla = (Boolean) configClass.getMethod("isVanillaTextures").invoke(null);
                if (!vanilla) {
                    boolean isNew = (Boolean) configClass.getMethod("isNewTextures").invoke(null);
                    return isNew ? LOOTR_SPRITE : OLD_LOOTR_SPRITE;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
