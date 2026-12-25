// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：mixin/mixins/client/AbstractClientPlayerMixin.java）
package com.aetherteam.aether.mixin.mixins.client;

import com.aetherteam.aether.mixin.AetherMixinHooks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {

    @WrapMethod(method = "getSkin()Lnet/minecraft/world/entity/player/PlayerSkin;")
    private PlayerSkin getSkin(Operation<PlayerSkin> original) {
        AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer) (Object) this;
        PlayerSkin skin = original.call();
        ItemStack stack = AetherMixinHooks.isCapeVisible(abstractClientPlayer);
        if (!stack.isEmpty()) {
            Identifier texture = AetherMixinHooks.getCapeTexture(stack);
            if (texture != null) {
                // getCapeTexture() 已包含完整 textures/...png 路径，需使用双参构造避免 26.1.2 二次拼接前后缀
                return new PlayerSkin(skin.body(), new ClientAsset.ResourceTexture(texture, texture), skin.elytra(), skin.model(), skin.secure());
            }
        }
        return skin;
    }
}
