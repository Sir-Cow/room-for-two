package sircow.roomfortwo.config;

import com.google.gson.*;
import sircow.roomfortwo.Constants;
import sircow.roomfortwo.util.SleepPosition;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CLIENT_FILE_NAME = "roomfortwo-client.json";

    private static ClientModConfig clientConfig = new ClientModConfig();

    private ConfigManager() {}

    public static void loadClient(Path configDirectory) {
        Path configFile = configDirectory.resolve(CLIENT_FILE_NAME);

        try {
            Files.createDirectories(configDirectory);
        }
        catch (IOException exception) {
            Constants.LOG.error("Failed to create the config directory", exception);
            clientConfig = new ClientModConfig();
            return;
        }

        if (!Files.exists(configFile)) {
            clientConfig = new ClientModConfig();
            saveClient(configDirectory);
            return;
        }

        boolean missingKeys;

        try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);

            if (!element.isJsonObject()) throw new IOException("Config root is not a JSON object");

            JsonObject json = element.getAsJsonObject();
            clientConfig = fromJson(json, new ClientModConfig());
            JsonObject defaults = GSON.toJsonTree(new ClientModConfig()).getAsJsonObject();
            missingKeys = !json.keySet().containsAll(defaults.keySet());
        }
        catch (Exception exception) {
            Constants.LOG.error("Failed to load {}, using defaults", configFile, exception);
            clientConfig = new ClientModConfig();
            missingKeys = true;
        }

        if (missingKeys) saveClient(configDirectory);
    }

    public static void saveClient(Path configDirectory) {
        Path configFile = configDirectory.resolve(CLIENT_FILE_NAME);
        JsonObject json = new JsonObject();

        json.addProperty("maxRenderedOccupants", clientConfig.maxRenderedOccupants);
        json.addProperty("renderDistance", clientConfig.renderDistance);
        json.addProperty("sleepPosition", clientConfig.sleepPosition.getName());

        write(configFile, json);
    }

    public static ClientModConfig getClient() {
        return clientConfig;
    }

    private static ClientModConfig fromJson(JsonObject json, ClientModConfig config) {
        config.maxRenderedOccupants = getInt(json, "maxRenderedOccupants", config.maxRenderedOccupants, 2, 256);
        config.renderDistance = getDouble(json, "renderDistance", config.renderDistance, 4.0D, 128.0D);

        SleepPosition sleepPosition = SleepPosition.fromString(getString(json, "sleepPosition", config.sleepPosition.getName()));
        config.sleepPosition = sleepPosition != null ? sleepPosition : SleepPosition.NONE;

        return config;
    }

    private static void write(Path configFile, JsonObject json) {
        Path temporaryFile = configFile.resolveSibling(configFile.getFileName() + ".tmp");

        try {
            Files.createDirectories(configFile.getParent());

            try (Writer writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
                GSON.toJson(json, writer);
            }

            try {
                Files.move(temporaryFile, configFile, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, configFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException exception) {
            Constants.LOG.error("Failed to save {}", configFile, exception);
        }
    }

    private static int getInt(JsonObject json, String key, int defaultValue, int minimum, int maximum) {
        JsonElement element = json.get(key);

        if (element == null || !element.isJsonPrimitive()) return defaultValue;

        try {
            return Math.max(minimum, Math.min(maximum, element.getAsInt()));
        }
        catch (RuntimeException exception) {
            return defaultValue;
        }
    }

    private static double getDouble(JsonObject json, String key, double defaultValue, double minimum, double maximum) {
        JsonElement element = json.get(key);

        if (element == null || !element.isJsonPrimitive()) return defaultValue;

        try {
            double value = element.getAsDouble();

            if (!Double.isFinite(value)) return defaultValue;

            return Math.max(minimum, Math.min(maximum, value));
        }
        catch (RuntimeException exception) {
            return defaultValue;
        }
    }

    private static String getString(JsonObject json, String key, String defaultValue) {
        JsonElement element = json.get(key);

        if (element == null || !element.isJsonPrimitive()) return defaultValue;

        try {
            return element.getAsString();
        }
        catch (RuntimeException exception) {
            return defaultValue;
        }
    }
}
