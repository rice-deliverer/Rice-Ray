package com.example.xray;

import com.example.ExampleMod;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class XrayClient {
    public static KeyMapping toggleKey;
    public static KeyMapping menuKey;

    public static void init() {
        XrayState.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(
                        ExampleMod.MOD_ID,
                        "xray"
                )
        );

        toggleKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key." + ExampleMod.MOD_ID + ".xray_toggle",
                        InputConstants.KEY_SEMICOLON,
                        category
                )
        );

        menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping(
                        "key." + ExampleMod.MOD_ID + ".xray_menu",
                        InputConstants.KEY_RSHIFT,
                        category
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            XrayState.tick(client);

            while (toggleKey.consumeClick()) {
                XrayState.toggle();
            }

            while (menuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new XrayScreen());
                }
            }
        });
    }
}
