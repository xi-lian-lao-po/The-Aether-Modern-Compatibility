// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/ValkyrieTeleportEvent.java）
package com.aetherteam.aether.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

public class ValkyrieTeleportEvent extends EntityTeleportEvent implements ICancellableEvent {
    public ValkyrieTeleportEvent(Entity entity, double targetX, double targetY, double targetZ) {
        this(entity, entity.level() instanceof ServerLevel serverLevel ? serverLevel : null, targetX, targetY, targetZ);
    }

    public ValkyrieTeleportEvent(Entity entity, ServerLevel targetLevel, double targetX, double targetY, double targetZ) {
        super(entity, targetLevel, targetX, targetY, targetZ);
    }
}
