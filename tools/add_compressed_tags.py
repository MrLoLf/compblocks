#!/usr/bin/env python3
"""Add compressed variants to c: tags and create compressedblocks: tags.

Reads universal_allowlist.json (entries may be bare paths = minecraft, or
"namespace:path") and writes:
- data/c/tags/item/*.json: compressed variants of every allowed vanilla member
- data/compressedblocks/tags/block/x{t}.json and .../item/x{t}.json: per tier
- data/compressedblocks/tags/block|item/compressed_<...>.json: per material

Usage: python3 tools/add_compressed_tags.py
"""
import json, pathlib

ROOT = pathlib.Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/compressedblocks"
DATA = ROOT / "src/main/resources/data"

allowlist = json.loads((ASSETS / "universal_allowlist.json").read_text())
blocks = allowlist.get("blocks", [])
items = allowlist.get("items", [])

def split_entry(e):
    if ":" in e:
        ns, path = e.split(":", 1)
        return ns, path
    return "minecraft", e

def compressed_name(ns, path, tier):
    if ns == "minecraft":
        return f"compressedblocks:compressed_{path}_x{tier}"
    return f"compressedblocks:compressed_{ns}_{path}_x{tier}"

def material_tag_name(ns, path):
    return f"compressed_{path}" if ns == "minecraft" else f"compressed_{ns}_{path}"

def write_tag(path, values):
    path.parent.mkdir(parents=True, exist_ok=True)
    write(path, {"replace": False, "values": values})

def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n")

# --- c: item tags: add compressed variants of allowed members ---
for tag_file in sorted((DATA / "c/tags/item").glob("*.json")):
    data = json.loads(tag_file.read_text())
    values = list(data.get("values", []))
    for v in values:
        if not isinstance(v, str) or ":" not in v:
            continue
        ns, path = v.split(":", 1)
        if ns == "minecraft":
            if path in blocks or path in items:
                for t in range(1, 9):
                    cid = compressed_name("minecraft", path, t)
                    if cid not in values:
                        values.append(cid)
        else:
            if f"{ns}:{path}" in blocks or f"{ns}:{path}" in items:
                for t in range(1, 9):
                    cid = compressed_name(ns, path, t)
                    if cid not in values:
                        values.append(cid)
    data["values"] = values
    write(tag_file, data)

# --- compressedblocks: per-tier tags ---
for t in range(1, 9):
    write_tag(DATA / f"compressedblocks/tags/block/x{t}.json",
              [compressed_name(*split_entry(e), t) for e in blocks])
    write_tag(DATA / f"compressedblocks/tags/item/x{t}.json",
              [compressed_name(*split_entry(e), t) for e in blocks + items])

# --- compressedblocks: per-material tags ---
for e in blocks + items:
    ns, path = split_entry(e)
    tag = material_tag_name(ns, path)
    if e in blocks:
        write_tag(DATA / f"compressedblocks/tags/block/{tag}.json",
                  [compressed_name(ns, path, t) for t in range(1, 9)])
    write_tag(DATA / f"compressedblocks/tags/item/{tag}.json",
              [compressed_name(ns, path, t) for t in range(1, 9)])

# --- compressedblocks: storage aggregate (all tiers of every source) ---
# Single tag for storage mods / datapacks that key off one "storage" tag.
write_tag(DATA / "compressedblocks/tags/block/storage.json",
          [compressed_name(*split_entry(e), t) for e in blocks for t in range(1, 9)])
write_tag(DATA / "compressedblocks/tags/item/storage.json",
          [compressed_name(*split_entry(e), t) for e in blocks + items for t in range(1, 9)])

print(f"blocks={len(blocks)} items={len(items)} tags updated")
