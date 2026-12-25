// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/block/FastModel.java）
package com.aetherteam.aether.client.renderer.block;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

/**
 * 天境浆果丛模型包装器（26.1.2 基于 DelegateBlockStateModel，渲染层级由材质透明度与区块管线统一调度）。
 */
public class FastModel extends DelegateBlockStateModel {
    public FastModel(BlockStateModel originalModel) {
        super(originalModel);
    }
}
