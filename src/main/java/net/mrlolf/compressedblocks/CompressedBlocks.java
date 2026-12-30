package net.mrlolf.compressedblocks;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.mrlolf.compressedblocks.block.compressedblocks;
import net.mrlolf.compressedblocks.config.CompressedConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CompressedBlocks.MOD_ID)
public class CompressedBlocks {
    public static final String MOD_ID = "compressedblocks";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CompressedBlocks(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CompressedConfig.SPEC);
        CompressedConfig.configFileName = "compressedblocks-common.toml";
        CompressedConfig.loadFromFile(FMLPaths.CONFIGDIR.get());
        modBus.addListener(compressedblocks::onRegisterBlocks);
        modBus.addListener(compressedblocks::onRegisterItems);
        if (CompressedConfig.creativeTab.equals("own")) {
            compressedblocks.TABS.register("compressedblocks", compressedblocks::createOwnTab);
            compressedblocks.TABS.register(modBus);
        }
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
