package net.mrlolf.compressedblocks.integration.jei;

import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.ingredient.IGuiItemStackGroup;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * JEI 8 (1.17.1) compression chain: source item on the left, x1..x8
 * compressed variants on the right.
 */
public final class CompressionChainCategory implements IRecipeCategory<CompressionChainRecipe> {
    private final IDrawable background;
    private final IDrawable icon;

    public CompressionChainCategory(IGuiHelper guiHelper, ItemStack iconStack) {
        background = guiHelper.createBlankDrawable(180, 54);
        icon = guiHelper.createDrawableIngredient(iconStack);
    }

    @Override
    public Identifier getUid() {
        return Identifier.of("compressedblocks", "compression_chain");
    }

    @Override
    public Class<CompressionChainRecipe> getRecipeClass() {
        return CompressionChainRecipe.class;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.compressedblocks.compression_chain");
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
    public void setIngredients(CompressionChainRecipe recipe, IIngredients ingredients) {
        ingredients.setInput(VanillaTypes.ITEM, recipe.getSource());
        ingredients.setOutputs(VanillaTypes.ITEM, recipe.getTiers());
    }

    @Override
    public void setRecipe(IRecipeLayout layout, CompressionChainRecipe recipe, IIngredients ingredients) {
        IGuiItemStackGroup group = layout.getItemStacks();
        group.init(9, true, 18, 18);
        group.set(0, recipe.getSource());
        List<ItemStack> tiers = recipe.getTiers();
        for (int i = 0; i < tiers.size(); i++) {
            group.set(i + 1, tiers.get(i));
        }
    }
}
