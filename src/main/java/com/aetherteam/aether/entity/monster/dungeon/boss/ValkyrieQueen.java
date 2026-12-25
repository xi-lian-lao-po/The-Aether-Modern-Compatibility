// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：entity/monster/dungeon/boss/ValkyrieQueen.java）
package com.aetherteam.aether.entity.monster.dungeon.boss;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.client.AetherClientBridge;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.data.resources.registries.AetherStructures;
import com.aetherteam.aether.entity.AetherBossMob;
import com.aetherteam.aether.entity.AetherEntityTypes;
import com.aetherteam.aether.entity.NpcDialogue;
import com.aetherteam.aether.entity.ai.goal.NpcDialogueGoal;
import com.aetherteam.aether.entity.monster.dungeon.AbstractValkyrie;
import com.aetherteam.aether.entity.projectile.crystal.ThunderCrystal;
import com.aetherteam.aether.event.AetherEventDispatch;
import com.aetherteam.aether.item.AetherItems;
import com.aetherteam.aether.network.packet.clientbound.BossInfoPacket;
import com.aetherteam.aether.network.packet.clientbound.QueenDialoguePacket;
import com.aetherteam.aether.network.packet.serverbound.NpcPlayerInteractPacket;
import com.aetherteam.aether.compat.nitrogen.entity.BossRoomTracker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.tuple.Pair;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public class ValkyrieQueen extends AbstractValkyrie implements AetherBossMob<ValkyrieQueen>, NpcDialogue, IEntityWithComplexSpawn {
    private static final EntityDataAccessor<Boolean> DATA_IS_READY = SynchedEntityData.defineId(ValkyrieQueen.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Component> DATA_BOSS_NAME = SynchedEntityData.defineId(ValkyrieQueen.class, EntityDataSerializers.COMPONENT);
    private static final Music VALKYRIE_QUEEN_MUSIC = new Music(AetherSoundEvents.MUSIC_BOSS_VALKYRIE_QUEEN, 0, 0, true);
    public static final Map<Block, Function<BlockState, BlockState>> DUNGEON_BLOCK_CONVERSIONS = new HashMap<>(Map.ofEntries(
        Map.entry(AetherBlocks.LOCKED_ANGELIC_STONE.get(), (blockState) -> AetherBlocks.ANGELIC_STONE.get().defaultBlockState()),
        Map.entry(AetherBlocks.TRAPPED_ANGELIC_STONE.get(), (blockState) -> AetherBlocks.ANGELIC_STONE.get().defaultBlockState()),
        Map.entry(AetherBlocks.LOCKED_LIGHT_ANGELIC_STONE.get(), (blockState) -> AetherBlocks.LIGHT_ANGELIC_STONE.get().defaultBlockState()),
        Map.entry(AetherBlocks.TRAPPED_LIGHT_ANGELIC_STONE.get(), (blockState) -> AetherBlocks.LIGHT_ANGELIC_STONE.get().defaultBlockState()),
        Map.entry(AetherBlocks.BOSS_DOORWAY_ANGELIC_STONE.get(), (blockState) -> Blocks.AIR.defaultBlockState()),
        Map.entry(AetherBlocks.TREASURE_DOORWAY_ANGELIC_STONE.get(), (blockState) -> AetherBlocks.SKYROOT_TRAPDOOR.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, blockState.getValue(HorizontalDirectionalBlock.FACING)))
    ));

    private final ServerBossEvent bossFight;
    @Nullable
    private BossRoomTracker<ValkyrieQueen> dungeon;
    @Nullable
    private AABB dungeonBounds;

    @Nullable
    private Player conversingPlayer;

    public ValkyrieQueen(EntityType<? extends ValkyrieQueen> type, Level level) {
        super(type, level);
        this.bossFight = (ServerBossEvent) new ServerBossEvent(this.getUUID(), this.getBossName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS).setPlayBossMusic(true);
        this.setBossFight(false);
        this.xpReward = XP_REWARD_BOSS;
        this.setPersistenceRequired();
    }

    @Override
    @SuppressWarnings("deprecation")
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
        this.setBossName(BossNameGenerator.generateValkyrieName(this.getRandom()));

        if (reason == EntitySpawnReason.STRUCTURE) {
            StructureManager manager = level.getLevel().structureManager();
            manager.registryAccess().lookup(Registries.STRUCTURE).ifPresent(registry -> {
                    Structure temple = registry.getValue(AetherStructures.SILVER_DUNGEON);
                    if (temple != null) {
                        StructureStart start = manager.getStructureAt(this.blockPosition(), temple);
                        if (start != StructureStart.INVALID_START) {
                            BoundingBox box = start.getBoundingBox();
                            AABB dungeonBounds = new AABB(box.minX(), box.minY(), box.minZ(), box.maxX() + 1, box.maxY() + 1, box.maxZ() + 1);
                            this.setDungeonBounds(dungeonBounds);
                        }
                    }
                }
            );
        }
        return spawnData;
    }

    @Override
    public void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new NpcDialogueGoal<>(this));
        this.goalSelector.addGoal(1, new GetUnstuckGoal(this));
        this.goalSelector.addGoal(2, new ThunderCrystalAttackGoal(this, 450, 28.0F));
        this.goalSelector.addGoal(3, new LungeGoal(this, 0.65, 0));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (livingEntity, level) -> this.isBossFight()));
    }

    public static AttributeSupplier.Builder createMobAttributes() {
        return AbstractValkyrie.createAttributes()
                .add(Attributes.FOLLOW_RANGE, 28.0)
                .add(Attributes.ATTACK_DAMAGE, 13.5)
                .add(Attributes.MAX_HEALTH, 500.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_IS_READY, false);
        builder.define(DATA_BOSS_NAME, Component.literal("Valkyrie Queen"));
    }

    @Override
    public void tick() {
        super.tick();
        this.breakBlocks();
        this.evaporate();
        double motionY = this.getDeltaMovement().y();
        if (!this.onGround() && Math.abs(motionY - this.lastMotionY) > 0.07 && Math.abs(motionY - this.lastMotionY) < 0.09) {
            this.setDeltaMovement(this.getDeltaMovement().add(0, 0.055, 0));
        }
    }

    private void breakBlocks() {
        LivingEntity target = this.getTarget();
        if (this.level() instanceof ServerLevel serverLevel) {
            if (target != null) {
                if (EventHooks.canEntityGrief(serverLevel, this)) {
                    for (int i = 0; i < 2; i++) {
                        Vec3i vector = i == 0 ? this.getMotionDirection().getUnitVec3i() : Vec3i.ZERO;
                        BlockPos upperPosition = BlockPos.containing(this.getEyePosition()).offset(vector);
                        BlockPos lowerPosition = this.blockPosition().offset(vector);
                        BlockState upperState = this.level().getBlockState(upperPosition);
                        BlockState lowerState = this.level().getBlockState(lowerPosition);
                        if (this.isBreakable(upperState)
                                && (upperState.getShape(this.level(), upperPosition).equals(Shapes.block()) || !upperState.getCollisionShape(this.level(), upperPosition).isEmpty())
                                && (this.getDungeon() == null || this.getDungeon().roomBounds().contains(upperPosition.getCenter()))) {
                            this.level().destroyBlock(upperPosition, true, this);
                            this.swing(InteractionHand.MAIN_HAND);
                        } else if (this.isBreakable(lowerState)
                                && (lowerState.getShape(this.level(), lowerPosition).equals(Shapes.block()) || !lowerState.getCollisionShape(this.level(), lowerPosition).isEmpty())
                                && (this.getDungeon() == null || this.getDungeon().roomBounds().contains(lowerPosition.getCenter()))) {
                            this.level().destroyBlock(lowerPosition, true, this);
                            this.swing(InteractionHand.MAIN_HAND);
                        }
                    }
                }
            }
        }
    }

    private boolean isBreakable(BlockState blockState) {
        return !blockState.isAir() && !blockState.is(AetherTags.Blocks.VALKYRIE_QUEEN_UNBREAKABLE) && blockState.getBlock().defaultDestroyTime() >= 0.0F && blockState.getBlock().defaultDestroyTime() < 100.0F;
    }

    private void evaporate() {
        Pair<BlockPos, BlockPos> minMax = this.getDefaultBounds(this);
        AetherBossMob.super.evaporate(this, minMax.getLeft(), minMax.getRight(), (blockState) -> !blockState.is(AetherTags.Blocks.VALKYRIE_QUEEN_UNBREAKABLE));
    }

    @Override
    public void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        this.bossFight.setProgress(this.getHealth() / this.getMaxHealth());
        this.trackDungeon();
    }

    @Override
    protected boolean teleportAroundTarget(Entity target) {
        Vec2 targetVec = new Vec2((this.getRandom().nextFloat() - 0.5F), (this.getRandom().nextFloat() - 0.5F)).normalized();
        double x = target.getX() + targetVec.x * 7;
        double y = target.getY();
        double z = target.getZ() + targetVec.y * 7;
        if (this.getDungeon() != null) {
            AABB room = this.getDungeon().roomBounds();
            x = Mth.clamp(x, room.minX + 1, room.maxX - 1);
            y = Mth.clamp(y, room.minY + 1, room.maxY - 1);
            z = Mth.clamp(z, room.minZ + 1, room.maxZ - 1);
        }
        return this.teleport(x, y, z);
    }

    protected void teleportUnstuck(Entity target) {
        this.teleport(target.getX(), target.getY(), target.getZ());
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND) {
            if (!this.isBossFight() && !this.level().isClientSide()) {
                if (!this.isReady()) {
                    this.lookAt(player, 180.0F, 180.0F);
                    if (player instanceof ServerPlayer serverPlayer) {
                        if (this.getConversingPlayer() == null) {
                            this.playSound(this.getInteractSound(), 1.0F, this.getVoicePitch());
                            PacketDistributor.sendToPlayer(serverPlayer, new QueenDialoguePacket(this.getId()));
                            this.setConversingPlayer(serverPlayer);
                        }
                    }
                } else {
                    this.chatWithNearby(Component.translatable("gui.aether.queen.dialog.ready"), true);
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void openDialogueScreen() {
        if (this.level().isClientSide()) {
            AetherClientBridge.openValkyrieQueenDialogue(this);
        }
    }

    @Override
    public void handleNpcInteraction(Player player, byte interactionID) {
        switch (interactionID) {
            case 0:
                this.chat(player, Component.translatable("gui.aether.queen.dialog.answer"), true);
                break;
            case 1:
                if (this.level().getDifficulty() == Difficulty.PEACEFUL) {
                    this.chat(player, Component.translatable("gui.aether.queen.dialog.peaceful"), true);
                } else {
                    if (player.getInventory().countItem(AetherItems.VICTORY_MEDAL.get()) >= 10) {
                        this.readyUp();
                        int count = 10;
                        for (ItemStack item : player.inventoryMenu.getItems()) {
                            if (item.is(AetherItems.VICTORY_MEDAL.get())) {
                                if (item.getCount() > count) {
                                    item.shrink(count);
                                    break;
                                } else {
                                    count -= item.getCount();
                                    item.setCount(0);
                                }
                            }
                            if (count <= 0) break;
                        }
                    } else {
                        this.chat(player, Component.translatable("gui.aether.queen.dialog.no_medals"), true);
                    }
                }
                break;
            case 2:
                this.chat(player, Component.translatable("gui.aether.queen.dialog.deny_fight"), true);
                break;
            case 3:
            default:
                this.chat(player, Component.translatable("gui.aether.queen.dialog.goodbye"), true);
                break;
        }
        this.setConversingPlayer(null);
    }

    public void readyUp() {
        MutableComponent message = Component.translatable("gui.aether.queen.dialog.begin");
        this.chatWithNearby(message, true);
        this.setReady(true);
    }

    protected void chatWithNearby(Component message, boolean sound) {
        AABB room = this.dungeon == null ? this.getBoundingBox().inflate(16) : this.dungeon.roomBounds();
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.getEntitiesOfClass(Player.class, room, player -> NON_COMBAT.test(serverLevel, this, player)).forEach(player -> this.chat(player, message, sound));
        }
    }

    @Override
    protected void chat(Player player, Component message, boolean sound) {
        player.sendSystemMessage(Component.literal("[").append(this.getBossName().copy().withStyle(ChatFormatting.YELLOW)).append("]: ").append(message));
        this.playSound(this.getInteractSound(), 1.0F, this.getVoicePitch());
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.hurtServer(level, source, amount);
        }
        if (this.isReady()) {
            if (source.getEntity() instanceof LivingEntity attacker && this.level().getDifficulty() != Difficulty.PEACEFUL) {
                if (this.getDungeon() == null || this.getDungeon().isPlayerWithinRoomInterior(attacker)) {
                    if (super.hurtServer(level, source, amount) && this.getHealth() > 0) {
                        if (!this.isBossFight()) {
                            this.chatWithNearby(Component.translatable("gui.aether.queen.dialog.fight"), false);
                            this.setHealth(this.getMaxHealth());
                            this.setBossFight(true);
                            if (this.getDungeon() != null) {
                                this.closeRoom();
                            }
                            AetherEventDispatch.onBossFightStart(this, this.getDungeon());
                        }
                        return true;
                    }
                } else {
                    if (attacker instanceof ServerPlayer player) {
                        this.displayTooFarMessage(player);
                        return false;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity entity) {
        boolean result = super.doHurtTarget(level, entity);
        if (entity instanceof ServerPlayer player && player.getHealth() <= 0) {
            this.chat(player, Component.translatable("gui.aether.queen.dialog.playerdeath"), true);
        }
        return result;
    }

    @Override
    public void reset() {
        this.setBossFight(false);
        this.setTarget(null);
        if (this.getDungeon() != null) {
            this.openRoom();
        }
        AetherEventDispatch.onBossFightStop(this, this.getDungeon());
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide()) {
            this.bossFight.setProgress(this.getHealth() / this.getMaxHealth());
            this.chatWithNearby(Component.translatable("gui.aether.queen.dialog.defeated"), false);
            this.spawnExplosionParticles();
            if (this.getDungeon() != null) {
                this.getDungeon().grantAdvancements(source);
                this.tearDownRoom();
            }
        }
        super.die(source);
    }

    @Override
    public void tearDownRoom() {
        for (BlockPos pos : BlockPos.betweenClosed((int) this.dungeonBounds.minX, (int) this.dungeonBounds.minY, (int) this.dungeonBounds.minZ, (int) this.dungeonBounds.maxX, (int) this.dungeonBounds.maxY, (int) this.dungeonBounds.maxZ)) {
            BlockState state = this.level().getBlockState(pos);
            BlockState newState = this.convertBlock(this.level(), pos, state);
            if (newState != null) {
                this.level().setBlock(pos, newState, 1 | 2);
            }
        }
    }

    @Override
    public void checkDespawn() {
    }

    @Nullable
    @Override
    public BlockState convertBlock(Level level, BlockPos blockPos, BlockState state) {
        return DUNGEON_BLOCK_CONVERSIONS.getOrDefault(state.getBlock(), (blockState) -> null).apply(state);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        PacketDistributor.sendToPlayer(player, new BossInfoPacket.Display(this.bossFight.getId(), this.getId()));
        if (this.getDungeon() == null || this.getDungeon().isPlayerTracked(player)) {
            this.bossFight.addPlayer(player);
            AetherEventDispatch.onBossFightPlayerAdd(this, this.getDungeon(), player);
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        PacketDistributor.sendToPlayer(player, new BossInfoPacket.Remove(this.bossFight.getId(), this.getId()));
        this.bossFight.removePlayer(player);
        AetherEventDispatch.onBossFightPlayerRemove(this, this.getDungeon(), player);
    }

    @Override
    public void onDungeonPlayerAdded(@Nullable Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            this.bossFight.addPlayer(serverPlayer);
            AetherEventDispatch.onBossFightPlayerAdd(this, this.getDungeon(), serverPlayer);
        }
    }

    @Override
    public void onDungeonPlayerRemoved(@Nullable Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            this.bossFight.removePlayer(serverPlayer);
            AetherEventDispatch.onBossFightPlayerRemove(this, this.getDungeon(), serverPlayer);
        }
    }

    public boolean isReady() {
        return this.getEntityData().get(DATA_IS_READY);
    }

    public void setReady(boolean ready) {
        this.getEntityData().set(DATA_IS_READY, ready);
    }

    @Override
    public Component getBossName() {
        return this.getEntityData().get(DATA_BOSS_NAME);
    }

    @Override
    public void setBossName(Component component) {
        this.getEntityData().set(DATA_BOSS_NAME, component);
        this.bossFight.setName(component);
    }

    @Nullable
    @Override
    public BossRoomTracker<ValkyrieQueen> getDungeon() {
        return this.dungeon;
    }

    @Override
    public void setDungeon(@Nullable BossRoomTracker<ValkyrieQueen> dungeon) {
        this.dungeon = dungeon;
        if (this.dungeonBounds == null) {
            this.dungeonBounds = dungeon.roomBounds();
        }
    }

    @Override
    public boolean isBossFight() {
        return this.bossFight.isVisible();
    }

    @Override
    public void setBossFight(boolean isFighting) {
        this.bossFight.setVisible(isFighting);
    }

    @Nullable
    @Override
    public Identifier getBossBarTexture() {
        return Identifier.fromNamespaceAndPath(Aether.MODID, "boss_bar/valkyrie_queen");
    }

    @Nullable
    @Override
    public Identifier getBossBarBackgroundTexture() {
        return Identifier.fromNamespaceAndPath(Aether.MODID, "boss_bar/valkyrie_queen_background");
    }

    @Nullable
    @Override
    public Music getBossMusic() {
        return VALKYRIE_QUEEN_MUSIC;
    }

    public void setDungeonBounds(@Nullable AABB dungeonBounds) {
        this.dungeonBounds = dungeonBounds;
    }

    @Nullable
    @Override
    public Player getConversingPlayer() {
        return this.conversingPlayer;
    }

    @Override
    public void setConversingPlayer(@Nullable Player player) {
        this.conversingPlayer = player;
    }

    @Override
    public void setCustomName(@Nullable Component pName) {
        super.setCustomName(pName);
        if (pName != null) {
            this.setBossName(pName);
        }
    }

    protected SoundEvent getInteractSound() {
        return AetherSoundEvents.ENTITY_VALKYRIE_QUEEN_INTERACT.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return AetherSoundEvents.ENTITY_VALKYRIE_QUEEN_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return AetherSoundEvents.ENTITY_VALKYRIE_QUEEN_DEATH.get();
    }

    @Override
    public boolean isAffectedByFluids() {
        return this.jumping;
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        this.addBossSaveData(output);
        if (this.dungeonBounds != null) {
            output.putDouble("DungeonBoundsMinX", this.dungeonBounds.minX);
            output.putDouble("DungeonBoundsMinY", this.dungeonBounds.minY);
            output.putDouble("DungeonBoundsMinZ", this.dungeonBounds.minZ);
            output.putDouble("DungeonBoundsMaxX", this.dungeonBounds.maxX);
            output.putDouble("DungeonBoundsMaxY", this.dungeonBounds.maxY);
            output.putDouble("DungeonBoundsMaxZ", this.dungeonBounds.maxZ);
        }
        output.putBoolean("Ready", this.isReady());
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.readBossSaveData(input);
        if (!Double.isNaN(input.getDoubleOr("DungeonBoundsMinX", Double.NaN))) {
            double minX = input.getDoubleOr("DungeonBoundsMinX", 0.0);
            double minY = input.getDoubleOr("DungeonBoundsMinY", 0.0);
            double minZ = input.getDoubleOr("DungeonBoundsMinZ", 0.0);
            double maxX = input.getDoubleOr("DungeonBoundsMaxX", 0.0);
            double maxY = input.getDoubleOr("DungeonBoundsMaxY", 0.0);
            double maxZ = input.getDoubleOr("DungeonBoundsMaxZ", 0.0);
            this.dungeonBounds = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        }
        this.setReady(input.getBooleanOr("Ready", this.isReady()));
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer) {
        this.writeBossSpawnData(buffer);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf additionalData) {
        this.readBossSpawnData(additionalData);
    }

    public static class ThunderCrystalAttackGoal extends Goal {
        private final Mob mob;
        private final int attackInterval;
        private final float attackRadius;
        private int attackTime = 0;

        public ThunderCrystalAttackGoal(Mob mob, int attackInterval, float attackRadius) {
            this.mob = mob;
            this.attackInterval = attackInterval;
            this.attackRadius = attackRadius;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.mob.getTarget();
            if (target != null && target.isAlive()) {
                return this.mob.level().getDifficulty() != Difficulty.PEACEFUL;
            } else {
                return false;
            }
        }

        @Override
        public void tick() {
            if (this.mob.getTarget() != null) {
                double distance = this.mob.distanceTo(this.mob.getTarget());
                if (distance < this.attackRadius) {
                    if (++this.attackTime >= this.attackInterval) {
                        ThunderCrystal thunderCrystal = new ThunderCrystal(AetherEntityTypes.THUNDER_CRYSTAL.get(), this.mob.level(), this.mob, this.mob.getTarget());
                        this.mob.level().addFreshEntity(thunderCrystal);
                        this.attackTime = this.mob.getRandom().nextInt(40);
                    }
                }
            }
        }

        public boolean requiresUpdateEveryTick() {
            return true;
        }
    }

    public static class GetUnstuckGoal extends Goal {
        private final ValkyrieQueen valkyrie;
        protected int stuckTimer;

        public GetUnstuckGoal(ValkyrieQueen valkyrie) {
            this.valkyrie = valkyrie;
        }

        @Override
        public boolean canUse() {
            Entity target = this.valkyrie.getTarget();
            if (target == null) {
                return false;
            } else if (target.getY() > this.valkyrie.getY()) {
                if (this.stuckTimer++ >= 75) {
                    this.stuckTimer = 0;
                    return true;
                }
            } else {
                this.stuckTimer = 0;
            }
            return false;
        }

        @Override
        public void start() {
            if (this.valkyrie.getTarget() != null) {
                this.valkyrie.teleportUnstuck(this.valkyrie.getTarget());
            }
        }
    }
}
