// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/ai/goal/NpcDialogueGoal.java）
package com.aetherteam.aether.entity.ai.goal;

import com.aetherteam.aether.entity.NpcDialogue;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

public class NpcDialogueGoal<T extends Mob & NpcDialogue> extends LookAtPlayerGoal {
    private final T npc;

    public NpcDialogueGoal(T npc) {
        super(npc, Player.class, 8.0F);
        this.npc = npc;
        this.setFlags(EnumSet.of(Goal.Flag.JUMP, Flag.LOOK, Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.npc.getConversingPlayer() != null && this.npc.getConversingPlayer().isAlive() && !this.npc.hurtMarked && this.npc.distanceToSqr(this.npc.getConversingPlayer()) <= 64.0F) {
            this.lookAt = this.npc.getConversingPlayer();
            return true;
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        super.start();
        this.npc.getNavigation().stop();
    }

    @Override
    public void stop() {
        super.stop();
        this.npc.setConversingPlayer(null);
    }
}
