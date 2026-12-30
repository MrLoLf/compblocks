package net.mrlolf.compressedblocks.integration.jei;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * JEI compression-chain view (JEI 20+ / Minecraft 1.21.4+ and 26.x,
 * NeoForge). Only loaded when JEI is present (JEI discovers
 * {@code @JeiPlugin} classes). For 1.21.4 the identifier type is
 * ResourceLocation instead of Identifier; see the 1.21.4 variant.
 */
@JeiPlugin
public final class CompressedBlocksJeiPlugin implements IModPlugin {
    public static final IRecipeType<CompressionChainRecipe> COMPRESSION_CHAIN =
            IRecipeType.create(ResourceLocation.fromNamespaceAndPath("compressedblocks", "compression_chain"),
                               CompressionChainRecipe.class);

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("compressedblocks", "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CompressionChainCategory(
                registration.getJeiHelpers().getGuiHelper(), firstTierStack()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<CompressionChainRecipe> recipes = new ArrayList<>();
        var seen = new java.util.HashSet<String>();
        for (String[] entry : loadAllowlist()) {
            String ns = entry[0], path = entry[1];
            if (!seen.add(ns + ":" + path)) {
                continue;
            }
            Item source = lookup(ResourceLocation.fromNamespaceAndPath(ns, path));
            if (source == null || source == Items.AIR) {
                continue;
            }
            List<ItemStack> tiers = new ArrayList<>();
            boolean complete = true;
            for (int t = 1; t <= 8; t++) {
                String name = ns.equals("minecraft")
                        ? "compressed_" + path + "_x" + t
                        : "compressed_" + ns + "_" + path + "_x" + t;
                Item item = lookup(ResourceLocation.fromNamespaceAndPath("compressedblocks", name));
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
            Item item = lookup(ResourceLocation.fromNamespaceAndPath("compressedblocks", name));
            if (item != null && item != Items.AIR) {
                return new ItemStack(item);
            }
        }
        return ItemStack.EMPTY;
    }

    private static Item lookup(ResourceLocation id) {
        return BuiltInRegistries.ITEM.get(id).map(Holder.Reference::value).orElse(null);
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
