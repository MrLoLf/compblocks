package net.mrlolf.compressedblocks.integration.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/** One source material -> its x1..x8 compressed variants (JEI chain view). */
public final class CompressionChainRecipe {
    private final ItemStack source;
    private final List<ItemStack> tiers;

    public CompressionChainRecipe(ItemStack source, List<ItemStack> tiers) {
        this.source = source;
        this.tiers = List.copyOf(tiers);
    }

    public ItemStack getSource() {
        return source;
    }

    public List<ItemStack> getTiers() {
        return tiers;
    }
}
