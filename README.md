# Compressed blocks mod for fabric mod loader

![Downloads](https://img.shields.io/modrinth/dt/LIv30E74) ![Stars](https://img.shields.io/github/stars/MrLoLf/compblocks)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api "Fabric API") required

I got inspired by [Compressed Blocks for Fabric](https://www.curseforge.com/minecraft/mc-mods/compressed-blocks-for-fabric "Compressed Blocks for Fabric") so check it out if you need this mod for an older Minecraft version.

## Universal compression

This mod allows you to compress **every block and item in the game** into condensed versions to save on storage space:

- **1,143 blocks** and **530 items**, each with **8 compression tiers (x1–x8)** — 9,144 compressed blocks and 4,240 compressed items.
- **x1** compresses 9 of the original into 1. Each higher tier compresses 9 of the previous tier into 1 (x8 = 9⁷ = 4,782,969 originals in one block/item).
- Crafting recipes for every tier, plus uncrafting (1 → 9 of the previous tier) and recipe-unlock advancements.
- Compressed blocks are inert storage cubes with darkened textures (darker per tier, with a darkened edge frame). Logs keep their orientation, sand/gravel keep gravity, and flammability and tool requirements are inherited from the source block. Compressed items are plain storage items.
- Transparent blocks (glass, leaves, plants, …) stay transparent and render correctly — the block below shows through.

## Compatibility

- **Storage / tech mods**: AE2, Mekanism, Create, Sophisticated Storage, Storage Drawers — compressed blocks/items are ordinary blocks/items, no integration code needed.
- **Modded content**: `modded_allowlist` config generates compressed variants at runtime (presence-gated); `blacklist` removes any variant entirely. See [MODPACK.md](MODPACK.md).
- **Recipe browsers**: JEI (compression-chain plugin), REI, EMI — all recipes are vanilla crafting recipes.
- **KubeJS**: recipes and tags are plain datapack content, see `examples/kubejs/`.

## Requirements

- Minecraft **26.3 or newer** (26.3, 26.4 and 26.4.1 tested)
- Fabric Loader **0.20.1 or newer**
- Fabric API **0.170.0+26.4.1 or newer**
- Java **25 or newer**

## Languages

Full translations for 20 languages (all 13,384 entries): English, Simplified Chinese, German, Hindi, Spanish, Arabic, French, Bengali, Portuguese (Brazil), Russian, Indonesian, Urdu, Japanese, Korean, Italian, Vietnamese, Tamil, Telugu, Marathi, Punjabi.

Modpack authors: see [MODPACK.md](MODPACK.md) and preset datapack zips on the [GitHub release](https://github.com/MrLoLf/compblocks/releases/tag/v1.17).
