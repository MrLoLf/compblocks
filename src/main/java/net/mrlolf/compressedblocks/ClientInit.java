package net.mrlolf.compressedblocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.mrlolf.compressedblocks.runtime.RuntimeGeneration;

@Environment(EnvType.CLIENT)
public final class ClientInit implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RuntimeGeneration.generateClientResourcepack(FabricLoader.getInstance().getGameDir());
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            try {
                var mgr = client.getResourcePackManager();
                mgr.scanPacks();
                java.util.Collection<String> selected = new java.util.ArrayList<>(mgr.getEnabledNames());
                if (!selected.contains("file/" + RuntimeGeneration.PACK_ID)) selected.add("file/" + RuntimeGeneration.PACK_ID);
                mgr.setEnabledProfiles(selected);
                CompressedBlocks.LOGGER.info("Runtime generation: client pack enabled: {}", mgr.getEnabledNames().contains("file/" + RuntimeGeneration.PACK_ID));
                client.reloadResources();
            } catch (Throwable t) {
                CompressedBlocks.LOGGER.warn("Runtime generation: failed to enable client resourcepack", t);
            }
        });
    }
}
