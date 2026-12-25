// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/ValkyrieQueenRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.layers.ValkyrieWingsLayer;
import com.aetherteam.aether.client.renderer.entity.model.ValkyrieModel;
import com.aetherteam.aether.client.renderer.entity.model.ValkyrieWingsModel;
import com.aetherteam.aether.client.renderer.entity.state.ValkyrieRenderState;
import com.aetherteam.aether.entity.monster.dungeon.boss.ValkyrieQueen;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class ValkyrieQueenRenderer extends MobRenderer<ValkyrieQueen, ValkyrieRenderState, ValkyrieModel> {
    private static final Identifier VALKYRIE_QUEEN_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/valkyrie_queen/valkyrie_queen.png");

    public ValkyrieQueenRenderer(EntityRendererProvider.Context context) {
        super(context, new ValkyrieModel(context.bakeLayer(AetherModelLayers.VALKYRIE_QUEEN)), 0.3F);
        this.addLayer(new ValkyrieWingsLayer(this, VALKYRIE_QUEEN_TEXTURE, new ValkyrieWingsModel<>(context.bakeLayer(AetherModelLayers.VALKYRIE_QUEEN_WINGS))));
    }

    @Override
    public ValkyrieRenderState createRenderState() {
        return new ValkyrieRenderState();
    }

    @Override
    public void extractRenderState(ValkyrieQueen entity, ValkyrieRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.isEntityOnGround = entity.isEntityOnGround();
        state.attackTime = entity.getAttackAnim(partialTicks);
    }

    @Override
    public Identifier getTextureLocation(ValkyrieRenderState state) {
        return VALKYRIE_QUEEN_TEXTURE;
    }
}
