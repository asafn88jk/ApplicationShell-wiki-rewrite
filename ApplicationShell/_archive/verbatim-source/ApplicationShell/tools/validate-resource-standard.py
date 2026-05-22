#!/usr/bin/env python3
"""Validate ApplicationShell spec/resource metadata and local-link rules.

No third-party dependencies. Run from the vault root:
  python3 ApplicationShell/tools/validate-resource-standard.py
"""
from __future__ import annotations

import argparse
import re
import sys
from dataclasses import dataclass
from pathlib import Path
from typing import Iterable

ROOTS = [Path("ApplicationShell/SemanticShell"), Path("ApplicationShell/LeumitDB")]
REQUIRED_META = ["id", "status", "kind", "owner", "implementationDeps", "testingDeps"]
RESOURCE_META = ["resourceLevel", "resourceType", "curationMode", "resourceScope"]
RAW_PATH_RE = re.compile(
    r"(/home/|/Users/|~/|\\b[A-Za-z]:\\\\|materials/|JETv3/|donors/|calcite/core/src|xyflow/packages)"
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
FORBIDDEN_WORD_RE = re.compile(
    r"\b(" + "|".join(re.escape(word) for word in FORBIDDEN_WORDS) + r")\b"
    + "|"
    + "|".join(re.escape(phrase) for phrase in FORBIDDEN_PHRASES),
    re.IGNORECASE,
)
WIKILINK_RE = re.compile(r"!?\[\[([^\]\n]+)\]\]")
HEADING_RE = re.compile(r"^#{1,6}\s+(.+?)\s*$", re.MULTILINE)


@dataclass
class Note:
    path: Path
    text: str
    frontmatter: dict[str, object]
    body_start_line: int


def clean_scalar(value: str) -> str:
    value = value.strip()
    if len(value) >= 2 and value[0] == value[-1] and value[0] in {'"', "'"}:
        return value[1:-1]
    return value


def parse_frontmatter(text: str) -> tuple[dict[str, object], int]:
    if not text.startswith("---\n"):
        return {}, 1
    lines = text.splitlines()
    end_idx = None
    for idx in range(1, len(lines)):
        if lines[idx].strip() == "---":
            end_idx = idx
            break
    if end_idx is None:
        return {}, 1

    data: dict[str, object] = {}
    current_key: str | None = None
    for line in lines[1:end_idx]:
        if not line.strip():
            continue
        if line.startswith((" ", "\t")) or line.lstrip().startswith("- "):
            if current_key and line.lstrip().startswith("- "):
                data.setdefault(current_key, [])
                if not isinstance(data[current_key], list):
                    data[current_key] = [data[current_key]]
                data[current_key].append(clean_scalar(line.lstrip()[2:]))
            continue
        match = re.match(r"^([A-Za-z0-9_-]+):\s*(.*)$", line)
        if not match:
            current_key = None
            continue
        key, raw = match.groups()
        current_key = key
        if raw == "":
            data[key] = []
        elif raw == "[]":
            data[key] = []
        elif raw.startswith("[") and raw.endswith("]"):
            inner = raw[1:-1].strip()
            data[key] = [] if not inner else [clean_scalar(part) for part in inner.split(",")]
        else:
            data[key] = clean_scalar(raw)
    return data, end_idx + 2


def load_notes(roots: Iterable[Path]) -> list[Note]:
    notes: list[Note] = []
    for root in roots:
        if not root.exists():
            continue
        files = [root] if root.is_file() else sorted(root.rglob("*.md"))
        for path in files:
            if "implementation-packets" in path.parts:
                continue
            if is_contract_pack_artifact_note(path):
                continue
            text = path.read_text(encoding="utf-8")
            fm, body_start = parse_frontmatter(text)
            notes.append(Note(path=path, text=text, frontmatter=fm, body_start_line=body_start))
    return notes


def is_under_resources(path: Path) -> bool:
    return "resources" in path.parts


def is_resource_note(path: Path) -> bool:
    return is_under_resources(path) and path.name != "README.md"


def is_contract_pack_artifact_note(path: Path) -> bool:
    parts = path.parts
    if "04-contracts" not in parts:
        return False
    idx = parts.index("04-contracts")
    if len(parts) <= idx + 2:
        return False
    pack_name = parts[idx + 1]
    if pack_name == "resources":
        return False
    return path.name != "spec.md"


def is_local_resource_ref(value: str, vault_root: Path) -> bool:
    target = wikilink_target(value)
    if RAW_PATH_RE.search(target):
        return False
    if not target.startswith("ApplicationShell/"):
        return False
    resolved = resolve_path_ref(target, vault_root)
    return bool(resolved and is_resource_note(resolved))


def line_number(text: str, offset: int) -> int:
    return text.count("\n", 0, offset) + 1


def frontmatter_line(note: Note, key: str) -> int:
    for idx, line in enumerate(note.text.splitlines(), start=1):
        if idx >= note.body_start_line:
            break
        if re.match(rf"^{re.escape(key)}:\s*", line):
            return idx
    return 1


def sourcepath_allowed_line(note: Note, line: str, lineno: int) -> bool:
    return (
        note.frontmatter.get("resourceLevel") == "leaf"
        and lineno < note.body_start_line
        and line.startswith("sourcePath:")
    )


def wikilink_target(value: str) -> str:
    target = value.strip()
    if target.startswith("[[") and target.endswith("]]" ):
        target = target[2:-2]
    target = target.split("|", 1)[0].split("#", 1)[0].strip()
    return target


def resolve_path_ref(target: str, vault_root: Path, from_path: Path | None = None) -> Path | None:
    target = wikilink_target(target)
    if not target:
        return None
    candidates: list[Path] = []
    raw = Path(target)
    if target.startswith("ApplicationShell/"):
        candidates.append(vault_root / raw)
        if raw.suffix == "":
            candidates.append(vault_root / raw.with_suffix(".md"))
    elif from_path:
        candidates.append(from_path.parent / raw)
        if raw.suffix == "":
            candidates.append(from_path.parent / raw.with_suffix(".md"))
        candidates.append(vault_root / raw)
        if raw.suffix == "":
            candidates.append(vault_root / raw.with_suffix(".md"))
    else:
        candidates.append(vault_root / raw)
        if raw.suffix == "":
            candidates.append(vault_root / raw.with_suffix(".md"))
    for candidate in candidates:
        if candidate.exists():
            return candidate
    return None


def build_basename_index(vault_root: Path) -> dict[str, list[Path]]:
    index: dict[str, list[Path]] = {}
    for path in vault_root.rglob("*.md"):
        index.setdefault(path.stem, []).append(path)
    return index


def resolve_wikilink(target: str, vault_root: Path, from_path: Path, basename_index: dict[str, list[Path]]) -> tuple[bool, str]:
    target = wikilink_target(target)
    if not target:
        return True, "same-note heading"
    resolved = resolve_path_ref(target, vault_root, from_path)
    if resolved:
        return True, str(resolved)
    # Obsidian also resolves by note basename.
    if "/" not in target and Path(target).suffix == "":
        matches = basename_index.get(target, [])
        if len(matches) == 1:
            return True, str(matches[0])
        if len(matches) > 1:
            return False, f"ambiguous basename ({len(matches)} matches)"
    return False, "missing"


def body_has_heading(note: Note, heading: str) -> bool:
    wanted = heading.casefold()
    for match in HEADING_RE.finditer(note.text):
        if match.group(1).strip().casefold() == wanted:
            return True
    return False


def check_note(note: Note, vault_root: Path, basename_index: dict[str, list[Path]]) -> list[str]:
    errors: list[str] = []
    rel = note.path.as_posix()

    for key in REQUIRED_META:
        if key not in note.frontmatter:
            errors.append(f"{rel}:1 missing required metadata `{key}`")

    if is_resource_note(note.path):
        if note.frontmatter.get("kind") != "resource":
            errors.append(f"{rel}:1 resource file must use `kind: resource`")
        for key in RESOURCE_META:
            if key not in note.frontmatter:
                errors.append(f"{rel}:1 missing resource metadata `{key}`")
        level = note.frontmatter.get("resourceLevel")
        source_path = note.frontmatter.get("sourcePath")
        source_resources = note.frontmatter.get("sourceResources")

        if level == "leaf":
            if not isinstance(source_path, str) or not source_path.strip():
                errors.append(f"{rel}:1 leaf resource needs exactly one scalar `sourcePath`")
            elif ";" in source_path or "\n" in source_path:
                errors.append(f"{rel}:{frontmatter_line(note, 'sourcePath')} leaf `sourcePath` must be one source")
            if source_resources:
                errors.append(f"{rel}:1 leaf resource must not use `sourceResources`")
            if not body_has_heading(note, "What to keep"):
                errors.append(f"{rel}:1 leaf resource needs `## What to keep`")
        elif level == "compilation":
            if source_path:
                errors.append(f"{rel}:1 compilation resource must not use `sourcePath`")
            if not isinstance(source_resources, list) or not source_resources:
                errors.append(f"{rel}:1 compilation resource needs non-empty `sourceResources`")
            else:
                for value in source_resources:
                    if not isinstance(value, str) or not is_local_resource_ref(value, vault_root):
                        errors.append(f"{rel}:1 `sourceResources` must point to local resource notes: {value}")
            if not body_has_heading(note, "Inputs"):
                errors.append(f"{rel}:1 compilation resource needs `## Inputs`")
        elif level is not None:
            errors.append(f"{rel}:1 unknown resourceLevel `{level}`")

        source_headings = re.findall(r"^##\s+Source\b", note.text, re.MULTILINE)
        if len(source_headings) > 1:
            errors.append(f"{rel}:1 no donor dump: multiple `## Source` sections")
        if note.frontmatter.get("transcriptionStatus") == "full" and not (
            note.frontmatter.get("fullTranscriptionReason") or body_has_heading(note, "Full transcription reason")
        ):
            errors.append(f"{rel}:1 `transcriptionStatus: full` needs a narrow reason")
        in_fence = False
        fence_start = 0
        for idx, line in enumerate(note.text.splitlines(), start=1):
            if line.startswith("```"):
                if in_fence:
                    if idx - fence_start > 120:
                        errors.append(f"{rel}:{fence_start} no donor dump: fenced block exceeds 120 lines")
                    in_fence = False
                else:
                    in_fence = True
                    fence_start = idx

    # Raw upstream paths appear only as a leaf resource sourcePath line.
    for idx, line in enumerate(note.text.splitlines(), start=1):
        if RAW_PATH_RE.search(line) and not sourcepath_allowed_line(note, line, idx):
            errors.append(f"{rel}:{idx} raw upstream path outside leaf `sourcePath`")

    # Forbidden wording scan.
    for match in FORBIDDEN_WORD_RE.finditer(note.text):
        errors.append(f"{rel}:{line_number(note.text, match.start())} forbidden wording `{match.group(0)}`")

    # Wikilink resolution.
    for match in WIKILINK_RE.finditer(note.text):
        target = match.group(1)
        ok, detail = resolve_wikilink(target, vault_root, note.path, basename_index)
        if not ok:
            errors.append(f"{rel}:{line_number(note.text, match.start())} unresolved wikilink `[[{target}]]` ({detail})")

    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate ApplicationShell resource standard.")
    parser.add_argument("--root", action="append", default=[], help="Root file/folder to validate; repeatable")
    parser.add_argument("--max-errors", type=int, default=200, help="Maximum errors to print")
    args = parser.parse_args()

    vault_root = Path.cwd()
    roots = [Path(p) for p in args.root] if args.root else ROOTS
    notes = load_notes(roots)
    basename_index = build_basename_index(vault_root / "ApplicationShell")
    errors: list[str] = []
    for note in notes:
        errors.extend(check_note(note, vault_root, basename_index))

    if errors:
        print(f"FAIL: {len(errors)} ApplicationShell resource-standard issue(s)")
        for error in errors[: args.max_errors]:
            print(error)
        if len(errors) > args.max_errors:
            print(f"... {len(errors) - args.max_errors} more")
        return 1
    print(f"PASS: checked {len(notes)} note(s)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
