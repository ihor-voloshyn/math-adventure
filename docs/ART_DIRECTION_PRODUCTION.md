# Math Adventure — Production 2.5D Art Direction

## Decision

The current VectorDrawable set is a temporary technical placeholder, not acceptable production art. Do not polish it by adding more primitive vector shapes. Replace it with a coherent illustrated game-art set while preserving gameplay, math logic, scene IDs and renderer contract.

The game remains 2.5D: fixed camera; illustrated backgrounds built from depth layers; independent transparent character sprites. No 3D meshes, camera rotation, free camera movement or perspective gimmicks.

## Visual target

A premium, warm, storybook-fantasy adventure for children aged approximately 6–10. The visual language should feel like a professionally art-directed indie adventure game rather than clip-art, flat icons or generic mobile-game stock art.

- Hand-painted digital illustration with controlled painterly texture and clean readable edges.
- Strong shape design and appealing, expressive characters; silhouettes readable at phone size.
- Restrained natural palette: moss and fern greens, warm timber, muted turquoise/blue distance, golden sunlight and earthy path tones.
- Consistent light direction, material treatment, edge treatment and shadow softness across all assets.
- Layered depth: foreground framing, playable midground, background silhouettes and atmospheric distance.
- Detailed focal areas, quieter peripheral areas, and negative space for gameplay/UI.
- Avoid micro-detail noise, photorealism, flat geometric abstraction, thick black outlines, chibi proportions, random gradients and text embedded in art.

## Camera and composition

- Landscape master composition: 16:9.
- Design for the phone viewport as a center-cropped safe composition; critical landmarks and character interaction zones remain inside the central 60% width.
- Consistent ground plane and character foot-contact line across locations.
- Background remains legible behind UI overlays; reserve calm low-detail areas for controls and quest text.
- Characters are authored separately with transparent backgrounds and consistent apparent scale, ground contact and light direction.

## Seven core assets

1. **House** — welcoming lived-in fantasy home; timber-and-stone architecture, warm window light, readable doorway, purposeful props, garden details and layered foreground framing.
2. **Village** — charming settlement with distinct buildings, central path, greenery, lanterns, sign-free landmarks and distant hills. Lively but uncluttered playable area.
3. **Forest** — inviting mysterious woodland; layered trunks and foliage frame a winding path; warm light shafts, atmospheric depth, roots, ferns, mushrooms and subtle discoveries. Adventurous, not frightening.
4. **Clearing / battle arena** — natural open clearing, readable flat combat ground, strong focal landmark (ancient tree or standing stones), layered forest perimeter and uncluttered space for hero/enemy silhouettes and combat UI.
5. **Hero: young knight** — memorable child adventurer, not a generic adult warrior; distinctive face, expressive eyes, hairstyle, practical fantasy clothing, small shield and modest sword. Friendly, brave, curious. Full-body neutral pose, feet visible.
6. **Pet: fox companion** — expressive fox with distinctive silhouette, large readable tail, warm fur markings and kind alert expression. Full-body neutral idle pose, feet visible.
7. **Monster: forest guardian** — impressive but non-horror woodland creature; bark/leaf/stone materials, readable silhouette and expressive face. A challenge that could become a friend. Full-body idle pose with clear ground contact.

## Deliverable format

The current VectorDrawable files may remain temporarily as placeholders, but must not be treated as final art.

- Backgrounds: layered PNG or WebP, 16:9 master, source target 2048×1152 or higher.
- Character sprites: transparent PNG, source target 1024 px or larger on the long edge.
- Optional independent foreground/midground layers for parallax or occlusion.
- Retain editable/source files in `assets/art/source/`; optimized runtime exports in `app/src/main/res/drawable-nodpi/` or a documented asset directory.
- Keep characters separate from scene backgrounds. No UI, text, numbers, answer options, labels or locale-specific content baked into artwork.

## Production pipeline

1. Approve one representative visual direction using one hero concept and one scene concept before producing the complete set.
2. Lock a compact art bible: palette, light direction, material treatment, proportions, camera, scale and safe areas.
3. Produce the seven core assets in the same style.
4. Review at actual Android viewport size and 1× scale; reject assets that lose silhouette or readability.
5. Export optimized runtime files and integrate without changing game rules, math task flow, progress or localization.
6. Run Android build and unit tests; perform visual QA on a real device or emulator in all four locations and battle state.

## Acceptance criteria

- All seven assets visibly belong to one game and one art team.
- Character silhouettes and expressions remain clear at typical phone display size.
- Backgrounds have visible depth and painterly detail, not primitive geometric vector shapes.
- Four scenes are distinct and immediately recognizable.
- Hero, Pet and Monster remain separate transparent assets with consistent scale and lighting.
- Portrait cropping does not cut off the primary landmark or gameplay area.
- No UI text or locale-specific content is embedded in art.
- Existing mechanics, math validation, task generation, progress and locale behavior are unchanged.
- Build and tests pass; visual review is recorded separately from automated test results.

## Explicit non-goals

No gameplay or math logic redesign; no 3D conversion; no camera movement; no merge into `main` without explicit approval.

## Combat HUD layout

- Keep the hero heart counter inside the combat task panel, above the math prompt.
- Do not float the heart counter in the top-right HUD area; it must not overlap the language selector or localized header content on compact screens.
