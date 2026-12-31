package net.mrlolf.compressedblocks.config;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.mrlolf.compressedblocks.CompressedBlocks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Modpack author configuration in {@code config/compressedblocks.json}.
 * Loaded at mod initialization, before registration. See {@code MODPACK.md}.
 * Registration always covers all 8 tiers (datapack recipes/tags reference
 * every tier); {@code creative_max_tiers} / {@code creative_blacklist}
 * filter only the creative tab.
 */
public final class CompressedConfig {
    public static int creativeMaxTiers = 8;
    /** "building_blocks", "own", or "hidden". */
    public static String creativeTab = "building_blocks";
    public static boolean gravityBlocks = true;
    public static boolean flammability = true;
    /** Modded sources to compress at runtime, as "namespace:path". Presence-gated. */
    public static List<String> moddedAllowlist = List.of();
    /** Sources fully removed: no compressed blocks/items registered, recipes overridden. */
    public static List<String> blacklist = List.of();
    /** Source IDs hidden from the creative tab, "namespace:path" or bare "path". */
    public static List<String> creativeBlacklist = List.of();

    private static final String DEFAULT_CONFIG = """
            {
              "creative_max_tiers": 8,
              "creative_tab": "building_blocks",
              "gravity_blocks": true,
              "flammability": true,
              "creative_blacklist": [],
              "modded_allowlist": [],
              "blacklist": []
            }
            """;

    public static void load() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        Path file = dir.resolve("compressedblocks.json");
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULT_CONFIG);
            }
            applyConfig(parseJson(file));
            // KubeJS override (examples/kubejs/server/compressedblocks_config.js):
            // written by scripts at server start; takes precedence over the
            // main config and applies on the next restart.
            Path override = dir.resolve("compressedblocks_override.json");
            if (Files.exists(override)) {
                applyConfig(parseJson(override));
                CompressedBlocks.LOGGER.info("Applied config override {}", override);
            }
            if (!creativeTab.equals("building_blocks") && !creativeTab.equals("own")
                    && !creativeTab.equals("hidden")) {
                creativeTab = "building_blocks";
            }
        } catch (Exception e) {
            CompressedBlocks.LOGGER.warn("Failed to read config {}, using defaults", file, e);
        }
    }

    private static JsonObject parseJson(Path file) throws IOException {
        return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    }

    private static void applyConfig(JsonObject obj) {
        if (obj.has("creative_max_tiers")) {
            creativeMaxTiers = Math.max(1, Math.min(8, obj.get("creative_max_tiers").getAsInt()));
        }
        if (obj.has("creative_tab")) {
            creativeTab = obj.get("creative_tab").getAsString();
        }
        if (obj.has("gravity_blocks")) {
            gravityBlocks = obj.get("gravity_blocks").getAsBoolean();
        }
        if (obj.has("flammability")) {
            flammability = obj.get("flammability").getAsBoolean();
        }
        if (obj.has("modded_allowlist") && obj.get("modded_allowlist").isJsonArray()) {
            List<String> out = new ArrayList<>();
            for (JsonElement e : obj.getAsJsonArray("modded_allowlist")) {
                out.add(e.getAsString());
            }
            moddedAllowlist = out;
        }
        if (obj.has("blacklist") && obj.get("blacklist").isJsonArray()) {
            List<String> out = new ArrayList<>();
            for (JsonElement e : obj.getAsJsonArray("blacklist")) {
                out.add(e.getAsString());
            }
            blacklist = out;
        }
        if (obj.has("creative_blacklist") && obj.get("creative_blacklist").isJsonArray()) {
            List<String> out = new ArrayList<>();
            for (JsonElement e : obj.getAsJsonArray("creative_blacklist")) {
                out.add(e.getAsString());
            }
            creativeBlacklist = out;
        }
    }

    public static boolean isBlacklisted(String namespace, String path) {
        return blacklist.contains(namespace + ":" + path) || blacklist.contains(path);
    }

    public static boolean isCreativeBlacklisted(String namespace, String path) {
        return creativeBlacklist.contains(namespace + ":" + path) || creativeBlacklist.contains(path);
    }

    public static boolean showInCreativeTab(String namespace, String path, int tier) {
        return tier <= creativeMaxTiers && !isCreativeBlacklisted(namespace, path);
    }

    private CompressedConfig() {}
}
