package com.ultimateescape.profile;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Global profile library. Texture files are stored beside profiles in config/ultimateescape/textures. */
public final class NextbotProfiles {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, NextbotProfile>>() {}.getType();
    private static final Map<String, NextbotProfile> PROFILES = new LinkedHashMap<>();
    private static final Path ROOT = FMLPaths.CONFIGDIR.get().resolve("ultimateescape");
    private static final Path FILE = ROOT.resolve("profiles.json");
    private NextbotProfiles() {}

    public static synchronized void load() {
        PROFILES.clear();
        try {
            Files.createDirectories(ROOT.resolve("textures"));
            if (Files.notExists(FILE)) {
                registerInternal(new NextbotProfile("default", "Nextbot", 1.0D, 1000.0F, 1.0F, 2.0F));
                save();
                return;
            }
            try (Reader reader = Files.newBufferedReader(FILE)) {
                Map<String, NextbotProfile> loaded = GSON.fromJson(reader, MAP_TYPE);
                if (loaded != null) loaded.forEach((id, profile) -> {
                    try { if (profile != null && id.equals(profile.id())) registerInternal(profile); }
                    catch (RuntimeException ignored) { }
                });
            }
            if (PROFILES.isEmpty()) registerInternal(new NextbotProfile("default", "Nextbot", 1.0D, 1000.0F, 1.0F, 2.0F));
        } catch (Exception e) {
            System.err.println("[Ultimate Escape] Could not load profiles: " + e.getMessage());
            if (PROFILES.isEmpty()) registerInternal(new NextbotProfile("default", "Nextbot", 1.0D, 1000.0F, 1.0F, 2.0F));
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(ROOT.resolve("textures"));
            try (Writer writer = Files.newBufferedWriter(FILE)) { GSON.toJson(PROFILES, MAP_TYPE, writer); }
        } catch (Exception e) { System.err.println("[Ultimate Escape] Could not save profiles: " + e.getMessage()); }
    }

    public static synchronized void put(NextbotProfile profile) { registerInternal(profile); save(); }
    private static void registerInternal(NextbotProfile profile) { PROFILES.put(profile.id(), profile); }
    public static synchronized NextbotProfile get(String id) { return PROFILES.get(id); }
    public static synchronized Collection<NextbotProfile> all() { return java.util.List.copyOf(PROFILES.values()); }
    public static Path textureDirectory() { return ROOT.resolve("textures"); }
    public static Path texturePath(String id) { return textureDirectory().resolve(id + ".png"); }
}
