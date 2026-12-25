// 天境 I 客户端专属桥接类（隔离所有公共类对客户端 API 的直接引用，确保独立服务端安全加载）
package com.aetherteam.aether.client;

import com.aetherteam.aether.client.gui.screen.ValkyrieQueenDialogueScreen;
import com.aetherteam.aether.client.particle.AetherParticleTypes;
import com.aetherteam.aether.client.sound.FadeOutSoundInstance;
import com.aetherteam.aether.entity.monster.dungeon.boss.ValkyrieQueen;
import com.aetherteam.aether.mixin.mixins.client.accessor.I18nAccessor;
import com.aetherteam.aether.mixin.mixins.common.accessor.MinecraftServerAccessor;
import com.aetherteam.aether.perk.types.MoaSkins;
import java.nio.file.Path;
import java.util.Set;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class AetherClientBridge {
    private AetherClientBridge() {}

    public static void playPortalAmbientSound(BlockPos pos, RandomSource random) {
        Minecraft.getInstance().getSoundManager().play(new FadeOutSoundInstance(
                AetherSoundEvents.BLOCK_AETHER_PORTAL_AMBIENT.get(),
                SoundSource.BLOCKS,
                0.5F,
                random.nextFloat() * 0.4F + 0.8F,
                RandomSource.create(random.nextLong()),
                false,
                0,
                SoundInstance.Attenuation.LINEAR,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                false
        ));
    }

    public static void animateDoorwayBlock(Block block, BlockState state, boolean invisible, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode != null && minecraft.gameMode.getPlayerMode() == GameType.CREATIVE && minecraft.player != null && minecraft.level != null) {
            ItemStack itemStack = minecraft.player.getMainHandItem();
            Item item = itemStack.getItem();
            if (item instanceof BlockItem blockItem) {
                if (blockItem.getBlock() == block && invisible) {
                    minecraft.level.addParticle(AetherParticleTypes.BOSS_DOORWAY_BLOCK.get(), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    public static void openValkyrieQueenDialogue(ValkyrieQueen queen) {
        Minecraft.getInstance().setScreen(new ValkyrieQueenDialogueScreen(queen));
    }

    public static boolean consumeInvisibilityToggleClick() {
        return AetherKeys.INVISIBILITY_TOGGLE.consumeClick();
    }

    public static boolean i18nExists(String key) {
        return I18n.exists(key);
    }

    public static boolean isLocalPlayer(Player player) {
        return player instanceof LocalPlayer;
    }

    public static boolean canUnlockLevel(Path basePath) {
        if (Minecraft.getInstance().screen != null && Minecraft.getInstance().screen instanceof SelectWorldScreen && Minecraft.getInstance().getSingleplayerServer() != null) {
            return basePath.getFileName().toString().equals(((MinecraftServerAccessor) Minecraft.getInstance().getSingleplayerServer()).aether$getStorageSource().getLevelId());
        }
        return false;
    }

    public static boolean checkAdvancementRoot(AdvancementHolder holder, Identifier root) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            for (AdvancementHolder current = holder; current != null && current.value().parent().isPresent(); current = player.connection.getAdvancements().get(current.value().parent().get())) {
                if (current.id().equals(root)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void registerClientMoaSkins() {
        if (Minecraft.getInstance().level != null) {
            MoaSkins.registerMoaSkins(Minecraft.getInstance().level);
        }
    }

    public static Set<String> getLanguageDataKeys() {
        return I18nAccessor.aether$getLanguage().getLanguageData().keySet();
    }
}
