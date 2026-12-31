package net.mrlolf.compressedblocks;

import net.fabricmc.api.ModInitializer;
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
        var tab = CompressedConfig.creativeTab.equals("own")
                ? compressedblocks.createOwnTab()
                : null;
        compressedblocks.registerBlocks(tab);
        ModRegistries.registerModStuffs();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            RuntimeGeneration.generateServerDatapack(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("world").resolve("datapacks"));
            try {
                var mgr = server.getDataPackManager();
                mgr.scanPacks();
                boolean added = mgr.enable("file/" + RuntimeGeneration.PACK_ID);
                LOGGER.info("Runtime generation: datapack enabled: {}", added);
                if (added) {
                    java.util.Collection<String> selected = new java.util.ArrayList<>(mgr.getEnabledNames());
                    if (!selected.contains("file/" + RuntimeGeneration.PACK_ID)) selected.add("file/" + RuntimeGeneration.PACK_ID);
                    server.reloadResources(selected);
                }
            } catch (Throwable t) {
                LOGGER.warn("Runtime generation: failed to enable datapack", t);
            }
        });
    }
}
