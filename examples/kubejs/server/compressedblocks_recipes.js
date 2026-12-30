// Remove compressed recipes for tiers x7/x8 (keep x1-x6 only).
// Run with KubeJS 7/8/9 server scripts.
ServerEvents.recipes(event => {
  event.forEachRecipe('crafting_shaped', recipe => {
    const id = recipe.id.toString()
    if (id.startsWith('compressedblocks:compressed_') && /_x[78]$/.test(id)) {
      event.remove({ id })
    }
  })
  event.forEachRecipe('crafting_shapeless', recipe => {
    const id = recipe.id.toString()
    if (id.startsWith('compressedblocks:') && /uncraftx[78]$/.test(id)) {
      event.remove({ id })
    }
  })
})
