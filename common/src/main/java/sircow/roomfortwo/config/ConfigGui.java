package sircow.roomfortwo.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import sircow.roomfortwo.platform.Services;

public final class ConfigGui {
    private ConfigGui() {}

    public static Screen createScreen(Screen parentScreen) {
        if (Services.YACL != null) return Services.YACL.createConfigScreen(parentScreen);
        if (Services.CLOTH_CONFIG != null) return Services.CLOTH_CONFIG.createConfigScreen(parentScreen);

        return null;
    }

    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();

        if (Services.YACL != null) {
            minecraft.execute(() -> minecraft.gui.setScreen(Services.YACL.createConfigScreen(minecraft.gui.screen())));
            return;
        }

        if (Services.CLOTH_CONFIG != null) {
            minecraft.execute(() -> minecraft.gui.setScreen(Services.CLOTH_CONFIG.createConfigScreen(null)));
            return;
        }

        if (minecraft.player != null) {
            minecraft.player.sendSystemMessage(Component.translatable("roomfortwo.message.no_config_screen").withColor(TextColor.RED));
        }
    }
}
