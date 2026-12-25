// 内置 Cumulus 标题界面菜单配置项
package com.aetherteam.aether.compat.cumulus;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class CumulusConfig {
    public static class Client {
        public final ModConfigSpec.ConfigValue<Boolean> enable_menu_api;
        public final ModConfigSpec.ConfigValue<String> active_menu;
        public final ModConfigSpec.ConfigValue<Boolean> enable_menu_list_button;

        public Client(ModConfigSpec.Builder builder) {
            builder.push("Menu");
            this.enable_menu_api = builder
                    .comment("Determines whether the Menu API is enabled or not")
                    .translation("config.cumulus_menus.client.menu.enable_menu_api")
                    .define("Enable Menu API", true);
            this.active_menu = builder
                    .comment("Sets the current active menu title screen")
                    .translation("config.cumulus_menus.client.menu.active_menu")
                    .define("Active Menu", "minecraft:minecraft");
            this.enable_menu_list_button = builder
                    .comment("Adds a button to the top right of the main menu screen to open a menu selection screen")
                    .translation("config.cumulus_menus.client.menu.enable_menu_list_button")
                    .define("Enables menu selection button", true);
            builder.pop();
        }
    }

    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        Pair<Client, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT_SPEC = pair.getRight();
        CLIENT = pair.getLeft();
    }
}
