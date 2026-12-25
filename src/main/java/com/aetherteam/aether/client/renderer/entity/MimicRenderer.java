// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/renderer/entity/MimicRenderer.java）
package com.aetherteam.aether.client.renderer.entity;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.client.renderer.AetherModelLayers;
import com.aetherteam.aether.client.renderer.entity.model.MimicModel;
import com.aetherteam.aether.entity.monster.dungeon.Mimic;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModList;

import java.util.Calendar;

public class MimicRenderer extends MobRenderer<Mimic, LivingEntityRenderState, MimicModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/mimic/normal.png");
    private static final Identifier XMAS_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/mimic/christmas.png");
    private static final Identifier LOOTR_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/mimic/lootr.png");
    private static final Identifier OLD_LOOTR_TEXTURE = Identifier.fromNamespaceAndPath(Aether.MODID, "textures/entity/mobs/mimic/old_lootr.png");

    private final boolean isChristmas;

    public MimicRenderer(EntityRendererProvider.Context renderer) {
        super(renderer, new MimicModel(renderer.bakeLayer(AetherModelLayers.MIMIC)), 1.0F);
        Calendar calendar = Calendar.getInstance();
        this.isChristmas = calendar.get(Calendar.MONTH) == Calendar.DECEMBER
                && calendar.get(Calendar.DAY_OF_MONTH) >= 24
                && calendar.get(Calendar.DAY_OF_MONTH) <= 26;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTextureLocation(LivingEntityRenderState state) {
        // 可选联动 Lootr 使用反射检测配置，避免强依赖导致的缺类崩溃
        if (ModList.get().isLoaded("lootr")) {
            Identifier lootrTexture = resolveLootrTexture();
            if (lootrTexture != null) {
                return lootrTexture;
            }
        }
        return this.isChristmas ? XMAS_TEXTURE : TEXTURE;
    }

    private static Identifier resolveLootrTexture() {
        try {
            Class<?> configClass = Class.forName("noobanidus.mods.lootr.neoforge.config.ConfigManager");
            boolean vanilla = (Boolean) configClass.getMethod("isVanillaTextures").invoke(null);
            if (!vanilla) {
                boolean isNew = (Boolean) configClass.getMethod("isNewTextures").invoke(null);
                return isNew ? LOOTR_TEXTURE : OLD_LOOTR_TEXTURE;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
