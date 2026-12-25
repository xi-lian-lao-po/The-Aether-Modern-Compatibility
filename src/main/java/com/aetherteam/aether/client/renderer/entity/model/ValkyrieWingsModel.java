// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/model/ValkyrieWingsModel.java）
package com.aetherteam.aether.client.renderer.entity.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class ValkyrieWingsModel<S extends EntityRenderState> extends EntityModel<S> {
    public final ModelPart rightWing;
    public final ModelPart leftWing;

    public ValkyrieWingsModel(ModelPart root) {
        super(root);
        this.rightWing = root.getChild("right_wing");
        this.leftWing = root.getChild("left_wing");
    }

    public static LayerDefinition createMainLayer(float offsetY, float offsetZ) {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();
        partDefinition.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(24, 31).mirror().addBox(-19.0F, -4.5F, 0.0F, 19.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(-0.5F, offsetY, offsetZ, 0.0F, 0.2F, 0.125F));
        partDefinition.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(24, 31).addBox(0.0F, -4.5F, 0.0F, 19.0F, 8.0F, 1.0F), PartPose.offsetAndRotation(0.5F, offsetY, offsetZ, 0.0F, -0.2F, -0.125F));
        return LayerDefinition.create(meshDefinition, 64, 32);
    }
}
