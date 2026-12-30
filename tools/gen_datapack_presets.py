#!/usr/bin/env python3
"""Generate drop-in preset datapacks that disable compressed recipes.

A higher-priority datapack cannot delete a recipe, so disabled recipes are
overridden with the same ID but an impossible ingredient (minecraft:air).
The compressed blocks/items still exist (tags/creative tab unaffected);
only crafting is disabled. Enable via world -> Data Packs, or copy into
server datapacks/ and enable in server.properties / world data.

Presets:
  tiers-1-4        disable x5-x8 (compress + uncraft)
  no-high-tiers    disable x7-x8 (compress + uncraft)
  vanilla-only     disable all tiers for non-minecraft sources

Usage: python3 tools/gen_datapack_presets.py [--pack-format N] [--out DIR]
"""
import argparse, json, pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
DATA = ROOT / "src/main/resources/data"
ALLOWLIST = ROOT / "src/main/resources/assets/compressedblocks/universal_allowlist.json"

def parse_args():
    p = argparse.ArgumentParser()
    p.add_argument("--pack-format", type=int, default=46,
                   help="pack_format for pack.mcmeta (warning only if wrong)")
    p.add_argument("--out", type=pathlib.Path, default=ROOT / "datapacks")
    return p.parse_args()

def recipe_dir():
    return "recipe" if (DATA / "compressedblocks/recipe").exists() else "recipes"

def compressed_id(ns, path, tier):
    name = f"compressed_{path}_x{tier}" if ns == "minecraft" else f"compressed_{ns}_{path}_x{tier}"
    return f"compressedblocks:{name}"

def disable_recipe(out_root, recipe_rel, recipe_id, result_id):
    """Write an impossible-ingredient override for one compress recipe."""
    d = out_root / "data/compressedblocks" / recipe_rel
    d.mkdir(parents=True, exist_ok=True)
    obj = {"type": "minecraft:crafting_shaped", "pattern": ["WWW", "WWW", "WWW"],
           "key": {"W": "minecraft:air"},
           "result": {"item" if recipe_rel == "recipes" else "id": result_id, "count": 1}}
    fname = recipe_id.rsplit(":", 1)[-1]
    (d / f"{fname}.json").write_text(json.dumps(obj, indent=2) + "\n")

def main():
    args = parse_args()
    rel = recipe_dir()
    allow = json.loads(ALLOWLIST.read_text())
    entries = []  # (namespace, path)
    for e in allow.get("blocks", []) + allow.get("items", []):
        if ":" in e:
            ns, path = e.split(":", 1)
        else:
            ns, path = "minecraft", e
        entries.append((ns, path))

    presets = {
        "tiers-1-4": lambda ns, path, t: t >= 5,
        "no-high-tiers": lambda ns, path, t: t >= 7,
        "vanilla-only": lambda ns, path, t: ns != "minecraft",
    }
    for name, pred in presets.items():
        out = args.out / name
        (out / "data").mkdir(parents=True, exist_ok=True)
        (out / "pack.mcmeta").write_text(json.dumps(
            {"pack": {"pack_format": args.pack_format,
                      "description": f"Compressed Blocks preset: {name}"}}, indent=2) + "\n")
        for ns, path in entries:
            for t in range(1, 9):
                if not pred(ns, path, t):
                    continue
                # Disabling the compress recipe for tier t also disables
                # every higher tier (they take tier t-1 as ingredient).
                disable_recipe(out, rel, compressed_id(ns, path, t),
                               compressed_id(ns, path, t))
        print(f"{name}: wrote overrides for {sum(1 for ns, path in entries for t in range(1, 9) if pred(ns, path, t))} tiers")

if __name__ == "__main__":
    main()
