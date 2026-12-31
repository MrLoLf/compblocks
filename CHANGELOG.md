## 1.17.4-1.17.1 — supported mods + runtime-generation fixes

- Supported mods (runtime `modded_allowlist` / build-time allowlist, sample entries included): Create, Farmer's Delight, Macaw's Furniture (verified end-to-end on NeoForge 1.21.4), Ars Nouveau, Occultism, Industrial Foregoing. See MODPACK.md.
- Fix: runtime-generated advancements are now written to `advancements/` (were failing to parse).

## 1.17.3-1.17.1 — blacklist (fully remove compressed variants)

- Config `blacklist` (`namespace:path`): compressed blocks/items for listed sources are not registered at all (all 8 tiers); recipes, loot tables and advancements are neutralized and shipped tags filtered at runtime. Works for vanilla and modded sources. Restart to apply. `creative_blacklist` remains hide-only.
- NeoForge 1.21.5–1.21.11: runtime generation (modded_allowlist / blacklist) added.

## 1.17.2-1.17.1 — runtime generation (modded_allowlist)

- Config `modded_allowlist` (`namespace:path`): compressed variants for modded blocks/items are registered and generated at runtime (recipes/loot/advancements + client assets), presence-gated — no custom build needed. Restart to apply.
- NeoForge: generation on item registration; Fabric: generation in registration handlers / SERVER_STARTING, datapack auto-enabled via world datapacks.

## 1.17.1-1.17.1 — deferred registration (late mods)

- NeoForge: registration moved from constructor-time registry scan to `RegisterEvent` handlers, so blocks/items from mods that load after compressedblocks are compressed too.
- Fabric 1.19.4+: same via `RegistryEntryAddedCallback`; 1.17.1/1.18.2 via a `Registry.register` mixin.

## 1.17 — modpack integration

- Preset datapacks in `datapacks/`: `tiers-1-4`, `no-high-tiers`,
  `vanilla-only` (disable high-tier / modded crafting recipes).
- KubeJS helpers (`examples/kubejs/server/compressedblocks_helper.js`):
  `removeCompressedTiers`, `addCompressedToTag`, `blacklistCompressed`.
- KubeJS config override: `compressedblocks_config.js` writes
  `config/compressedblocks_override.json`, applied on next restart.
- Storage tag: `compressedblocks:storage` (block + item, all tiers).
- Modded-content generator now supports all versions
  (`tools/modded_allowlist.txt`, extra mod jars).
- JEI compression-chain view (optional, client-side): one entry per
  source showing source -> x1..x8. JEI plugin omitted on 1.17.1
  (JEI 8 is Forge-only), 1.19.4 and 1.20.2-1.20.6 (JEI 13/18 fabric-api
  not Loom-remappable), and Fabric 1.21.2-1.21.4 (no JEI Fabric build).

# Changelog

## 1.16 — modpack support

- Config (Fabric: `config/compressedblocks.json`; NeoForge: ModConfig
  TOML): `creative_max_tiers`, `creative_tab` (`building_blocks` /
  `own` / `hidden`), `gravity_blocks`, `flammability`,
  `creative_blacklist`. Registration always covers all 8 tiers
  (datapack recipes/tags require every tier); config filters the
  creative tab only.
- Tags: compressed variants added to `c:*` item tags; new
  `compressedblocks` tier (`x1`–`x8`) and per-material tags.
- Allowlist is now `namespace:path` (bare paths still accepted as
  minecraft). Generator extended for modded content
  (`tools/modded_allowlist.txt`, extra mod jars).
- Modpack documentation: `MODPACK.md`, KubeJS examples in
  `examples/kubejs/`.

## 1.15.1 — universal compression (previous release)

- Universal compression: compressed variants (x1–x8) for every vanilla
  block and item. See README.
