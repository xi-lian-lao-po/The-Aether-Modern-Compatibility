// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/model/CockatriceModel.java）
package com.aetherteam.aether.client.renderer.entity.model;

import com.aetherteam.aether.client.renderer.entity.state.BipedBirdRenderState;
import net.minecraft.client.model.geom.ModelPart;

public class CockatriceModel extends BipedBirdModel<BipedBirdRenderState> {
    public CockatriceModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(BipedBirdRenderState state) {
        super.setupAnim(state);
        this.jaw.xRot = 0.35F;
    }
}
