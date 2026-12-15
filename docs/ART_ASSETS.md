# Math Adventure 2.5D Art Assets

## Art direction
The current VectorDrawable set is a **temporary technical placeholder** and has been rejected as production-quality art after hands-on review. Do not treat its primitive geometric shapes as the visual target. The production target is defined in [ART_DIRECTION_PRODUCTION.md](ART_DIRECTION_PRODUCTION.md): premium hand-painted storybook fantasy, layered 2.5D environments, expressive independent character sprites and a coherent art bible. Keep the fixed camera and independent background/sprite architecture. No 3D meshes, perspective camera movement, camera rotation or runtime procedural scene geometry.

## Current drawable set
All artwork is stored in `app/src/main/res/drawable-nodpi/` as Android VectorDrawable XML:
- `house.xml` — home interior/exterior scene backdrop.
- `village.xml` — village scene backdrop.
- `forest.xml` — forest scene backdrop.
- `battle_field.xml` — clearing / battle arena backdrop.
- `knight.xml` — hero sprite.
- `pet.xml` — fox companion sprite.
- `monster.xml` — forest guardian enemy sprite.

## Rendering contract
- `AdventureRenderer` uses a fixed camera and scales scene backgrounds with center-crop.
- Character sprites preserve their aspect ratio and are bottom-aligned to the scene ground line.
- Backgrounds and sprites are independent resources; changing the active locale must not affect art resource IDs.
- The renderer owns placement and scaling only. Artwork contains no UI, labels, numbers or language-dependent text.
- Keep Android resource names lowercase with underscores. Use `drawable-nodpi` for artwork whose dimensions are authored in a fixed pixel-like coordinate system.

## Acceptance checks
- House, Village, Forest and Clearing each render a dedicated full-screen backdrop.
- Hero, Pet and Monster are independent sprite resources.
- No superseded raster files remain in the drawable resource directory.
- The camera remains fixed; no 3D model or rotation path is introduced.
