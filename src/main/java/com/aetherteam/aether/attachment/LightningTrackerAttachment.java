// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：attachment/LightningTrackerAttachment.java）
package com.aetherteam.aether.attachment;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class LightningTrackerAttachment {
    private int ownerID;
    @Nullable
    private Entity owner;

    public static final MapCodec<LightningTrackerAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("owner_id").forGetter(o -> o.owner != null ? o.owner.getId() : o.ownerID)
    ).apply(instance, LightningTrackerAttachment::new));

    protected LightningTrackerAttachment() {

    }

    private LightningTrackerAttachment(int ownerID) {
        this.ownerID = ownerID;
    }

    public void setOwner(Entity owner) {
        this.owner = owner;
    }

    @Nullable
    public Entity getOwner(Level level) {
        if (this.owner == null) {
            this.owner = level.getEntity(this.ownerID);
        }
        return this.owner;
    }
}
