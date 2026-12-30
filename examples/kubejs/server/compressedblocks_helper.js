// Compressed Blocks helpers for KubeJS 7/8/9 (server scripts).
// Loads automatically when placed in kubejs/server/.
//
//   removeCompressedTiers([7, 8])          // drop x7/x8 compress + uncraft recipes
//   addCompressedToTag('mymod:tag', 'minecraft:stone')  // all tiers
//   addCompressedToTag('mymod:tag', 'create:crusher', [1, 2, 3])
//   blacklistCompressed('minecraft:dirt')  // hide from creative tab (see below)
//
// Materials: "namespace:path" or bare "path" (minecraft).

const _cb_tiers = [1, 2, 3, 4, 5, 6, 7, 8]

function _cb_id(material, tier) {
  const [ns, path] = material.includes(':') ? material.split(':', 1) : ['minecraft', material]
  const name = ns === 'minecraft' ? `compressed_${path}_x${tier}` : `compressed_${ns}_${path}_x${tier}`
  return `compressedblocks:${name}`
}

function removeCompressedTiers(tiers) {
  const bad = tiers.filter(t => !_cb_tiers.includes(t))
  if (bad.length) throw new Error(`removeCompressedTiers: invalid tiers ${bad}`)
  // Defer to a recipes event so this works regardless of load order.
  ServerEvents.recipes(event => {
    event.forEachRecipe('crafting_shaped', recipe => {
      const id = recipe.id.toString()
      if (id.startsWith('compressedblocks:compressed_') && tiers.some(t => id.endsWith(`_x${t}`))) {
        event.remove({ id })
      }
    })
    event.forEachRecipe('crafting_shapeless', recipe => {
      const id = recipe.id.toString()
      if (id.startsWith('compressedblocks:') && tiers.some(t => id.endsWith(`uncraftx${t}`))) {
        event.remove({ id })
      }
    })
  })
}

function addCompressedToTag(tag, material, tiers = _cb_tiers) {
  const ids = tiers.filter(t => _cb_tiers.includes(t)).map(t => _cb_id(material, t))
  ServerEvents.tags(event => event.add(tag, ids))
}

function blacklistCompressed(material) {
  // Creative-tab blacklist lives in config, not tags. Write an override
  // file (see compressedblocks_config.js) and restart the server.
  ServerEvents.starting(event => {
    const Files = Java.loadClass('java.nio.file.Files')
    const Path = Java.loadClass('java.nio.file.Path')
    const file = Path.of('config', 'compressedblocks_override.json')
    let blacklist = []
    try {
      const existing = JSON.parse(Files.readString(file))
      blacklist = existing.creative_blacklist || []
    } catch (e) { /* no override file yet */ }
    if (!blacklist.includes(material)) blacklist.push(material)
    Files.writeString(file, JSON.stringify({ creative_blacklist: blacklist }, null, 2))
    console.log(`[compressedblocks] blacklisted ${material}; restart to apply`)
  })
}
