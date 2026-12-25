// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：world/processor/AetherPosRuleTests.java）
package com.aetherteam.aether.world.processor;

import com.aetherteam.aether.Aether;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.templatesystem.PosRuleTestType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class AetherPosRuleTests {
    public static final DeferredRegister<PosRuleTestType<?>> POS_RULE_TESTS = DeferredRegister.create(BuiltInRegistries.POS_RULE_TEST.key(), Aether.MODID);

    public static final Supplier<PosRuleTestType<BorderBoxPosTest>> BORDER_BOX = POS_RULE_TESTS.register("border_box", () -> () -> BorderBoxPosTest.CODEC);
}
