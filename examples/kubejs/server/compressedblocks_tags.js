// Add all compressed stone variants to a custom tag.
// Compressed variants are already in c: tags (see MODPACK.md); this shows
// how to target a specific material across all tiers.
ServerEvents.tags(event => {
  event.add('mymod:compressed_stone', [
    'compressedblocks:compressed_stone_x1',
    'compressedblocks:compressed_stone_x2',
    'compressedblocks:compressed_stone_x3',
    'compressedblocks:compressed_stone_x4',
    'compressedblocks:compressed_stone_x5',
    'compressedblocks:compressed_stone_x6',
    'compressedblocks:compressed_stone_x7',
    'compressedblocks:compressed_stone_x8',
  ])
})
