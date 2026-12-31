# Compressed blocks mod for fabric mod loader

![Downloads](https://img.shields.io/modrinth/dt/LIv30E74) ![Stars](https://img.shields.io/github/stars/MrLoLf/compblocks)

[Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api "Fabric API") required

I got inspired by [Compressed Blocks for Fabric](https://www.curseforge.com/minecraft/mc-mods/compressed-blocks-for-fabric "Compressed Blocks for Fabric") so check it out if you nedd this mod for an older minecraft version.

This mod allows you to compress the following blocks into condensed versions to save on storage space:

- **Cobblestone**
- **Dirt**
- **Gravel**
- **Sand**
- **Netherrack**
- **Iron**
- **Clay**
- **Acacia Wood**
- **Birch Wood**
- **Oak Wood**
- **Dark Oak Wood**
- **Jungle Wood**
- **Gold**
- **Coal**
- **Emerald**
- **Diamond**
- **Amethyst**
- **Copper**
- **Lapis**
- **Redstone**
- **Netherite**
- **Andesite**
- **Diorite**
- **Granite**
- **Obsidian**
- **Cobbled Deepslate**
- **Deepslate**
- **Quartz**
- **Wool**
- **Stone**
- **Glass**
- **Terracotta**

Modpack authors: see [MODPACK.md](MODPACK.md) and preset datapack zips on the [GitHub release](https://github.com/MrLoLf/compblocks/releases/tag/v1.17).

## Compatibility

- **Storage / tech mods**: AE2, Mekanism, Create, Sophisticated Storage, Storage Drawers — compressed blocks/items are ordinary blocks/items, no integration code needed.
- **Modded content**: `modded_allowlist` config generates compressed variants at runtime (presence-gated); `blacklist` removes any variant entirely. See [MODPACK.md](MODPACK.md).
- **Recipe browsers**: JEI (compression-chain plugin), REI, EMI — all recipes are vanilla crafting recipes.
- **KubeJS**: recipes and tags are plain datapack content, see `examples/kubejs/`.
