// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/ai/controller/FallingMoveControl.java）
package com.aetherteam.aether.entity.ai.controller;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;

public class FallingMoveControl extends MoveControl {
    public FallingMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        if (this.operation == MoveControl.Operation.JUMPING) {
            this.mob.setSpeed((float) (this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
            if (this.mob.onGround()) {
                this.operation = MoveControl.Operation.WAIT;
            } else {
                this.operation = MoveControl.Operation.MOVE_TO;
            }
        } else {
            super.tick();
        }
    }
}
