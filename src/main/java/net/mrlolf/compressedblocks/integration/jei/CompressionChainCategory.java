package net.mrlolf.compressedblocks.integration.jei;

import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.text.Text;
import net.minecraft.item.ItemStack;

/**
 * Compression chain: source item on the left, x1..x8 compressed variants
 * on the right. JEI 13-18 (Minecraft 1.19.4-1.20.6).
 */
public final class CompressionChainCategory implements IRecipeCategory<CompressionChainRecipe> {
    private final IDrawable background;
    private final IDrawable icon;

    public CompressionChainCategory(IGuiHelper guiHelper, ItemStack iconStack) {
        background = guiHelper.createBlankDrawable(180, 54);
        icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, iconStack);
    }

    @Override
    public RecipeType<CompressionChainRecipe> getRecipeType() {
        return CompressedBlocksJeiPlugin.COMPRESSION_CHAIN;
    }

    @Override
    public Text getTitle() {
        return Text.translatable("jei.compressedblocks.compression_chain");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 180;
    }

    @Override
    public int getHeight() {
        return 54;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, CompressionChainRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 19).setStandardSlotBackground()
               .addIngredient(VanillaTypes.ITEM_STACK, recipe.getSource());
        int x = 35;
        for (ItemStack tier : recipe.getTiers()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, x, 19).setOutputSlotBackground()
                   .addIngredient(VanillaTypes.ITEM_STACK, tier);
            x += 24;
        }
    }
}
