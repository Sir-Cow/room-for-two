package sircow.roomfortwo.config;

import net.neoforged.fml.loading.FMLPaths;

public final class NeoForgeConfig {
    private NeoForgeConfig() {}

    public static void loadClient() {
        ConfigManager.loadClient(FMLPaths.CONFIGDIR.get());
    }

    public static void saveClient() {
        ConfigManager.saveClient(FMLPaths.CONFIGDIR.get());
    }
}
