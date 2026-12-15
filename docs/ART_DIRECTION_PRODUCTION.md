# Math Adventure — Production 2.5D Art Direction

## Decision

The current vector artwork in the prototype is a technical placeholder, not acceptable production art. Do not polish it by adding more primitive vector shapes. Replace it with a coherent illustrated game-art set while preserving the existing gameplay, math logic, scene IDs and renderer contract.

The game remains **2.5D**:
- fixed camera and stable composition;
- illustrated backgrounds built from depth layers;
- independent transparent character sprites;
- no 3D meshes, camera rotation, free camera movement or perspective gimmicks.

## Visual target

A premium, warm, storybook-fantasy adventure for children aged approximately 6–10. The visual language should feel like a professionally art-directed indie adventure game rather than clip-art, flat icons or generic mobile-game stock art.

### Rendering qualities
- Hand-painted digital illustration with controlled painterly texture and clean readable edges.
- Strong shape design and appealing, expressive characters; silhouettes must remain readable at phone size.
- Rich but restrained natural palette: moss and fern greens, warm timber, muted turquoise/blue distance, golden sunlight, earthy path tones.
- Consistent light direction, material treatment, line/edge treatment and shadow softness across every asset.
- Layered depth: foreground framing, playable midground, background silhouettes and atmospheric distance.
- Detailed focal areas, quieter peripheral areas, and clear negative space where gameplay/UI may appear.
- Avoid excessive micro-detail, noisy textures, photorealism, flat geometric abstraction, thick black outlines, chibi proportions, random gradients and text embedded in art.

## Camera and composition

- Landscape master composition: 16:9.
- Design for the existing portrait/phone viewport as a center-cropped safe composition; critical landmarks and character interaction zones must remain inside the central 60% width.
- Ground plane and character foot-contact line must be consistent across locations.
- Background must remain legible behind UI overlays; reserve calm low-detail areas for controls and quest text.
- Characters are authored separately with transparent backgrounds and consistent apparent scale, ground contact and light direction.

## Asset briefs

### 1. House
A welcoming, lived-in fantasy home that communicates safety and the start of an adventure. Distinctive timber-and-stone architecture, warm window light, readable doorway, a few purposeful props, garden details and layered foreground framing. Avoid a single flat house silhouette.

### 2. Village
A small, charming settlement with several visually distinct buildings, a central path, greenery, lanterns/sign-free landmarks and distant hills. The scene should feel inhabited without becoming cluttered. Preserve a clear playable area.

### 3. Forest
An inviting but mysterious woodland. Layered trunks and foliage frame a winding path; shafts of warm light, atmospheric depth, roots, ferns, mushrooms and a few subtle discoveries. It should feel adventurous, not frightening.

### 4. Clearing / battle arena
A natural open clearing with a readable flat combat ground plane, a strong focal landmark (ancient tree, standing stones or similar), layered forest perimeter and enough uncluttered space for hero and enemy silhouettes. Keep the centre visually calm for combat UI.

### 5. Hero — young knight
A memorable child-friendly adventurer, not a generic adult warrior. Distinctive face, expressive eyes, readable hairstyle, practical fantasy clothing, small shield and modest sword. Friendly, brave and curious. No aggressive realism, gore or oversized weaponry. Neutral standing pose facing slightly toward the playfield; full body, feet visible.

### 6. Pet — fox companion
A charming, expressive fox with a distinctive silhouette, large readable tail, warm fur markings and alert but kind expression. Full body, neutral idle pose, feet visible. Its proportions must remain consistent across future animation frames.

### 7. Monster — forest guardian
A visually impressive but non-horror woodland creature: large readable silhouette, natural bark/leaf/stone materials, expressive face and clear emotional intent. It should look like a challenge that can become a friend, not a nightmare. Full body, neutral battle-ready idle pose, feet/ground contact visible.

## Deliverable format

The current Android VectorDrawable files may remain temporarily as placeholders, but they must not be treated as final art.

Preferred production assets:
- backgrounds: layered PNG or WebP, 16:9 master, high-resolution source (target 2048×1152 or higher);
- character sprites: transparent PNG, high-resolution source (target 1024 px or larger on the long edge);
- optional separate foreground/midground layers where parallax or occlusion is needed;
- source files retained in `assets/art/source/`; optimized runtime exports in `app/src/main/res/drawable-nodpi/` or an explicitly documented asset directory.

Use lossless/alpha-capable formats for sprites. Do not flatten characters into scene backgrounds. Do not bake UI, text, numbers, answer options, labels or language-specific content into artwork.

## Production pipeline

1. Approve one representative visual direction using a single hero concept and one scene concept before producing the complete set.
2. Lock a compact art bible: palette, light direction, material treatment, proportions, camera, scale and safe areas.
3. Produce the seven core assets in the same style.
4. Review the assets at actual Android viewport size and at 1× scale; reject assets that lose silhouette/readability.
5. Export optimized runtime files and integrate them without changing game rules, math task flow, progress or localization.
6. Run Android build and unit tests; perform visual QA on a real device or emulator in all four locations and battle state.

## Acceptance criteria

- The seven core assets are recognizably from one game and one art team.
- Character silhouettes and expressions are clear at typical phone display size.
- Backgrounds have visible depth and painterly detail, not primitive geometric vector shapes.
- The four scenes are distinct and immediately recognizable.
- Hero, Pet and Monster remain separate transparent assets with consistent scale and lighting.
- Portrait cropping does not cut off the primary landmark or gameplay area.
- No UI text or locale-specific content is embedded in art.
- Existing mechanics, math validation, task generation, progress and locale behavior are unchanged.
- Build and tests pass; visual review is recorded separately from automated test results.

## Explicit non-goals

- No redesign of gameplay or math logic as part of the art task.
- No 3D conversion.
- No camera movement.
- No merging into `main` without explicit approval.
