#!/usr/bin/env python3
"""Validate ApplicationShell contract-pack methodology traceability.

No third-party dependencies. Run from the vault root:
  python3 ApplicationShell/tools/validate-contract-methodology.py
"""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path
from typing import Iterable

DEFAULT_ROOTS = [
    Path("ApplicationShell/SemanticShell/04-contracts"),
    Path("ApplicationShell/LeumitDB/04-contracts"),
]
TRACE_RE = {
    "REQ": re.compile(r"(^|[\s|`])REQ-[A-Za-z0-9][A-Za-z0-9._-]*\b"),
    "AC": re.compile(r"(^|[\s|`])AC-[A-Za-z0-9][A-Za-z0-9._-]*\b"),
    "TEST": re.compile(r"(^|[\s|`])TEST-[A-Za-z0-9][A-Za-z0-9._-]*\b"),
}


def read_text(path: Path) -> tuple[str | None, str | None]:
    try:
        return path.read_text(encoding="utf-8"), None
    except UnicodeDecodeError as exc:
        return None, f"{path.as_posix()}:1 file must be UTF-8 text ({exc})"


def iter_contract_roots(roots: Iterable[Path]) -> list[Path]:
    contract_roots: list[Path] = []
    for root in roots:
        if not root.exists():
            continue
        if root.is_dir() and root.name == "04-contracts":
            contract_roots.append(root)
            continue
        if root.is_dir() and root.parent.name == "04-contracts":
            contract_roots.append(root.parent)
            continue
        if root.is_dir():
            contract_roots.extend(path for path in root.rglob("04-contracts") if path.is_dir())
    return sorted(set(contract_roots))


def iter_pack_dirs(roots: Iterable[Path]) -> list[Path]:
    packs: list[Path] = []
    for root in roots:
        if root.exists() and root.is_dir() and root.parent.name == "04-contracts":
            if not should_skip_pack(root):
                packs.append(root)
            continue
        for contract_root in iter_contract_roots([root]):
            for child in sorted(contract_root.iterdir()):
                if child.is_dir() and not should_skip_pack(child):
                    packs.append(child)
    return sorted(set(packs))


def should_skip_pack(path: Path) -> bool:
    return path.name in {"resources", ".obsidian"} or path.name.startswith("_")


def line_has_trace(line: str, prefix: str) -> bool:
    return bool(TRACE_RE[prefix].search(line))


def text_has_trace(text: str, prefix: str) -> bool:
    return any(line_has_trace(line, prefix) for line in text.splitlines())


def tests_have_test_id(tests_dir: Path) -> tuple[bool, list[str]]:
    errors: list[str] = []
    found_file = False
    for path in sorted(tests_dir.rglob("*")):
        if not path.is_file():
            continue
        found_file = True
        text, read_error = read_text(path)
        if read_error:
            errors.append(read_error)
            continue
        assert text is not None
        if text_has_trace(text, "TEST"):
            return True, errors
    if not found_file:
        errors.append(f"{tests_dir.as_posix()}:1 tests/ must contain at least one file with a TEST- line")
    return False, errors


def validate_pack(pack_dir: Path) -> list[str]:
    errors: list[str] = []

    requirements_path = pack_dir / "requirements.md"
    if not requirements_path.exists():
        errors.append(f"{pack_dir.as_posix()}:1 missing required requirements.md")
    else:
        text, read_error = read_text(requirements_path)
        if read_error:
            errors.append(read_error)
        else:
            assert text is not None
            if not text_has_trace(text, "REQ"):
                errors.append(f"{requirements_path.as_posix()}:1 requirements.md needs at least one REQ- line")
            if not text_has_trace(text, "AC"):
                errors.append(f"{requirements_path.as_posix()}:1 requirements.md needs at least one AC- line")

    spec_path = pack_dir / "spec.md"
    if not spec_path.exists():
        errors.append(f"{pack_dir.as_posix()}:1 missing spec.md; cannot verify requirements.md link")
    else:
        text, read_error = read_text(spec_path)
        if read_error:
            errors.append(read_error)
        else:
            assert text is not None
            if "requirements.md" not in text:
                errors.append(f"{spec_path.as_posix()}:1 spec.md must mention or link requirements.md")

    tests_dir = pack_dir / "tests"
    if not tests_dir.is_dir():
        errors.append(f"{pack_dir.as_posix()}:1 missing tests/ directory with at least one TEST- line")
    else:
        has_test, test_errors = tests_have_test_id(tests_dir)
        errors.extend(test_errors)
        if not has_test:
            errors.append(f"{tests_dir.as_posix()}:1 tests/ needs at least one TEST- line")

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate ApplicationShell contract-pack methodology traceability.")
    parser.add_argument("--root", action="append", default=[], help="Root file/folder to validate; repeatable")
    parser.add_argument("--max-errors", type=int, default=200, help="Maximum errors to print")
    args = parser.parse_args()

    roots = [Path(value) for value in args.root] if args.root else DEFAULT_ROOTS
    packs = iter_pack_dirs(roots)
    errors: list[str] = []
    for pack_dir in packs:
        errors.extend(validate_pack(pack_dir))

    if errors:
        print(f"FAIL: {len(errors)} ApplicationShell contract-methodology issue(s)")
        for error in errors[: args.max_errors]:
            print(error)
        if len(errors) > args.max_errors:
            print(f"... {len(errors) - args.max_errors} more")
        return 1

    print(f"PASS: checked {len(packs)} contract methodology pack(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
