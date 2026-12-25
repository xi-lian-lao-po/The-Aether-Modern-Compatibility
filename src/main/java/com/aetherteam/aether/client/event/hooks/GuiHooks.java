// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/event/hooks/GuiHooks.java）
package com.aetherteam.aether.client.event.hooks;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.client.AetherKeys;
import com.aetherteam.aether.client.gui.component.inventory.AccessoryButton;
import com.aetherteam.aether.client.gui.component.skins.RefreshButton;
import com.aetherteam.aether.client.gui.screen.inventory.AetherAccessoriesScreen;
import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import com.aetherteam.aether.client.gui.screen.perks.MoaSkinsScreen;
import com.aetherteam.aether.entity.AetherBossMob;
import com.aetherteam.aether.event.hooks.DimensionHooks;
import com.aetherteam.aether.inventory.menu.AetherAccessoriesMenu;
import com.aetherteam.aether.network.packet.serverbound.OpenAccessoriesPacket;
import com.aetherteam.aether.perk.PerkUtil;
import com.aetherteam.aether.compat.nitrogen.api.users.User;
import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Tuple;
import net.minecraft.world.BossEvent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GuiHooks {

    public static final Map<UUID, Integer> BOSS_EVENTS = new HashMap<>();
    private static boolean shouldAddButton = true;
    private static boolean generateTrivia = true;
    @Nullable
    private static Screen lastScreen = null;

    public static boolean isAccessoryButtonEnabled() {
        return !AetherConfig.CLIENT.disable_accessory_button.get() && !AetherConfig.COMMON.use_default_accessories_menu.get();
    }

    @Nullable
    public static AccessoryButton setupAccessoryButton(Screen screen, Tuple<Integer, Integer> offsets) {
        AbstractContainerScreen<?> containerScreen = canCreateAccessoryButtonForScreen(screen);
        if (containerScreen != null) {
            return new AccessoryButton(containerScreen, containerScreen.getGuiLeft() + offsets.getA(), containerScreen.getGuiTop() + offsets.getB(), AetherAccessoriesScreen.ACCESSORIES_BUTTON);
        }
        return null;
    }

    @Nullable
    private static AbstractContainerScreen<?> canCreateAccessoryButtonForScreen(Screen screen) {
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen || (screen instanceof AetherAccessoriesScreen && shouldAddButton)) {
            return (AbstractContainerScreen<?>) screen;
        } else if (screen instanceof AetherAccessoriesScreen) {
            shouldAddButton = true;
        }
        return null;
    }

    @Nullable
    public static GridLayout setupPerksButtons(Screen screen) {
        if (screen instanceof PauseScreen) {
            User user = UserData.Client.getClientUser();
            int x = AetherConfig.CLIENT.layout_perks_x.get();
            int y = AetherConfig.CLIENT.layout_perks_y.get();

            GridLayout gridLayout = new GridLayout();
            gridLayout.defaultCellSetting().padding(58, 4, 4, 0);
            GridLayout.RowHelper rowHelper = gridLayout.createRowHelper(1);

            if (user != null) {
                if (!AetherConfig.CLIENT.disable_skins_button.get() || PerkUtil.hasAnyMoaSkins().test(user)) {
                    createSkinsButton(screen, rowHelper);
                } else {
                    y -= 6;
                }
                if (PerkUtil.hasDeveloperGlow().test(user) || PerkUtil.hasHalo().test(user)) {
                    createCustomizationsButton(screen, rowHelper);
                } else {
                    y -= 6;
                }
            } else {
                y -= 12;
            }

            gridLayout.arrangeElements();
            FrameLayout.alignInRectangle(gridLayout, x, y, screen.width, screen.height, 0.5F, 0.25F);

            return gridLayout;
        }
        return null;
    }

    private static void createSkinsButton(Screen screen, GridLayout.RowHelper rowHelper) {
        ImageButton skinsButton = new ImageButton(0, 0, 20, 20, AetherAccessoriesScreen.SKINS_BUTTON,
                (pressed) -> Minecraft.getInstance().setScreen(new MoaSkinsScreen(screen)),
                Component.translatable("gui.aether.accessories.skins_button"));
        skinsButton.setTooltip(Tooltip.create(Component.translatable("gui.aether.accessories.skins_button")));
        rowHelper.addChild(skinsButton);
    }

    private static void createCustomizationsButton(Screen screen, GridLayout.RowHelper rowHelper) {
        ImageButton customizationButton = new ImageButton(0, 0, 20, 20, AetherAccessoriesScreen.CUSTOMIZATION_BUTTON,
                (pressed) -> Minecraft.getInstance().setScreen(new AetherCustomizationsScreen(screen)),
                Component.translatable("gui.aether.accessories.customization_button"));
        customizationButton.setTooltip(Tooltip.create(Component.translatable("gui.aether.accessories.customization_button")));
        rowHelper.addChild(customizationButton);
    }

    public static void drawTrivia(Screen screen, GuiGraphicsExtractor guiGraphics) {
        generateTrivia(screen);
        if (screen instanceof GenericMessageScreen || screen instanceof LevelLoadingScreen) {
            Component triviaLine = Aether.TRIVIA_READER.getTriviaLine();
            if (triviaLine != null && AetherConfig.STARTUP.enable_trivia.get()) {
                Font font = Minecraft.getInstance().font;
                int y = (screen.height - 7) - font.wordWrapHeight(triviaLine, screen.width);
                for (FormattedCharSequence sequence : font.split(triviaLine, screen.width)) {
                    guiGraphics.centeredText(font, sequence, screen.width / 2, y, 0xFFFFFF99);
                    y += 9;
                }
            }
        }
        if ((screen instanceof TitleScreen && !(lastScreen instanceof TitleScreen)) || (screen instanceof PauseScreen && !(lastScreen instanceof PauseScreen))) {
            if (!Aether.TRIVIA_READER.getTrivia().isEmpty()) {
                Aether.TRIVIA_READER.randomizeTriviaIndex();
            }
        }
        lastScreen = screen;
    }

    private static void generateTrivia(Screen screen) {
        if (screen instanceof TitleScreen) {
            if (generateTrivia) {
                if (Aether.TRIVIA_READER.getTrivia().isEmpty()) {
                    Aether.TRIVIA_READER.generateTriviaList();
                    generateTrivia = false;
                }
            }
        } else if (screen instanceof LevelLoadingScreen) {
            if (generateTrivia) {
                if (Aether.TRIVIA_READER.getTrivia().isEmpty()) {
                    Aether.TRIVIA_READER.generateTriviaList();
                    generateTrivia = false;
                }
            }
        }
    }

    public static void drawAetherTravelMessage(Screen screen, GuiGraphicsExtractor guiGraphics) {
        if (screen instanceof LevelLoadingScreen || screen instanceof ProgressScreen) {
            if (Minecraft.getInstance().player != null) {
                if (DimensionHooks.displayAetherTravel) {
                    if (DimensionHooks.playerLeavingAether) {
                        guiGraphics.centeredText(screen.getMinecraft().font, Component.translatable("gui.aether.descending"), screen.width / 2, AetherConfig.CLIENT.portal_text_y.get(), 0xFFFFFFFF);
                    } else {
                        guiGraphics.centeredText(screen.getMinecraft().font, Component.translatable("gui.aether.ascending"), screen.width / 2, AetherConfig.CLIENT.portal_text_y.get(), 0xFFFFFFFF);
                    }
                }
            }
        } else {
            DimensionHooks.displayAetherTravel = false;
        }
    }

    public static void handlePatreonRefreshRebound() {
        if (RefreshButton.reboundTimer > 0) {
            RefreshButton.reboundTimer--;
        }
        if (RefreshButton.reboundTimer < 0) {
            RefreshButton.reboundTimer = 0;
        }
    }

    public static void openAccessoryMenu() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.getOverlay() == null && minecraft.screen == null) {
            if (!AetherConfig.CLIENT.disable_accessory_button.get() && AetherKeys.OPEN_ACCESSORY_INVENTORY.consumeClick()) {
                if (minecraft.gameMode != null && minecraft.gameMode.isServerControlledInventory()) {
                    minecraft.player.sendOpenInventory();
                } else {
                    com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new OpenAccessoriesPacket(ItemStack.EMPTY));
                    shouldAddButton = false;
                }
            }
        }
    }

    public static void closeContainerMenu(int key, int action) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof AbstractContainerScreen<?> abstractContainerScreen) {
            if (!AetherConfig.CLIENT.disable_accessory_button.get() && AetherKeys.OPEN_ACCESSORY_INVENTORY.getKey().getValue() == key && (action == InputConstants.PRESS || action == InputConstants.REPEAT)) {
                abstractContainerScreen.onClose();
            }
        }
    }

    public static void drawBossHealthBar(GuiGraphicsExtractor guiGraphics, int x, int y, LerpingBossEvent bossEvent) {
        int entityID = BOSS_EVENTS.get(bossEvent.getId());
        if (Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(entityID) instanceof AetherBossMob<?> aetherBossMob) {
            drawBar(guiGraphics, x + 2, y + 2, bossEvent, aetherBossMob);
            Component component = bossEvent.getName();
            int nameLength = Minecraft.getInstance().font.width(component);
            int nameX = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2 - nameLength / 2;
            int nameY = y - 9;
            guiGraphics.text(Minecraft.getInstance().font, component, nameX, nameY, 0xFFFFFFFF);
        }
    }

    public static void drawBar(GuiGraphicsExtractor guiGraphics, int x, int y, BossEvent bossEvent, AetherBossMob<?> aetherBossMob) {
        if (aetherBossMob.getBossBarBackgroundTexture() != null && aetherBossMob.getBossBarTexture() != null) {
            x -= 37;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, aetherBossMob.getBossBarBackgroundTexture(), 256, 16, 0, 0, x, y, 256, 16);
            int health = (int) (bossEvent.getProgress() * 256.0F);
            if (health > 0) {
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, aetherBossMob.getBossBarTexture(), 256, 16, 0, 0, x, y, health, 16);
            }
        }
    }

    public static boolean isAetherBossBar(UUID uuid) {
        return BOSS_EVENTS.containsKey(uuid);
    }
}
