// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/NotGrounded.java）
package com.aetherteam.aether.entity;

import net.minecraft.world.entity.Entity;

public interface NotGrounded {
    boolean isEntityOnGround();

    void setEntityOnGround(boolean onGround);
}
