package dev.voidclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.voidclient.module.ModuleManager;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("voidclient");
    private static final String ACTIVE_FILE = "active-profile.txt";
    private static String active = "PvP";

    private ConfigManager() {}

    public static List<String> profiles() {
        try {
            Files.createDirectories(DIR);
            try (var stream = Files.list(DIR)) {
                return stream.filter(p -> p.toString().endsWith(".json"))
                    .map(p -> p.getFileName().toString().replaceFirst("\\.json$", ""))
                    .sorted().toList();
            }
        } catch (IOException e) { return List.of("PvP", "BaseFinder"); }
    }

    public static String activeProfile() { return active; }

    public static void save(String name) {
        if (!valid(name)) return;
        try {
            Files.createDirectories(DIR);
            Files.writeString(DIR.resolve(name + ".json"),
                GSON.toJson(ModuleManager.snapshot()), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            active = name;
            Files.writeString(DIR.resolve(ACTIVE_FILE), active);
        } catch (IOException e) {
            System.err.println("[VoidClient] Could not save profile: " + e.getMessage());
        }
    }

    public static void load(String name) {
        if (!valid(name)) return;
        Path file = DIR.resolve(name + ".json");
        try {
            Files.createDirectories(DIR);
            if (!Files.exists(file)) {
                applyPreset(name);
                save(name);
                return;
            }
            Map<?, ?> raw = GSON.fromJson(Files.readString(file), Map.class);
            Map<String, Boolean> values = new HashMap<>();
            if (raw != null) raw.forEach((k, v) -> {
                if (k instanceof String key && v instanceof Boolean b) values.put(key, b);
            });
            ModuleManager.apply(values);
            active = name;
            Files.writeString(DIR.resolve(ACTIVE_FILE), active);
        } catch (Exception e) {
            System.err.println("[VoidClient] Could not load profile: " + e.getMessage());
        }
    }

    public static void loadActive() {
        try {
            Files.createDirectories(DIR);
            Path p = DIR.resolve(ACTIVE_FILE);
            if (Files.exists(p)) active = Files.readString(p).trim();
        } catch (IOException ignored) {}
        if (!valid(active)) active = "PvP";
        load(active);
    }

    private static void applyPreset(String name) {
        ModuleManager.apply(Map.of());
        if (name.equalsIgnoreCase("BaseFinder") || name.equalsIgnoreCase("Explorer")) {
            for (String n : List.of("ShowHUD", "Radar", "ChunkFinder", "StorageESP", "BlockESP", "HoleESP")) {
                ModuleManager.find(n).ifPresent(m -> m.setEnabled(true));
            }
        } else {
            for (String n : List.of("ShowHUD", "TotemCounter", "CustomCrosshair", "NameTags")) {
                ModuleManager.find(n).ifPresent(m -> m.setEnabled(true));
            }
        }
    }

    private static boolean valid(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]{1,32}");
    }
}
