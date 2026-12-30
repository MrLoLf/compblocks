package net.mrlolf.compressedblocks.integration.jei;

import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.constants.VanillaTypes;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;

/**
 * Compression chain: source item on the left, x1..x8 compressed variants
 * on the right. Layout step 24px per tier, 8 output slots.
 */
public final class CompressionChainCategory extends AbstractRecipeCategory<CompressionChainRecipe> {
    public CompressionChainCategory(IGuiHelper guiHelper, ItemStack icon) {
        super(CompressedBlocksJeiPlugin.COMPRESSION_CHAIN,
              Text.translatable("jei.compressedblocks.compression_chain"),
              guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon), 180, 54);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CompressionChainRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(1, 19).setStandardSlotBackground()
               .addIngredient(VanillaTypes.ITEM_STACK, recipe.getSource());
        int x = 35;
        for (ItemStack tier : recipe.getTiers()) {
            builder.addOutputSlot(x, 19).setOutputSlotBackground()
                   .addIngredient(VanillaTypes.ITEM_STACK, tier);
            x += 24;
        }
    }
}
