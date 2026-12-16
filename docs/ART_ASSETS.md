# Math Adventure 2.5D Art Assets

## Art direction
The Android prototype uses a consistent, friendly illustrated fantasy style with warm earth tones, clear silhouettes, simplified shapes and a fixed camera. Scenes are 2.5D compositions: full-screen illustrated backgrounds plus independent character sprites. No 3D meshes, perspective camera movement, camera rotation or runtime procedural scene geometry.

## Current drawable set
All artwork is stored in `app/src/main/res/drawable-nodpi/` as Android VectorDrawable XML:
- `house.xml` — home scene backdrop.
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
- The renderer owns placement and scaling only. Artwork contains no UI, labels, numbers or language-dependent text; localized scene labels are rendered as a separate UI overlay.
- Keep Android resource names lowercase with underscores. Use `drawable-nodpi` for artwork authored in a fixed coordinate system.

## Acceptance checks
- House, Village, Forest and Clearing each render a dedicated full-screen backdrop.
- Hero, Pet and Monster are independent sprite resources.
- Superseded raster files are removed from drawable resource directories.
- The camera remains fixed; no 3D model or rotation path is introduced.


## Approved mockup style and character identity lock

The approved combat-screen mockup is the visual reference for the production art direction. Match its bright, colorful, friendly, polished cartoon 2.5D fantasy-adventure look: dimensional characters, expressive faces, soft lighting and shadows, richly illustrated environments, saturated but harmonious colors, and clean readable silhouettes. Do not mix this direction with the former flat geometric/vector placeholder style.

### Canonical character identity (continuity requirement)

- Every recurring character has one canonical design identity: stable character/asset ID, face, facial proportions, eyes, muzzle/nose, hairstyle, body proportions, fur/skin colors and markings, clothing, armor, accessories and signature items.
- The hero, pet and recurring NPCs/enemies must look like the same individual in every location, battle, menu, reward screen and illustration. A location change must never randomly regenerate or substitute their appearance.
- Create and retain approved canonical reference artwork/model sheets for each recurring character. All poses, expressions, animation frames and scene-specific renders must be derived from those references, not independently re-imagined.
- Clothing, armor, equipment, pet appearance, facial features and body design may change only when an explicit game event or scripted customization/equipment change requires it. A change must be driven by the character/equipment state and remain consistent in every subsequent scene.
- Expressions and poses may vary when animation or story context requires them, but the underlying identity and defining features must remain recognizable and unchanged.
- Use stable asset IDs and explicit variants (for example: hero_knight_default, hero_knight_iron_armor, pet_fox_default). Never overwrite the canonical default with a one-off scene variant.
- Maintain a character continuity sheet containing front/side/three-quarter views, face close-up, palette/material swatches, clothing/accessory inventory, scale reference and approved expression/pose range.
- Before accepting generated artwork, compare it against the canonical reference. Reject face drift, changed clothing/armor, altered markings, inconsistent proportions, unexpected accessories or style drift.

### Scene composition and UI separation

- Backgrounds, characters, foreground props, effects and UI remain separate composited layers/resources. Never bake characters, hearts, task text or answer buttons into a location background.
- Keep the combatants completely inside the visible gameplay area and above the task panel; the task panel must not cover faces or essential parts of their bodies.
- The math task prompt and every answer choice must be readable and independently tappable. Each answer is its own button with a distinct hit area; buttons must not overlap, clip labels or become visually merged at supported screen sizes and translations.
- Use responsive rows/grid sizing and spacing based on available width and height. If space is constrained, reflow or resize the answer buttons while preserving separate hit targets; do not solve the problem by allowing overlap or truncation.
