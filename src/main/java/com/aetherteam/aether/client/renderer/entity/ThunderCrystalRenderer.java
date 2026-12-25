// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/ThunderCrystalRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.CrystalModel;
import com.aetherteam.aether.client.renderer.entity.state.CrystalRenderState;
import com.aetherteam.aether.entity.projectile.crystal.ThunderCrystal;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class ThunderCrystalRenderer extends AbstractCrystalRenderer<ThunderCrystal> {
    private static final Identifier THUNDER_CRYSTAL_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/projectile/crystals/electric_ball.png");

    public ThunderCrystalRenderer(EntityRendererProvider.Context context) {
        super(context, new CrystalModel(context.bakeLayer(AetherModelLayers.THUNDER_CRYSTAL)));
    }

    @Override
    public Identifier getTextureLocation(CrystalRenderState state) {
        return THUNDER_CRYSTAL_TEXTURE;
    }
}
