package net.mrlolf.compressedblocks.util;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.Identifier;
import net.mrlolf.compressedblocks.CompressedBlocks;

public class ModTags {
    public class Blocks{
        public static final TagKey<Block> createTag(String name){
            return TagKey.create(BuiltInRegistries.BLOCK.key(), Identifier.fromNamespaceAndPath(CompressedBlocks.MOD_ID, name));
        }
        public static final TagKey<Block> createCommonTag(String name){
            return TagKey.create(BuiltInRegistries.BLOCK.key(), Identifier.fromNamespaceAndPath("c", name));
        }
    }

    public class Items{

        public static final TagKey<Item> createTag(String name){
            return TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath(CompressedBlocks.MOD_ID, name));
        }
        public static final TagKey<Item> createCommonTag(String name){
            return TagKey.create(BuiltInRegistries.ITEM.key(), Identifier.fromNamespaceAndPath("c", name));
        }

    }
}
