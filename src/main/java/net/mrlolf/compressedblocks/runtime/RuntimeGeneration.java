package net.mrlolf.compressedblocks.runtime;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mrlolf.compressedblocks.CompressedBlocks;
import net.mrlolf.compressedblocks.config.CompressedConfig;
import net.mrlolf.compressedblocks.block.compressedblocks;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.net.URL;
import java.util.jar.JarFile;
import javax.imageio.ImageIO;

/**
 * Runtime generation for modded content listed in {@code modded_allowlist}
 * (config). Server datapack (recipes/loot/advancements) and client
 * resourcepack (blockstates/models/items/textures) are generated only for
 * sources that were actually registered (presence-gated), so packs that
 * don't install a mod get no broken datapack entries.
 */
public final class RuntimeGeneration {
    public static final String PACK_ID = "compressedblocks-generated";
    public static final int PACK_FORMAT = 93; // MC 26.4.1

    private static final float[] BRIGHTNESS = {1.00f, 0.88f, 0.76f, 0.65f, 0.55f, 0.46f, 0.38f, 0.30f};
    private static final float[] EDGE_DARKEN = new float[8];
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    static {
        for (int t = 1; t <= 8; t++) {
            EDGE_DARKEN[t - 1] = 1.0f - 0.10f * t;
        }
    }

    private RuntimeGeneration() {}

    public static String cname(String ns, String base, int tier) {
        return ns.equals("minecraft")
                ? "compressed_" + base + "_x" + tier
                : "compressed_" + ns + "_" + base + "_x" + tier;
    }

    // ---------- server datapack ----------

    public static void generateServerDatapack(Path datapackDir) {
        if (compressedblocks.HANDLED_MODDED_BLOCKS.isEmpty()
                && compressedblocks.HANDLED_MODDED_ITEMS.isEmpty()
                && CompressedConfig.blacklist.isEmpty()) {
            CompressedBlocks.LOGGER.info("Runtime generation: no modded sources registered, skipping datapack generation");
            return;
        }
        // World datapacks live in <gameDir>/<level-name>/datapacks (default level name "world");
        // they are auto-enabled on world load. Generate there so the pack is
        // discovered during configurePackRepository (before initServer).
        Path root = datapackDir.resolve(PACK_ID);
        try {
            writeJson(root.resolve("pack.mcmeta"), packMcmeta());
            for (String entry : compressedblocks.HANDLED_MODDED_BLOCKS) {
                String[] parts = entry.split(":", 2);
                String ns = parts[0], base = parts[1];
                for (int t = 1; t <= 8; t++) {
                    String cid = cname(ns, base, t);
                    writeRecipe(root, cid, compressRecipe(ns, base, t));
                    writeAdvancement(root, cid, advancement("compressedblocks:" + cid,
                            t == 1 ? ns + ":" + base : "compressedblocks:" + cname(ns, base, t - 1)));
                    String unc = base + "uncraftx" + t;
                    writeRecipe(root, unc, uncraftRecipe(ns, base, t));
                    writeAdvancement(root, unc, advancement("compressedblocks:" + unc,
                            "compressedblocks:" + cid));
                }
                writeLoot(root, entry, ns, base);
            }
            for (String entry : compressedblocks.HANDLED_MODDED_ITEMS) {
                String[] parts = entry.split(":", 2);
                String ns = parts[0], base = parts[1];
                for (int t = 1; t <= 8; t++) {
                    String cid = cname(ns, base, t);
                    writeRecipe(root, cid, compressRecipe(ns, base, t));
                    writeAdvancement(root, cid, advancement("compressedblocks:" + cid,
                            t == 1 ? ns + ":" + base : "compressedblocks:" + cname(ns, base, t - 1)));
                    String unc = base + "uncraftx" + t;
                    writeRecipe(root, unc, uncraftRecipe(ns, base, t));
                    writeAdvancement(root, unc, advancement("compressedblocks:" + unc,
                            "compressedblocks:" + cid));
                }
            }
            Set<String> blacklistedIds = new LinkedHashSet<>();
            for (String entry : CompressedConfig.blacklist) {
                String[] parts = entry.contains(":") ? entry.split(":", 2) : new String[] {"minecraft", entry};
                String ns = parts[0], base = parts[1];
                for (int t = 1; t <= 8; t++) {
                    String cid = cname(ns, base, t);
                    blacklistedIds.add("compressedblocks:" + cid);
                    writeRecipe(root, cid, disabledRecipe(ns + ":" + base));
                    writeRecipe(root, base + "uncraftx" + t, disabledUncraftRecipe(ns, base, t));
                    writeAdvancement(root, cid, advancement("compressedblocks:" + cid, "minecraft:air"));
                    writeAdvancement(root, base + "uncraftx" + t, advancement("compressedblocks:" + base + "uncraftx" + t, "minecraft:air"));
                    writeJson(root.resolve("data").resolve("compressedblocks").resolve("loot_table").resolve("blocks").resolve(cid + ".json"), emptyLoot());
                }
            }
            if (!blacklistedIds.isEmpty()) {
                writeBlacklistTagOverrides(root, blacklistedIds);
            }
            CompressedBlocks.LOGGER.info("Runtime generation: datapack written to {}", root);
        } catch (Exception e) {
            CompressedBlocks.LOGGER.warn("Runtime datapack generation failed", e);
        }
    }

    private static JsonObject compressRecipe(String ns, String base, int tier) {
        String src = tier == 1 ? ns + ":" + base : "compressedblocks:" + cname(ns, base, tier - 1);
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:crafting_shaped");
        JsonArray pattern = new JsonArray();
        pattern.add("WWW"); pattern.add("WWW"); pattern.add("WWW");
        o.add("pattern", pattern);
        JsonObject key = new JsonObject();
        key.addProperty("W", src);
        o.add("key", key);
        JsonObject result = new JsonObject();
        result.addProperty("id", "compressedblocks:" + cname(ns, base, tier));
        result.addProperty("count", 1);
        o.add("result", result);
        return o;
    }

    private static JsonObject uncraftRecipe(String ns, String base, int tier) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:crafting_shapeless");
        JsonArray ingredients = new JsonArray();
        ingredients.add("compressedblocks:" + cname(ns, base, tier));
        o.add("ingredients", ingredients);
        JsonObject result = new JsonObject();
        result.addProperty("id", tier == 1 ? ns + ":" + base
                : "compressedblocks:" + cname(ns, base, tier - 1));
        result.addProperty("count", 9);
        o.add("result", result);
        return o;
    }

    private static JsonObject disabledRecipe(String sourceId) {
        return disabledShaped(sourceId, 1);
    }

    private static JsonObject disabledUncraftRecipe(String ns, String base, int tier) {
        return disabledShaped(ns + ":" + base, 9);
    }

    // Impossible ingredient (bedrock in a shaped key): parses, never crafts.
    private static JsonObject disabledShaped(String sourceId, int count) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:crafting_shaped");
        JsonArray pattern = new JsonArray();
        pattern.add("WWW"); pattern.add("WWW"); pattern.add("WWW");
        o.add("pattern", pattern);
        JsonObject key = new JsonObject();
        key.addProperty("W", "minecraft:bedrock");
        o.add("key", key);
        JsonObject result = new JsonObject();
        result.addProperty("id", sourceId);
        result.addProperty("count", count);
        o.add("result", result);
        return o;
    }

    private static JsonObject advancement(String recipeId, String ingredientId) {
        JsonObject o = new JsonObject();
        o.addProperty("parent", "minecraft:recipes/root");
        JsonObject criteria = new JsonObject();
        JsonObject hasIngredient = new JsonObject();
        JsonObject cond1 = new JsonObject();
        JsonArray items = new JsonArray();
        JsonObject itemEntry = new JsonObject();
        JsonArray ids = new JsonArray(); ids.add(ingredientId);
        itemEntry.add("items", ids);
        items.add(itemEntry);
        cond1.add("items", items);
        hasIngredient.add("conditions", cond1);
        hasIngredient.addProperty("trigger", "minecraft:inventory_changed");
        criteria.add("has_ingredient", hasIngredient);
        JsonObject hasRecipe = new JsonObject();
        JsonObject cond2 = new JsonObject();
        cond2.addProperty("recipes", recipeId);
        hasRecipe.add("conditions", cond2);
        hasRecipe.addProperty("trigger", "minecraft:recipe_unlocked");
        criteria.add("has_the_recipe", hasRecipe);
        o.add("criteria", criteria);
        JsonArray req = new JsonArray();
        JsonArray reqInner = new JsonArray();
        reqInner.add("has_the_recipe"); reqInner.add("has_ingredient");
        req.add(reqInner);
        o.add("requirements", req);
        JsonObject rewards = new JsonObject();
        JsonArray recipes = new JsonArray(); recipes.add(recipeId);
        rewards.add("recipes", recipes);
        o.add("rewards", rewards);
        return o;
    }

    private static JsonObject lootTable(String ns, String base, int tier) {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);
        JsonArray entries = new JsonArray();
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", "compressedblocks:" + cname(ns, base, tier));
        entries.add(entry);
        pool.add("entries", entries);
        JsonArray conditions = new JsonArray();
        JsonObject cond = new JsonObject();
        cond.addProperty("condition", "minecraft:survives_explosion");
        conditions.add(cond);
        pool.add("conditions", conditions);
        pools.add(pool);
        o.add("pools", pools);
        return o;
    }

    private static JsonObject emptyLoot() {
        JsonObject o = new JsonObject();
        o.addProperty("type", "minecraft:block");
        o.add("pools", new JsonArray());
        return o;
    }

    // Shipped tags reference compressed variants that are not registered for
    // blacklisted sources; override any tag containing a blacklisted id with
    // a replace:true copy minus those ids.
    private static void writeBlacklistTagOverrides(Path root, Set<String> blacklistedIds) throws Exception {
        List<Map.Entry<String, byte[]>> files = new ArrayList<>();
        java.util.Enumeration<URL> roots = RuntimeGeneration.class.getClassLoader().getResources("");
        while (roots.hasMoreElements()) {
            URL url = roots.nextElement();
            if (!"file".equals(url.getProtocol())) continue;
            Path src = Path.of(url.toURI());
            if (Files.isRegularFile(src)) {
                try (JarFile jar = new JarFile(src.toFile())) {
                    var entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        JarEntry e = entries.nextElement();
                        if (e.isDirectory() || !e.getName().startsWith("data/") || !e.getName().contains("/tags/") || !e.getName().endsWith(".json")) continue;
                        try (InputStream in = jar.getInputStream(e)) {
                            files.add(Map.entry(e.getName(), in.readAllBytes()));
                        }
                    }
                }
            } else if (Files.isDirectory(src)) {
                try (var stream = Files.walk(src)) {
                    stream.filter(f -> f.toString().contains("/data/") && f.toString().contains("/tags/") && f.toString().endsWith(".json"))
                          .forEach(f -> {
                              try { files.add(Map.entry(src.relativize(f).toString(), Files.readAllBytes(f))); }
                              catch (IOException ignored) {}
                          });
                }
            }
        }
        for (Map.Entry<String, byte[]> file : files) {
            JsonObject obj;
            try { obj = JsonParser.parseString(new String(file.getValue(), StandardCharsets.UTF_8)).getAsJsonObject(); }
            catch (Exception e) { continue; }
            if (!obj.has("values") || !obj.get("values").isJsonArray()) continue;
            JsonArray filtered = new JsonArray();
            boolean changed = false;
            for (JsonElement v : obj.getAsJsonArray("values")) {
                if (v.isJsonPrimitive() && v.getAsString().startsWith("compressedblocks:") && blacklistedIds.contains(v.getAsString())) { changed = true; continue; }
                filtered.add(v);
            }
            if (!changed) continue;
            obj.add("values", filtered);
            obj.addProperty("replace", true);
            writeJson(root.resolve(file.getKey()), obj);
        }
    }

    private static JsonObject packMcmeta() {
        JsonObject o = new JsonObject();
        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", PACK_FORMAT);
        pack.addProperty("description", "Compressed Blocks runtime-generated modded content");
        o.add("pack", pack);
        return o;
    }

    private static void writeJson(Path file, JsonObject obj) throws IOException {
        Files.createDirectories(file.getParent());
        Files.writeString(file, GSON.toJson(obj), StandardCharsets.UTF_8);
    }

    private static void writeRecipe(Path root, String id, JsonObject recipe) throws IOException {
        writeJson(root.resolve("data").resolve("compressedblocks").resolve("recipe").resolve(id + ".json"), recipe);
    }

    private static void writeAdvancement(Path root, String id, JsonObject adv) throws IOException {
        writeJson(root.resolve("data").resolve("compressedblocks").resolve("advancement").resolve("recipes").resolve("misc").resolve(id + ".json"), adv);
    }

    private static void writeLoot(Path root, String entry, String ns, String base) throws IOException {
        for (int t = 1; t <= 8; t++) {
            writeJson(root.resolve("data").resolve("compressedblocks").resolve("loot_table").resolve("blocks").resolve(cname(ns, base, t) + ".json"),
                    lootTable(ns, base, t));
        }
    }

    // ---------- client resourcepack ----------

    public static void generateClientResourcepack(Path gameDir) {
        if (compressedblocks.HANDLED_MODDED_BLOCKS.isEmpty()
                && compressedblocks.HANDLED_MODDED_ITEMS.isEmpty()) {
            return;
        }
        Path modsDir = gameDir.resolve("mods");
        List<Path> jars = new ArrayList<>();
        try (var stream = Files.list(modsDir)) {
            stream.filter(p -> p.toString().endsWith(".jar")).sorted().forEach(jars::add);
        } catch (IOException e) {
            CompressedBlocks.LOGGER.warn("Runtime resourcepack generation: cannot list mods dir", e);
            return;
        }
        Path root = gameDir.resolve("resourcepacks").resolve(PACK_ID);
        try {
            writeJson(root.resolve("pack.mcmeta"), packMcmeta());
            ModJarAccess jarsAccess = new ModJarAccess(jars);
            for (String entry : compressedblocks.HANDLED_MODDED_BLOCKS) {
                String[] parts = entry.split(":", 2);
                genModdedBlock(jarsAccess, root, parts[0], parts[1]);
            }
            for (String entry : compressedblocks.HANDLED_MODDED_ITEMS) {
                String[] parts = entry.split(":", 2);
                genModdedItem(jarsAccess, root, parts[0], parts[1]);
            }
            CompressedBlocks.LOGGER.info("Runtime generation: resourcepack written to {}", root);
        } catch (Exception e) {
            CompressedBlocks.LOGGER.warn("Runtime resourcepack generation failed", e);
        }
    }

    /** Access to assets inside mod jars (read-only). */
    private static final class ModJarAccess {
        private final List<JarFile> jars = new ArrayList<>();
        ModJarAccess(List<Path> paths) {
            for (Path p : paths) {
                try { jars.add(new JarFile(p.toFile())); } catch (IOException e) { /* skip */ }
            }
        }
        boolean exists(String path) {
            return find(path) != null;
        }
        private record Located(JarFile jar, JarEntry entry) {}
        byte[] read(String path) {
            Located loc = find(path);
            if (loc == null) return null;
            try (InputStream in = loc.jar().getInputStream(loc.entry())) {
                return in.readAllBytes();
            } catch (IOException ex) { return null; }
        }
        private Located find(String path) {
            for (JarFile j : jars) {
                JarEntry e = j.getJarEntry(path);
                if (e != null) return new Located(j, e);
            }
            return null;
        }
        JsonObject readJson(String path) {
            byte[] data = read(path);
            if (data == null) return null;
            try { return new JsonParser().parse(new java.io.StringReader(new String(data, StandardCharsets.UTF_8))).getAsJsonObject(); }
            catch (Exception e) { return null; }
        }
    }

    private static void genModdedBlock(ModJarAccess jars, Path root, String ns, String base) throws IOException {
        JsonObject bs = jars.readJson("assets/" + ns + "/blockstates/" + base + ".json");
        if (bs == null || (!jars.exists("assets/" + ns + "/items/" + base + ".json")
                && !jars.exists("assets/" + ns + "/models/item/" + base + ".json"))) return;
        boolean pillar = false;
        String modelRef = null;
        if (bs.has("variants")) {
            for (Map.Entry<String, JsonElement> en : bs.getAsJsonObject("variants").entrySet()) {
                if (en.getKey().startsWith("axis=")) pillar = true;
                JsonElement v = en.getValue();
                if (v.isJsonArray() && v.getAsJsonArray().size() > 0) v = v.getAsJsonArray().get(0);
                if (v.isJsonObject() && v.getAsJsonObject().has("model")) {
                    modelRef = v.getAsJsonObject().get("model").getAsString();
                    break;
                }
            }
        }
        if (modelRef == null && bs.has("multipart")) {
            for (JsonElement part : bs.getAsJsonArray("multipart")) {
                JsonObject apply = part.getAsJsonObject().get("apply").isJsonObject()
                        ? part.getAsJsonObject().get("apply").getAsJsonObject()
                        : (part.getAsJsonObject().get("apply").getAsJsonArray().size() > 0
                           ? part.getAsJsonObject().get("apply").getAsJsonArray().get(0).getAsJsonObject() : null);
                if (apply != null && apply.has("model")) { modelRef = apply.get("model").getAsString(); break; }
            }
        }
        if (modelRef == null) { CompressedBlocks.LOGGER.warn("Runtime generation: skip block {}:{} (no model)", ns, base); return; }
        String[] mp = modelRef.split(":", 2);
        String mns = mp.length == 2 ? mp[0] : ns;
        String mrest = mp.length == 2 ? mp[1] : mp[0];
        if (!mrest.startsWith("block/")) { CompressedBlocks.LOGGER.warn("Runtime generation: skip block {}:{} (unsupported model {})", ns, base, modelRef); return; }
        String tex = pickBlockTexture(jars, resolveModel(jars, "block", mrest.substring(6), mns));
        if (tex == null) { CompressedBlocks.LOGGER.warn("Runtime generation: skip block {}:{} (no texture)", ns, base); return; }
        for (int t = 1; t <= 8; t++) {
            String cid = cname(ns, base, t);
            writeDarkened(jars, tex, root.resolve("assets/compressedblocks/textures/block/" + cid + ".png"), t);
            Path modelDir = root.resolve("assets/compressedblocks/models/block");
            JsonObject model = new JsonObject();
            if (pillar) {
                model.addProperty("parent", "minecraft:block/cube_column");
                JsonObject textures = new JsonObject();
                textures.addProperty("end", "compressedblocks:block/" + cid);
                textures.addProperty("side", "compressedblocks:block/" + cid);
                model.add("textures", textures);
                writeJson(modelDir.resolve(cid + ".json"), model);
                JsonObject horiz = new JsonObject();
                horiz.addProperty("parent", "minecraft:block/cube_column_horizontal");
                horiz.add("textures", textures);
                writeJson(modelDir.resolve(cid + "_horizontal.json"), horiz);
                JsonObject bsOut = new JsonObject();
                JsonObject variants = new JsonObject();
                JsonObject vx = new JsonObject(); vx.addProperty("model", "compressedblocks:block/" + cid + "_horizontal"); vx.addProperty("x", 90); vx.addProperty("y", 90);
                variants.add("axis=x", vx);
                JsonObject vy = new JsonObject(); vy.addProperty("model", "compressedblocks:block/" + cid);
                variants.add("axis=y", vy);
                JsonObject vz = new JsonObject(); vz.addProperty("model", "compressedblocks:block/" + cid + "_horizontal"); vz.addProperty("x", 90);
                variants.add("axis=z", vz);
                bsOut.add("variants", variants);
                writeJson(root.resolve("assets/compressedblocks/blockstates").resolve(cid + ".json"), bsOut);
            } else {
                model.addProperty("parent", "minecraft:block/cube_all");
                JsonObject textures = new JsonObject();
                textures.addProperty("all", "compressedblocks:block/" + cid);
                model.add("textures", textures);
                writeJson(modelDir.resolve(cid + ".json"), model);
                JsonObject bsOut = new JsonObject();
                JsonObject variants = new JsonObject();
                JsonObject empty = new JsonObject();
                empty.addProperty("model", "compressedblocks:block/" + cid);
                variants.add("", empty);
                bsOut.add("variants", variants);
                writeJson(root.resolve("assets/compressedblocks/blockstates").resolve(cid + ".json"), bsOut);
            }
            JsonObject itemDef = new JsonObject();
            JsonObject mdl = new JsonObject();
            mdl.addProperty("type", "minecraft:model");
            mdl.addProperty("model", "compressedblocks:block/" + cid);
            itemDef.add("model", mdl);
            writeJson(root.resolve("assets/compressedblocks/items").resolve(cid + ".json"), itemDef);
        }
    }

    private static void genModdedItem(ModJarAccess jars, Path root, String ns, String base) throws IOException {
        JsonObject itemDef = jars.readJson("assets/" + ns + "/items/" + base + ".json");
        if (itemDef == null || !itemDef.has("model") || !itemDef.get("model").isJsonObject()
                || !itemDef.getAsJsonObject("model").has("model")) return;
        String modelRef = itemDef.getAsJsonObject("model").get("model").getAsString();
        String[] mp = modelRef.split(":", 2);
        String mns = mp.length == 2 ? mp[0] : ns;
        String mrest = mp.length == 2 ? mp[1] : mp[0];
        String kind = mrest.startsWith("item/") ? "item" : mrest.startsWith("block/") ? "block" : null;
        if (kind == null) { CompressedBlocks.LOGGER.warn("Runtime generation: skip item {}:{} (unsupported model {})", ns, base, modelRef); return; }
        String tex = pickItemTexture(jars, resolveModel(jars, kind, mrest.substring(mrest.indexOf('/') + 1), mns));
        if (tex == null) { CompressedBlocks.LOGGER.warn("Runtime generation: skip item {}:{} (no texture)", ns, base); return; }
        for (int t = 1; t <= 8; t++) {
            String cid = cname(ns, base, t);
            writeDarkened(jars, tex, root.resolve("assets/compressedblocks/textures/item/" + cid + ".png"), t);
            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:item/generated");
            JsonObject textures = new JsonObject();
            textures.addProperty("layer0", "compressedblocks:item/" + cid);
            model.add("textures", textures);
            writeJson(root.resolve("assets/compressedblocks/models/item").resolve(cid + ".json"), model);
            JsonObject out = new JsonObject();
            JsonObject mdl = new JsonObject();
            mdl.addProperty("type", "minecraft:model");
            mdl.addProperty("model", "compressedblocks:item/" + cid);
            out.add("model", mdl);
            if (itemDef.has("tints")) out.add("tints", itemDef.get("tints"));
            writeJson(root.resolve("assets/compressedblocks/items").resolve(cid + ".json"), out);
        }
    }

    private static Map<String, String> resolveModel(ModJarAccess jars, String kind, String name, String ns) {
        Map<String, String> merged = new HashMap<>();
        Set<String> seen = new LinkedHashSet<>();
        List<String[]> stack = new ArrayList<>();
        stack.add(new String[]{kind, name, ns});
        while (!stack.isEmpty()) {
            String[] cur = stack.remove(stack.size() - 1);
            String key = cur[0] + "/" + cur[1] + "@" + cur[2];
            if (!seen.add(key)) continue;
            String path = "assets/" + cur[2] + "/models/" + cur[0] + "/" + cur[1] + ".json";
            JsonObject model = jars.readJson(path);
            if (model == null && !cur[2].equals("minecraft")) {
                model = jars.readJson("assets/minecraft/models/" + cur[0] + "/" + cur[1] + ".json");
            }
            if (model == null) continue;
            if (model.has("textures")) {
                for (Map.Entry<String, JsonElement> en : model.getAsJsonObject("textures").entrySet()) {
                    String v = en.getValue().isJsonObject() && en.getValue().getAsJsonObject().has("sprite")
                            ? en.getValue().getAsJsonObject().get("sprite").getAsString()
                            : en.getValue().getAsString();
                    if (v != null && !v.isEmpty()) merged.put(en.getKey(), v);
                }
            }
            if (model.has("parent")) {
                String parent = model.get("parent").getAsString();
                String pns, prest;
                if (parent.contains(":")) { String[] pp = parent.split(":", 2); pns = pp[0]; prest = pp[1]; }
                else { pns = cur[2]; prest = parent; }
                String pk = prest.startsWith("block/") ? "block" : "item";
                stack.add(new String[]{pk, prest.substring(prest.indexOf('/') + 1), pns});
            }
        }
        return merged;
    }

    private static String resolveTexture(ModJarAccess jars, String tex, Map<String, String> merged) {
        Set<String> seen = new java.util.HashSet<>();
        while (tex != null && tex.startsWith("#") && seen.add(tex)) {
            tex = merged.get(tex.substring(1));
        }
        if (tex == null) return null;
        String ns, rest;
        if (tex.contains(":")) { String[] pp = tex.split(":", 2); ns = pp[0]; rest = pp[1]; }
        else { ns = "minecraft"; rest = tex; }
        if (!(rest.startsWith("block/") || rest.startsWith("item/"))) return null;
        String path = "assets/" + (ns.equals("") ? "minecraft" : ns) + "/textures/" + rest + ".png";
        return jars.exists(path) ? path : null;
    }

    private static String pickBlockTexture(ModJarAccess jars, Map<String, String> merged) {
        for (String k : new String[]{"all", "side", "texture", "top", "bottom", "end", "cross", "wall", "pane", "plant"}) {
            String p = resolveTexture(jars, merged.get(k), merged);
            if (p != null) return p;
        }
        for (String v : merged.values()) {
            String p = resolveTexture(jars, v, merged);
            if (p != null) return p;
        }
        return null;
    }

    private static String pickItemTexture(ModJarAccess jars, Map<String, String> merged) {
        for (String k : new String[]{"layer0", "layer1", "layer2", "layer3"}) {
            String p = resolveTexture(jars, merged.get(k), merged);
            if (p != null) return p;
        }
        for (String v : merged.values()) {
            String p = resolveTexture(jars, v, merged);
            if (p != null) return p;
        }
        return null;
    }

    private static void writeDarkened(ModJarAccess jars, String texPath, Path dest, int tier) throws IOException {
        byte[] data = jars.read(texPath);
        if (data == null) return;
        BufferedImage img = ImageIO.read(new java.io.ByteArrayInputStream(data));
        if (img == null) return;
        float f = BRIGHTNESS[tier - 1];
        float edge = EDGE_DARKEN[tier - 1];
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                float factor = (x == 0 || y == 0 || x == img.getWidth() - 1 || y == img.getHeight() - 1) ? f * edge : f;
                int r = Math.min(255, Math.max(0, (int) (((rgb >> 16) & 0xFF) * factor)));
                int g = Math.min(255, Math.max(0, (int) (((rgb >> 8) & 0xFF) * factor)));
                int b = Math.min(255, Math.max(0, (int) ((rgb & 0xFF) * factor)));
                img.setRGB(x, y, (rgb & 0xFF000000) | (r << 16) | (g << 8) | b);
            }
        }
        Files.createDirectories(dest.getParent());
        if (!ImageIO.write(img, "png", dest.toFile())) {
            throw new IOException("Failed to write image " + dest);
        }
    }

    /** Enable the generated resourcepack on the client via options.txt (best effort). */
    public static void enableClientPack(Path gameDir) {
        Path options = gameDir.resolve("options.txt");
        String packId = "file/" + PACK_ID;
        try {
            List<String> lines = Files.exists(options) ? Files.readAllLines(options) : new ArrayList<>();
            boolean found = false;
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).startsWith("pack.enabled:")) {
                    String v = lines.get(i).substring("pack.enabled:".length()).trim();
                    JsonArray arr = new JsonArray();
                    try {
                        for (JsonElement e : new JsonParser().parse(new java.io.StringReader(v)).getAsJsonArray()) arr.add(e.getAsString());
                    } catch (Exception ignored) {}
                    if (!contains(arr, packId)) arr.add(packId);
                    lines.set(i, "pack.enabled:" + GSON.toJson(arr));
                    found = true;
                }
            }
            if (!found) {
                JsonArray arr = new JsonArray();
                arr.add(packId);
                lines.add("pack.enabled:" + GSON.toJson(arr));
            }
            Files.write(options, lines);
        } catch (IOException e) {
            CompressedBlocks.LOGGER.warn("Runtime generation: failed to enable resourcepack in options.txt", e);
        }
    }

    private static boolean contains(JsonArray arr, String v) {
        for (JsonElement e : arr) if (e.getAsString().equals(v)) return true;
        return false;
    }
}
