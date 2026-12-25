// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/blockentity/TreasureChestRenderer.java）
package com.aetherteam.aether.client.renderer.blockentity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.blockentity.TreasureChestBlockEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class TreasureChestRenderer extends ChestRenderer<TreasureChestBlockEntity> {
    public static final SpriteId TREASURE_CHEST_SPRITE = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath(Aether.MODID, "entity/tiles/chest/treasure_chest"));
    public static final SpriteId TREASURE_CHEST_LEFT_SPRITE = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath(Aether.MODID, "entity/tiles/chest/treasure_chest_left"));
    public static final SpriteId TREASURE_CHEST_RIGHT_SPRITE = new SpriteId(Sheets.CHEST_SHEET, Identifier.fromNamespaceAndPath(Aether.MODID, "entity/tiles/chest/treasure_chest_right"));

    public TreasureChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    @Nullable
    protected SpriteId getCustomSprite(TreasureChestBlockEntity blockEntity, ChestRenderState renderState) {
        return switch (renderState.type) {
            case LEFT -> TREASURE_CHEST_LEFT_SPRITE;
            case RIGHT -> TREASURE_CHEST_RIGHT_SPRITE;
            case SINGLE -> TREASURE_CHEST_SPRITE;
        };
    }
}
