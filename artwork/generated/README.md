# Generated artwork inbox

GitHub Copilot should save image candidates here. This is an inbox, not the Android runtime resource directory.

## Folder layout

- source/ — original high-resolution generated masters and editable/source files.
- characters/ — transparent character sprite candidates and approved exports.
- environments/ — full-resolution location background candidates.
- review/ — contact sheets and review comparisons.
- metadata/ — prompt, model, reference and approval records.

## Rules for Copilot

1. Read artwork/prompts/README.md and GLOBAL_STYLE.md before generating.
2. Read the matching individual prompt file.
3. Use an approved visual reference image as an actual image input whenever one exists. A Markdown URL is not an image input.
4. Save outputs as candidates. Never overwrite approved files or current Android placeholders.
5. Preserve transparency for character sprites. Verify dimensions and alpha channel before marking ready.
6. Use exact stable asset IDs and lowercase snake_case filenames.
7. Save a sidecar Markdown record under metadata/ for each output. Record prompt path, model/version if known, source reference images, dimensions, format, date and status.
8. Do not modify application code, renderer mappings or drawable resources during image generation unless separately instructed.
9. Do not claim a candidate is approved. Approval requires human review.

## Naming

- Character master: <character_id>_model_sheet.png
- Character pose: <character_id>_<pose>.png
- Environment master: environment_<scene>_master.png
- Metadata: same basename with .md

## Approval states

Use only candidate, approved, rejected. A candidate must never be consumed by the app as production artwork.
