// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/tools/abilities/ValkyrieTool.java）
package com.aetherteam.aether.item.tools.abilities;

import com.aetherteam.aether.Aether;
import net.minecraft.resources.Identifier;

public interface ValkyrieTool {

    double RANGE_MODIFER = 3.5;

    Identifier BLOCK_INTERACTION_RANGE_MODIFIER_UUID = Identifier.fromNamespaceAndPath(Aether.MODID, "valkyrie_tool_block_interaction_range");

    Identifier ENTITY_INTERACTION_RANGE_MODIFIER_UUID = Identifier.fromNamespaceAndPath(Aether.MODID, "valkyrie_tool_entity_interaction_range");
}
