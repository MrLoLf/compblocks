package net.mrlolf.compressedblocks;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.mrlolf.compressedblocks.runtime.RuntimeGeneration;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.mrlolf.compressedblocks.block.compressedblocks;
import net.mrlolf.compressedblocks.config.CompressedConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CompressedBlocks.MOD_ID)
public class CompressedBlocks {
    public static final String MOD_ID = "compressedblocks";
    private static boolean clientPackEnabled;
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CompressedBlocks(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CompressedConfig.SPEC);
        CompressedConfig.configFileName = "compressedblocks-common.toml";
        CompressedConfig.loadFromFile(FMLPaths.CONFIGDIR.get());
        modBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, compressedblocks::onRegisterBlocks);
        modBus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, compressedblocks::onRegisterItems);
        if (CompressedConfig.creativeTab.equals("own")) {
            compressedblocks.TABS.register("compressedblocks", compressedblocks::createOwnTab);
            compressedblocks.TABS.register(modBus);
        }
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> {
            if (clientPackEnabled) return;
            clientPackEnabled = true;
            try {
                var mc = net.minecraft.client.Minecraft.getInstance();
                if (mc != null) {
                    boolean added = mc.getResourcePackRepository().addPack("file/" + RuntimeGeneration.PACK_ID);
                    LOGGER.info("Runtime generation: client pack added: {} selected={}", added, mc.getResourcePackRepository().getSelectedIds());
                    mc.reloadResourcePacks();
                }
            } catch (Throwable t) {
                LOGGER.warn("Runtime generation: failed to enable client resourcepack", t);
            }
        });
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (!CompressedConfig.creativeTab.equals("building_blocks")
                    || !event.getTabKey().equals(compressedblocks.CREATIVE_TAB)) {
                return;
            }
            for (Item holder : compressedblocks.CREATIVE_TAB_HOLDERS) {
                event.accept(new ItemStack(holder));
            }
        });
    }
}
