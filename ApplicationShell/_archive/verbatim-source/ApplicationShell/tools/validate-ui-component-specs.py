#!/usr/bin/env python3
"""Validate complete UI component specification coverage for active frontend notes.

Scope intentionally excludes curated resources and archived notes. Each active frontend
note must either provide a rendered component/surface spec or explicitly classify
itself as a non-rendered support spec under the same binding section.
"""
from __future__ import annotations

import argparse
import re
from pathlib import Path
from typing import Iterable

ROOT = Path("ApplicationShell")
BINDING_SECTION = "## Complete UI component specification — 2026-05-20"
REQUIRED_SUBSECTIONS = [
    "### Component identity",
    "### Reachability and shell placement",
    "### Wireframe",
    "### Visual anatomy",
    "### Controls manifest",
    "### Tables, trees, and lists manifest",
    "### Dialogs, menus, and popovers manifest",
    "### State ownership",
    "### Command/API map",
    "### Validation and security",
    "### Accessibility",
    "### Design tokens and styling",
    "### Generated files and dependency links",
    "### Acceptance criteria",
    "### Verification steps",
]
CONTROL_COLUMNS = [
    "Control ID",
    "Label",
    "Type",
    "Icon",
    "Location",
    "Behavior",
    "Enabled when",
    "Disabled reason",
    "Command or API",
    "Keyboard",
    "ARIA/test selector",
]
TABLE_COLUMNS = [
    "Table/list/tree ID",
    "Column or node",
    "Label",
    "Icon",
    "Source field",
    "Formatter",
    "Sort/filter",
    "Selection/action",
    "Empty value/state",
]
OVERLAY_COLUMNS = [
    "Overlay/menu ID",
    "Trigger",
    "Title/label",
    "Fields/actions",
    "Default focus",
    "Close behavior",
    "Command/API",
]
BLOCKED_TERMS = ["TODO", "TBD", "later", "as appropriate", "etc.", "..."]


def active_frontend_notes(root: Path) -> list[Path]:
    notes: list[Path] = []
    for product in ("SemanticShell", "LeumitDB"):
        base = root / product / "05-frontend"
        if not base.exists():
            continue
        for path in sorted(base.rglob("*.md")):
            parts = set(path.parts)
            if "resources" in parts or "_archive" in parts:
                continue
            notes.append(path)
    return notes


def section_after(text: str, heading: str) -> str | None:
    idx = text.find(heading)
    if idx < 0:
        return None
    tail = text[idx + len(heading):]
    next_heading = re.search(r"\n## (?!#)", tail)
    if next_heading:
        return tail[: next_heading.start()]
    return tail


def table_has_columns(section: str, columns: Iterable[str]) -> bool:
    lower = section.lower()
    return all(col.lower() in lower for col in columns)


def validate_note(path: Path) -> list[str]:
    text = path.read_text(encoding="utf-8")
    errors: list[str] = []
    section = section_after(text, BINDING_SECTION)
    if section is None:
        return [f"missing binding section `{BINDING_SECTION}`"]

    for sub in REQUIRED_SUBSECTIONS:
        if sub not in section:
            errors.append(f"missing subsection `{sub}`")

    is_support = "Component applicability: support spec / not a rendered component" in section

    if not table_has_columns(section, CONTROL_COLUMNS):
        errors.append("controls manifest missing required columns")
    if not table_has_columns(section, TABLE_COLUMNS):
        errors.append("tables/trees/lists manifest missing required columns")
    if not table_has_columns(section, OVERLAY_COLUMNS):
        errors.append("dialogs/menus/popovers manifest missing required columns")

    if not is_support and "```text" not in section:
        errors.append("rendered component missing text wireframe block")
    if is_support and "Consuming component specs" not in section and "consuming component" not in section.lower():
        errors.append("support spec missing consuming component links/reason")

    if "- [ ]" not in section:
        errors.append("acceptance criteria checkboxes missing")
    if "## Required generated files manifest — 2026-05-20" not in text and "Generated-files manifest | N/A" not in section and "Generated files and dependency links" in section and "N/A" not in section:
        errors.append("missing generated-files manifest link or explicit N/A")

    blocked_hits = []
    for term in BLOCKED_TERMS:
        if re.search(rf"(?i)(^|\W){re.escape(term)}(\W|$)", section):
            blocked_hits.append(term)
    if blocked_hits:
        errors.append("blocked placeholder language in binding section: " + ", ".join(sorted(set(blocked_hits))))

    return errors


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--root", default="ApplicationShell", help="ApplicationShell root")
    parser.add_argument("--max-errors", type=int, default=80)
    args = parser.parse_args()

    root = Path(args.root)
    notes = active_frontend_notes(root)
    issue_count = 0
    failing = 0
    for path in notes:
        errors = validate_note(path)
        if errors:
            failing += 1
            rel = path.as_posix()
            for err in errors:
                issue_count += 1
                if issue_count <= args.max_errors:
                    print(f"ERROR {rel}: {err}")
    print(f"Checked {len(notes)} active frontend notes; failing notes={failing}; issues={issue_count}.")
    if issue_count:
        if issue_count > args.max_errors:
            print(f"Output truncated after {args.max_errors} issues.")
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
