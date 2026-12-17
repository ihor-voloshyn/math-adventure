# Math Adventure — Copilot artwork prompt pack

This directory contains production prompts for generating game assets with GitHub Copilot image generation.

## Read and execute in this order

1. GLOBAL_STYLE.md — mandatory for every generation.
2. ../references/README.md — written specifications and renderer references.
3. Character prompts: HERO_KNIGHT.md, PET_FOX.md, FOREST_MONSTER.md.
4. Environment prompts: HOUSE.md, VILLAGE.md, FOREST.md, BATTLEFIELD.md.
5. Save all candidates under ../generated/. Never overwrite approved assets.

## Mandatory workflow

- Generate the three character model sheets first. Approve one canonical design per character before generating alternate poses.
- Use each approved character sheet as an actual image reference for every subsequent generation. Prefer reference-guided generation or editing over text-only regeneration.
- Generate one environment at a time.
- Keep source masters and runtime exports separate. Record model, prompt, references, date, dimensions and approval state in a sidecar Markdown file.
- Never silently replace a canonical asset.

## Current reference limitation

The approved combat-screen mockup was selected in the project conversation, but its image file is not present in the repository snapshot. Existing art-direction documents are written specifications, not image inputs. Add the approved mockup to artwork/references/approved/ before asking Copilot to use it as an actual image reference.
