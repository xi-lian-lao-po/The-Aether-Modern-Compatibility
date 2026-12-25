// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：block/utility/SunAltarBlock.java）
package com.aetherteam.aether.block.utility;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.attachment.AetherTimeAttachment;
import com.aetherteam.aether.blockentity.SunAltarBlockEntity;
import com.aetherteam.aether.command.SunAltarWhitelist;
import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.aetherteam.aether.network.packet.clientbound.OpenSunAltarPacket;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;

public class SunAltarBlock extends BaseEntityBlock {

    public static final MapCodec<SunAltarBlock> CODEC = simpleCodec(SunAltarBlock::new);

    public SunAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SunAltarBlockEntity(pos, state);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            if (AetherConfig.SERVER.sun_altar_whitelist.get() && !player.permissions().hasPermission(Permissions.COMMANDS_OWNER) && !SunAltarWhitelist.INSTANCE.isWhiteListed(player.getGameProfile())) {
                player.sendOverlayMessage(Component.translatable(Aether.MODID + ".sun_altar.no_permission"));
            } else {
                if (this.canControlDimension(level)) {
                    if (level.hasData(AetherDataAttachments.AETHER_TIME)) {
                        if (!level.getData(AetherDataAttachments.AETHER_TIME).isEternalDay()) {
                            this.openScreen(level, pos, player, AetherTimeAttachment.getTicksPerDay());
                        } else {
                            player.sendOverlayMessage(Component.translatable(Aether.MODID + ".sun_altar.in_control"));
                        }
                    } else {
                        this.openScreen(level, pos, player, AetherTimeAttachment.getTicksPerDay());
                    }
                } else {
                    player.sendOverlayMessage(Component.translatable(Aether.MODID + ".sun_altar.no_power"));
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

    private boolean canControlDimension(Level level) {
        boolean defaultCheck = AetherConfig.SERVER.sun_altar_dimensions.get().contains(level.dimension().identifier().toString());
        if (AetherConfig.SERVER.sync_aether_time.get()) {
            return level.dimension() == Level.OVERWORLD || level.dimension() == AetherDimensions.AETHER_LEVEL || defaultCheck;
        } else {
            return defaultCheck;
        }
    }

    protected void openScreen(Level level, BlockPos pos, Player player, int timeScale) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof SunAltarBlockEntity sunAltar) {
                PacketDistributor.sendToPlayer(serverPlayer, new OpenSunAltarPacket(sunAltar.getName(), timeScale));
            }
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
