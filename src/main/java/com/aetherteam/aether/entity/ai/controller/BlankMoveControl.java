// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/ai/controller/BlankMoveControl.java）
package com.aetherteam.aether.entity.ai.controller;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;

public class BlankMoveControl extends MoveControl {
    public BlankMoveControl(Mob mob) {
        super(mob);
    }

    public void tick() {
    }
}
