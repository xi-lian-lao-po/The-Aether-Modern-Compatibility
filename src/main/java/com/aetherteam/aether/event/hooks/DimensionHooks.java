// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：event/hooks/DimensionHooks.java）
package com.aetherteam.aether.event.hooks;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.attachment.AetherPlayerAttachment;
import com.aetherteam.aether.attachment.AetherTimeAttachment;
import com.aetherteam.aether.block.portal.AetherPortalShape;
import com.aetherteam.aether.data.resources.registries.AetherDimensions;
import com.aetherteam.aether.mixin.mixins.common.accessor.ServerGamePacketListenerImplAccessor;
import com.aetherteam.aether.mixin.mixins.common.accessor.ServerLevelAccessor;
import com.aetherteam.aether.network.packet.clientbound.AetherTravelPacket;
import com.aetherteam.aether.network.packet.clientbound.LeavingAetherPacket;
import com.aetherteam.aether.network.packet.clientbound.PortalInteractPacket;
import com.aetherteam.aether.world.AetherLevelData;
import com.aetherteam.aether.world.LevelUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.Optional;

public class DimensionHooks {
    public static boolean playerLeavingAether;
    public static boolean displayAetherTravel;
    public static int teleportationTimer;

    public static void startInAether(Player player) {
        var aetherPlayer = player.getData(AetherDataAttachments.AETHER_PLAYER);
        if (AetherConfig.SERVER.spawn_in_aether.get()) {
            if (aetherPlayer.canSpawnInAether()) {
                if (player instanceof ServerPlayer serverPlayer) {
                    MinecraftServer server = serverPlayer.level().getServer();
                    if (server != null) {
                        ServerLevel aetherLevel = server.getLevel(AetherDimensions.AETHER_LEVEL);
                        if (aetherLevel != null && serverPlayer.level().dimension() == Level.OVERWORLD) {
                            TeleportTransition transition = new TeleportTransition(aetherLevel, checkPositionsForInitialSpawn(aetherLevel, serverPlayer.blockPosition()).getCenter(), Vec3.ZERO, serverPlayer.getYRot(), serverPlayer.getXRot(), TeleportTransition.DO_NOTHING);
                            if (serverPlayer.teleport(transition) != null) {
                                serverPlayer.setRespawnPosition(new ServerPlayer.RespawnConfig(net.minecraft.world.level.storage.LevelData.RespawnData.of(AetherDimensions.AETHER_LEVEL, serverPlayer.blockPosition(), serverPlayer.getYRot(), serverPlayer.getXRot()), true), false);
                                aetherPlayer.setCanSpawnInAether(false);
                            }
                        }
                    }
                }
            }
        } else {
            aetherPlayer.setCanSpawnInAether(false);
        }
    }

    private static BlockPos checkPositionsForInitialSpawn(Level level, BlockPos origin) {
        if (!isSafe(level, origin)) {
            for (int i = 0; i <= 750; i += 5) {
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    BlockPos offsetPosition = origin.offset(facing.getUnitVec3i().multiply(i));
                    if (isSafeAround(level, offsetPosition)) {
                        return offsetPosition;
                    }
                    BlockPos heightmapPosition = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, offsetPosition);
                    if (isSafeAround(level, heightmapPosition)) {
                        return heightmapPosition;
                    }
                }
            }
        }
        return origin;
    }

    public static boolean isSafeAround(Level level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        if (!isSafe(level, belowPos)) {
            return false;
        }
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            if (!isSafe(level, belowPos.relative(facing, 2))) {
                return false;
            }
        }
        return true;
    }

    private static boolean isSafe(Level level, BlockPos pos) {
        return level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).is(AetherTags.Blocks.AETHER_DIRT) && level.getBlockState(pos.above()).isAir() && level.getBlockState(pos.above(2)).isAir();
    }

    public static boolean createPortal(Player player, Level level, BlockPos pos, @Nullable Direction direction, ItemStack stack, InteractionHand hand) {
        if (!level.isClientSide()) {
            if (!ModList.get().isLoaded("immersive_portals_core") || !AetherConfig.COMMON.enable_immersive_portals_compatibility.get()) {
                if (direction != null) {
                    BlockPos relativePos = pos.relative(direction);
                    if (stack.is(AetherTags.Items.AETHER_PORTAL_ACTIVATION_ITEMS)) {

                        if ((level.dimension() == LevelUtil.returnDimension() || level.dimension() == LevelUtil.destinationDimension())) {
                            Optional<AetherPortalShape> optional = AetherPortalShape.findEmptyAetherPortalShape(level, relativePos, Direction.Axis.X);
                            if (optional.isPresent()) {
                                PacketDistributor.sendToAllPlayers(new PortalInteractPacket(player.getId(), hand == InteractionHand.MAIN_HAND));
                                optional.get().createPortalBlocks();
                                if (!player.isCreative()) {
                                    if (stack.getCount() > 1) {
                                        stack.shrink(1);
                                        ItemStackTemplate remainder = stack.getItem().getCraftingRemainder(stack);
                                        player.addItem(remainder != null ? remainder.create() : ItemStack.EMPTY);
                                    } else if (stack.isDamageableItem()) {
                                        stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                                    } else {
                                        ItemStackTemplate remainder = stack.getItem().getCraftingRemainder(stack);
                                        player.setItemInHand(hand, remainder != null ? remainder.create() : ItemStack.EMPTY);
                                    }
                                }
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public static boolean detectWaterInFrame(LevelAccessor levelAccessor, BlockPos pos, BlockState blockState, FluidState fluidState) {
        if (levelAccessor instanceof Level level) {
            if (!level.isClientSide()) {
                if (!ModList.get().isLoaded("immersive_portals_core") || !AetherConfig.COMMON.enable_immersive_portals_compatibility.get()) {
                    if (fluidState.is(Fluids.WATER) && fluidState.createLegacyBlock().getBlock() == blockState.getBlock()) {
                        if ((level.dimension() == LevelUtil.returnDimension() || level.dimension() == LevelUtil.destinationDimension()) && !AetherConfig.SERVER.disable_aether_portal.get()) {
                            Optional<AetherPortalShape> optional = AetherPortalShape.findEmptyAetherPortalShape(level, pos, Direction.Axis.X);
                            if (optional.isPresent()) {
                                optional.get().createPortalBlocks();
                                return true;
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public static void tickTime(Level level) {
        if (level.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE) && level instanceof ServerLevel serverLevel) {
            ServerLevelAccessor serverLevelAccessor = (ServerLevelAccessor) serverLevel;
            com.aetherteam.aether.mixin.mixins.common.accessor.LevelAccessor levelAccessor = (com.aetherteam.aether.mixin.mixins.common.accessor.LevelAccessor) level;
            long i = levelAccessor.aether$getLevelData().getGameTime() + 1L;
            serverLevelAccessor.aether$getServerLevelData().setGameTime(i);
            if (serverLevel.getGameRules().get(GameRules.ADVANCE_TIME)) {
                long newTime = serverLevel.getData(AetherDataAttachments.AETHER_TIME).tickTime(level);
                serverLevel.dimensionTypeRegistration().value().defaultClock().ifPresent(clock ->
                        serverLevel.clockManager().setTotalTicks(clock, newTime));
            }
        }
    }

    public static void checkEternalDayConfig(Level level) {
        if (!level.isClientSide() && level.hasData(AetherDataAttachments.AETHER_TIME)) {
            var aetherTime = level.getData(AetherDataAttachments.AETHER_TIME);
            boolean eternalDay = aetherTime.isEternalDay();
            if (AetherConfig.SERVER.disable_eternal_day.get() && eternalDay) {
                aetherTime.setEternalDay(false);
                aetherTime.updateEternalDay(level);
            }
        }
    }

    public static void dimensionTravel(Entity entity, ResourceKey<Level> dimension) {
        if (entity instanceof Player player) {
            if (!player.level().isClientSide()) {
                var aetherPlayer = player.getData(AetherDataAttachments.AETHER_PLAYER);
                if (!AetherConfig.SERVER.spawn_in_aether.get() || !aetherPlayer.canSpawnInAether()) {
                    if (entity.level().getBiome(entity.blockPosition()).is(AetherTags.Biomes.DISPLAY_TRAVEL_TEXT)) {
                        if (entity.level().dimension() == LevelUtil.destinationDimension() && dimension == LevelUtil.returnDimension()) {
                            displayAetherTravel = true;
                            playerLeavingAether = true;
                            PacketDistributor.sendToAllPlayers(new AetherTravelPacket(true));
                            PacketDistributor.sendToAllPlayers(new LeavingAetherPacket(true));
                        } else if (entity.level().dimension() == LevelUtil.returnDimension() && dimension == LevelUtil.destinationDimension()) {
                            displayAetherTravel = true;
                            playerLeavingAether = false;
                            PacketDistributor.sendToAllPlayers(new AetherTravelPacket(true));
                            PacketDistributor.sendToAllPlayers(new LeavingAetherPacket(false));
                        } else {
                            displayAetherTravel = false;
                            PacketDistributor.sendToAllPlayers(new AetherTravelPacket(false));
                        }
                    }
                }
            }
        }
    }

    public static void removePlayerAerbunny(Entity entity) {
        if (entity instanceof Player player) {
            player.getData(AetherDataAttachments.AETHER_PLAYER.get()).removeAerbunny();
        }
    }

    public static void remountPlayerAerbunny(Player player) {
        player.getData(AetherDataAttachments.AETHER_PLAYER.get()).remountAerbunny(player);
    }

    public static void travelling(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (teleportationTimer > 0) {
                ServerGamePacketListenerImplAccessor serverGamePacketListenerImplAccessor = (ServerGamePacketListenerImplAccessor) serverPlayer.connection;
                serverGamePacketListenerImplAccessor.aether$setAboveGroundTickCount(0);
                serverGamePacketListenerImplAccessor.aether$setAboveGroundVehicleTickCount(0);
                teleportationTimer--;
            }
            if (teleportationTimer < 0 || serverPlayer.verticalCollisionBelow) {
                teleportationTimer = 0;
            }
        }
    }

    public static void initializeLevelData(LevelAccessor level) {
        if (level instanceof ServerLevel serverLevel && serverLevel.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            AetherLevelData levelData = new AetherLevelData(serverLevel, serverLevel.getServer().getWorldData(), serverLevel.getServer().getWorldData().overworldData(), serverLevel.getData(AetherDataAttachments.AETHER_TIME).getDayTime());
            ServerLevelAccessor serverLevelAccessor = (ServerLevelAccessor) serverLevel;
            com.aetherteam.aether.mixin.mixins.common.accessor.LevelAccessor levelAccessor = (com.aetherteam.aether.mixin.mixins.common.accessor.LevelAccessor) level;
            serverLevelAccessor.aether$setServerLevelData(levelData);
            levelAccessor.aether$setLevelData(levelData);
        }
    }

    @Nullable
    public static Long finishSleep(LevelAccessor level, long newTime) {
        if (level instanceof ServerLevel serverLevel && serverLevel.dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            var weatherData = serverLevel.getServer().getWeatherData();
            weatherData.setRainTime(0);
            weatherData.setRaining(false);
            weatherData.setThunderTime(0);
            weatherData.setThundering(false);

            long time = newTime + (24000L * AetherTimeAttachment.getTicksPerDayMultiplier());
            return time - time % (long) AetherTimeAttachment.getTicksPerDay();
        }
        return null;
    }

    public static boolean isEternalDay(Player player) {
        if (player.level().dimensionTypeRegistration().is(AetherDimensions.AETHER_DIMENSION_TYPE)) {
            return player.level().getData(AetherDataAttachments.AETHER_TIME).isEternalDay();
        }
        return false;
    }
}
