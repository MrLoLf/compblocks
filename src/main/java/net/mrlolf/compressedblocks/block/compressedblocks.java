package net.mrlolf.compressedblocks.block;

import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.Block;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.PillarBlock;
import net.mrlolf.compressedblocks.block.GravityBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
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
    private static final Set<String> blockItemHandled = new HashSet<>();
    public static final Set<String> HANDLED_MODDED_BLOCKS = new LinkedHashSet<>();
    public static final Set<String> HANDLED_MODDED_ITEMS = new LinkedHashSet<>();
    private static final Set<String> handledBlocks = new HashSet<>();
    private static final Set<String> handledItems = new HashSet<>();

    /** Items to show in the creative tab (filtered by config). */
    public static final List<Item> CREATIVE_TAB_ITEMS = new ArrayList<>();
    private static final Pattern QUOTED = Pattern.compile("\"([^\"]+)\"");

    public static void registerBlocks() {
        CompressedBlocks.LOGGER.info("Registering Blocks for " + MOD_ID);
        Allowlist allowlist = loadAllowlist();
        handledBlocks.clear();
        handledItems.clear();
        // Content from mods initializing after us: register callbacks first,
        // then scan what is already registered.
        RegistryEntryAddedCallback.event(Registries.BLOCK)
                .register((int id, Identifier key, Block source) -> handleBlockEntry(key, source, allowlist));
        RegistryEntryAddedCallback.event(Registries.ITEM)
                .register((int id, Identifier key, Item source) -> handleItemEntry(key, source, allowlist));
        int blockCount = 0, itemCount = 0;
        for (Identifier key : new ArrayList<>(Registries.BLOCK.getIds())) {
            Block source = Registries.BLOCK.get(key);
            if (source != null) {
                blockCount += handleBlockEntry(key, source, allowlist);
            }
        }
        for (Identifier key : new ArrayList<>(Registries.ITEM.getIds())) {
            Item source = Registries.ITEM.get(key);
            if (source != null) {
                itemCount += handleItemEntry(key, source, allowlist);
            }
        }
                RuntimeGeneration.generateServerDatapack(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("world").resolve("datapacks"));
        CompressedBlocks.LOGGER.info("Registered {} compressed blocks and {} compressed items", blockCount, itemCount);
    }

    private static int handleBlockEntry(Identifier key, Block source, Allowlist allowlist) {
        if (CompressedConfig.isBlacklisted(key.getNamespace(), key.getPath())) {
            return 0;
        }
        if (key.getNamespace().equals(MOD_ID) || !allowlist.blocks.contains(fullId(key)) || !handledBlocks.add(fullId(key))) {
            return 0;
        }
        int count = 0;
        for (int tier = 1; tier <= 8; tier++) {
            String name = compressedName(key, tier);
            Block compressed = createCompressedBlock(source, name, tier);
            registerBlockItem(name, compressed, key, tier);
            COMPRESSED_SOURCE.put(compressed, source);
            count++;
        }
        blockItemHandled.add(fullId(key));
        if (!key.getNamespace().equals("minecraft") && !key.getNamespace().equals(MOD_ID)) {
            HANDLED_MODDED_BLOCKS.add(fullId(key));
            RuntimeGeneration.generateServerDatapack(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("world").resolve("datapacks"));
        }
        return count;
    }

    private static int handleItemEntry(Identifier key, Item source, Allowlist allowlist) {
        if (CompressedConfig.isBlacklisted(key.getNamespace(), key.getPath())) {
            return 0;
        }
        if (key.getNamespace().equals(MOD_ID) || !allowlist.items.contains(fullId(key))
                || source == Items.AIR || blockItemHandled.contains(fullId(key)) || !handledItems.add(fullId(key))) {
            return 0;
        }
        int count = 0;
        for (int tier = 1; tier <= 8; tier++) {
            String name = compressedName(key, tier);
                Item item = Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name),
                        new Item(new Item.Settings().registryKey(
                                net.minecraft.registry.RegistryKey.of(
                                        net.minecraft.registry.RegistryKey.ofRegistry(Identifier.of("minecraft", "item")),
                                        Identifier.of(MOD_ID, name)))));
            if (CompressedConfig.showInCreativeTab(key.getNamespace(), key.getPath(), tier)) {
                CREATIVE_TAB_ITEMS.add(item);
            }
            count++;
        }
        if (!key.getNamespace().equals("minecraft") && !key.getNamespace().equals(MOD_ID)) {
            HANDLED_MODDED_ITEMS.add(fullId(key));
            RuntimeGeneration.generateServerDatapack(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("world").resolve("datapacks"));
        }
        return count;
    }

    private static Block createCompressedBlock(Block source, String name, int tier) {
        var settings = Block.Settings.create()
                .strength(HARDNESS[tier - 1], RESISTANCE[tier - 1]).requiresTool()
                .registryKey(net.minecraft.registry.RegistryKey.of(
                        net.minecraft.registry.RegistryKey.ofRegistry(Identifier.of("minecraft", "block")),
                                Identifier.of(MOD_ID, name)))
                .lootTable(java.util.Optional.of(net.minecraft.registry.RegistryKey.of(
                        net.minecraft.registry.RegistryKey.ofRegistry(Identifier.of("minecraft", "loot_table")),
                        Identifier.of(MOD_ID, "blocks/" + name))));
        if (source instanceof FallingBlock && CompressedConfig.gravityBlocks) return new GravityBlock(settings);
        if (source instanceof PillarBlock) return new PillarBlock(settings);
        return new Block(settings);
    }

    private static void registerBlockItem(String name, Block block, Identifier key, int tier) {
        Item item = Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name),
                new BlockItem(block, new Item.Settings().useBlockPrefixedTranslationKey().registryKey(
                        net.minecraft.registry.RegistryKey.of(
                                net.minecraft.registry.RegistryKey.ofRegistry(Identifier.of("minecraft", "item")),
                                Identifier.of(MOD_ID, name)))));
        if (CompressedConfig.showInCreativeTab(key.getNamespace(), key.getPath(), tier)) {
            CREATIVE_TAB_ITEMS.add(item);
        }
        Registry.register(Registries.BLOCK, Identifier.of(MOD_ID, name), block);
    }

    private static String fullId(Identifier key) {
        return key.getNamespace() + ":" + key.getPath();
    }

    private static String compressedName(Identifier key, int tier) {
        return key.getNamespace().equals("minecraft")
                ? "compressed_" + key.getPath() + "_x" + tier
                : "compressed_" + key.getNamespace() + "_" + key.getPath() + "_x" + tier;
    }

    public static void registerOwnTab() {
        ItemGroup tab = ItemGroup.create(ItemGroup.Row.BOTTOM, 0)
                .displayName(Text.literal("Compressed Blocks"))
                .icon(() -> new net.minecraft.item.ItemStack(Items.COMMAND_BLOCK))
                .entries((displayContext, entries) -> {
                    if (!CompressedConfig.creativeTab.equals("own")) {
                        return;
                    }
                    for (Item item : CREATIVE_TAB_ITEMS) {
                        entries.add(new net.minecraft.item.ItemStack(item));
                    }
                })
                .build();
        Registry.register(Registries.ITEM_GROUP, Identifier.of(MOD_ID, "compressedblocks"), tab);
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
