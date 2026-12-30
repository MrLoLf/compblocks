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
