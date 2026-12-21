package com.manhuntai.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.manhuntai.ManhuntMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("manhunt-ai.json");
    private static ManhuntConfig current = new ManhuntConfig();

    private ConfigManager() {}

    public static ManhuntConfig get() {
        return current;
    }

    public static void set(ManhuntConfig next) {
        if (next == null) return;
        next.clamp();
        current = next;
        save();
    }

    public static String toJson(ManhuntConfig cfg) {
        return GSON.toJson(cfg);
    }

    public static ManhuntConfig fromJson(String json) {
        ManhuntConfig parsed = GSON.fromJson(json, ManhuntConfig.class);
        if (parsed == null) return new ManhuntConfig();
        parsed.clamp();
        return parsed;
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try {
            String raw = Files.readString(CONFIG_PATH);
            current = fromJson(raw);
        } catch (Exception e) {
            ManhuntMod.LOGGER.error("Failed to load manhunt-ai.json; restoring defaults.", e);
            current = new ManhuntConfig();
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(current));
        } catch (IOException e) {
            ManhuntMod.LOGGER.error("Failed to save manhunt-ai.json.", e);
        }
    }
}
