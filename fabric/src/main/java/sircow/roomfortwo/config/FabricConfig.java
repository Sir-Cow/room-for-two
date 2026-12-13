package sircow.roomfortwo.config;

import net.fabricmc.loader.api.FabricLoader;

public final class FabricConfig {
    private FabricConfig() {}

    public static void loadClient() {
        ConfigManager.loadClient(FabricLoader.getInstance().getConfigDir());
    }

    public static void saveClient() {
        ConfigManager.saveClient(FabricLoader.getInstance().getConfigDir());
    }
}
