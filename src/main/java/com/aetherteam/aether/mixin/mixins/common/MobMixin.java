// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/common/MobMixin.java）
package com.aetherteam.aether.mixin.mixins.common;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.mixin.AetherMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Mob.class)
public class MobMixin {

    // 26.1.2 中 Mob#canTakeItem 已移除，保留 equipItemIfPossible 注入
    @ModifyReturnValue(at = @At(value = "RETURN"), method = "equipItemIfPossible(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;")
    private ItemStack equipItemIfPossible(ItemStack original, @Local(ordinal = 0, argsOnly = true) ServerLevel level, @Local(ordinal = 0, argsOnly = true) ItemStack stack) {
        Mob mob = (Mob) (Object) this;
        var data = mob.getData(AetherDataAttachments.MOB_ACCESSORY);
        String identifier = AetherMixinHooks.getIdentifierForItem(mob, stack);
        if (identifier != null) {
            ItemStack accessory = AetherMixinHooks.getItemByIdentifier(mob, identifier);
            boolean flag = AetherMixinHooks.canReplaceCurrentAccessory(mob, stack, accessory);
            if (flag && mob.canHoldItem(stack)) {
                double dropChance = data.getEquipmentDropChance(identifier);
                if (!accessory.isEmpty() && Math.max(mob.getRandom().nextFloat() - 0.1F, 0.0F) < dropChance) {
                    mob.spawnAtLocation(level, accessory);
                }
                AetherMixinHooks.setItemByIdentifier(mob, stack, identifier);
                data.setGuaranteedDrop(identifier);
                mob.setPersistenceRequired();
                return stack;
            }
        }
        return original;
    }
}
