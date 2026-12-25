// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：attachment/PhoenixArrowAttachment.java）
package com.aetherteam.aether.attachment;

import com.aetherteam.aether.network.packet.PhoenixArrowSyncPacket;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import com.aetherteam.aether.compat.nitrogen.network.packet.SyncPacket;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.HitResult;
import org.apache.commons.lang3.tuple.Triple;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class PhoenixArrowAttachment implements INBTSynchable {
    private boolean isPhoenixArrow;
    private int fireTime;

    private final Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> synchableFunctions = Map.ofEntries(
            Map.entry("setPhoenixArrow", Triple.of(Type.BOOLEAN, (object) -> this.setPhoenixArrow((boolean) object), this::isPhoenixArrow))
    );

    public static final MapCodec<PhoenixArrowAttachment> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("is_phoenix_arrow").forGetter(PhoenixArrowAttachment::isPhoenixArrow),
            Codec.INT.fieldOf("fire_time").forGetter(PhoenixArrowAttachment::getFireTime)
    ).apply(instance, PhoenixArrowAttachment::new));

    public PhoenixArrowAttachment() {
        this(false, 0);
    }

    private PhoenixArrowAttachment(boolean isPhoenixArrow, int fireTime) {
        this.setPhoenixArrow(isPhoenixArrow);
        this.setFireTime(fireTime);
    }

    @Override
    public Map<String, Triple<Type, Consumer<Object>, Supplier<Object>>> getSynchableFunctions() {
        return this.synchableFunctions;
    }

    public void setPhoenixArrow(boolean isPhoenixArrow) {
        this.isPhoenixArrow = isPhoenixArrow;
    }

    public boolean isPhoenixArrow() {
        return this.isPhoenixArrow;
    }

    public void setFireTime(int time) {
        this.fireTime = time;
    }

    public int getFireTime() {
        return this.fireTime;
    }

    @Override
    public SyncPacket getSyncPacket(int entityID, String key, Type type, Object value) {
        return new PhoenixArrowSyncPacket(entityID, key, type, value);
    }
}
