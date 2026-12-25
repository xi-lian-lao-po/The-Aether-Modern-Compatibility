// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/model/MoaModel.java）
package com.aetherteam.aether.client.renderer.entity.model;

import com.aetherteam.aether.client.renderer.entity.state.MoaRenderState;
import net.minecraft.client.model.geom.ModelPart;

public class MoaModel extends BipedBirdModel<MoaRenderState> {
    public MoaModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(MoaRenderState state) {
        super.setupAnim(state);
        this.jaw.xRot = state.isSitting ? 0.0F : 0.35F;
        this.rightLeg.visible = state.renderLegs;
        this.leftLeg.visible = state.renderLegs;
    }
}
