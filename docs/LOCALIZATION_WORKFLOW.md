# Android localization workflow

## Supported locales

The Android prototype currently ships with:

- `en` — English (source language)
- `pl` — Polski
- `uk` — Українська

The supported-language registry is `AppLocale.kt`. The English source resources live in
`app/src/main/res/values/strings.xml`; each additional locale has a matching
`values-<language-code>/strings.xml` directory. The language picker uses text names (no flags)
and sorts them with the current locale's collation rules.

## Add a language

1. Choose a two-letter ISO 639-1 language code for the app locale (for example, `ru` for Russian).
2. Add `SupportedLanguage("<code>", "<native language name>")` to the registry in
   `AppLocale.kt`. Do not add a locale until its resource file is ready.
3. Create `app/src/main/res/values-<code>/strings.xml`.
4. Copy the resource names and resource types from the English source file, then translate
   values only. Keep every formatting placeholder intact (for example, `%1$d` and `%2$s`).
5. Run `python3 scripts/check_android_localizations.py` and the Android build/tests.
6. Review the language picker, long strings, line wrapping, number/date formatting and RTL
   layout where applicable on a real device or emulator.

The checker is part of Repository QA and fails the pull request if a registered locale is
missing, a resource is missing/extra, resource types differ, formatting placeholders drift,
or a string-array has a different number of items.

## Resource rules

- Resource names are stable identifiers, not user-facing text. Never translate or rename them.
- English is the canonical source. Update English first, then update every supported locale in
  the same change.
- Use Android `<plurals>` for count-dependent phrases. Do not build grammar by concatenating
  translated fragments. The checker validates plural resource names and formatting placeholders;
  each language may use the plural quantity categories required by Android for that locale.
- Use positional format arguments (`%1$s`, `%2$d`) when a string has more than one argument.
  This allows translators to reorder words without changing code.
- Use `formatted="false"` only for text that intentionally contains percent signs which must
  not be interpreted as formatting placeholders.
- Prefer Android resource formatting and locale-aware APIs for numbers, dates, times and
  measurements. Never format these values by concatenating localized words in Kotlin.
- Do not use language flags as identifiers. Show native language names.
- Missing translations must be caught in CI; English is a runtime fallback, not a substitute
  for completing a release translation.

## Future learning and story content

This resource mechanism is for short app UI text. As quests, dialogue, hints, item descriptions
and curriculum content grow, move those texts into structured content catalogs keyed by stable
IDs (for example, `quest.forest.first_battle.title`), with one locale file/catalog per language.
Keep IDs, math blueprints, operands, correct answers, validation rules, mastery evidence and
adaptive decisions language-neutral.

The content pipeline must follow these boundaries:

- The math engine owns answer generation and correctness. Never derive an answer by parsing
  translated display text.
- A task blueprint stores structured mathematical data separately from its localized prompt,
  hint and feedback.
- Locale changes affect presentation only. They must not change task IDs, generated values,
  progress, mastery, quest state or save data.
- Every content catalog must declare its source locale and be checked for missing IDs,
  unsupported IDs and placeholder mismatches before release.
- Localize number formatting, units, accessibility labels and text direction as presentation
  concerns; do not encode locale-specific grammar into math logic.

## Release checklist

- [ ] Every registered locale has a complete, validated resource/catalog set.
- [ ] Resource names and placeholder signatures match English.
- [ ] Plural forms are grammatically correct for the target language.
- [ ] Long text fits supported phone sizes without clipping.
- [ ] Language selection persists after app restart and does not reset progress.
- [ ] Unsupported device languages fall back to English on first launch.
- [ ] Switching locale does not alter math generation, validation, mastery or game state.
- [ ] A reviewer has checked each supported locale on a device/emulator.
