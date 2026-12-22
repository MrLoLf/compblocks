package net.mrlolf.compressedblocks.util;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.mrlolf.compressedblocks.CompressedBlocks;
import net.mrlolf.compressedblocks.block.compressedblocks;

public class ModRegistries {
    public static void registerModStuffs(){
        registerFlammableBlock();
    }

    private static void registerFlammableBlock(){
        CompressedBlocks.LOGGER.info("Registering Flamable Blocks for "+ CompressedBlocks.MOD_ID);
        FlammableBlockRegistry registry = FlammableBlockRegistry.getDefaultInstance();
        registry.add(compressedblocks.COMPRESSED_ACACIA, 10, 5);
        registry.add(compressedblocks.COMPRESSED_ACACIA2, 10, 5);
        registry.add(compressedblocks.COMPRESSED_ACACIA3, 10, 5);
        registry.add(compressedblocks.COMPRESSED_ACACIA4, 15, 5);
        registry.add(compressedblocks.COMPRESSED_ACACIA5, 15, 5);
        registry.add(compressedblocks.COMPRESSED_ACACIA6, 20, 5);
        registry.add(compressedblocks.COMPRESSED_ACACIA7, 20, 5);
        registry.add(compressedblocks.COMPRESSED_ACACIA8, 30, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH, 10, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH2, 10, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH3, 10, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH4, 15, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH5, 15, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH6, 20, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH7, 20, 5);
        registry.add(compressedblocks.COMPRESSED_BIRCH8, 30, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK, 10, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK2, 10, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK3, 10, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK4, 15, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK5, 15, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK6, 20, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK7, 20, 5);
        registry.add(compressedblocks.COMPRESSED_DARK_OAK8, 30, 5);
        registry.add(compressedblocks.COMPRESSED_OAK, 10, 5);
        registry.add(compressedblocks.COMPRESSED_OAK2, 10, 5);
        registry.add(compressedblocks.COMPRESSED_OAK3, 10, 5);
        registry.add(compressedblocks.COMPRESSED_OAK4, 15, 5);
        registry.add(compressedblocks.COMPRESSED_OAK5, 15, 5);
        registry.add(compressedblocks.COMPRESSED_OAK6, 20, 5);
        registry.add(compressedblocks.COMPRESSED_OAK7, 20, 5);
        registry.add(compressedblocks.COMPRESSED_OAK8, 30, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE, 10, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE2, 10, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE3, 10, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE4, 15, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE5, 15, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE6, 20, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE7, 20, 5);
        registry.add(compressedblocks.COMPRESSED_JUNGLE8, 30, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE, 10, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE2, 10, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE3, 10, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE4, 15, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE5, 15, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE6, 20, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE7, 20, 5);
        registry.add(compressedblocks.COMPRESSED_SPRUCE8, 30, 5);
    }
}
