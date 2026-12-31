# Modpack authors

Compressed Blocks is designed to be a passive storage layer: compressed
blocks and items are inert, use vanilla crafting recipes, and work with
any mod that handles ordinary blocks/items (storage, creative tabs,
recipe browsers). No integration code is required for most modpacks.

## Config

### Fabric
`config/compressedblocks.json` (created on first run):

```json
{
  "creative_max_tiers": 8,
  "creative_tab": "building_blocks",
  "gravity_blocks": true,
  "flammability": true,
  "creative_blacklist": [],
  "blacklist": []
}
```

### NeoForge
`config/compressedblocks-local.toml` (or `compressedblocks-common.toml`
on older loaders), same options as TOML:

```toml
[general]
creative_max_tiers = 8
creative_tab = "building_blocks"
gravity_blocks = true
flammability = true
creative_blacklist = []
blacklist = []
```

| Option | Effect |
|---|---|
| `creative_max_tiers` (1–8) | Max tier shown in the creative tab. Registration always covers all 8 tiers (datapack recipes/tags reference every tier). |
| `creative_tab` | `building_blocks` (default), `own` (dedicated tab), or `hidden`. On 1.18.2 and older, `own` falls back to `building_blocks`. |
| `gravity_blocks` | `false` makes sand/gravel compressed blocks plain cubes instead of falling blocks. |
| `flammability` | `false` disables fire inheritance from source blocks. |
| `creative_blacklist` | Source IDs (`namespace:path` or bare `path` for minecraft) hidden from the creative tab. |
| `blacklist` | Source IDs (`namespace:path` or bare `path` for minecraft) whose compressed variants do not exist at all — see below. |

Config is read at mod initialization; restart the server to apply changes.

## Tags

- `c:*` item tags now include compressed variants of every allowed
  material (e.g. `c:stone` includes `compressed_stone_x1`–`x8`).
- New `compressedblocks` tags:
  - `compressedblocks/tags/block/x1`–`x8` and `.../tags/item/x1`–`x8`
    (all compressed blocks/items of a tier)
  - `compressedblocks/tags/block/compressed_<material>` and
    `.../tags/item/compressed_<material>` (all tiers of one source)

Use these in recipes/tags of other mods, or add compressed variants to
your own tags via datapack (`"replace": false`).

## Removing / changing recipes

All recipes are vanilla `crafting_shaped`/`crafting_shapeless` datapack
files under `data/compressedblocks/recipe/`. Override or remove them with
a higher-priority datapack, or with KubeJS (see `examples/kubejs/`).

## KubeJS

No KubeJS binding is required: recipes and tags are plain datapack
content. Examples in `examples/kubejs/` show removing high-tier recipes
and adding compressed variants to custom tags.

## JEI / REI / EMI

No plugin needed: all recipes are vanilla crafting recipes and appear
automatically in JEI, REI, and EMI.

## Storage mods

Compressed blocks/items are ordinary blocks/items, so AE2,
Sophisticated Storage, Shulker Boxonator, Storage Drawers, etc. handle
them without integration code.

## Runtime generation (modded_allowlist)

List modded sources in the config (`modded_allowlist` in
`compressedblocks.json` / NeoForge TOML config, `namespace:path` per
entry). Compressed variants are registered and recipes/loot/advancements
+ client assets are generated at runtime — only for sources that are
actually installed (presence-gated). No custom build needed; restart the
server to apply. Blocks need a blockstate plus an item definition
(modern) or legacy item model; first-variant models must be `block/...`.

## Removing compressed variants (blacklist)

List sources in `blacklist` (config, `namespace:path` or bare `path` for
minecraft) to remove their compressed variants entirely: no compressed
blocks/items are registered for them (all 8 tiers), and recipes, loot
tables, advancements and shipped tags are neutralized at runtime. Works
for vanilla and modded sources (e.g. `mekanism:steel_block`); restart to
apply. Unlike `creative_blacklist`, which only hides from the creative
tab, blacklisted variants cannot be crafted or obtained.

## Supported mods

Tested with the runtime `modded_allowlist` / build-time `tools/modded_allowlist.txt` (sample entries included). Compressed variants are inert storage; enable per mod via `modded_allowlist` (runtime) or the build-time allowlist (extra mod jars).

- **Create** (`create:`) — 643 blocks, legacy item models; 1.21.1-pinned (NeoForge).
- **Farmer's Delight** (`farmersdelight:`) — 132 blocks, legacy item models; 1.21.1-pinned (NeoForge).
- **Macaw's Furniture** (`mcwfurnitures:`) — 714 blocks, modern item definitions; 1.21.4+ (NeoForge) — verified end-to-end.
- **Ars Nouveau** (`ars_nouveau:`) — 200 blocks, legacy item models (NeoForge; needs Curios/Geckolib/LambDynamicLights).
- **Occultism** (`occultism:`) — 164 blocks, legacy item models (NeoForge; needs Curios/Geckolib/Modonomicon/SmartBrainLib).
- **Industrial Foregoing** (`industrialforegoing:`) — 72 blocks, legacy item models (NeoForge; needs Titanium).

## Modded content (build-time)

To compress blocks/items from other mods, edit
`tools/modded_allowlist.txt` (one `namespace:path` per line) and run:

```
python3 tools/generate_universal.py <minecraft-client.jar> <mod-jar>...
```

This generates faithful darkened assets, recipes, loot tables, and
language entries for the allowlisted modded content. Only the 26.4.1
build currently ships the extended generator; other versions accept
`namespace:path` allowlist entries in Java but their pre-generated
resources only cover vanilla content.

## Loader notes

- **NeoForge**: each NeoForge version pins to a single Minecraft version
  (e.g. NeoForge 20.6.x only runs on 1.20.6), so NeoForge builds are
  single-MC-version jars. Fabric builds combine MC ranges.
- **Fabric**: combined branches cover ranges (e.g. `1.21.5-1.21.11`).

## Preset datapacks

Preset zips are published on the
[GitHub release](https://github.com/MrLoLf/compblocks/releases/tag/v1.17)
(one zip per MC version × preset). In-repo copies are under `datapacks/`.

`datapacks/` ships drop-in packs that disable high-tier recipes:
`tiers-1-4` (only x1–x4), `no-high-tiers` (only x1–x6), and
`vanilla-only` (disable non-minecraft sources). Enable via world →
Data Packs. See `datapacks/README.md`.

## KubeJS helpers

`examples/kubejs/server/compressedblocks_helper.js` provides
`removeCompressedTiers([7, 8])`, `addCompressedToTag(tag, material, tiers)`,
and `blacklistCompressed(material)`. `compressedblocks_config.js` writes
`config/compressedblocks_override.json`, which overrides the main config
(creative tab / gravity / flammability / blacklist) on the next restart.

## Storage tags

`compressedblocks:storage` (block and item) aggregates every compressed
variant of every source (all tiers) for storage mods / datapacks keyed
off a single storage tag.

## Modded content (build-time)

To compress blocks/items from other mods, edit
`tools/modded_allowlist.txt` (one `namespace:path` per line) and run:

```
python3 tools/generate_universal.py <minecraft-client.jar> <mod-jar>...
```

The generator supports modded content on all versions; shipped resources
only cover vanilla content until regeneration.
