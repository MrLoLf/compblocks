package net.mrlolf.compressedblocks.block;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.Identifier;
import net.mrlolf.compressedblocks.CompressedBlocks;
import net.mrlolf.compressedblocks.config.CompressedConfig;
import net.mrlolf.compressedblocks.runtime.RuntimeGeneration;
import net.mrlolf.compressedblocks.runtime.RuntimeGeneration;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static net.mrlolf.compressedblocks.CompressedBlocks.MOD_ID;

/** Universal compression (x1..x8) for every vanilla block/item in universal_allowlist.json. */
public class compressedblocks {

    private static final float[] HARDNESS = {2f, 2f, 2f, 2f, 3f, 3f, 4f, 4f};
    private static final float[] RESISTANCE = {40f, 100f, 200f, 1000f, 2000f, 5000f, 10000f, 100000f};
    public static final Map<Block, Block> COMPRESSED_SOURCE = new LinkedHashMap<>();
    public static final Set<String> HANDLED_MODDED_BLOCKS = new LinkedHashSet<>();
    public static final Set<String> HANDLED_MODDED_ITEMS = new LinkedHashSet<>();
    private static final Set<String> handledBlocks = new HashSet<>();
    private static final Set<String> handledItems = new HashSet<>();
    private static ItemGroup activeOwnTab;
    private static Allowlist cachedAllowlist;
    private static boolean initialized;
    private static final Pattern QUOTED = Pattern.compile("\"([^\"]+)\"");

    public static void registerBlocks(ItemGroup ownTab) {
        CompressedBlocks.LOGGER.info("Registering Blocks for " + MOD_ID);
        Allowlist allowlist = loadAllowlist();
        cachedAllowlist = allowlist;
        activeOwnTab = ownTab;
        handledBlocks.clear();
        handledItems.clear();
        int blockCount = 0, itemCount = 0;
        for (Identifier key : new ArrayList<>(Registry.BLOCK.getIds())) {
            Block source = Registry.BLOCK.get(key);
            if (source != null) {
                blockCount += handleBlockEntry(key, source, allowlist, ownTab);
            }
        }
        for (Identifier key : new ArrayList<>(Registry.ITEM.getIds())) {
            Item source = Registry.ITEM.get(key);
            if (source != null) {
                itemCount += handleItemEntry(key, source, allowlist, ownTab);
            }
        }
        initialized = true;
                RuntimeGeneration.generateServerDatapack(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("world").resolve("datapacks"));
        CompressedBlocks.LOGGER.info("Registered {} compressed blocks and {} compressed items", blockCount, itemCount);
    }

    public static void onRegistryRegister(Registry<?> registry, Identifier id, Object value) {
        if (!initialized || cachedAllowlist == null || id.getNamespace().equals(MOD_ID)) {
            return;
        }
        if (registry == Registry.BLOCK && value instanceof Block block) {
            handleBlockEntry(id, block, cachedAllowlist, activeOwnTab);
        } else if (registry == Registry.ITEM && value instanceof Item item) {
            handleItemEntry(id, item, cachedAllowlist, activeOwnTab);
        }
    }

    private static int handleBlockEntry(Identifier key, Block source, Allowlist allowlist, ItemGroup ownTab) {
        if (CompressedConfig.isBlacklisted(key.getNamespace(), key.getPath())) {
            return 0;
        }
        if (key.getNamespace().equals(MOD_ID) || !allowlist.blocks.contains(fullId(key)) || !handledBlocks.add(fullId(key))) {
            return 0;
        }
        int count = 0;
        for (int tier = 1; tier <= 8; tier++) {
            String name = compressedName(key, tier);
            Block compressed = createCompressedBlock(source, name, tier, ownTab);
            registerBlockItem(name, compressed, key, tier, ownTab);
            COMPRESSED_SOURCE.put(compressed, source);
            count++;
        }
        if (!key.getNamespace().equals("minecraft") && !key.getNamespace().equals(MOD_ID)) {
            HANDLED_MODDED_BLOCKS.add(fullId(key));
            RuntimeGeneration.generateServerDatapack(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("world").resolve("datapacks"));
        }
        return count;
    }

    private static int handleItemEntry(Identifier key, Item source, Allowlist allowlist, ItemGroup ownTab) {
        if (CompressedConfig.isBlacklisted(key.getNamespace(), key.getPath())) {
            return 0;
        }
        if (key.getNamespace().equals(MOD_ID) || !allowlist.items.contains(fullId(key))
                || source == Items.AIR || (source instanceof BlockItem && allowlist.blocks.contains(fullId(key)))
                || !handledItems.add(fullId(key))) {
            return 0;
        }
        int count = 0;
        for (int tier = 1; tier <= 8; tier++) {
            String name = compressedName(key, tier);
            Registry.register(Registry.ITEM, new Identifier(MOD_ID, name),
                    new Item(new FabricItemSettings().group(ownTab != null ? ownTab : ItemGroup.BUILDING_BLOCKS)));
            count++;
        }
        if (!key.getNamespace().equals("minecraft") && !key.getNamespace().equals(MOD_ID)) {
            HANDLED_MODDED_ITEMS.add(fullId(key));
            RuntimeGeneration.generateServerDatapack(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("world").resolve("datapacks"));
        }
        return count;
    }

    private static Block createCompressedBlock(Block source, String name, int tier, ItemGroup ownTab) {
        var settings = Block.Settings.of(net.minecraft.block.Material.DECORATION,
                net.minecraft.block.MapColor.GRAY)
                .strength(HARDNESS[tier - 1], RESISTANCE[tier - 1]).requiresTool();
        if (source instanceof FallingBlock && CompressedConfig.gravityBlocks) return new FallingBlock(settings);
        if (source instanceof PillarBlock) return new PillarBlock(settings);
        return new Block(settings);
    }

    private static void registerBlockItem(String name, Block block, Identifier key, int tier, ItemGroup ownTab) {
        Registry.register(Registry.ITEM, new Identifier(MOD_ID, name),
                new BlockItem(block, new FabricItemSettings().group(ownTab != null ? ownTab : ItemGroup.BUILDING_BLOCKS)));
        Registry.register(Registry.BLOCK, new Identifier(MOD_ID, name), block);
    }

    private static String fullId(Identifier key) {
        return key.getNamespace() + ":" + key.getPath();
    }

    private static String compressedName(Identifier key, int tier) {
        return key.getNamespace().equals("minecraft")
                ? "compressed_" + key.getPath() + "_x" + tier
                : "compressed_" + key.getNamespace() + "_" + key.getPath() + "_x" + tier;
    }

    public static ItemGroup createOwnTab() {
        // 1.18.2: old-style ItemGroup(column, name); items are assigned to it
        // via FabricItemSettings.group() at registration time. The tab appears
        // in creative inventory from all created groups.
        return new ItemGroup(0, "compressedblocks") {
            @Override
            public net.minecraft.item.ItemStack createIcon() {
                return new net.minecraft.item.ItemStack(Items.COMMAND_BLOCK);
            }
        };
    }

    private static List<String> normalize(List<String> entries) {
        List<String> out = new ArrayList<>();
        for (String e : entries) {
            out.add(e.contains(":") ? e : "minecraft:" + e);
        }
        return out;
    }

    private record Allowlist(List<String> blocks, List<String> items) {}

    private static Allowlist loadAllowlist() {
        try (InputStream in = compressedblocks.class.getResourceAsStream("/assets/compressedblocks/universal_allowlist.json")) {
            if (in == null) throw new IllegalStateException("universal_allowlist.json missing");
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            List<String> blocks = normalize(extractArray(json, "blocks"));
            List<String> items = normalize(extractArray(json, "items"));
            for (String entry : CompressedConfig.moddedAllowlist) {
                String normalized = entry.contains(":") ? entry : "minecraft:" + entry;
                if (!blocks.contains(normalized)) blocks.add(normalized);
                if (!items.contains(normalized)) items.add(normalized);
            }
            return new Allowlist(blocks, items);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load universal_allowlist.json", e);
        }
    }

    private static List<String> extractArray(String json, String key) {
        List<String> out = new ArrayList<>();
        Matcher km = Pattern.compile("\"" + key + "\"\\s*:\\s*\\[").matcher(json);
        if (!km.find()) return out;
        int end = json.indexOf(']', km.end());
        if (end < 0) return out;
        Matcher m = QUOTED.matcher(json.substring(km.end(), end));
        while (m.find()) out.add(m.group(1));
        return out;
    }
}
