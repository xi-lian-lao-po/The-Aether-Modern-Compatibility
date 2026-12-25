// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：inventory/container/LoreInventory.java）
package com.aetherteam.aether.inventory.container;

import com.aetherteam.aether.advancement.AetherAdvancementTriggers;
import com.aetherteam.aether.client.AetherClientBridge;
import com.aetherteam.aether.inventory.menu.LoreBookMenu;
import com.aetherteam.aether.network.packet.serverbound.LoreExistsPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class LoreInventory extends SimpleContainer {
    public final Player player;
    public LoreBookMenu menu;

    public LoreInventory(Player player) {
        super(1);
        this.player = player;
    }

    @Override
    public void setItem(int index, ItemStack stack) {
        if (!stack.isEmpty()) {
            if (this.player.level().isClientSide() && AetherClientBridge.isLocalPlayer(this.player)) {
                if (this.menu.loreEntryKeyExists(stack)) {
                    com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new LoreExistsPacket(this.player.getId(), stack, true));
                } else {
                    com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new LoreExistsPacket(this.player.getId(), stack, false));
                }
            } else if (this.player instanceof ServerPlayer serverPlayer) {
                if (this.menu.getLoreEntryExists()) {
                    AetherAdvancementTriggers.LORE_ENTRY.get().trigger(serverPlayer, stack);
                }
            }
        }
        super.setItem(index, stack);
    }

    public void setMenu(LoreBookMenu menu) {
        this.menu = menu;
    }
}
