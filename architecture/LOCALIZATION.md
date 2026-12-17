# Localization architecture

## Decision

Math Adventure uses one bundled `localization.json` as the single source of localized application and game text. The initial supported locales are English (`en`), Polish (`pl`) and Ukrainian (`uk`). English is the canonical source and default language.

The JSON is organized by content namespace. Each translatable leaf stores all locale values together:

```json
{
  "schemaVersion": 1,
  "ui": {
    "start_game": {
      "en": "Start game",
      "pl": "Rozpocznij grę",
      "uk": "Почати гру"
    }
  }
}
```

The language-root form (`en: {...}`) and one-file-per-language approach are not used. New languages are added as additional properties to each leaf. New content categories are added as namespaces within the same file.

## Resolution contract

Resolve each key independently:

1. Selected locale value, if present and non-empty.
2. English value for the same key, if present and non-empty.
3. A built-in technical placeholder (`Text unavailable`) if neither value is available.

A missing translation must not change the language used for other elements. An unknown key follows the same placeholder path and is diagnosed separately.

The JSON catalog is not allowed to be a single point of failure. A small critical English UI dictionary must be embedded in the application and used if the catalog is missing, malformed or unavailable. The emergency dictionary covers at minimum app launch, navigation, retry/error feedback and a way to leave the current screen.

## Diagnostics

The localization resolver records these diagnostic categories:

| Event | When it is recorded |
|---|---|
| `LOCALIZATION_FALLBACK` | Selected locale has no value; English was used |
| `LOCALIZATION_MISSING_KEY` | Requested key is absent from the catalog |
| `LOCALIZATION_MISSING_DEFAULT` | Key exists but its English value is absent or blank |
| `LOCALIZATION_CATALOG_LOAD_ERROR` | Catalog cannot be loaded or parsed |
| `LOCALIZATION_FORMAT_ERROR` | Runtime formatting arguments do not match a template |

Each record includes the stable key when applicable, requested locale, actual locale used when applicable, app version and catalog schema version. Events are stored locally for offline operation, deduplicated within a session and aggregated to avoid repeated writes during rendering. They must not contain personal data, answers or player progress. A developer-accessible diagnostic summary/export is required; the debug build exposes it by long-pressing the language selector and copying the summary to the clipboard. Remote telemetry is out of scope until separately approved with privacy and consent rules.

## Quality gates

- The validator checks JSON syntax, schema version, supported locales, stable key tree, leaf shape, non-empty English values, locale codes and formatting placeholder parity.
- Missing Polish/Ukrainian values are reported as incomplete translations even though runtime fallback is allowed.
- Missing English values for critical UI, navigation, task prompts, answer feedback and controls fail CI.
- A missing English value for non-critical content still produces a runtime placeholder and diagnostic; it must be reported by validation.
- A missing or malformed catalog must not prevent the app from opening its minimal English UI.

## Boundaries

Localization is presentation-only. It must not affect math task IDs, generated operands or answers, correctness validation, Mastery, adaptive logic, quest state or saved progress. Mathematical task data is structured separately from localized prompts and hints. The game remains offline-first; the catalog is bundled with the app.

## Migration status

The Android prototype now uses the bundled single-file JSON catalog for current UI text. Runtime per-key fallback, embedded emergency English strings, offline diagnostics and a debug-only diagnostics view are implemented in the localization feature branch. CI/build/test results must be checked before this work is considered complete.
