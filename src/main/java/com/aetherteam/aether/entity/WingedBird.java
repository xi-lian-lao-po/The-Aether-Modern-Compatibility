// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/WingedBird.java）
package com.aetherteam.aether.entity;

public interface WingedBird extends NotGrounded {
    float getWingRotation();

    void setWingRotation(float rot);

    float getPrevWingRotation();

    void setPrevWingRotation(float rot);

    float getWingDestPos();

    void setWingDestPos(float pos);

    float getPrevWingDestPos();

    void setPrevWingDestPos(float pos);

    default void animateWings() {
        this.setPrevWingRotation(this.getWingRotation());
        this.setPrevWingDestPos(this.getWingDestPos());
        if (!this.isEntityOnGround()) {
            this.setWingDestPos(this.getWingDestPos() + 0.45F);
            this.setWingDestPos(Math.min(1.0F, Math.max(0.01F, this.getWingDestPos())));
        } else {
            this.setWingDestPos(0.0F);
            this.setWingRotation(0.0F);
        }
        this.setWingRotation(this.getWingRotation() + 3.0F);
    }
}
