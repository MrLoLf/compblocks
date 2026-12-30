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
                boolean added = client.getResourcePackManager().addPack("file/" + RuntimeGeneration.PACK_ID);
                CompressedBlocks.LOGGER.info("Runtime generation: client pack added: {}", added);
                client.reloadResourcePacks();
            } catch (Throwable t) {
                CompressedBlocks.LOGGER.warn("Runtime generation: failed to enable client resourcepack", t);
            }
        });
    }
}
