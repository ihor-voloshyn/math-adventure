# Global visual style — mandatory

## Product and audience

Math Adventure is a warm fantasy adventure for children approximately 6–10 years old. All assets must look like one coherent, professionally art-directed game.

## Target direction

- Bright, colorful, polished cartoon 2.5D fantasy-adventure illustration.
- Dimensional characters with expressive, readable faces.
- Rich storybook environments with foreground, midground and distant background.
- Soft directional lighting, natural contact shadows and consistent material treatment.
- Saturated but harmonious colors, clear focal hierarchy and clean silhouettes.
- Friendly wonder, courage and discovery. Creatures may be exciting but never horror-like.
- Detailed focal areas and quieter low-detail zones for gameplay UI.
- Premium painterly finish with clean readable edges.

Do not use the former flat geometric/vector placeholder style. Avoid photorealism, generic stock art, thick black outlines, chibi proportions, excessive micro-detail, random gradients, noisy textures, UI mockups, lettering, logos, watermarks or signatures.

## Camera and composition

- Fixed-camera 2.5D game world. No 3D mesh render, camera rotation or dramatic perspective distortion.
- Environment master: landscape 16:9, 2048×1152 or larger.
- Keep critical landmarks and play space inside the central 60% width for phone center-cropping.
- Character sprites: transparent PNG, full body, feet and all appendages inside canvas, 1024 px or larger on long edge.
- Consistent warm key light from upper-left/front-left, soft ambient fill and subtle ground-contact shadow.
- Characters share a consistent ground plane, apparent scale and lighting across all locations.
- Keep the lower gameplay area and central combat zone visually calm.
- Never draw HUD, hearts, task cards, numbers, answer buttons, labels, readable signs or locale-specific content into artwork.

## Identity continuity — non-negotiable

A recurring character is one persistent individual, not a prompt that may be reinterpreted.

- First create and approve a canonical model sheet for each character.
- The sheet defines face, eye shape/color, head/body proportions, hair/fur, markings, outfit, armor, accessories, palette and silhouette.
- Every later pose, expression, animation frame, reward image or location appearance MUST use the approved image as a visual reference.
- Preserve identity exactly: no face drift, eye changes, hairstyle changes, altered fur markings, changed clothing/armor, changed colors, new accessories or proportion drift.
- Change only pose, expression or action when the scene requires it. Equipment/clothing changes require an explicit game event or equipment state.
- Never create a new design from text alone after a canonical sheet exists. If its reference image is unavailable, stop and request it.
- Keep canonical defaults untouched; store variants under distinct IDs and filenames.

## Character model-sheet deliverable

Create a clean sheet on a neutral background containing front, three-quarter and side full-body views, face close-up, a small consistent expression row (neutral, happy, determined, surprised), and palette/material swatches. All views must show the exact same individual and costume. Put labels in a Markdown sidecar, not inside the image.

## Output and review

- Source masters: artwork/generated/source/
- Character candidates/exports: artwork/generated/characters/
- Environment candidates: artwork/generated/environments/
- Review sheets: artwork/generated/review/
- Metadata: artwork/generated/metadata/
- PNG for transparent sprites; PNG or WebP for backgrounds.
- Never overwrite Android placeholders or approved files.
- Each output needs a sidecar record with prompt path, model/version if known, reference image paths, dimensions, format, date and status: candidate/approved/rejected.

Reject face/style drift, cropped sprites, missing alpha, baked-in UI/text, inconsistent light/scale, malformed anatomy, extra limbs, accidental accessories, signatures and watermarks.
