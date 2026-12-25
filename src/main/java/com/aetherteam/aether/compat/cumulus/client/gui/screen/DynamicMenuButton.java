// 内置 Cumulus 动态可见性与偏移按钮
package com.aetherteam.aether.compat.cumulus.client.gui.screen;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

public class DynamicMenuButton extends BuilderMadeButton {
    private final int originX;
    private List<ModConfigSpec.ConfigValue<Boolean>> displayConfigs = List.of();
    private List<ModConfigSpec.ConfigValue<Boolean>> offsetConfigs = List.of();
    public boolean enabled = true;

    public DynamicMenuButton(Button.Builder builder) {
        super(builder.createNarration(DEFAULT_NARRATION));
        this.originX = this.getX();
    }

    @Override
    public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (this.shouldRender()) {
            this.enabled = true;
            this.active = true;
            this.visible = true;
            this.setX(this.getOriginX() + gatherOffsets(this.offsetConfigs));
            super.extractContents(guiGraphics, mouseX, mouseY, partialTicks);
        } else {
            this.enabled = false;
            this.active = false;
            this.visible = false;
        }
    }

    private boolean shouldRender() {
        for (ModConfigSpec.ConfigValue<Boolean> value : this.displayConfigs) {
            if (!value.get()) {
                return false;
            }
        }
        return true;
    }

    private int gatherOffsets(@Nullable List<ModConfigSpec.ConfigValue<Boolean>> configs) {
        int offset = 0;
        if (configs != null) {
            for (ModConfigSpec.ConfigValue<Boolean> value : configs) {
                if (value.get()) {
                    offset -= 24;
                }
            }
        }
        return offset;
    }

    @SafeVarargs
    public final void setDisplayConfigs(ModConfigSpec.ConfigValue<Boolean>... displayConfigs) {
        this.displayConfigs = List.of(displayConfigs);
    }

    @SafeVarargs
    public final void setOffsetConfigs(ModConfigSpec.ConfigValue<Boolean>... offsetConfigs) {
        this.offsetConfigs = List.of(offsetConfigs);
    }

    public int getOriginX() {
        return this.originX;
    }
}
