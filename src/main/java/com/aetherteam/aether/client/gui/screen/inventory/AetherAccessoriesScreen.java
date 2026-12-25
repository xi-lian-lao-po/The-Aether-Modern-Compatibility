// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/gui/screen/inventory/AetherAccessoriesScreen.java）
package com.aetherteam.aether.client.gui.screen.inventory;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.client.AetherKeys;
import com.aetherteam.aether.client.gui.screen.perks.AetherCustomizationsScreen;
import com.aetherteam.aether.client.gui.screen.perks.MoaSkinsScreen;
import com.aetherteam.aether.compat.nitrogen.api.users.User;
import com.aetherteam.aether.compat.nitrogen.api.users.UserData;
import com.aetherteam.aether.compat.nitrogen.attachment.AttachmentUtil;
import com.aetherteam.aether.inventory.menu.AetherAccessoriesMenu;
import com.aetherteam.aether.inventory.menu.slot.AccessorySlot;
import com.aetherteam.aether.mixin.mixins.client.accessor.ScreenAccessor;
import com.aetherteam.aether.network.packet.serverbound.ClearItemPacket;
import com.aetherteam.aether.perk.PerkUtil;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.CraftingRecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Tuple;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 天境经典饰品界面（26.1.2 基于 Curios 槽位与原版配方书组件实现）。
 */
public class AetherAccessoriesScreen extends AbstractContainerScreen<AetherAccessoriesMenu> implements RecipeUpdateListener {
    public static final WidgetSprites ACCESSORIES_BUTTON = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "inventory/accessories_button"), Identifier.fromNamespaceAndPath(Aether.MODID, "inventory/accessories_button_highlighted"));
    public static final WidgetSprites SKINS_BUTTON = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "skins/skins_button"), Identifier.fromNamespaceAndPath(Aether.MODID, "skins/skins_button_highlighted"));
    public static final WidgetSprites CUSTOMIZATION_BUTTON = new WidgetSprites(Identifier.fromNamespaceAndPath(Aether.MODID, "customization/customization_button"), Identifier.fromNamespaceAndPath(Aether.MODID, "customization/customization_button_highlighted"));

    private static final Identifier ACCESSORIES_INVENTORY = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/inventory/accessories.png");
    private static final Identifier ACCESSORIES_INVENTORY_CREATIVE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/gui/inventory/accessories_creative.png");

    private static final SimpleContainer DESTROY_ITEM_CONTAINER = new SimpleContainer(1);
    private final Map<AccessorySlot, RenderToggleButton> cosmeticButtons = new LinkedHashMap<>();
    private final CraftingRecipeBookComponent recipeBookComponent;
    private final EffectsInInventory effects;
    private boolean widthTooNarrow;
    private boolean buttonClicked;
    private boolean isRenderButtonHovered;
    @Nullable
    private Slot destroyItemSlot;
    private int nukeCoolDown = 0;

    public AetherAccessoriesScreen(AetherAccessoriesMenu accessoriesMenu, Inventory playerInventory, Component title) {
        super(accessoriesMenu, playerInventory, title, playerInventory.player.isCreative() ? 194 : 176, 166);
        this.recipeBookComponent = new CraftingRecipeBookComponent(accessoriesMenu);
        this.effects = new EffectsInInventory(this);
    }

    @Override
    public void init() {
        super.init();
        this.widthTooNarrow = this.width < 379;
        this.getRecipeBookComponent().init(this.width, this.height, this.getMinecraft(), this.widthTooNarrow);
        this.updateScreenPosition();
        this.addWidget(this.getRecipeBookComponent());
        this.setInitialFocus(this.getRecipeBookComponent());

        if (this.getMinecraft().player != null && this.getRecipeBookComponent().isVisible()) {
            this.getRecipeBookComponent().toggleVisibility();
            this.updateScreenPosition();
        }

        this.addRenderableWidget(new ImageButton(this.getGuiLeft() + 142, this.height / 2 - 22, 20, 18, RecipeBookComponent.RECIPE_BUTTON_SPRITES, pressed -> {
            this.getRecipeBookComponent().toggleVisibility();
            this.updateScreenPosition();
            pressed.setPosition(this.getGuiLeft() + 142, this.height / 2 - 22);
            this.buttonClicked = true;
        }));

        this.updateRenderButtons();

        User user = UserData.Client.getClientUser();
        if (user != null) {
            if (!AetherConfig.CLIENT.disable_skins_button.get() || PerkUtil.hasAnyMoaSkins().test(user)) {
                ImageButton skinsButton = this.createSkinsButton();
                this.addRenderableWidget(skinsButton);
            }
            if (PerkUtil.hasDeveloperGlow().test(user) || PerkUtil.hasHalo().test(user)) {
                ImageButton customizationButton = this.createCustomizationButton();
                this.addRenderableWidget(customizationButton);
            }
        }
    }

    @Override
    protected void containerTick() {
        if (this.nukeCoolDown > 0) {
            this.nukeCoolDown--;
        }
        this.getRecipeBookComponent().tick();
    }

    private void updateScreenPosition() {
        int i;
        if (this.getRecipeBookComponent().isVisible() && !this.widthTooNarrow) {
            int offset = 200 - this.creativeXOffset();
            i = 177 + (this.width - this.getXSize() - offset) / 2;
        } else {
            i = (this.width - this.getXSize()) / 2;
        }
        this.leftPos = i;
        this.updateRenderButtons();
    }

    private ImageButton createSkinsButton() {
        ImageButton skinsButton = new ImageButton(this.getGuiLeft() - 22, this.getGuiTop() + 2, 20, 20, SKINS_BUTTON,
            pressed -> this.getMinecraft().setScreen(new MoaSkinsScreen(this)),
            Component.translatable("gui.aether.accessories.skins_button")) {
            @Override
            public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
                super.extractContents(guiGraphics, mouseX, mouseY, partialTick);
                if (!AetherAccessoriesScreen.this.getRecipeBookComponent().isVisible()) {
                    this.setX(AetherAccessoriesScreen.this.getGuiLeft() - 22);
                    this.setY(AetherAccessoriesScreen.this.getGuiTop() + 2);
                } else {
                    this.setX(AetherAccessoriesScreen.this.getGuiLeft() + 2);
                    this.setY(AetherAccessoriesScreen.this.getGuiTop() - 22);
                }
            }
        };
        skinsButton.setTooltip(Tooltip.create(Component.translatable("gui.aether.accessories.skins_button")));
        return skinsButton;
    }

    private ImageButton createCustomizationButton() {
        ImageButton customizationButton = new ImageButton(this.getGuiLeft() - 22, this.getGuiTop() + 24, 20, 20, CUSTOMIZATION_BUTTON,
            pressed -> this.getMinecraft().setScreen(new AetherCustomizationsScreen(this)),
            Component.translatable("gui.aether.accessories.customization_button")) {
            @Override
            public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
                super.extractContents(guiGraphics, mouseX, mouseY, partialTick);
                if (!AetherAccessoriesScreen.this.getRecipeBookComponent().isVisible()) {
                    this.setX(AetherAccessoriesScreen.this.getGuiLeft() - 22);
                    this.setY(AetherAccessoriesScreen.this.getGuiTop() + 24);
                } else {
                    this.setX(AetherAccessoriesScreen.this.getGuiLeft() + 24);
                    this.setY(AetherAccessoriesScreen.this.getGuiTop() - 22);
                }
            }
        };
        customizationButton.setTooltip(Tooltip.create(Component.translatable("gui.aether.accessories.customization_button")));
        return customizationButton;
    }

    private void updateRenderButtons() {
        ScreenAccessor screenAccessor = (ScreenAccessor) this;
        screenAccessor.aether$getNarratables().removeIf(widget -> widget instanceof RenderToggleButton);
        this.children().removeIf(widget -> widget instanceof RenderToggleButton);
        this.cosmeticButtons.clear();
        for (Slot slot : this.menu.slots) {
            if (slot instanceof AccessorySlot accessorySlot) {
                RenderToggleButton slotButton = new RenderToggleButton(slot.x + this.leftPos + 13, slot.y + this.topPos - 2, accessorySlot);
                slotButton.visible = accessorySlot.isActive();
                slotButton.active = accessorySlot.isActive();
                this.cosmeticButtons.put(accessorySlot, this.addWidget(slotButton));
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.effects.extractRenderState(guiGraphics, mouseX, mouseY);
        if (this.getRecipeBookComponent().isVisible() && this.widthTooNarrow) {
            this.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
        } else {
            super.extractContents(guiGraphics, mouseX, mouseY, partialTicks);

            for (RenderToggleButton cosmeticButton : this.cosmeticButtons.values()) {
                cosmeticButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
            }

            boolean isButtonHovered = false;
            for (GuiEventListener widget : this.children()) {
                if (widget instanceof RenderToggleButton renderButton && renderButton.isHovered()) {
                    isButtonHovered = true;
                }
            }
            this.isRenderButtonHovered = isButtonHovered;
            LocalPlayer clientPlayer = Minecraft.getInstance().player;
            if (!this.isRenderButtonHovered && clientPlayer != null && clientPlayer.inventoryMenu.getCarried().isEmpty() && this.getSlotUnderMouse() != null) {
                Slot slot = this.getSlotUnderMouse();
                if (slot instanceof AccessorySlot accessorySlot && !slot.hasItem()) {
                    guiGraphics.setTooltipForNextFrame(this.font, Component.translatable("curios.identifier." + accessorySlot.getSlotIdentifier()), mouseX, mouseY);
                }
            }

            if (this.getMinecraft().player != null) {
                if (this.getMinecraft().player.isCreative() && this.destroyItemSlot == null) {
                    this.destroyItemSlot = new Slot(DESTROY_ITEM_CONTAINER, 0, 172, 142);
                    this.getMenu().slots.add(this.destroyItemSlot);
                } else if (!this.getMinecraft().player.isCreative() && this.destroyItemSlot != null) {
                    this.getMenu().slots.remove(this.destroyItemSlot);
                    this.destroyItemSlot = null;
                }
            }

            if (this.destroyItemSlot != null && this.isHovering(this.destroyItemSlot.x, this.destroyItemSlot.y, 16, 16, mouseX, mouseY)) {
                guiGraphics.setTooltipForNextFrame(this.font, Component.translatable("inventory.binSlot"), mouseX, mouseY);
            }
        }
        guiGraphics.nextStratum();
        this.getRecipeBookComponent().extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.ScreenEvent.Render.Foreground(this, guiGraphics, mouseX, mouseY, partialTicks));
        guiGraphics.nextStratum();
        this.extractCarriedItem(guiGraphics, mouseX, mouseY);
        this.extractSnapbackItem(guiGraphics);
        this.extractTooltip(guiGraphics, mouseX, mouseY);
        this.getRecipeBookComponent().extractTooltip(guiGraphics, mouseX, mouseY, this.hoveredSlot);
    }

    @Override
    protected void extractSlots(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        super.extractSlots(guiGraphics, mouseX, mouseY);
        this.getRecipeBookComponent().extractGhostRecipe(guiGraphics, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
        if (this.getMinecraft().player != null) {
            int i = this.getGuiLeft();
            int j = this.getGuiTop();
            Identifier tex = this.getMinecraft().player.isCreative() ? ACCESSORIES_INVENTORY_CREATIVE : ACCESSORIES_INVENTORY;
            guiGraphics.blit(RenderPipelines.GUI_TEXTURED, tex, i, j, 0.0F, 0.0F, this.getXSize(), this.getYSize(), 256, 256);
            InventoryScreen.extractEntityInInventoryFollowsMouse(guiGraphics, i + 9, j + 8, i + 58, j + 78, 30, 0.1575F, mouseX, mouseY, this.getMinecraft().player);
        }
    }

    private int creativeXOffset() {
        return this.getMinecraft().player != null && this.getMinecraft().player.isCreative() ? 18 : 0;
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        LocalPlayer clientPlayer = this.getMinecraft().player;
        if (clientPlayer != null && clientPlayer.inventoryMenu.getCarried().isEmpty() && !this.isRenderButtonHovered) {
            if (this.hoveredSlot != null && this.hoveredSlot.hasItem()) {
                guiGraphics.setTooltipForNextFrame(this.font, this.hoveredSlot.getItem(), mouseX, mouseY);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (this.getMinecraft().player != null) {
            guiGraphics.text(this.font, this.title, 115, 6, 0xFF404040, false);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.getRecipeBookComponent().isVisible() && this.widthTooNarrow) {
            this.getRecipeBookComponent().toggleVisibility();
            this.updateScreenPosition();
            return true;
        } else if (AetherKeys.OPEN_ACCESSORY_INVENTORY.isActiveAndMatches(InputConstants.getKey(event))) {
            LocalPlayer playerEntity = this.getMinecraft().player;
            if (playerEntity != null) {
                playerEntity.closeContainer();
            }
            return true;
        } else {
            return this.getRecipeBookComponent().keyPressed(event) || super.keyPressed(event);
        }
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return this.getRecipeBookComponent().charTyped(event) || super.charTyped(event);
    }

    @Override
    protected boolean isHovering(int rectX, int rectY, int rectWidth, int rectHeight, double pointX, double pointY) {
        if (this.isRenderButtonHovered) {
            return false;
        }
        return (!this.widthTooNarrow || !this.getRecipeBookComponent().isVisible()) && super.isHovering(rectX, rectY, rectWidth, rectHeight, pointX, pointY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.getRecipeBookComponent().mouseClicked(event, doubleClick)) {
            this.setFocused(this.getRecipeBookComponent());
            return true;
        } else {
            return (!this.widthTooNarrow || !this.getRecipeBookComponent().isVisible()) && super.mouseClicked(event, doubleClick);
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.buttonClicked) {
            this.buttonClicked = false;
            return true;
        } else {
            return super.mouseReleased(event);
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
        boolean outside = mouseX < (double) guiLeft || mouseY < (double) guiTop || mouseX >= (double) (guiLeft + this.getXSize()) || mouseY >= (double) (guiTop + this.getYSize());
        return this.getRecipeBookComponent().hasClickedOutside(mouseX, mouseY, this.getGuiLeft(), this.getGuiTop(), this.getXSize(), this.getYSize()) && outside;
    }

    @Override
    protected void slotClicked(@Nullable Slot slot, int slotId, int mouseButton, ContainerInput type) {
        this.getRecipeBookComponent().slotClicked(slot);
        if (this.getMinecraft().player != null && this.getMinecraft().gameMode != null) {
            boolean quickMove = type == ContainerInput.QUICK_MOVE;
            if (slot != null || type == ContainerInput.QUICK_CRAFT) {
                if (slot == null || slot.mayPickup(this.getMinecraft().player)) {
                    if (slot == this.destroyItemSlot && this.destroyItemSlot != null && quickMove) {
                        for (int j = 0; j < this.getMinecraft().player.inventoryMenu.getItems().size(); ++j) {
                            if (this.nukeCoolDown <= 0) {
                                this.nukeCoolDown = 10;
                            }
                            this.getMinecraft().gameMode.handleCreativeModeItemAdd(ItemStack.EMPTY, j);
                        }
                    } else if (slot == this.destroyItemSlot && this.destroyItemSlot != null) {
                        this.getMenu().setCarried(ItemStack.EMPTY);
                        AttachmentUtil.sendToServer(new ClearItemPacket(this.getMinecraft().player.getId()));
                    }
                }
            }
            super.slotClicked(slot, slotId, mouseButton, type);
        }
    }

    @Override
    public void recipesUpdated() {
        this.getRecipeBookComponent().recipesUpdated();
    }

    @Override
    public void fillGhostRecipe(RecipeDisplay display) {
        this.getRecipeBookComponent().fillGhostRecipe(display);
    }

    public CraftingRecipeBookComponent getRecipeBookComponent() {
        return this.recipeBookComponent;
    }

    @Override
    public boolean showsActiveEffects() {
        return this.effects.canSeeEffects();
    }

    public static Tuple<Integer, Integer> getButtonOffset(Screen screen) {
        int x = 0;
        int y = 0;
        if (screen instanceof InventoryScreen) {
            x = AetherConfig.CLIENT.button_inventory_x.get();
            y = AetherConfig.CLIENT.button_inventory_y.get();
        }
        if (screen instanceof CreativeModeInventoryScreen) {
            x = AetherConfig.CLIENT.button_creative_x.get();
            y = AetherConfig.CLIENT.button_creative_y.get();
        }
        if (screen instanceof AetherAccessoriesScreen) {
            x = AetherConfig.CLIENT.button_accessories_x.get();
            y = AetherConfig.CLIENT.button_accessories_y.get();
        }
        return new Tuple<>(x, y);
    }

    /**
     * 单个 Curios 槽位的渲染可见性切换小按钮。
     */
    private static class RenderToggleButton extends Button {
        private final AccessorySlot accessorySlot;

        RenderToggleButton(int x, int y, AccessorySlot accessorySlot) {
            super(x, y, 5, 5, Component.empty(), button -> accessorySlot.toggleRender(), DEFAULT_NARRATION);
            this.accessorySlot = accessorySlot;
        }

        @Override
        protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
            boolean enabled = this.accessorySlot.isRenderEnabled();
            int borderColor = this.isHovered() ? 0xFFFFFFFF : 0xFF333333;
            int fillColor = enabled ? 0xFF55CC55 : 0xFFCC4444;
            guiGraphics.fill(this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, borderColor);
            guiGraphics.fill(this.getX() + 1, this.getY() + 1, this.getX() + this.width - 1, this.getY() + this.height - 1, fillColor);
        }
    }
}
