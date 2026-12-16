package sircow.roomfortwo.platform;

import sircow.roomfortwo.Constants;
import sircow.roomfortwo.platform.services.IClothConfigHelper;
import sircow.roomfortwo.platform.services.IPlatformHelper;
import sircow.roomfortwo.platform.services.IPlatformNetwork;
import sircow.roomfortwo.platform.services.IYaclConfigHelper;

import java.util.ServiceLoader;
import java.util.function.Supplier;

public class Services {
    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);
    public static final IPlatformNetwork NETWORK = ServiceLoader.load(IPlatformNetwork.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Failed to load IPlatformNetwork service"));
    public static final IClothConfigHelper CLOTH_CONFIG = loadClothConfigHelper();
    public static final IYaclConfigHelper YACL = loadYaclHelper();

    private static IClothConfigHelper loadClothConfigHelper() {
        if (PLATFORM.isModLoaded("cloth-config")) {
            return loadOptional(IClothConfigHelper.class, () -> null);
        }
        return null;
    }

    private static IYaclConfigHelper loadYaclHelper() {
        if (PLATFORM.isModLoaded("yet_another_config_lib_v3")) {
            return loadOptional(IYaclConfigHelper.class, () -> null);
        }
        return null;
    }

    public static <T> T load(Class<T> clazz) {
        final T loadedService = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }

    public static <T> T loadOptional(Class<T> clazz, Supplier<T> fallback) {
        final T loadedService = ServiceLoader.load(clazz)
                .findFirst()
                .orElseGet(fallback);
        Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
