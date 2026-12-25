// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/listeners/DimensionListener.java）
package com.aetherteam.aether.event.listeners;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.event.hooks.DimensionHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.ClockAdjustment;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.AlterGroundEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.concurrent.atomic.AtomicReference;

public class DimensionListener {

    public static void listen(IEventBus bus) {
        bus.addListener(DimensionListener::onPlayerLogin);
        bus.addListener(DimensionListener::onInteractWithPortalFrame);
        bus.addListener(DimensionListener::onWaterExistsInsidePortalFrame);
        bus.addListener(DimensionListener::onWorldTick);
        bus.addListener(DimensionListener::onEntityTravelToDimension);
        bus.addListener(DimensionListener::onPlayerChangedDimension);
        bus.addListener(DimensionListener::onPlayerTraveling);
        bus.addListener(DimensionListener::onWorldLoad);
        bus.addListener(DimensionListener::onSleepFinish);
        bus.addListener(DimensionListener::onTriedToSleep);
        bus.addListener(DimensionListener::onAlterGround);
    }

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        DimensionHooks.startInAether(player);
    }

    public static void onInteractWithPortalFrame(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockPos blockPos = event.getPos();
        Direction direction = event.getFace();
        ItemStack itemStack = event.getItemStack();
        InteractionHand interactionHand = event.getHand();
        if (DimensionHooks.createPortal(player, level, blockPos, direction, itemStack, interactionHand)) {
            event.setCanceled(true);
        }
    }

    public static void onWaterExistsInsidePortalFrame(BlockEvent.NeighborNotifyEvent event) {
        LevelAccessor level = event.getLevel();
        BlockPos blockPos = event.getPos();
        BlockState blockState = level.getBlockState(blockPos);
        FluidState fluidState = level.getFluidState(blockPos);
        if (DimensionHooks.detectWaterInFrame(level, blockPos, blockState, fluidState)) {
            event.setCanceled(true);
        }
    }

    public static void onWorldTick(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        if (!level.isClientSide()) {
            DimensionHooks.tickTime(level);
            DimensionHooks.checkEternalDayConfig(level);
        }
    }

    public static void onEntityTravelToDimension(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        ResourceKey<Level> dimension = event.getDimension();
        DimensionHooks.dimensionTravel(entity, dimension);
        DimensionHooks.removePlayerAerbunny(entity);
    }

    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        Player player = event.getEntity();
        DimensionHooks.remountPlayerAerbunny(player);
    }

    public static void onPlayerTraveling(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        DimensionHooks.travelling(player);
    }

    public static void onWorldLoad(LevelEvent.Load event) {
        LevelAccessor level = event.getLevel();
        DimensionHooks.initializeLevelData(level);
    }

    public static void onSleepFinish(SleepFinishedTimeEvent event) {
        LevelAccessor level = event.getLevel();
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            long currentTime = serverLevel.getOverworldClockTime();
            long candidateTime = currentTime;
            ClockAdjustment adjustment = event.getAdjustment();
            if (adjustment instanceof ClockAdjustment.Absolute absolute) {
                candidateTime = absolute.ticks();
            } else if (adjustment instanceof ClockAdjustment.Relative relative) {
                candidateTime = currentTime + relative.ticks();
            }
            Long time = DimensionHooks.finishSleep(level, candidateTime);
            if (time != null) {
                event.setAdjustment(new ClockAdjustment.Absolute(time));
            }
        }
    }

    public static void onTriedToSleep(CanPlayerSleepEvent event) {
        Player player = event.getEntity();
        if (DimensionHooks.isEternalDay(player)) {
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
        }
    }

    public static void onAlterGround(AlterGroundEvent event) {
        TreeDecorator.Context context = event.getContext();
        AlterGroundEvent.StateProvider provider = event.getStateProvider();
        event.setStateProvider((level, rand, pos) -> {
            AtomicReference<BlockState> oldState = new AtomicReference<>();
            BlockState attemptedState = provider.getState(level, rand, pos);
            if (context.level().isStateAtPosition(pos, state -> {
                if (state.is(AetherTags.Blocks.AETHER_DIRT)) {
                    oldState.set(state);
                    return true;
                } else {
                    return false;
                }
            })) {
                return attemptedState != null && attemptedState.is(Blocks.PODZOL) ? oldState.get() : attemptedState;
            } else {
                return attemptedState;
            }
        });
    }
}
