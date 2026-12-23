#!/usr/bin/env python3
"""Generate compressed variants for every vanilla block and item.

Reads the Minecraft client jar (assets only), darkens source textures per
tier, and emits blockstates/models/textures/loot/recipes/advancements/lang
plus an allowlist the Java side registers from.

Usage: python3 tools/generate_universal.py [path/to/minecraft-client.jar]
"""
import json, pathlib, shutil, sys, zipfile

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/compressedblocks"
DATA = ROOT / "src/main/resources/data/compressedblocks"
# Usage: python3 tools/generate_universal.py [client.jar] [--era legacy|modern] [--mc-version X]
# legacy = Minecraft <=1.21.4 (recipes/, loot_tables/, tags/blocks/, models/item only)
# modern = Minecraft >=1.21.5 (recipe/, loot_table/, tags/block/, items/*.json)
_ERA = "modern"; _MC_VERSION = "26.4.1"; _args = sys.argv[1:]
if "--era" in _args: _ERA = _args[_args.index("--era") + 1]
if "--mc-version" in _args: _MC_VERSION = _args[_args.index("--mc-version") + 1]
MC_JAR = (pathlib.Path(_args[0]) if _args and not _args[0].startswith("--") else
          pathlib.Path.home() / f".gradle/caches/fabric-loom/{_MC_VERSION}/minecraft-client.jar")
assert _ERA in ("legacy", "modern"), _ERA
LEGACY = _ERA == "legacy"
def _res(key):
    return "item" if LEGACY else "id"
TIERS = range(1, 9)
# Brightness relative to source texture. Gentle enough that the source
# pattern (e.g. oxidized copper patina) stays visible at x8.
BRIGHTNESS = {1: 1.00, 2: 0.88, 3: 0.76, 4: 0.65, 5: 0.55, 6: 0.46, 7: 0.38, 8: 0.30}
# Extra darkening applied only to the 1px outer frame ("layer around it").
EDGE_DARKEN = {t: 1.0 - 0.10 * t for t in TIERS}

BLOCK_EXCLUDE = {"command_block", "chain_command_block", "repeating_command_block",
                 "structure_block", "jigsaw", "spawner", "piston",
                 # No BlockItem (asItem() == AIR): generator must mirror Java's filter.
                 "air", "cave_air", "void_air", "bedrock", "barrier", "light",
                 "end_portal", "end_gateway", "moving_piston", "piston_head",
                 # Entities, not blocks in 26.4.1 (ItemFrameItem, not BlockItem).
                 "item_frame", "glow_item_frame"}
ITEM_EXCLUDE = {"air"}

BLOCK_PREF = ["all", "side", "texture", "top", "bottom", "end", "cross", "wall", "pane", "plant"]

jar = zipfile.ZipFile(MC_JAR)
def read_json(path):
    try:
        return json.loads(jar.read(path))
    except Exception:
        return None
def jar_exists(path):
    return path in jar.namelist()

def resolve_model(kind, name):
    """Return merged textures dict for a model, following parent chain."""
    merged, seen = {}, set()
    stack = [(kind, name)]
    while stack:
        k, n = stack.pop()
        if (k, n) in seen:
            continue
        seen.add((k, n))
        path = f"assets/minecraft/models/{k}/{n}.json"
        if not jar_exists(path):
            continue
        d = read_json(path)
        if not d:
            continue
        for kk, vv in d.get("textures", {}).items():
            if isinstance(vv, dict):
                vv = vv.get("sprite")  # {"sprite": "block/...", ...}
            if vv:
                merged[kk] = vv
        parent = d.get("parent")
        if parent:
            ns, _, rest = parent.partition(":")
            if ns == "minecraft":
                pk = "block" if rest.startswith("block/") else "item"
                stack.append((pk, rest.split("/", 1)[1]))
            else:  # relative path, same category
                stack.append((k, parent.split("/")[-1]))
    return merged

def resolve_texture(tex, merged):
    """Resolve a texture value (possibly '#key') to an assets path or None."""
    seen = set()
    while tex and tex.startswith("#") and tex[1:] not in seen:
        seen.add(tex[1:])
        tex = merged.get(tex[1:])
    if not tex:
        return None
    if ":" in tex:
        ns, _, rest = tex.partition(":")
    else:
        ns, rest = "", tex
    if rest.startswith(("block/", "item/")) and ns in ("minecraft", ""):
        return f"assets/minecraft/textures/{rest}.png"
    return None

def pick_block_texture(merged):
    for key in BLOCK_PREF:
        p = resolve_texture(merged.get(key), merged)
        if p and jar_exists(p):
            return p
    for v in merged.values():
        p = resolve_texture(v, merged)
        if p and jar_exists(p):
            return p
    return None

def pick_item_texture(merged):
    for key in ("layer0", "layer1", "layer2", "layer3"):
        p = resolve_texture(merged.get(key), merged)
        if p and jar_exists(p):
            return p
    for v in merged.values():
        p = resolve_texture(v, merged)
        if p and jar_exists(p):
            return p
    return None

def darkened(src_path, dest_path, tier, opaque=False):
    im = Image.open(jar.open(src_path)).convert("RGBA")
    f = BRIGHTNESS[tier]
    px = im.load()
    w, h = im.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if x in (0, w - 1) or y in (0, h - 1):
                f2 = f * EDGE_DARKEN[tier]
            else:
                f2 = f
            px[x, y] = (int(r * f2), int(g * f2), int(b * f2), 255 if opaque else a)
    dest_path.parent.mkdir(parents=True, exist_ok=True)
    im.save(dest_path)

def write(path, obj):
    p = pathlib.Path(path)
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=2) + "\n")

def recipe_compress(base, tier, source_id):
    return {
        "type": "minecraft:crafting_shaped",
        "pattern": ["WWW", "WWW", "WWW"],
        "key": {"W": source_id},
        "result": {_res("result"): f"compressedblocks:compressed_{base}_x{tier}", "count": 1},
    }

def recipe_uncraft(base, tier):
    result = (f"minecraft:{base}" if tier == 1
              else f"compressedblocks:compressed_{base}_x{tier - 1}")
    return {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [f"compressedblocks:compressed_{base}_x{tier}"],
        "result": {_res("result"): result, "count": 9},
    }

def advancement(recipe_id, ingredient_id):
    return {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "has_ingredient": {"conditions": {"items": [{"items": ingredient_id}]},
                               "trigger": "minecraft:inventory_changed"},
            "has_the_recipe": {"conditions": {"recipes": recipe_id},
                               "trigger": "minecraft:recipe_unlocked"},
        },
        "requirements": [["has_the_recipe", "has_ingredient"]],
        "rewards": {"recipes": [recipe_id]},
    }

def gen_compress_recipes(base):
    recipe_dir = "recipes" if LEGACY else "recipe"
    adv_dir = "advancements/recipes/misc" if LEGACY else "advancement/recipes/misc"
    for t in TIERS:
        src = f"minecraft:{base}" if t == 1 else f"compressedblocks:compressed_{base}_x{t - 1}"
        rid = f"compressed_{base}_x{t}"
        write(DATA / f"{recipe_dir}/{rid}.json", recipe_compress(base, t, src))
        write(DATA / f"{adv_dir}/{rid}.json", advancement(f"compressedblocks:{rid}", src))
        write(DATA / f"{recipe_dir}/{base}uncraftx{t}.json", recipe_uncraft(base, t))
        write(DATA / f"{adv_dir}/{base}uncraftx{t}.json",
              advancement(f"compressedblocks:{base}uncraftx{t}", f"compressedblocks:compressed_{base}_x{t}"))

en_us = read_json("assets/minecraft/lang/en_us.json") or {}
block_ids = sorted(p.split("/")[-1][:-5] for p in jar.namelist()
                   if p.startswith("assets/minecraft/blockstates/") and p.endswith(".json"))
if LEGACY:
    # No items/*.json pre-1.21.5: en_us item.minecraft.* keys are the registry.
    item_ids = sorted(k.rsplit(".", 1)[1] for k in en_us if k.startswith("item.minecraft."))
else:
    # Item definitions are the authoritative registry (models/item/ also has
    # non-registry templates like bow_pulling_0).
    item_ids = sorted(p.split("/")[-1][:-5] for p in jar.namelist()
                      if p.startswith("assets/minecraft/items/") and p.endswith(".json"))

# Clean generated dirs (lang merged separately, base-material c-tags kept).
_clean = [ASSETS / "blockstates", ASSETS / "models/block", ASSETS / "models/item",
          ASSETS / "textures/block", ASSETS / "textures/item"]
if LEGACY:
    _clean += [ASSETS / "items", DATA / "recipes", DATA / "loot_tables/blocks",
               DATA / "advancements/recipes/misc"]
else:
    _clean += [ASSETS / "items", DATA / "recipe", DATA / "loot_table/blocks",
               DATA / "advancement/recipes/misc"]
for d in _clean:
    if d.exists():
        shutil.rmtree(d)
for _tag_dir in ("data/c/tags/item", "data/c/tags/items"):
    for p in (ROOT / f"src/main/resources/{_tag_dir}").glob("compressed_*.json"):
        p.unlink()

allowed_blocks, allowed_items = [], []
new_lang = {}  # key -> English name, added to every lang file

for base in block_ids:
    if base in BLOCK_EXCLUDE or base == "air":
        continue
    if LEGACY:
        # 1.21.4+ has items/*.json item definitions; earlier only models/item.
        if not (jar_exists(f"assets/minecraft/items/{base}.json")
                or jar_exists(f"assets/minecraft/models/item/{base}.json")):
            continue  # No BlockItem (e.g. attached_melon_stem)
    elif not jar_exists(f"assets/minecraft/items/{base}.json"):
        continue  # No BlockItem (e.g. attached_melon_stem)
    bs = read_json(f"assets/minecraft/blockstates/{base}.json") or {}
    if any(k.startswith("axis=") for k in bs.get("variants", {})):
        pillar = True
    else:
        pillar = False
    bs = read_json(f"assets/minecraft/blockstates/{base}.json") or {}
    model_name = base
    for v in bs.get("variants", {}).values():
        if isinstance(v, list):
            v = v[0] if v else {}
        if isinstance(v, dict) and v.get("model"):
            model_name = (v["model"].partition(":")[2] or v["model"]).removeprefix("block/")
            break
    else:
        for part in bs.get("multipart", []):
            applies = part.get("apply", [])
            if isinstance(applies, dict):
                applies = [applies]
            for a in applies:
                if isinstance(a, dict) and a.get("model"):
                    model_name = (a["model"].partition(":")[2] or a["model"]).removeprefix("block/")
                    break
    tex = pick_block_texture(resolve_model("block", model_name))
    if not tex:
        print(f"SKIP block {base}: no texture"); continue
    allowed_blocks.append(base)
    for t in TIERS:
        dest = ASSETS / f"textures/block/compressed_{base}_x{t}.png"
        darkened(tex, dest, t)
        if pillar:
            model = {"parent": "minecraft:block/cube_column",
                     "textures": {"end": f"compressedblocks:block/compressed_{base}_x{t}",
                                  "side": f"compressedblocks:block/compressed_{base}_x{t}"}}
            write(ASSETS / f"models/block/compressed_{base}_x{t}.json", model)
            write(ASSETS / f"models/block/compressed_{base}_x{t}_horizontal.json",
                  {**model, "parent": "minecraft:block/cube_column_horizontal"})
            write(ASSETS / f"blockstates/compressed_{base}_x{t}.json", {"variants": {
                "axis=x": {"model": f"compressedblocks:block/compressed_{base}_x{t}_horizontal", "x": 90, "y": 90},
                "axis=y": {"model": f"compressedblocks:block/compressed_{base}_x{t}"},
                "axis=z": {"model": f"compressedblocks:block/compressed_{base}_x{t}_horizontal", "x": 90}}})
        else:
            write(ASSETS / f"models/block/compressed_{base}_x{t}.json",
                  {"parent": "minecraft:block/cube_all",
                   "textures": {"all": f"compressedblocks:block/compressed_{base}_x{t}"}})
            write(ASSETS / f"blockstates/compressed_{base}_x{t}.json",
                  {"variants": {"": {"model": f"compressedblocks:block/compressed_{base}_x{t}"}}})
        write(ASSETS / f"items/compressed_{base}_x{t}.json",
              {"model": {"type": "minecraft:model",
                         "model": f"compressedblocks:block/compressed_{base}_x{t}"}})
        _loot = {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0,
               "entries": [{"type": "minecraft:item", "name": f"compressedblocks:compressed_{base}_x{t}"}]}]}
        if LEGACY:
            _loot["pools"][0]["conditions"] = [{"condition": "minecraft:survives_explosion"}]
        else:
            _loot["pools"][0]["condition"] = {"type": "minecraft:survives_explosion"}
        _loot_dir = "loot_tables/blocks" if LEGACY else "loot_table/blocks"
        write(DATA / f"{_loot_dir}/compressed_{base}_x{t}.json", _loot)
        name = en_us.get(f"block.minecraft.{base}", base.replace("_", " ").title())
        new_lang[f"block.compressedblocks.compressed_{base}_x{t}"] = f"{t}x Compressed {name}"
        if LEGACY:
            write(ROOT / f"src/main/resources/data/c/tags/items/compressed_{base}_x{t}.json",
                  {"replace": False, "values": [f"compressedblocks:compressed_{base}_x{t}"]})
    gen_compress_recipes(base)

for base in item_ids:
    if base in BLOCK_EXCLUDE or base in ITEM_EXCLUDE or base in allowed_blocks:
        continue  # BlockItem: handled as block above
    if LEGACY:
        if not jar_exists(f"assets/minecraft/models/item/{base}.json"):
            continue
        kind, leaf_name = "item", base
        item_def = read_json(f"assets/minecraft/models/item/{base}.json") or {}
    else:
        item_def = read_json(f"assets/minecraft/items/{base}.json") or {}
        model_ref = (item_def.get("model") or {}).get("model", "") if isinstance(item_def.get("model"), dict) else ""
        if model_ref.startswith(("minecraft:item/", "minecraft:block/")):
            kind, leaf_name = ("item" if "item/" in model_ref else "block"), model_ref.split("/", 1)[1]
        else:  # conditional models (compass/clock): use a concrete variant model
            leaf_name = next((c for c in (f"{base}_16", f"{base}_00", base)
                              if jar_exists(f"assets/minecraft/models/item/{c}.json")), None)
            kind = "item" if leaf_name else None
    leaf_model = read_json(f"assets/minecraft/models/{kind}/{leaf_name}.json") if kind else None
    if not leaf_model or not leaf_model.get("textures"):
        tex = pick_item_texture(resolve_model("item", leaf_name)) if leaf_name else None
        if not tex:
            print(f"SKIP item {base}: no model/texture"); continue
        allowed_items.append(base)
        for t in TIERS:
            dest = ASSETS / f"textures/item/compressed_{base}_x{t}.png"
            darkened(tex, dest, t)
            write(ASSETS / f"models/item/compressed_{base}_x{t}.json",
                  {"parent": "minecraft:item/generated",
                   "textures": {"layer0": f"compressedblocks:item/compressed_{base}_x{t}"}})
            item_entry = {"model": {"type": "minecraft:model",
                                    "model": f"compressedblocks:item/compressed_{base}_x{t}"}}
            if item_def.get("tints"):
                item_entry["tints"] = item_def["tints"]
            if LEGACY:
                write(ASSETS / f"models/item/compressed_{base}_x{t}.json",
                      {"parent": "minecraft:item/generated",
                       "textures": {"layer0": f"compressedblocks:item/compressed_{base}_x{t}"}})
            else:
                write(ASSETS / f"items/compressed_{base}_x{t}.json", item_entry)
            name = en_us.get(f"item.minecraft.{base}", base.replace("_", " ").title())
            new_lang[f"item.compressedblocks.compressed_{base}_x{t}"] = f"{t}x Compressed {name}"
        gen_compress_recipes(base)
        continue
    # Faithful copy of the vanilla model geometry (handheld, cross, custom
    # elements, trim layers...), only the textures are darkened.
    merged = resolve_model(kind, leaf_name)
    allowed_items.append(base)
    for t in TIERS:
        new_model = json.loads(json.dumps(leaf_model))
        for key, val in list(new_model.get("textures", {}).items()):
            src_file = resolve_texture(val if isinstance(val, str) else (val or {}).get("sprite"), merged)
            if not src_file or not jar_exists(src_file):
                continue
            tex_base = pathlib.Path(src_file).name[:-4]
            dest = ASSETS / f"textures/item/compressed_{base}_x{t}__{tex_base}.png"
            darkened(src_file, dest, t)
            replacement = f"compressedblocks:item/compressed_{base}_x{t}__{tex_base}"
            if isinstance(val, dict):
                new_model["textures"][key]["sprite"] = replacement
            else:
                new_model["textures"][key] = replacement
        write(ASSETS / f"models/item/compressed_{base}_x{t}.json", new_model)
        if not LEGACY:
            item_entry = {"model": {"type": "minecraft:model",
                                    "model": f"compressedblocks:item/compressed_{base}_x{t}"}}
            if item_def.get("tints"):
                item_entry["tints"] = item_def["tints"]
            write(ASSETS / f"items/compressed_{base}_x{t}.json", item_entry)
        name = en_us.get(f"item.minecraft.{base}", base.replace("_", " ").title())
        new_lang[f"item.compressedblocks.compressed_{base}_x{t}"] = f"{t}x Compressed {name}"
    gen_compress_recipes(base)

# Mineable / needs-tool tags: vanilla membership + compressed variants of members.
_tag_prefix = "tags/blocks" if LEGACY else "tags/block"
tag_files = [f"{_tag_prefix}/mineable/pickaxe.json", f"{_tag_prefix}/mineable/axe.json",
             f"{_tag_prefix}/mineable/shovel.json", f"{_tag_prefix}/mineable/hoe.json",
             f"{_tag_prefix}/needs_stone_tool.json", f"{_tag_prefix}/needs_iron_tool.json",
             f"{_tag_prefix}/needs_diamond_tool.json"]
for rel in tag_files:
    src = read_json(f"data/minecraft/{rel}")
    if not src:
        continue
    values = list(src.get("values", []))
    for v in values:
        if v.startswith("minecraft:") and v[10:] in allowed_blocks:
            for t in TIERS:
                values.append(f"compressedblocks:compressed_{v[10:]}_x{t}")
    write(ROOT / f"src/main/resources/data/minecraft/{rel}", {"replace": False, "values": values})

# Lang: official vanilla translations for 15 locales (downloaded from
# InventivetalentDev/minecraft-assets @ target version, cached in tools/vanilla_lang/);
# token-translated base names for bn/ur/te/mr/pa (no official Java packs).
# Existing entries that are not English fallbacks are preserved.
import urllib.request, urllib.error
sys.path.insert(0, str(ROOT / "tools"))
import lang_dict_bn, lang_dict_ur, lang_dict_te, lang_dict_mr, lang_dict_pa

VANILLA_CODE = {"en_us": "en_us", "zh_cn": "zh_cn", "de_de": "de_de", "es_es": "es_es",
                "ar_sa": "ar_sa", "fr_fr": "fr_fr", "pt_br": "pt_br", "ru_ru": "ru_ru",
                "ja_jp": "ja_jp", "ko_kr": "ko_kr", "it_it": "it_it",
                "hi": "hi_in", "id": "id_id", "vi": "vi_vn", "ta": "ta_in"}
# (compressed word, position, multiplier format)
TEMPLATES = {"en_us": ("Compressed", "prefix", "x"), "zh_cn": ("压缩的", "prefix", "x"),
             "de_de": ("komprimierter", "prefix", "x"), "hi": ("संपीड़ित", "prefix", "x"),
             "es_es": ("comprimido", "suffix", "x"), "ar_sa": ("مضغوط", "suffix", "x"),
             "fr_fr": ("compressé", "suffix", "x"), "bn": ("সংকুচিত", "prefix", "x"),
             "pt_br": ("compactado", "suffix", "x"), "ru_ru": ("Сжатый", "suffix", "x"),
             "id": ("terkompresi", "suffix", "x"), "ur": ("کمپریسڈ", "suffix", "x"),
             "ja_jp": ("圧縮された", "prefix", "×"), "ko_kr": ("압축된", "prefix", "배"),
             "it_it": ("compresso", "suffix", "x"), "vi": ("đã nén", "suffix", "x"),
             "ta": ("சுருக்கப்பட்ட", "prefix", "x"), "te": ("కుదించబడిన", "prefix", "x"),
             "mr": ("संपीडित", "prefix", "x"), "pa": ("ਸੰਪੀੜਿਤ", "prefix", "x")}
TOKEN_DICTS = {"bn": lang_dict_bn.DICT, "ur": lang_dict_ur.DICT, "te": lang_dict_te.DICT,
               "mr": lang_dict_mr.DICT, "pa": lang_dict_pa.DICT}
ALIASES = {"hi_in": "hi", "id_id": "id", "vi_vn": "vi", "ta_in": "ta"}

def fetch_vanilla_lang(code):
    cache = ROOT / "tools/vanilla_lang" / _MC_VERSION / f"{code}.json"
    if cache.exists():
        return json.loads(cache.read_text())
    url = f"https://raw.githubusercontent.com/InventivetalentDev/minecraft-assets/{_MC_VERSION}/assets/minecraft/lang/{code}.json"
    try:
        with urllib.request.urlopen(url, timeout=30) as r:
            data = r.read()
        cache.parent.mkdir(parents=True, exist_ok=True)
        cache.write_bytes(data)
        return json.loads(data)
    except Exception as e:
        print(f"WARN: could not fetch vanilla lang {code}: {e}; falling back to en_us")
        return {}

def translate_name(en_name, d):
    words = en_name.lower().split()
    out, i = [], 0
    while i < len(words):
        for L in (4, 3, 2, 1):
            if i + L <= len(words) and " ".join(words[i:i + L]) in d:
                out.append(d[" ".join(words[i:i + L])]); i += L; break
        else:
            out.append(words[i]); i += 1
    return " ".join(out)

def render(tier, base_name, locale):
    word, pos, mult = TEMPLATES[locale]
    m = f"{tier}{mult}"
    return f"{m} {word} {base_name}" if pos == "prefix" else f"{m} {base_name} {word}"

lang_dir = ASSETS / "lang"
existing = {}
for p in sorted(lang_dir.glob("*.json")):
    existing[p.stem] = json.loads(p.read_text())

def vanilla_name(vd, kind, base):
    return vd.get(f"{kind}.minecraft.{base}") or en_us.get(f"{kind}.minecraft.{base}") \
        or base.replace("_", " ").title()

vanilla_cache = {code: fetch_vanilla_lang(code) for code in set(VANILLA_CODE.values())}
generated = {}
for locale in TEMPLATES:
    vd = vanilla_cache.get(VANILLA_CODE.get(locale, ""), {})
    out = {}
    for base in allowed_blocks:
        for t in TIERS:
            key = f"block.compressedblocks.compressed_{base}_x{t}"
            name = vanilla_name(vd, "block", base) if locale in VANILLA_CODE \
                else translate_name(en_us.get(f"block.minecraft.{base}", base.replace("_", " ").title()), TOKEN_DICTS[locale])
            out[key] = render(t, name, locale)
    for base in allowed_items:
        for t in TIERS:
            key = f"item.compressedblocks.compressed_{base}_x{t}"
            name = vanilla_name(vd, "item", base) if locale in VANILLA_CODE \
                else translate_name(en_us.get(f"item.minecraft.{base}", base.replace("_", " ").title()), TOKEN_DICTS[locale])
            out[key] = render(t, name, locale)
    # Preserve hand-made entries: no ASCII words (old English-fallback
    # entries from the previous generation must be replaced).
    for k, v in existing.get(locale, {}).items():
        if k in out and not any(w.isascii() and w.isalpha() for w in v.split()):
            out[k] = v
    generated[locale] = out
    write(lang_dir / f"{locale}.json", out)
for alias, src in ALIASES.items():
    write(lang_dir / f"{alias}.json", generated[src])
write(ASSETS / "universal_allowlist.json",
      {"blocks": allowed_blocks, "items": allowed_items})
print(f"blocks={len(allowed_blocks)} items={len(allowed_items)} lang_keys={len(new_lang)}")
