#!/usr/bin/env python3
"""Validate ApplicationShell contract-pack folders.

No third-party dependencies. Run from the vault root:
  python3 ApplicationShell/tools/validate-contract-packs.py

YAML note: Python stdlib has no YAML parser. This validator uses a strict
structural YAML check for indentation, key/list shape, tabs, brackets, and
common authoring errors, but it is not a complete YAML implementation.
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from typing import Iterable

DEFAULT_ROOTS = [Path("ApplicationShell/SemanticShell"), Path("ApplicationShell/LeumitDB")]
ARTIFACT_CATEGORIES = {
    "schemas": {"schemas", "schema"},
    "api": {"api", "apis", "openapi"},
    "commands": {"commands", "command"},
    "persistence": {"persistence", "storage"},
    "examples": {"examples", "example"},
    "tests": {"tests", "test", "fixtures"},
    "codegen": {"codegen", "generated", "bindings"},
    "open-gaps": {"open-gaps", "gaps"},
}
KIND_REQUIRED_CATEGORIES = {
    "schema": {"schemas", "examples", "tests"},
    "api": {"api", "examples", "tests"},
    "command": {"commands", "examples", "tests"},
    "persistence": {"persistence", "examples", "tests"},
    "mixed": {"examples", "tests"},
}
PLACEHOLDER_RE = re.compile(
    r"\b(TODO|TBD|FIXME|XXX|lorem ipsum|placeholder|coming soon|fill in|to be written|to be determined|add later)\b",
    re.IGNORECASE,
)
FORBIDDEN_WORDS = [
    "auth" + "ority",
    "prove" + "nance",
    "ker" + "beros",
    "j" + "wt",
    "o" + "auth",
    "to" + "ken",
]
FORBIDDEN_PHRASES = ["source " + "of truth"]
FORBIDDEN_RE = re.compile(
    r"\b(" + "|".join(re.escape(word) for word in FORBIDDEN_WORDS) + r")\b"
    + "|"
    + "|".join(re.escape(phrase) for phrase in FORBIDDEN_PHRASES),
    re.IGNORECASE,
)
FRONTMATTER_RE = re.compile(r"^---\n(.*?)\n---\n", re.DOTALL)
TEXT_EXTENSIONS = {".md", ".txt", ".json", ".yaml", ".yml", ".ts", ".tsx", ".js", ".jsx"}

def clean_scalar(value: str) -> str:
    value = value.strip()
    if len(value) >= 2 and value[0] == value[-1] and value[0] in {'"', "'"}:
        return value[1:-1]
    return value


def parse_frontmatter(text: str) -> dict[str, object]:
    match = FRONTMATTER_RE.match(text)
    if not match:
        return {}
    data: dict[str, object] = {}
    current_key: str | None = None
    for raw_line in match.group(1).splitlines():
        line = raw_line.rstrip()
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        if line.startswith((" ", "\t")) or line.lstrip().startswith("- "):
            if current_key and line.lstrip().startswith("- "):
                data.setdefault(current_key, [])
                if not isinstance(data[current_key], list):
                    data[current_key] = [data[current_key]]
                data[current_key].append(clean_scalar(line.lstrip()[2:]))
            continue
        match_key = re.match(r"^([A-Za-z0-9_-]+):\s*(.*)$", line)
        if not match_key:
            current_key = None
            continue
        key, raw_value = match_key.groups()
        current_key = key
        if raw_value in {"", "[]"}:
            data[key] = []
        elif raw_value.startswith("[") and raw_value.endswith("]"):
            inner = raw_value[1:-1].strip()
            data[key] = [] if not inner else [clean_scalar(part) for part in inner.split(",")]
        else:
            data[key] = clean_scalar(raw_value)
    return data


def line_number(text: str, offset: int) -> int:
    return text.count("\n", 0, offset) + 1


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
    for contract_root in iter_contract_roots(roots):
        for child in sorted(contract_root.iterdir()):
            if not child.is_dir():
                continue
            if child.name in {"resources", ".obsidian"} or child.name.startswith("_"):
                continue
            packs.append(child)
    return packs


def category_for_name(name: str) -> str | None:
    stem = Path(name).stem.casefold()
    for category, aliases in ARTIFACT_CATEGORIES.items():
        if stem in aliases:
            return category
    return None


def collect_categories(pack_dir: Path) -> set[str]:
    categories: set[str] = set()
    for child in pack_dir.iterdir():
        if child.name == "spec.md":
            continue
        category = category_for_name(child.name)
        if category:
            categories.add(category)
    return categories


def contract_kinds(meta: dict[str, object]) -> set[str]:
    raw = meta.get("contractKind") or meta.get("contractKinds") or meta.get("contractTypes")
    if isinstance(raw, str):
        return {part.strip().casefold() for part in re.split(r"[, ]+", raw) if part.strip()}
    if isinstance(raw, list):
        return {str(part).strip().casefold() for part in raw if str(part).strip()}
    return set()


def check_balanced(value: str) -> bool:
    stack: list[str] = []
    pairs = {"(": ")", "[": "]", "{": "}"}
    for char in value:
        if char in pairs:
            stack.append(pairs[char])
        elif char in pairs.values():
            if not stack or stack.pop() != char:
                return False
    return not stack


def validate_yaml_structure(path: Path, text: str) -> list[str]:
    errors: list[str] = []
    block_indent: int | None = None
    continuation_indent: int | None = None
    for idx, raw_line in enumerate(text.splitlines(), start=1):
        if "\t" in raw_line:
            errors.append(f"{path.as_posix()}:{idx} invalid YAML structure: tab character")
            continue
        if not raw_line.strip() or raw_line.lstrip().startswith("#") or raw_line.strip() in {"---", "..."}:
            continue
        indent = len(raw_line) - len(raw_line.lstrip(" "))
        stripped = raw_line.strip()
        if block_indent is not None:
            if indent > block_indent:
                continue
            block_indent = None
        if continuation_indent is not None and indent <= continuation_indent:
            continuation_indent = None
        if indent % 2 != 0:
            errors.append(f"{path.as_posix()}:{idx} invalid YAML structure: indentation must use two-space steps")
        if stripped.startswith("- "):
            value = stripped[2:].strip()
            if value and ":" in value and not re.match(r"^[^:#][^:]*:\s*.*$", value):
                errors.append(f"{path.as_posix()}:{idx} invalid YAML structure: malformed list mapping")
            if value and not check_balanced(value):
                errors.append(f"{path.as_posix()}:{idx} invalid YAML structure: unbalanced value")
            if value.endswith(("|", ">")):
                block_indent = indent
            elif value:
                continuation_indent = indent
            continue
        if not re.match(r"^[^:#][^:]*:\s*.*$", stripped):
            if continuation_indent is not None and indent > continuation_indent:
                continue
            errors.append(f"{path.as_posix()}:{idx} invalid YAML structure: expected key/value or list item")
            continue
        value = stripped.split(":", 1)[1].strip()
        if value and not check_balanced(value):
            errors.append(f"{path.as_posix()}:{idx} invalid YAML structure: unbalanced value")
        if value in {"|", ">", "|-", ">-", "|+", ">+"}:
            block_indent = indent
        elif value:
            continuation_indent = indent
    return errors


def read_text_file(path: Path) -> tuple[str | None, str | None]:
    try:
        return path.read_text(encoding="utf-8"), None
    except UnicodeDecodeError as exc:
        return None, f"{path.as_posix()}:1 file must be UTF-8 text ({exc})"


def iter_pack_files(pack_dir: Path) -> Iterable[Path]:
    for path in sorted(pack_dir.rglob("*")):
        if path.is_file():
            yield path


def validate_file(path: Path) -> list[str]:
    errors: list[str] = []
    text, read_error = read_text_file(path)
    if read_error:
        return [read_error]
    assert text is not None
    if not text.strip():
        return [f"{path.as_posix()}:1 empty placeholder file"]

    if path.suffix.casefold() in TEXT_EXTENSIONS:
        for match in PLACEHOLDER_RE.finditer(text):
            errors.append(f"{path.as_posix()}:{line_number(text, match.start())} placeholder text `{match.group(0)}`")
        for match in FORBIDDEN_RE.finditer(text):
            errors.append(f"{path.as_posix()}:{line_number(text, match.start())} forbidden wording `{match.group(0)}`")

    suffix = path.suffix.casefold()
    if suffix == ".json":
        try:
            json.loads(text)
        except json.JSONDecodeError as exc:
            errors.append(f"{path.as_posix()}:{exc.lineno} invalid JSON: {exc.msg}")
    elif suffix in {".yaml", ".yml"}:
        errors.extend(validate_yaml_structure(path, text))
    return errors


def validate_pack_dir(pack_dir: Path) -> list[str]:
    errors: list[str] = []
    spec_path = pack_dir / "spec.md"
    if not spec_path.exists():
        errors.append(f"{pack_dir.as_posix()}:1 missing required spec.md")
        spec_meta: dict[str, object] = {}
    else:
        text, read_error = read_text_file(spec_path)
        if read_error:
            errors.append(read_error)
            spec_meta = {}
        else:
            assert text is not None
            spec_meta = parse_frontmatter(text)
            if not spec_meta:
                errors.append(f"{spec_path.as_posix()}:1 spec.md needs YAML frontmatter")
            if "contractKind" not in spec_meta and "contractKinds" not in spec_meta and "contractTypes" not in spec_meta:
                errors.append(f"{spec_path.as_posix()}:1 spec.md needs contractKind")

    categories = collect_categories(pack_dir)
    if not categories:
        errors.append(
            f"{pack_dir.as_posix()}:1 contract pack needs at least one artifact category: "
            + ", ".join(sorted(ARTIFACT_CATEGORIES))
        )

    for child in sorted(pack_dir.iterdir()):
        if not child.is_dir():
            continue
        if category_for_name(child.name) and not any(path.is_file() for path in child.rglob("*")):
            errors.append(f"{child.as_posix()}:1 artifact directory has no files")

    kinds = contract_kinds(spec_meta)
    unknown_kinds = kinds - set(KIND_REQUIRED_CATEGORIES)
    for kind in sorted(unknown_kinds):
        errors.append(
            f"{spec_path.as_posix()}:1 unknown contractKind `{kind}`; use "
            + ", ".join(sorted(KIND_REQUIRED_CATEGORIES))
        )
    for kind in sorted(kinds & set(KIND_REQUIRED_CATEGORIES)):
        missing = KIND_REQUIRED_CATEGORIES[kind] - categories
        for category in sorted(missing):
            errors.append(f"{pack_dir.as_posix()}:1 {kind} contract pack missing `{category}` artifact")

    peer_index = pack_dir.with_suffix(".md")
    if peer_index.exists():
        text, read_error = read_text_file(peer_index)
        if read_error:
            errors.append(read_error)
        else:
            assert text is not None
            target_a = f"[[{pack_dir.as_posix()}/spec.md"
            target_b = f"[[{pack_dir.as_posix()}"
            plain = f"{pack_dir.as_posix()}/spec.md"
            if target_a not in text and target_b not in text and plain not in text:
                errors.append(f"{peer_index.as_posix()}:1 same-name index must link to `{pack_dir.as_posix()}/spec.md`")

    for path in iter_pack_files(pack_dir):
        errors.extend(validate_file(path))
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate ApplicationShell contract-pack folders.")
    parser.add_argument("--root", action="append", default=[], help="Root file/folder to validate; repeatable")
    parser.add_argument("--max-errors", type=int, default=200, help="Maximum errors to print")
    args = parser.parse_args()

    roots = [Path(value) for value in args.root] if args.root else DEFAULT_ROOTS
    packs = iter_pack_dirs(roots)
    errors: list[str] = []
    for pack_dir in packs:
        errors.extend(validate_pack_dir(pack_dir))

    if errors:
        print(f"FAIL: {len(errors)} ApplicationShell contract-pack issue(s)")
        for error in errors[: args.max_errors]:
            print(error)
        if len(errors) > args.max_errors:
            print(f"... {len(errors) - args.max_errors} more")
        return 1
    print(f"PASS: checked {len(packs)} contract pack(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
