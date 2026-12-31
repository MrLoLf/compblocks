package net.mrlolf.compressedblocks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.mrlolf.compressedblocks.runtime.RuntimeGeneration;
import net.mrlolf.compressedblocks.block.compressedblocks;
import net.mrlolf.compressedblocks.config.CompressedConfig;
import net.mrlolf.compressedblocks.util.ModRegistries;
import net.minecraft.item.ItemGroups;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CompressedBlocks implements ModInitializer {
    public static final String MOD_ID = "compressedblocks";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);
    @Override
    public void onInitialize(){
        CompressedConfig.load();
        compressedblocks.registerBlocks();
        ModRegistries.registerModStuffs();
        if (CompressedConfig.creativeTab.equals("own")) {
            compressedblocks.registerOwnTab();
        } else if (CompressedConfig.creativeTab.equals("building_blocks")) {
            ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS)
                    .register(entries -> {
                        for (var item : compressedblocks.CREATIVE_TAB_ITEMS) {
                            entries.add(item);
                        }
                    });
        }
    }
}
