package de.banchecker;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class BanStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("banchecker.json");
    private static final Gson GSON = new Gson();
    private static final Type TYPE = new TypeToken<Map<String, Long>>() {}.getType();
    private static final Map<String, Long> BANS = new HashMap<>();

    private BanStore() {}

    public static synchronized void load() {
        try {
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    Map<String, Long> loaded = GSON.fromJson(reader, TYPE);
                    if (loaded != null) BANS.putAll(loaded);
                }
            }
        } catch (Exception e) {
            System.err.println("[BanChecker] Konnte banchecker.json nicht laden: " + e.getMessage());
        }
    }

    public static synchronized void put(String address, long expiryMillis) {
        if (address == null || address.isBlank()) return;
        BANS.put(normalize(address), expiryMillis);
        save();
    }

    public static synchronized Long get(String address) {
        if (address == null) return null;
        String key = normalize(address);
        Long expiry = BANS.get(key);
        if (expiry != null && expiry != -1L && expiry <= System.currentTimeMillis()) {
            BANS.remove(key);
            save();
            return null;
        }
        return expiry;
    }

    private static String normalize(String address) {
        return address.trim().toLowerCase(java.util.Locale.ROOT);
    }

    private static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(BANS, writer);
            }
        } catch (Exception e) {
            System.err.println("[BanChecker] Konnte Bans nicht speichern: " + e.getMessage());
        }
    }
}
