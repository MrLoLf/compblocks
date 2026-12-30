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

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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
    private static final Pattern QUOTED = Pattern.compile("\"([^\"]+)\"");

    public static void registerBlocks(ItemGroup ownTab) {
        CompressedBlocks.LOGGER.info("Registering Blocks for " + MOD_ID);
        Allowlist allowlist = loadAllowlist();
        int blockCount = 0, itemCount = 0;
        for (Identifier key : new ArrayList<>(Registry.BLOCK.getIds())) {
            if (!allowlist.blocks.contains(fullId(key))) continue;
            Block source = Registry.BLOCK.get(key);
            if (source == null) continue;
            for (int tier = 1; tier <= 8; tier++) {
                String name = compressedName(key, tier);
                Block compressed = createCompressedBlock(source, name, tier, ownTab);
                registerBlockItem(name, compressed, key, tier, ownTab);
                COMPRESSED_SOURCE.put(compressed, source);
                blockCount++;
            }
        }
        for (Identifier key : new ArrayList<>(Registry.ITEM.getIds())) {
            if (!allowlist.items.contains(fullId(key))) continue;
            Item source = Registry.ITEM.get(key);
            if (source == null || source == Items.AIR || (source instanceof BlockItem && allowlist.blocks.contains(fullId(key)))) continue;
            for (int tier = 1; tier <= 8; tier++) {
                String name = compressedName(key, tier);
                Registry.register(Registry.ITEM, new Identifier(MOD_ID, name),
                        new Item(new FabricItemSettings().group(ownTab != null ? ownTab : ItemGroup.BUILDING_BLOCKS)));
                itemCount++;
            }
        }
        CompressedBlocks.LOGGER.info("Registered {} compressed blocks and {} compressed items", blockCount, itemCount);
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
            return new Allowlist(normalize(extractArray(json, "blocks")), normalize(extractArray(json, "items")));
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
