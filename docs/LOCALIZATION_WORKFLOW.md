# Localization workflow

## Supported locales

The initial release supports exactly these locales, displayed in locale-aware alphabetical order by native language name:

- `en` — English (canonical/default language)
- `pl` — Polski
- `uk` — Українська

Use native language names, never flags. Additional locales must be addable without changing the localization architecture. Russian is not part of the initial release.

## Single localization source

The target architecture uses one bundled file for all application and game text:

`app/src/main/assets/localization/localization.json`

Do not create one file per language or separate authoring files per content category. The JSON is organized by content namespace, and each translatable leaf contains all locale values:

```json
{
  "schemaVersion": 1,
  "ui": {
    "start_game": {
      "en": "Start game",
      "pl": "Rozpocznij grę",
      "uk": "Почати гру"
    }
  },
  "locations": {
    "house": {
      "name": {
        "en": "Hero's House",
        "pl": "Dom bohatera",
        "uk": "Будинок bohatera"
      }
    }
  }
}
```

The example illustrates the shape; production values must be reviewed translations. Namespaces may include `ui`, `locations`, `characters`, `quests`, `dialogues`, `items`, `hints`, `feedback` and learning content. Stable keys are language-neutral identifiers in snake_case. Every leaf must contain locale values, not nested language-root objects.

The bundled JSON must be available offline. It is the single source of localized strings after migration; Android `strings.xml` files must not remain a parallel source of application/game copy. Keep player settings and progress in their appropriate persistence stores; do not put translations in a database.

> Implementation status: the Android prototype now loads all current UI strings from the bundled single-file JSON catalog. The former Android string-resource localization is being removed; the catalog is validated in Repository QA.

## Language selection and fallback

- English (`en`) is the canonical source and default language.
- On first launch, use the device language only if it is supported; otherwise select English.
- Persist the user's explicit language choice separately from game and learning progress. Changing language must never reset progress.
- Resolve each text key independently, in this order:
  1. Value for the currently selected language.
  2. English (`en`) value for that same key.
  3. A built-in technical placeholder such as `Text unavailable` if the English value is also absent or blank.
- Never switch the whole application language because one individual translation is missing.
- If the requested key does not exist, use the same technical placeholder and register a distinct missing-key diagnostic.
- The built-in emergency UI strings must not depend on loading the JSON file. If the file is missing, malformed or cannot be parsed, the app must still show a minimal usable English interface and register a catalog-load failure.
- Placeholders are a last-resort resilience mechanism, not acceptable release content. Missing English values for critical UI, navigation, math-task prompts, answer feedback or controls are release-blocking defects.

## Runtime diagnostics and fallback events

Whenever a non-English selected locale falls back to English, record a `LOCALIZATION_FALLBACK` diagnostic with at least:

- stable localization key;
- requested locale;
- actual locale used (`en`);
- diagnostic category, app version and catalog schema version.

Also distinguish:
- `LOCALIZATION_MISSING_KEY` — requested key does not exist;
- `LOCALIZATION_MISSING_DEFAULT` — key exists but its English value is absent or blank;
- `LOCALIZATION_CATALOG_LOAD_ERROR` — JSON is missing, malformed or cannot be loaded;
- `LOCALIZATION_FORMAT_ERROR` — a runtime formatting argument does not match the stored template.

Diagnostics must work offline and be stored locally. Deduplicate identical events within a session; aggregate counts rather than writing an event on every repeated render. Do not include personal data, answers, or learning/game progress in localization diagnostics. Provide a developer-accessible way to inspect and copy/export the diagnostic summary; the debug build exposes this from the language selector's long-press action. Any future remote reporting must be explicitly designed with privacy and consent requirements; it is not part of the offline-first baseline.

## Add or update translations

1. Add or update the English value first in the single JSON file.
2. Add translations for every currently supported locale under the same key.
3. Preserve stable keys; never encode translated text in identifiers.
4. Keep formatting placeholders identical across locales, including argument indexes and types.
5. Run the JSON schema/localization validator and Android build/tests.
6. Review text length, line wrapping, accessibility labels, number/date formatting and text direction on supported device sizes.

The CI validator must check JSON syntax, schema version, supported locale set, unique/stable key structure, non-empty English source values, translation leaf shape, placeholder parity, and invalid or unexpected locale codes. Missing translations in `pl` or `uk` may use English at runtime but must be reported by validation as incomplete translations. Missing English values for critical keys must fail CI.

## Content and math-engine boundaries

- Localization is presentation-only. It must not affect math IDs, task generation, operands, correct answers, validation, Mastery, adaptive decisions, quest state or save data.
- The math engine is the sole authority for answer generation and correctness. Never derive an answer by parsing translated display text.
- Store mathematical task data separately from localized prompt, hint and feedback text.
- Localize number formatting, units, accessibility labels and text direction as presentation concerns; do not encode locale-specific grammar into math logic.
- Keep the JSON bundled so the core game remains fully playable offline.

## Release checklist

- [x] One bundled `localization.json` contains all supported languages and all currently implemented UI text.
- [ ] English is the canonical source and first-launch default when the device language is unsupported.
- [ ] Missing selected-locale values fall back per key to English.
- [ ] Missing English values or unknown keys show the built-in placeholder and create diagnostics.
- [ ] A damaged/missing JSON catalog still leaves a minimal usable English UI.
- [ ] Diagnostics are offline, deduplicated per session and contain no personal or gameplay data.
- [ ] CI validates the JSON structure, English source values and translation completeness.
- [ ] Language choice persists and switching languages does not change progress.
- [ ] Math generation, validation, mastery and game state are locale-independent.
- [ ] Each supported locale has been reviewed on a device/emulator.
