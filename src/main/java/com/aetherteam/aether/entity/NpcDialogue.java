// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/NpcDialogue.java）
package com.aetherteam.aether.entity;

import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import javax.annotation.Nullable;

public interface NpcDialogue {

    void openDialogueScreen();

    void handleNpcInteraction(Player player, byte interactionID);

    void setConversingPlayer(@Nullable Player player);

    @Nullable
    Player getConversingPlayer();
}
