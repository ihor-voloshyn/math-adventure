#!/usr/bin/env python3
"""Validate the single bundled localization catalog."""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CATALOG = ROOT / "app/src/main/assets/localization/localization.json"
SUPPORTED = {"en", "pl", "uk"}
KEY_PATTERN = re.compile(r"^[a-z][a-z0-9_]*$")
PLACEHOLDER = re.compile(r"%(?:(\d+)\$)?[-#+ 0,(<]*\d*(?:\.\d+)?([a-zA-Z])")


def fail(message):
    print(f"LOCALIZATION ERROR: {message}", file=sys.stderr)


def signature(value):
    implicit = 1
    result = []
    for index, conversion in PLACEHOLDER.findall(value):
        result.append((index or str(implicit), conversion))
        if not index:
            implicit += 1
    return sorted(result)


def walk(node, path, errors, stats):
    if not isinstance(node, dict):
        errors.append(f"{path or '<root>'}: expected object")
        return
    if node and set(node).issubset(SUPPORTED) and all(isinstance(v, str) for v in node.values()):
        stats["leaves"] += 1
        if "en" not in node or not node["en"].strip():
            errors.append(f"{path}: missing/blank English default")
        for locale in sorted(SUPPORTED - set(node)):
            errors.append(f"{path}: missing {locale} translation (runtime fallback will use en)")
        for locale, value in node.items():
            if not isinstance(value, str) or not value.strip():
                errors.append(f"{path}: blank value for {locale}")
        if "en" in node:
            expected = signature(node["en"])
            for locale, value in node.items():
                if signature(value) != expected:
                    errors.append(f"{path}: placeholder mismatch in {locale}")
        return
    for key, value in node.items():
        if not KEY_PATTERN.match(key):
            errors.append(f"{path}: invalid stable key '{key}'")
        if isinstance(value, dict):
            walk(value, f"{path}.{key}" if path else key, errors, stats)
        else:
            errors.append(f"{path}.{key}: expected namespace or locale-value object")


def main():
    errors = []
    if not CATALOG.exists():
        fail(f"missing catalog: {CATALOG.relative_to(ROOT)}")
        return 1
    def reject_duplicate_keys(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError(f"duplicate JSON key: {key}")
            result[key] = value
        return result

    try:
        catalog = json.loads(CATALOG.read_text(encoding="utf-8"), object_pairs_hook=reject_duplicate_keys)
    except (OSError, json.JSONDecodeError, ValueError) as exc:
        fail(f"invalid JSON: {exc}")
        return 1
    if catalog.get("schemaVersion") != 1:
        errors.append("schemaVersion must be 1")
    if set(catalog.get("languages", [])) != SUPPORTED:
        errors.append(f"languages must be exactly {sorted(SUPPORTED)}")
    if not isinstance(catalog.get("ui"), dict):
        errors.append("ui namespace is required")
    stats = {"leaves": 0}
    for namespace, content in catalog.items():
        if namespace in {"schemaVersion", "languages"}:
            continue
        walk(content, namespace, errors, stats)
    if stats["leaves"] == 0:
        errors.append("catalog contains no translation leaves")
    if errors:
        for error in errors:
            fail(error)
        return 1
    print(f"Localization JSON OK: {', '.join(sorted(SUPPORTED))}; {stats['leaves']} translation keys validated.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
