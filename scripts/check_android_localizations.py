#!/usr/bin/env python3
"""Validate Android localization resources against the English source locale."""

from collections import Counter
from pathlib import Path
import re
import sys
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
APP_LOCALE = ROOT / "app/src/main/kotlin/com/ihorvoloshyn/mathadventure/AppLocale.kt"
RES = ROOT / "app/src/main/res"
RESOURCE_TAGS = {"string", "plurals", "string-array"}
LOCALE_DECLARATION = re.compile(r'SupportedLanguage\("([a-z]{2})",\s*"([^"]+)"\)')
PLACEHOLDER = re.compile(
    r"%(?:(\d+)\$)?[-#+ 0,(<]*\d*(?:\.\d+)?([a-zA-Z])"
)


def fail(message: str) -> None:
    print(f"LOCALIZATION ERROR: {message}", file=sys.stderr)


def placeholders(text: str) -> Counter:
    found = Counter()
    implicit_index = 1
    for explicit_index, conversion in PLACEHOLDER.findall(text):
        index = explicit_index or str(implicit_index)
        found[(index, conversion)] += 1
        if not explicit_index:
            implicit_index += 1
    return found


def read_resources(path: Path):
    root = ET.parse(path).getroot()
    resources = {}
    errors = []
    for node in root:
        if node.tag not in RESOURCE_TAGS or node.attrib.get("translatable") == "false":
            continue
        name = node.attrib.get("name")
        if not name:
            errors.append(f"{path}: <{node.tag}> is missing its name")
            continue
        if name in resources:
            errors.append(f"{path}: duplicate resource name '{name}'")
            continue

        if node.tag == "string":
            signatures = [placeholders("".join(node.itertext()))]
            item_count = None
        elif node.tag == "plurals":
            signatures = [
                placeholders("".join(item.itertext()))
                for item in node.findall("item")
            ]
            item_count = None
            if not signatures:
                errors.append(f"{path}: plural '{name}' has no <item> forms")
        else:
            items = node.findall("item")
            signatures = [placeholders("".join(item.itertext())) for item in items]
            item_count = len(items)

        combined = Counter()
        if node.tag == "plurals":
            # Languages may have different plural categories; compare the maximum
            # placeholder multiplicity across forms, not the number of forms.
            for signature in signatures:
                for placeholder, count in signature.items():
                    combined[placeholder] = max(combined[placeholder], count)
        else:
            for signature in signatures:
                combined.update(signature)
        resources[name] = {
            "type": node.tag,
            "placeholders": combined,
            "item_count": item_count,
        }
    return resources, errors


def main() -> int:
    if not APP_LOCALE.exists():
        fail(f"cannot find locale registry: {APP_LOCALE}")
        return 1

    source = APP_LOCALE.read_text(encoding="utf-8")
    declarations = LOCALE_DECLARATION.findall(source)
    if not declarations:
        fail("no SupportedLanguage declarations found in AppLocale.kt")
        return 1

    codes = [code for code, _ in declarations]
    if len(codes) != len(set(codes)):
        fail("duplicate language code in AppLocale.kt")
        return 1
    if "en" not in codes:
        fail("English (en) must remain the source locale")
        return 1

    locale_resources = {}
    errors = []
    for code in codes:
        folder = RES / ("values" if code == "en" else f"values-{code}")
        path = folder / "strings.xml"
        if not path.exists():
            errors.append(f"missing resource file for '{code}': {path.relative_to(ROOT)}")
            continue
        try:
            locale_resources[code], parse_errors = read_resources(path)
            errors.extend(parse_errors)
        except ET.ParseError as exc:
            errors.append(f"{path.relative_to(ROOT)}: invalid XML: {exc}")

    if "en" not in locale_resources:
        errors.append("English source resources could not be loaded")
    else:
        source_resources = locale_resources["en"]
        source_names = set(source_resources)
        for code, resources in locale_resources.items():
            if code == "en":
                continue
            names = set(resources)
            for name in sorted(source_names - names):
                errors.append(f"{code}: missing resource '{name}'")
            for name in sorted(names - source_names):
                errors.append(f"{code}: resource '{name}' does not exist in English source")
            for name in sorted(source_names & names):
                expected = source_resources[name]
                actual = resources[name]
                if actual["type"] != expected["type"]:
                    errors.append(
                        f"{code}: '{name}' has type {actual['type']}, "
                        f"expected {expected['type']}"
                    )
                    continue
                if actual["placeholders"] != expected["placeholders"]:
                    errors.append(
                        f"{code}: '{name}' has placeholder signature "
                        f"{dict(actual['placeholders'])}, expected "
                        f"{dict(expected['placeholders'])}"
                    )
                if expected["item_count"] is not None and actual["item_count"] != expected["item_count"]:
                    errors.append(
                        f"{code}: string-array '{name}' has {actual['item_count']} items, "
                        f"expected {expected['item_count']}"
                    )

    if errors:
        for error in errors:
            fail(error)
        return 1

    total = len(locale_resources["en"])
    print(
        "Localization resources OK: "
        + ", ".join(f"{code} ({len(locale_resources[code])} resources)" for code in codes)
        + f"; {total} source resources checked per locale."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
