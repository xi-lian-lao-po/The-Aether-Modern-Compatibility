// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/perks/MoaSkinsScreen.java）
package com.aetherteam.aether.client.gui.screen.perks;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.client.gui.component.skins.ChangeSkinButton;
import com.aetherteam.aether.client.gui.component.skins.PatreonButton;
import com.aetherteam.aether.client.gui.component.skins.RefreshButton;
import com.aetherteam.aether.data.resources.registries.AetherMoaTypes;
import com.aetherteam.aether.entity.AetherEntityTypes;
import com.aetherteam.aether.entity.passive.Moa;
import com.aetherteam.aether.network.packet.serverbound.ServerMoaSkinPacket;
import com.aetherteam.aether.perk.CustomizationsOptions;
import com.aetherteam.aether.perk.data.ClientMoaSkinPerkData;
import com.aetherteam.aether.perk.types.MoaData;
import com.aetherteam.aether.perk.types.MoaSkins;
import com.aetherteam.aether.compat.nitrogen.api.users.User;
import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import com.aetherteam.aether.compat.nitrogen.network.packet.serverbound.TriggerUpdateInfoPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.util.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MoaSkinsScreen extends Screen {
    public static final Identifier MOA_SKINS_GUI = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/perks/skins/skins.png");
    public static final Identifier LOCK_SPRITE = Identifier.fromNamespaceAndPath(Aether.MODID, "skins/lock");
    public static final Identifier SLOT_SELECTED_SPRITE = Identifier.fromNamespaceAndPath(Aether.MODID, "skins/slot_selected");

    public static final WidgetSprites SLOT_WIDGET = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "skins/slot"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/slot_disabled"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/slot_highlighted"));
    public static final WidgetSprites SCROLL_WIDGET = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "skins/scroll"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/scroll_disabled"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/scroll"));
    public static final WidgetSprites PERMANENT_WIDGET = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "skins/permanent"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/permanent_highlighted"));
    public static final WidgetSprites TEMPORARY_WIDGET = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "skins/temporary"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/temporary_highlighted"));

    private static final String PATREON_LINK = "https://www.patreon.com/TheAetherTeam";
    private static final String HELP_LINK = "https://github.com/The-Aether-Team/.github/wiki/Patreon-Guide";

    private final Screen lastScreen;
    private final int imageWidth = 176;
    private final int imageHeight = 184;
    private int leftPos;
    private int topPos;

    private final CustomizationsOptions customizations = CustomizationsOptions.INSTANCE;
    private List<MoaSkins.MoaSkin> moaSkins;
    private List<Float> snapPoints;
    private MoaSkins.MoaSkin selectedSkin;
    private ChangeSkinButton applyButton;
    private ChangeSkinButton removeButton;

    private boolean scrolling;
    private float scrollX;
    private float moaRotation = 0.0F;
    private Moa previewMoa;

    private boolean userConnectionExists = false;

    public MoaSkinsScreen(Screen lastScreen) {
        super(Component.translatable("gui.aether.moa_skins.title"));
        this.lastScreen = lastScreen;
    }

    @Override
    public void init() {
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        User user = UserData.Client.getClientUser();
        this.userConnectionExists = user != null;

        this.moaSkins = List.copyOf(MoaSkins.getMoaSkins().values());

        this.snapPoints = new ArrayList<>();

        int remainingSlots = this.moaSkins.size() - this.maxSlots();
        for (int i = 0; i <= remainingSlots; i++) {
            this.snapPoints.add((this.scrollbarGutterWidth() / remainingSlots) * i);
        }

        if (this.getMinecraft().player != null) {

            UUID uuid = this.getMinecraft().player.getUUID();
            Map<UUID, MoaData> userSkinsData = ClientMoaSkinPerkData.INSTANCE.getClientPerkData();

            if (this.getSelectedSkin() == null) {
                this.selectedSkin = userSkinsData.containsKey(uuid) ? userSkinsData.get(uuid).moaSkin() : this.moaSkins.getFirst();
            }

            this.applyButton = this.addRenderableWidget(new ChangeSkinButton(ChangeSkinButton.ButtonType.APPLY, Button.builder(Component.translatable("gui.aether.moa_skins.button.apply"),
                    (pressed) -> {
                        com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new ServerMoaSkinPacket.Apply(this.getMinecraft().player.getUUID(), new MoaData(this.getMinecraft().player.getData(AetherDataAttachments.AETHER_PLAYER).getLastRiddenMoa(), this.getSelectedSkin())));
                        this.customizations.setMoaSkin(this.getSelectedSkin().getId());
                        this.customizations.save();
                        this.customizations.load();
                    }
            ).bounds((this.leftPos + this.imageWidth) - 20, this.topPos + 13, 7, 7)));

            this.removeButton = this.addRenderableWidget(new ChangeSkinButton(ChangeSkinButton.ButtonType.REMOVE, Button.builder(Component.translatable("gui.aether.moa_skins.button.remove"),
                    (pressed) -> {
                        com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new ServerMoaSkinPacket.Remove(this.getMinecraft().player.getUUID()));
                        this.customizations.setMoaSkin("");
                        this.customizations.save();
                        this.customizations.load();
                    }
            ).bounds((this.leftPos + this.imageWidth) - 20, this.topPos + 22, 7, 7)));

            this.addRenderableWidget(new RefreshButton(Button.builder(Component.literal(""),
                    (pressed) -> {
                        if (RefreshButton.reboundTimer == 0) {
                            com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new TriggerUpdateInfoPacket(this.getMinecraft().player.getId()));
                            RefreshButton.reboundTimer = RefreshButton.reboundMax;
                        }
                    }
            ).bounds(this.leftPos + 7, this.topPos + this.imageHeight - 25, 18, 18).tooltip(Tooltip.create(Component.translatable("gui.aether.moa_skins.button.refresh")))));

            this.addRenderableWidget(new PatreonButton(Button.builder(Component.translatable("gui.aether.moa_skins.button.donate"),
                    (pressed) -> this.getMinecraft().setScreen(new ConfirmLinkScreen((callback) -> {
                        if (callback) {
                            Util.getPlatform().openUri(PATREON_LINK);
                        }
                        this.getMinecraft().setScreen(this);
                    }, PATREON_LINK, true))
            ).bounds(this.leftPos + (this.imageWidth / 2) - (54 / 2), this.topPos + this.imageHeight - 25, 54, 18)));

            this.addRenderableWidget(new PatreonButton(Button.builder(Component.literal("?"),
                    (pressed) -> this.getMinecraft().setScreen(new ConfirmLinkScreen((callback) -> {
                        if (callback) {
                            Util.getPlatform().openUri(HELP_LINK);
                        }
                        this.getMinecraft().setScreen(this);
                    }, HELP_LINK, true))
            ).bounds(this.leftPos + (this.imageWidth / 2) + 63, this.topPos + this.imageHeight - 25, 18, 18).tooltip(Tooltip.create(Component.translatable("gui.aether.moa_skins.button.help"))), true));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
        this.checkUserConnectionStatus();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.extractTransparentBackground(guiGraphics);
        this.renderWindow(guiGraphics);
        this.renderSlots(guiGraphics, mouseX, mouseY);
        this.renderInterface(guiGraphics, mouseX, mouseY, partialTicks);
    }

    private void renderWindow(GuiGraphicsExtractor guiGraphics) {
        User user = UserData.Client.getClientUser();
        Font font = this.getMinecraft().font;
        guiGraphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, MOA_SKINS_GUI, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        Component component = user == null ? Component.translatable("gui.aether.moa_skins.text.donate") : Component.translatable("gui.aether.moa_skins.text.reward");
        int y = (this.topPos + this.imageHeight - 69) + font.wordWrapHeight(component, this.imageWidth - 20);
        for (FormattedCharSequence sequence : font.split(component, this.imageWidth - 20)) {
            guiGraphics.centeredText(font, sequence, this.leftPos + (this.imageWidth / 2), y, 0xFFFFFFFF);
            y += 12;
        }
    }

    private void renderSlots(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (this.getMinecraft().player != null) {
            UUID uuid = this.getMinecraft().player.getUUID();
            Map<UUID, MoaData> userSkinsData = ClientMoaSkinPerkData.INSTANCE.getClientPerkData();
            User user = UserData.Client.getClientUser();

            List<MoaSkins.MoaSkin> visibleSkins = this.moaSkins.size() > this.maxSlots() ? this.moaSkins.subList(this.getSlotOffset(), this.getSlotOffset() + this.maxSlots()) : this.moaSkins;

            int slotIndex = 0;
            for (MoaSkins.MoaSkin skin : visibleSkins) {
                int x = this.leftPos + 7 + (slotIndex * 18);
                int y = (this.topPos + (this.imageHeight / 2)) + 9;

                if (user == null || !skin.getUserPredicate().test(user) || skin == this.getSelectedSkin() || this.getSlotIndex(mouseX, mouseY) == slotIndex) {
                    Identifier location = SLOT_WIDGET.get(user != null && skin.getUserPredicate().test(user), skin == this.getSelectedSkin() || this.getSlotIndex(mouseX, mouseY) == slotIndex);
                    guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, location, x, y, 18, 18);
                }

                if (userSkinsData.containsKey(uuid) && userSkinsData.get(uuid).moaSkin() == skin) {
                    guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, SLOT_SELECTED_SPRITE, x, y, 18, 18);
                }

                guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, skin.getIconLocation(), x + 1, y + 1, 16, 16);

                slotIndex++;
            }
        }
        this.renderScrollbar(guiGraphics);
        this.renderSlotTooltips(guiGraphics, mouseX, mouseY);
    }

    private void renderScrollbar(GuiGraphicsExtractor guiGraphics) {
        int scrollbarTop = (this.topPos + (this.imageHeight / 2)) + 29;
        int scrollbarLeft = this.leftPos + 8;

        Identifier location = SCROLL_WIDGET.get(this.moaSkins.size() > this.maxSlots(), true);
        guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, location, (int) (scrollbarLeft + this.scrollX), scrollbarTop, 13, 6);
    }

    private void renderSlotTooltips(GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        MoaSkins.MoaSkin skin = this.getSkinFromSlot(mouseX, mouseY);
        if (skin != null) {
            Component name = skin.getDisplayName();
            guiGraphics.setTooltipForNextFrame(this.getMinecraft().font, name, (int) mouseX, (int) mouseY);
        }
    }

    private void renderInterface(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        User user = UserData.Client.getClientUser();
        if (user != null && this.getSelectedSkin().getUserPredicate().test(user)) {
            this.applyButton.active = true;
            this.removeButton.active = true;

            if (this.getSelectedSkin().getInfo().lifetime() || user.getCurrentTier() == null || user.getCurrentTierLevel() < this.getSelectedSkin().getInfo().tier().getLevel()) {
                boolean mouseOver = this.isMouseOverIcon(mouseX, mouseY, 8);
                this.renderLifetimeIcon(guiGraphics, mouseOver);
                if (mouseOver) {
                    this.renderTooltip(Component.translatable("gui.aether.moa_skins.tooltip.title.access.lifetime"),
                            Component.translatable("gui.aether.moa_skins.tooltip.lifetime"), guiGraphics, mouseX, mouseY);
                }
            } else if (user.getCurrentTier() != null) {
                boolean mouseOver = this.isMouseOverIcon(mouseX, mouseY, 7);
                this.renderPledgingIcon(guiGraphics, mouseOver);
                if (mouseOver) {
                    this.renderTooltip(Component.translatable("gui.aether.moa_skins.tooltip.title.access.pledging"),
                            Component.translatable("gui.aether.moa_skins.tooltip.pledging", user.getCurrentTier().getDisplayName()), guiGraphics, mouseX, mouseY);
                }
            }
        } else {
            this.applyButton.active = false;
            this.removeButton.active = false;

            guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, LOCK_SPRITE, this.leftPos + 13, this.topPos + 13, 10, 14);

            if (this.getSelectedSkin().getInfo().lifetime()) {
                boolean mouseOver = this.isMouseOverIcon(mouseX, mouseY, 8);
                this.renderLifetimeIcon(guiGraphics, mouseOver);
                if (mouseOver) {
                    this.renderTooltip(Component.translatable("gui.aether.moa_skins.tooltip.title.access.lifetime"),
                            Component.translatable("gui.aether.moa_skins.tooltip.access.lifetime", this.getSelectedSkin().getInfo().tier().getDisplayName()), guiGraphics, mouseX, mouseY);
                }
            } else {
                boolean mouseOver = this.isMouseOverIcon(mouseX, mouseY, 7);
                this.renderPledgingIcon(guiGraphics, mouseOver);
                if (mouseOver) {
                    this.renderTooltip(Component.translatable("gui.aether.moa_skins.tooltip.title.access.pledging"),
                            Component.translatable("gui.aether.moa_skins.tooltip.access.pledging", this.getSelectedSkin().getInfo().tier().getDisplayName()), guiGraphics, mouseX, mouseY);
                }
            }
        }
        this.renderMoa(guiGraphics, partialTicks);
        guiGraphics.centeredText(this.getMinecraft().font, this.getSelectedSkin().getDisplayName(), this.leftPos + (this.imageWidth / 2), this.topPos + 12, 0xFFFFFFFF);
        guiGraphics.centeredText(this.getMinecraft().font, this.getTitle(), this.leftPos + (this.imageWidth / 2), this.topPos - 15, 0xFFFFFFFF);
    }

    private void renderLifetimeIcon(GuiGraphicsExtractor guiGraphics, boolean mouseOver) {
        Identifier location = PERMANENT_WIDGET.get(true, mouseOver);
        guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, location, this.leftPos + 13, (this.topPos + (this.imageHeight / 2)) - 9, 8, 7);
    }

    private void renderPledgingIcon(GuiGraphicsExtractor guiGraphics, boolean mouseOver) {
        Identifier location = TEMPORARY_WIDGET.get(true, mouseOver);
        guiGraphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, location, this.leftPos + 13, (this.topPos + (this.imageHeight / 2)) - 9, 7, 7);
    }

    private boolean isMouseOverIcon(int mouseX, int mouseY, int width) {
        int leftPos = this.leftPos + 13;
        int topPos = (this.topPos + (this.imageHeight / 2)) - 9;
        double mouseXDiff = mouseX - leftPos;
        double mouseYDiff = mouseY - topPos;
        return mouseYDiff <= 7 && mouseYDiff >= 0 && mouseXDiff <= width && mouseXDiff >= 0;
    }

    private void renderTooltip(MutableComponent title, Component description, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        List<FormattedText> formattedTextList = new ArrayList<>();
        formattedTextList.add(title.withStyle(ChatFormatting.GOLD));
        formattedTextList.addAll(this.getMinecraft().font.getSplitter().splitLines(description, this.width / 3, Style.EMPTY));
        guiGraphics.setComponentTooltipForNextFrame(this.getMinecraft().font, formattedTextList, mouseX, mouseY, ItemStack.EMPTY);
    }

    private void renderMoa(GuiGraphicsExtractor guiGraphics, float partialTicks) {
        if (this.getMinecraft().level != null) {
            if (this.getPreviewMoa() == null) {
                Moa moa = AetherEntityTypes.MOA.get().create(this.getMinecraft().level, net.minecraft.world.entity.EntitySpawnReason.EVENT);
                if (moa != null) {
                    moa.generateMoaUUID();
                    moa.setMoaTypeByKey(AetherMoaTypes.BLUE);
                    moa.setSaddled(true);
                    this.previewMoa = moa;
                }
            } else {
                this.moaRotation = Mth.wrapDegrees(Mth.lerp(partialTicks, this.moaRotation, this.moaRotation + 1.0F));
                int startX = this.leftPos + (this.imageWidth / 2);
                int startY = this.topPos + (this.imageHeight / 2);
                renderRotatingEntity(guiGraphics, startX - 300, startY - 135, startX + 300, startY + 65, 27, 0.055F, this.moaRotation, -20.0F, this.getPreviewMoa());
            }
        }
    }

    public static void renderRotatingEntity(GuiGraphicsExtractor guiGraphics, int startX, int startY, int endX, int endY, int scale, float yOffset, float angleXComponent, float angleYComponent, LivingEntity livingEntity) {
        float xAngle = angleXComponent / 20.0F;
        float yAngle = angleYComponent / 20.0F;
        InventoryScreen.renderEntityInInventoryFollowsAngle(guiGraphics, startX, startY, endX, endY, scale, yOffset, xAngle, yAngle, livingEntity);
    }

    private void checkUserConnectionStatus() {
        User user = UserData.Client.getClientUser();
        if (this.getMinecraft().player != null) {
            if (user == null && this.userConnectionExists) {
                com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new ServerMoaSkinPacket.Remove(this.getMinecraft().player.getUUID()));
                this.userConnectionExists = false;
            } else if (user != null && !this.userConnectionExists && MoaSkins.getMoaSkins().get(this.customizations.getMoaSkin()) != null) {
                com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil.sendToServer(new ServerMoaSkinPacket.Apply(this.getMinecraft().player.getUUID(), new MoaData(this.getMinecraft().player.getData(AetherDataAttachments.AETHER_PLAYER).getLastRiddenMoa(), MoaSkins.getMoaSkins().get(this.customizations.getMoaSkin()))));
                this.userConnectionExists = true;
            }
        }
    }

    @Override
    public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dragX, double dragY) {
        if (event.button() == 0) {
            float scrollbarGutterLeft = this.leftPos + 7.0F;
            float scrollbarGutterTop = (this.topPos + (this.imageHeight / 2.0F)) + 29.0F;
            double mouseXDiff = event.x() - scrollbarGutterLeft;
            double mouseYDiff = event.y() - scrollbarGutterTop;
            if (((mouseYDiff <= 6 && mouseYDiff >= 0) || this.scrolling) && mouseXDiff <= 160 && mouseXDiff >= 0) {
                this.scrolling = true;
                this.scrollX = Math.max(0, Math.min((float) mouseXDiff - (this.scrollbarWidth() / 2.0F), this.scrollbarGutterWidth()));
                return true;
            }
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int i = 0;
        int index = this.getSlotOffset();
        if (index != -1) {
            i = index;
        }
        if (scrollY < 0) {
            i = Math.min(i + 1, this.snapPoints.size() - 1);
        } else if (scrollY > 0) {
            i = Math.max(i - 1, 0);
        }
        this.scrollX = this.snapPoints.get(i);
        return true;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        MoaSkins.MoaSkin skin = this.getSkinFromSlot(event.x(), event.y());
        if (skin != null) {
            this.selectedSkin = skin;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Nullable
    private MoaSkins.MoaSkin getSkinFromSlot(double mouseX, double mouseY) {
        int slot = this.getSlotIndex(mouseX, mouseY);
        if (slot != -1) {
            int trueSlot = slot + this.getSlotOffset();
            return this.moaSkins.get(trueSlot);
        }
        return null;
    }

    private int getSlotIndex(double mouseX, double mouseY) {
        int slotLeft = this.leftPos + 7;
        int slotTop = (this.topPos + (this.imageHeight / 2)) + 9;
        double mouseXDiff = mouseX - slotLeft;
        double mouseYDiff = mouseY - slotTop;
        return mouseYDiff <= 18 && mouseYDiff >= 0 && mouseXDiff <= 160 && mouseXDiff >= 0 ? (int) (mouseXDiff / 18) : -1;
    }

    private int getSlotOffset() {
        int offset = 0;
        int index = this.snapPoints.indexOf(this.scrollX);
        if (index != -1) {
            offset = index;
        } else {
            for (int i = 0; i < this.snapPoints.size() - 1; i++) {
                float currentPoint = this.snapPoints.get(i);
                float nextPoint = this.snapPoints.get(i + 1);
                float midway = currentPoint + ((nextPoint - currentPoint) / 2.0F);
                if (this.scrollX > midway && this.scrollX < nextPoint) {
                    offset = i + 1;
                } else if (this.scrollX <= midway && this.scrollX > currentPoint) {
                    offset = i;
                }
            }
        }
        return offset;
    }

    @Override
    public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        this.scrolling = false;
        return super.mouseReleased(event);
    }

    private float scrollbarWidth() {
        return 13.0F;
    }

    private float scrollbarGutterWidth() {
        return 160.0F - this.scrollbarWidth();
    }

    private int maxSlots() {
        return 9;
    }

    @Override
    public void onClose() {
        this.getMinecraft().setScreen(this.lastScreen);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public MoaSkins.MoaSkin getSelectedSkin() {
        return this.selectedSkin;
    }

    public Moa getPreviewMoa() {
        return this.previewMoa;
    }
}
