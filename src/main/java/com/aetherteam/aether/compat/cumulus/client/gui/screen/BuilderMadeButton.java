// 内置 Cumulus 构造器按钮基类
package com.aetherteam.aether.compat.cumulus.client.gui.screen;

import com.aetherteam.aether.mixin.mixins.client.accessor.CumulusButtonBuilderAccessor;
import net.minecraft.client.gui.components.Button;

public abstract class BuilderMadeButton extends Button.Plain {
    protected BuilderMadeButton(Builder builder) {
        super(
                ((CumulusButtonBuilderAccessor) builder).cumulus$x(),
                ((CumulusButtonBuilderAccessor) builder).cumulus$y(),
                ((CumulusButtonBuilderAccessor) builder).cumulus$width(),
                ((CumulusButtonBuilderAccessor) builder).cumulus$height(),
                ((CumulusButtonBuilderAccessor) builder).cumulus$message(),
                ((CumulusButtonBuilderAccessor) builder).cumulus$onPress(),
                ((CumulusButtonBuilderAccessor) builder).cumulus$createNarration()
        );
        this.setTooltip(((CumulusButtonBuilderAccessor) builder).cumulus$tooltip());
    }
}
