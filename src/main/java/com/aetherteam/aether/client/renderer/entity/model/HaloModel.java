// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/model/HaloModel.java）
package com.aetherteam.aether.client.renderer.entity.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class HaloModel<S extends EntityRenderState> extends EntityModel<S> {
    public final ModelPart halo;

    public HaloModel(ModelPart root) {
        super(root);
        this.halo = root.getChild("halo");
    }

    public static LayerDefinition createLayer(float originY, float originZ, float offsetY, float offsetZ) {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("halo", CubeListBuilder.create()
                        .addBox("1", -2.0F, -10.0F + originY, 2.0F + originZ, 4, 1, 1, CubeDeformation.NONE, 0, 0)
                        .addBox("2", -2.0F, -10.0F + originY, -3.0F + originZ, 4, 1, 1, CubeDeformation.NONE, 0, 0)
                        .addBox("3", -3.0F, -10.0F + originY, -2.0F + originZ, 1, 1, 4, CubeDeformation.NONE, 0, 0)
                        .addBox("4", 2.0F, -10.0F + originY, -2.0F + originZ, 1, 1, 4, CubeDeformation.NONE, 0, 0),
                PartPose.offset(0.0F, 0.0F + offsetY, 0.0F + offsetZ));
        return LayerDefinition.create(meshDefinition, 16, 16);
    }
}
