# Math Adventure 2.5D Art Assets

## Art direction
The Android prototype uses a consistent, friendly illustrated fantasy style with warm earth tones, clear silhouettes, simplified shapes and a fixed camera. Scenes are 2.5D compositions: full-screen illustrated backgrounds plus independent character sprites. No 3D meshes, perspective camera movement, camera rotation or runtime procedural scene geometry.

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
