// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：command/AetherTimeCommand.java）
package com.aetherteam.aether.command;

import com.aetherteam.aether.attachment.AetherTimeAttachment;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.ServerClockManager;
import net.minecraft.world.clock.WorldClock;

import java.util.Optional;

public class AetherTimeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("aether")
                .then(Commands.literal("time").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("set")
                                .then(Commands.literal("day").executes((context) -> setTime(context.getSource(), 1000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.literal("noon").executes((context) -> setTime(context.getSource(), 6000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.literal("night").executes((context) -> setTime(context.getSource(), 13000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.literal("midnight").executes((context) -> setTime(context.getSource(), 18000 * AetherTimeAttachment.getTicksPerDayMultiplier())))
                                .then(Commands.argument("time", TimeArgument.time()).executes((context) -> setTime(context.getSource(), IntegerArgumentType.getInteger(context, "time"))))
                        ).then(Commands.literal("add")
                                .then(Commands.argument("time", TimeArgument.time()).executes((context) -> addTime(context.getSource(), IntegerArgumentType.getInteger(context, "time"))))
                        ).then(Commands.literal("query")
                                .then(Commands.literal("daytime").executes((context) -> queryTime(context.getSource(), getDayTime(context.getSource().getLevel()))))
                                .then(Commands.literal("day").executes((context) -> queryTime(context.getSource(), (int) (getDayTimeLong(context.getSource().getLevel()) / (AetherTimeAttachment.getTicksPerDay()) % (long) Integer.MAX_VALUE))))
                        )
                )
        );
    }

    private static long getDayTimeLong(ServerLevel level) {
        Optional<Holder<WorldClock>> clock = level.dimensionTypeRegistration().value().defaultClock();
        return clock.map(holder -> level.clockManager().getTotalTicks(holder)).orElse(0L);
    }

    private static int getDayTime(ServerLevel level) {
        return (int) getDayTimeLong(level);
    }

    private static int queryTime(CommandSourceStack source, int time) {
        source.sendSuccess(() -> Component.translatable("commands.time.query", time), false);
        return time;
    }

    private static int setTime(CommandSourceStack source, int time) {
        ServerLevel level = source.getLevel();
        ServerClockManager clockManager = level.clockManager();
        level.dimensionTypeRegistration().value().defaultClock().ifPresent(clock -> clockManager.setTotalTicks(clock, time));
        source.sendSuccess(() -> Component.translatable("commands.time.set", time), true);
        return getDayTime(source.getLevel());
    }

    private static int addTime(CommandSourceStack source, int amount) {
        ServerLevel level = source.getLevel();
        ServerClockManager clockManager = level.clockManager();
        level.dimensionTypeRegistration().value().defaultClock().ifPresent(clock -> clockManager.addTicks(clock, amount));
        int i = getDayTime(source.getLevel());
        source.sendSuccess(() -> Component.translatable("commands.time.set", i), true);
        return i;
    }
}
