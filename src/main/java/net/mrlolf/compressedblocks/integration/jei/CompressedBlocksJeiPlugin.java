package net.mrlolf.compressedblocks.integration.jei;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * JEI compression-chain view: one entry per source material showing
 * source -> x1..x8. Optional integration; only loaded when JEI is present
 * (Fabric entrypoint {@code jei_mod_plugin}).
 */
@JeiPlugin
public final class CompressedBlocksJeiPlugin implements IModPlugin {
    public static final IRecipeType<CompressionChainRecipe> COMPRESSION_CHAIN =
            IRecipeType.create(Identifier.of("compressedblocks", "compression_chain"),
                               CompressionChainRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return Identifier.of("compressedblocks", "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        ItemStack icon = firstTierStack();
        registration.addRecipeCategories(new CompressionChainCategory(
                registration.getJeiHelpers().getGuiHelper(), icon));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<CompressionChainRecipe> recipes = new ArrayList<>();
        var seen = new java.util.HashSet<String>();
        for (String[] entry : loadAllowlist()) {
            String ns = entry[0], path = entry[1];
            if (!seen.add(ns + ":" + path)) {
                continue; // BlockItems appear in both blocks and items lists.
            }
            Item source = Registries.ITEM.get(Identifier.of(ns, path));
            if (source == null || source == Items.AIR) {
                continue;
            }
            List<ItemStack> tiers = new ArrayList<>();
            boolean complete = true;
            for (int t = 1; t <= 8; t++) {
                String name = ns.equals("minecraft")
                        ? "compressed_" + path + "_x" + t
                        : "compressed_" + ns + "_" + path + "_x" + t;
                Item item = Registries.ITEM.get(Identifier.of("compressedblocks", name));
                if (item == null || item == Items.AIR) {
                    complete = false;
                    break;
                }
                tiers.add(new ItemStack(item));
            }
            if (complete && !tiers.isEmpty()) {
                recipes.add(new CompressionChainRecipe(new ItemStack(source), tiers));
            }
        }
        registration.addRecipes(COMPRESSION_CHAIN, recipes);
    }

    private static ItemStack firstTierStack() {
        for (String[] entry : loadAllowlist()) {
            String ns = entry[0], path = entry[1];
            String name = ns.equals("minecraft")
                    ? "compressed_" + path + "_x1"
                    : "compressed_" + ns + "_" + path + "_x1";
            Item item = Registries.ITEM.get(Identifier.of("compressedblocks", name));
            if (item != null && item != Items.AIR) {
                return new ItemStack(item);
            }
        }
        return ItemStack.EMPTY;
    }

    private static List<String[]> loadAllowlist() {
        List<String[]> out = new ArrayList<>();
        try (InputStream in = CompressedBlocksJeiPlugin.class
                .getResourceAsStream("/assets/compressedblocks/universal_allowlist.json")) {
            if (in == null) {
                return out;
            }
            var obj = JsonParser.parseString(
                    new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
            for (String key : new String[]{"blocks", "items"}) {
                JsonArray arr = obj.getAsJsonArray(key);
                for (JsonElement e : arr) {
                    String id = e.getAsString();
                    if (id.contains(":")) {
                        String[] parts = id.split(":", 2);
                        out.add(new String[]{parts[0], parts[1]});
                    } else {
                        out.add(new String[]{"minecraft", id});
                    }
                }
            }
        } catch (Exception ignored) {
            // Malformed allowlist: no chain entries.
        }
        return out;
    }
}
