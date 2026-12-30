# Preset datapacks

Drop-in datapacks that disable compressed crafting recipes. The compressed
blocks/items still exist (tags and creative tab unaffected); only crafting
is disabled. A higher-priority datapack cannot delete a recipe, so disabled
recipes are overridden with the same ID but an impossible ingredient
(`minecraft:air`). Disabling tier `t` also disables every higher tier,
since they take tier `t-1` as ingredient.

| Pack | Effect |
|---|---|
| `tiers-1-4` | Only x1–x4 craftable |
| `no-high-tiers` | Only x1–x6 craftable |
| `vanilla-only` | Disable all tiers for non-minecraft sources (no-op while only vanilla content is shipped) |

Enable via world → Data Packs, or drop the folder into the server's
`datapacks/` directory and enable it in the world. Regenerate with:

```
python3 tools/gen_datapack_presets.py --pack-format <N>
```

(`--pack-format` only affects `pack.mcmeta`; a mismatch warns but loads.)
