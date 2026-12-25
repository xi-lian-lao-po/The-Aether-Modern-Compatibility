// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/event/hooks/CapabilityClientHooks.java）
package com.aetherteam.aether.client.event.hooks;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.attachment.AetherPlayerAttachment;
import com.aetherteam.aether.client.AetherKeys;
import com.aetherteam.aether.compat.nitrogen.attachment.INBTSynchable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;

public class CapabilityClientHooks {
    public static class AetherPlayerHooks {

        public static void movementInput(Player player, ClientInput clientInput) {
            Input input = clientInput.keyPresses;
            var aetherPlayer = player.getData(AetherDataAttachments.AETHER_PLAYER);
            boolean isJumping = input.jump();
            if (isJumping != aetherPlayer.isJumping()) {
                aetherPlayer.setSynched(player.getId(), INBTSynchable.Direction.SERVER, "setJumping", isJumping);
            }
            boolean isMoving = isJumping || input.forward() || input.backward() || input.left() || input.right() || player.isFallFlying();
            if (isMoving != aetherPlayer.isMoving()) {
                aetherPlayer.setSynched(player.getId(), INBTSynchable.Direction.SERVER, "setMoving", isMoving);
            }
        }

        public static void mouseInput(int button) {
            checkHit(button);
            checkJumpAbility(button);
        }

        public static void keyInput(int key) {
            checkHit(key);
            checkJumpAbility(key);
        }

        private static void checkHit(int input) {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var aetherPlayer = player.getData(AetherDataAttachments.AETHER_PLAYER);
                boolean isAttack = input == Minecraft.getInstance().options.keyAttack.getKey().getValue();
                boolean isPressing = Minecraft.getInstance().options.keyAttack.isDown();
                boolean isHitting = isAttack && isPressing;
                if (isHitting != aetherPlayer.isHitting()) {
                    aetherPlayer.setSynched(player.getId(), INBTSynchable.Direction.SERVER, "setHitting", isHitting);
                }
            }
        }

        private static void checkJumpAbility(int input) {
            Player player = Minecraft.getInstance().player;
            if (player != null) {
                var aetherPlayer = player.getData(AetherDataAttachments.AETHER_PLAYER);
                if (input == AetherKeys.GRAVITITE_JUMP_ABILITY.getKey().getValue()) {
                    aetherPlayer.setSynched(player.getId(), INBTSynchable.Direction.SERVER, "setGravititeJumpActive", AetherKeys.GRAVITITE_JUMP_ABILITY.isDown());
                }
            }
        }
    }
}
