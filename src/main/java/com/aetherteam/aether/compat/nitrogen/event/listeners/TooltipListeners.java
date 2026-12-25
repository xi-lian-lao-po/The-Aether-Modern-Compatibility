// 内置 Nitrogen 物品能力提示监听器（配合原包内置 tooltips 资源包生效）
package com.aetherteam.aether.compat.nitrogen.event.listeners;

import com.aetherteam.aether.compat.nitrogen.NitrogenCompat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = NitrogenCompat.MODID, value = Dist.CLIENT)
public class TooltipListeners {
    public static final Map<Holder<Item>, TooltipPredicate> PREDICATES = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltipCreationLowPriority(ItemTooltipEvent event) {
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        List<Component> itemTooltips = event.getToolTip();
        Item.TooltipContext context = event.getContext();
        addAbilityTooltips(player, itemStack, itemTooltips, context);
    }

    public static void addAbilityTooltips(Player player, ItemStack stack, List<Component> components, Item.TooltipContext context) {
        for (int i = 1; i <= 5; i++) {
            String key = stack.getItem().getDescriptionId() + "." + NitrogenCompat.ASSET_MODID + ".ability.tooltip." + i;
            if (I18n.exists(key)) {
                Component component = Component.translatable(key);
                if (PREDICATES.containsKey(stack.typeHolder())) {
                    component = PREDICATES.get(stack.typeHolder()).override(player, stack, components, context, component);
                }
                if (i <= components.size()) {
                    components.add(i, component);
                } else {
                    components.add(component);
                }
            }
        }
    }

    @FunctionalInterface
    public interface TooltipPredicate {
        Component override(Player player, ItemStack stack, List<Component> components, Item.TooltipContext context, Component component);
    }
}
