package sircow.roomfortwo.config;

import net.minecraft.client.Minecraft;
import sircow.roomfortwo.platform.Services;

public final class ConfigSync {
    private ConfigSync() {}

    public static void sendSleepPosition() {
        if (Minecraft.getInstance().getConnection() == null) return;

        Services.NETWORK.sendSleepPosition(ConfigManager.getClient().sleepPosition);
    }
}
