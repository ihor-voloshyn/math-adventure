# Localization Architecture

**Project:** Math Adventure  
**Document:** Localization Architecture  
**Version:** 1.0  
**Status:** Approved product and architecture decision  
**Date:** 2026-12-13

## 1. Purpose

Define the localization rules for the initial Math Adventure release and ensure that future languages can be added without modifying the mathematical domain.

## 2. Initial supported locales

The initial release exposes exactly these three locales:

| Order | Display name | Locale tag | Role |
|---:|---|---|---|
| 1 | English | `en` | Primary language and source content |
| 2 | Polski | `pl` | Second implementation priority |
| 3 | Українська | `uk` | Third implementation priority |

The selector order and implementation priorities are the same and alphabetical. Do not expose Russian, Spanish, or any other locale in the initial selector. The architecture must allow future additions.

## 3. Language selector

- Use text labels only; do not use country flags or flag emojis.
- Initially display: **English → Polski → Українська**.
- When more locales are introduced, sort the available languages alphabetically by their display names localized for the active application locale.
- Use locale-aware collation and deterministic tie-breaking by locale tag.
- The selector must list only locales for which the application has been configured as supported.

## 4. Source language and translation workflow

English (`en`) is the canonical source language for:
- application UI;
- curriculum and skill descriptions;
- task prompts and word problems;
- hints and explanatory feedback;
- quest and gameplay text;
- accessibility labels and other player-facing strings.

New original copy is authored in English first. Polish and Ukrainian are translations of the English source. Translation must preserve mathematical meaning, terminology, age appropriateness, and pedagogical intent. A translation must never change numeric values, operators, answer rules, or the structure of a mathematical expression.

## 5. Separation from the mathematical domain

Localization is a presentation concern only.

- Stable skill IDs, task IDs, operation identifiers, mastery evidence keys, and domain enums must not be translated.
- Math Engine, Adaptive Engine, Task Generator, validation, and answer evaluation must not branch on UI language or inspect translated text to determine correctness.
- Mathematical expressions and values must be represented as structured data, not parsed from localized display strings.
- The same mathematical task and submitted answer must produce the same mathematical evaluation in every locale.
- Localized formatting of numbers, decimal separators, dates, and units belongs in the presentation layer; it must not change the underlying numeric values.

## 6. Resource organization

Use separate locale resource sets with stable keys. The exact Android resource mechanism may follow platform conventions, but it must preserve the following logical structure:

```text
localization/
  en/
    strings
    curriculum
    tasks
  pl/
    strings
    curriculum
    tasks
  uk/
    strings
    curriculum
    tasks
```

Resource keys must be stable and language-neutral, for example:

- `skill.add_basic.name`
- `task.addition.within_10.prompt`
- `hint.addition.make_ten`
- `ui.settings.language`

Do not use translated text as a key. Do not hardcode player-facing text in Kotlin or mathematical domain classes.

## 7. Missing translations and fallback

- English is the mandatory fallback locale.
- A missing Polish or Ukrainian key resolves to the corresponding English value.
- A missing key must never be shown as an internal key, null, or an empty string.
- Build-time or automated QA should report missing translation keys so they can be completed.
- The application must fail safely if even the English source key is missing; use a visible generic fallback only as a last-resort defensive behavior and log the missing key for developers.

## 8. Persistence and runtime switching

- Persist the selected locale in application settings.
- On first launch, use the device locale if it is one of the three supported locales; otherwise use English.
- The player or parent can explicitly change the language at any time.
- Apply a language change to localized presentation without recreating the child profile or resetting learning/game progress.
- The selected language must survive process death and application restart.
- Language changes must not affect deterministic task content, answer evaluation, Mastery, rewards, or save data.

## 9. Expansion rules

Adding a locale in the future should require:
1. adding the locale to the supported-locale catalog;
2. adding its resource set and translations;
3. adding translation completeness checks;
4. including its localized display name in the language selector.

It must not require changes to mathematical algorithms, skill IDs, task schemas, mastery models, or saved progress formats.

## 10. Acceptance checklist

- [ ] Initial selector contains exactly English, Polski, Українська.
- [ ] Selector order is alphabetical and uses text labels, not flags.
- [ ] English is the source language for new content.
- [ ] Polish and Ukrainian resources use stable keys matching English resources.
- [ ] All player-facing strings are externalized from code/domain logic.
- [ ] Missing translations fall back to English.
- [ ] Selected locale persists across restarts.
- [ ] Switching locale does not alter child profile, math progress, or game progress.
- [ ] Math Engine and task evaluation are locale-independent.
- [ ] Future locales can be added without changing mathematical domain code.
