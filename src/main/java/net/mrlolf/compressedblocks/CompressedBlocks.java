package net.mrlolf.compressedblocks;

import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.mrlolf.compressedblocks.block.compressedblocks;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(CompressedBlocks.MOD_ID)
public class CompressedBlocks {
    public static final String MOD_ID = "compressedblocks";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public CompressedBlocks(IEventBus modBus) {
        compressedblocks.BLOCKS.register(modBus);
        compressedblocks.ITEMS.register(modBus);
        compressedblocks.registerBlocks();
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (!event.getTabKey().equals(compressedblocks.CREATIVE_TAB)) {
                return;
            }
            for (var holder : compressedblocks.CREATIVE_TAB_HOLDERS) {
                event.accept(new ItemStack(holder.get()));
            }
        });
    }
}
