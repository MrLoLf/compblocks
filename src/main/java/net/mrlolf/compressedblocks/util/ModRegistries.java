package net.mrlolf.compressedblocks.util;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.mrlolf.compressedblocks.CompressedBlocks;
import net.mrlolf.compressedblocks.config.CompressedConfig;
import net.mrlolf.compressedblocks.block.compressedblocks;

public class ModRegistries {
    private static final int[] IGNITE_ODDS = {10, 10, 10, 15, 15, 20, 20, 30};

    public static void registerModStuffs() {
        if (!CompressedConfig.flammability) {
            return;
        }
        registerFlammableBlock();
    }

    private static void registerFlammableBlock() {
        CompressedBlocks.LOGGER.info("Registering Flamable Blocks for " + CompressedBlocks.MOD_ID);
        FlammableBlockRegistry registry = FlammableBlockRegistry.getDefaultInstance();
        for (var entry : compressedblocks.COMPRESSED_SOURCE.entrySet()) {
            var sourceFlammability = registry.get(entry.getValue());
            if (sourceFlammability == null) {
                continue;
            }
            registry.add(entry.getKey(), IGNITE_ODDS[tierOf(entry.getKey()) - 1], 5);
        }
    }

    private static int tierOf(net.minecraft.world.level.block.Block block) {
        String path = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).getPath();
        int idx = path.lastIndexOf("_x");
        return idx >= 0 ? Integer.parseInt(path.substring(idx + 2)) : 1;
    }
}
