# Math Adventure — Project Context

## Current product
Android-first, offline-first 2.5D math-learning RPG for grades 1–4. The current focus is stabilizing the Android MVP, localization, and the 2.5D presentation. Math generation and validation remain independent of UI and artwork.

## Approved localization decisions
- Initial supported languages: English (`en`), Polski (`pl`), Українська (`uk`).
- English is canonical/source/default; language names are native text labels, no flags.
- One bundled `localization.json` contains all locales and content namespaces.
- Resolve each key as selected locale → English → built-in technical placeholder.
- Localization is presentation-only and cannot change math IDs, generation, evaluation, Mastery, adaptive decisions, quest state, or saved progress.
- Russian is not in the initial release; architecture remains extensible.

## Math architecture boundary
Adaptive Engine → Task Generator → Math Engine.
- Adaptive Engine chooses skill, mode, difficulty and context.
- Task Generator creates a concrete task instance using generation constraints.
- Math Engine is the sole source of mathematical truth: it validates generated tasks and evaluates the child's answer.
- Task Generator does not determine the correct answer and does not mutate Mastery.

## World and gameplay
- 2.5D fixed-camera presentation with illustrated backgrounds and independent character sprites.
- Core scenes: House, Village, Forest, Clearing / battle arena.
- Core characters: young knight hero, fox companion, forest guardian.
- Artwork is language-independent; localized labels are separate UI overlays.
- Production art target is defined in `docs/ART_DIRECTION_PRODUCTION.md`; current vector artwork is a temporary technical placeholder.

## Recovery principle
This repository is the continuity layer for project decisions and implementation checkpoints.
