package net.mrlolf.compressedblocks.integration.jei;

import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.constants.VanillaTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Compression chain: source item on the left, x1..x8 compressed variants
 * on the right. JEI 20+ (Minecraft 1.21.4+ / 26.x).
 */
public final class CompressionChainCategory extends AbstractRecipeCategory<CompressionChainRecipe> {
    public CompressionChainCategory(IGuiHelper guiHelper, ItemStack icon) {
        super(CompressedBlocksJeiPlugin.COMPRESSION_CHAIN,
              Component.translatable("jei.compressedblocks.compression_chain"),
              guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon), 180, 54);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CompressionChainRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(1, 19).setStandardSlotBackground()
               .add(recipe.getSource());
        int x = 35;
        for (ItemStack tier : recipe.getTiers()) {
            builder.addOutputSlot(x, 19).setOutputSlotBackground()
                   .add(tier);
            x += 24;
        }
    }
}
