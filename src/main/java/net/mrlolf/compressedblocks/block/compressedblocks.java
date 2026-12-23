package net.mrlolf.compressedblocks.block;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.block.Block;
import net.minecraft.block.FallingBlock;
import net.mrlolf.compressedblocks.block.GravityBlock;
import net.minecraft.block.PillarBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.mrlolf.compressedblocks.CompressedBlocks;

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

    public static void registerBlocks() {
        CompressedBlocks.LOGGER.info("Registering Blocks for " + MOD_ID);
        Allowlist allowlist = loadAllowlist();
        int blockCount = 0, itemCount = 0;
        for (Identifier key : new ArrayList<>(Registries.BLOCK.getIds())) {
            if (!key.getNamespace().equals("minecraft") || !allowlist.blocks.contains(key.getPath())) continue;
            Block source = Registries.BLOCK.get(key);
            if (source == null) continue;
            for (int tier = 1; tier <= 8; tier++) {
                Block compressed = createCompressedBlock(source, tier);
                registerBlockItem("compressed_" + key.getPath() + "_x" + tier, compressed);
                COMPRESSED_SOURCE.put(compressed, source);
                blockCount++;
            }
        }
        for (Identifier key : new ArrayList<>(Registries.ITEM.getIds())) {
            if (!key.getNamespace().equals("minecraft") || !allowlist.items.contains(key.getPath())) continue;
            Item source = Registries.ITEM.get(key);
            if (source == null || source == Items.AIR || source instanceof BlockItem) continue;
            for (int tier = 1; tier <= 8; tier++) {
                String name = "compressed_" + key.getPath() + "_x" + tier;
                Item item = Registry.register(Registries.ITEM, new Identifier(MOD_ID, name),
                        new Item(new FabricItemSettings()));
                ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> entries.add(item));
                itemCount++;
            }
        }
        CompressedBlocks.LOGGER.info("Registered {} compressed blocks and {} compressed items", blockCount, itemCount);
    }

    private static Block createCompressedBlock(Block source, int tier) {
        var settings = FabricBlockSettings.copy(source)
                .strength(HARDNESS[tier - 1], RESISTANCE[tier - 1]).requiresTool();
        if (source instanceof FallingBlock) return new GravityBlock(settings);
        if (source instanceof PillarBlock) return new PillarBlock(settings);
        return new Block(settings);
    }

    private static void registerBlockItem(String name, Block block) {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> entries.add(block));
        Registry.register(Registries.ITEM, new Identifier(MOD_ID, name),
                new BlockItem(block, new FabricItemSettings()));
        Registry.register(Registries.BLOCK, new Identifier(MOD_ID, name), block);
    }

    private record Allowlist(List<String> blocks, List<String> items) {}

    private static Allowlist loadAllowlist() {
        try (InputStream in = compressedblocks.class.getResourceAsStream("/assets/compressedblocks/universal_allowlist.json")) {
            if (in == null) throw new IllegalStateException("universal_allowlist.json missing");
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return new Allowlist(extractArray(json, "blocks"), extractArray(json, "items"));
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
