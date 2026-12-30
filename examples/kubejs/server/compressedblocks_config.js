// Override Compressed Blocks config from KubeJS (both loaders).
// Writes config/compressedblocks_override.json on server start; the mod
// reads it at mod initialization, so changes apply on the NEXT restart.
// Keys (same as compressedblocks.json / .toml): creative_max_tiers (1-8),
// creative_tab ("building_blocks" | "own" | "hidden"), gravity_blocks,
// flammability, creative_blacklist (array of "namespace:path" / bare paths).
// Partial overrides are fine: only listed keys replace the main config.

const CB_CONFIG_OVERRIDE = {
  // creative_max_tiers: 4,
  // creative_tab: "hidden",
  // gravity_blocks: false,
  // flammability: false,
  // creative_blacklist: ["minecraft:dirt"],
}

ServerEvents.starting(event => {
  if (!Object.keys(CB_CONFIG_OVERRIDE).length) return
  const Files = Java.loadClass('java.nio.file.Files')
  const Path = Java.loadClass('java.nio.file.Path')
  const file = Path.of('config', 'compressedblocks_override.json')
  Files.writeString(file, JSON.stringify(CB_CONFIG_OVERRIDE, null, 2))
  console.log('[compressedblocks] wrote config override; restart to apply')
})
