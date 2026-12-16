package sircow.roomfortwo.config;

import net.minecraftforge.fml.loading.FMLPaths;

public final class ForgeConfig {
    private ForgeConfig() {}

    public static void loadClient() {
        ConfigManager.loadClient(FMLPaths.CONFIGDIR.get());
    }

    public static void saveClient() {
        ConfigManager.saveClient(FMLPaths.CONFIGDIR.get());
    }
}
