package net.mrlolf.compressedblocks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.mrlolf.compressedblocks.runtime.RuntimeGeneration;
import net.mrlolf.compressedblocks.block.compressedblocks;
import net.mrlolf.compressedblocks.config.CompressedConfig;
import net.mrlolf.compressedblocks.util.ModRegistries;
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
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            RuntimeGeneration.generateServerDatapack(server.getWorldPath(net.minecraft.world.level.storage.LevelResource.DATAPACK_DIR));
            try {
                var repo = server.getPackRepository();
                repo.reload();
                boolean added = repo.addPack("file/" + RuntimeGeneration.PACK_ID);
                LOGGER.info("Runtime generation: datapack added to pack repository: {}", added);
                if (added) {
                    java.util.Collection<String> selected = new java.util.ArrayList<>(repo.getSelectedIds());
                    if (!selected.contains("file/" + RuntimeGeneration.PACK_ID)) selected.add("file/" + RuntimeGeneration.PACK_ID);
                    server.reloadResources(selected);
                }
            } catch (Throwable t) {
                LOGGER.warn("Runtime generation: failed to enable datapack", t);
            }
        });
        if (CompressedConfig.creativeTab.equals("own")) {
            compressedblocks.registerOwnTab();
        } else if (CompressedConfig.creativeTab.equals("building_blocks")) {
            CreativeModeTabEvents.modifyOutputEvent(compressedblocks.CREATIVE_TAB)
                    .register(output -> {
                        for (var item : compressedblocks.CREATIVE_TAB_ITEMS) {
                            output.accept(new net.minecraft.world.item.ItemStack(item));
                        }
                    });
        }
    }
}
