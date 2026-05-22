#!/usr/bin/env python3
"""Report ApplicationShell readiness metadata, dependencies, and contract-pack gaps.

Stdlib-only. Default mode is read-only and writes nothing:
  python3 ApplicationShell/tools/readiness-report.py

Optional artifact emission writes only the stable verification summary:
  python3 ApplicationShell/tools/readiness-report.py --write-non-strict-findings
"""
from __future__ import annotations

import argparse
import importlib.util
import json
import os
import re
import sys
from collections import Counter, defaultdict
from dataclasses import dataclass, asdict
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Iterable

from product_readiness import collect_product_readiness_issues

DEFAULT_ROOT = Path("ApplicationShell")
DEFAULT_IMPLEMENTATION_ROOT = Path(os.environ.get("LEUMITDB_ROOT", "/Users/anahum/git/leumitdb"))
DEFAULT_CONTRACT_ROOTS = [Path("ApplicationShell/SemanticShell/04-contracts"), Path("ApplicationShell/LeumitDB/04-contracts")]
NON_STRICT_REPORT_PATH = Path("ApplicationShell/plans/verification/readiness-non-strict-artifact-findings.md")
REQUIRED_METADATA = ("id", "status", "kind", "owner", "implementationDeps", "testingDeps")
DEPENDENCY_KEYS = ("implementationDeps", "testingDeps")
FRONTMATTER_RE = re.compile(r"^---\n(.*?)\n---\n", re.DOTALL)
WIKILINK_RE = re.compile(r"!?(?<!`)\[\[([^\]\n]+)\]\]")
BACKTICK_PATH_RE = re.compile(r"`([^`]+)`")
PATH_TOKEN_RE = re.compile(r"(?P<path>(?:ApplicationShell/|frontend/|backend/|\.\.?/)[^\s)'\"]+)")
REQ_RE = re.compile(r"\bREQ-[A-Za-z0-9_.-]+")
AC_RE = re.compile(r"\bAC-[A-Za-z0-9_.-]+")
TEST_RE = re.compile(r"\bTEST-[A-Za-z0-9_.-]+")
EXECUTABLE_SUFFIXES = {".py", ".js", ".mjs", ".cjs", ".ts", ".tsx", ".sh"}
TEXT_SUFFIXES = {".md", ".txt", ".json", ".yaml", ".yml", ".ts", ".tsx", ".js", ".jsx", ".py", ".java", ".sql"}
SKIP_DIR_PARTS = {"node_modules", "__pycache__", ".git", "_archive"}
CONTRACT_ARTIFACT_MD = {"contract-tests.md", "target-files.md", "open-gaps.md", "README.md"}
PACKET_STATES = ("planned", "ready", "implemented", "verified")
PACKET_README_PATH = Path("execution-packets/README.md")
PACKET_002_DIR = Path("execution-packets/wave-01-backend-foundation/002-users-session")
PACKET_002_PACKET_PATH = PACKET_002_DIR / "packet.md"
PACKET_002_HANDOFF_PATH = PACKET_002_DIR / "handoff.md"
PACKET_002_BACKEND_SPEC_PATH = Path("LeumitDB/06-backend/user-management/spec.md")
PACKET_002_USERS_REQUIREMENTS_PATH = Path("LeumitDB/04-contracts/users/requirements.md")
PACKET_002_COLD_EXEC_ARTIFACTS = (
    Path("LeumitDB/04-contracts/users/spec.md"),
    PACKET_002_USERS_REQUIREMENTS_PATH,
    Path("LeumitDB/04-contracts/object-permissions/spec.md"),
    PACKET_002_BACKEND_SPEC_PATH,
    Path("LeumitDB/06-backend/backend-root.md"),
)


@dataclass(frozen=True)
class Note:
    path: str
    metadata: dict[str, Any]
    text: str
    has_frontmatter: bool


@dataclass(frozen=True)
class DependencyIssue:
    path: str
    key: str
    value: str
    issue: str


@dataclass(frozen=True)
class ContractPackReport:
    path: str
    owner: str
    contract_kind: str
    readiness: str
    has_schemas: bool
    has_examples: bool
    has_tests: bool
    has_requirements: bool
    has_req: bool
    has_ac: bool
    has_test_ids: bool
    has_executable_checks: bool
    has_open_gaps: bool
    open_gap_count: int
    has_codegen_targets: bool
    codegen_target_count: int
    stale_target_findings: list[str]


@dataclass(frozen=True)
class PacketMetadataReport:
    path: str
    packet_id: str
    state: str
    readiness: str
    source_field: str


@dataclass(frozen=True)
class PacketReadmeRow:
    packet_id: str
    state: str
    slice: str
    blocker_summary: str


def display_path(path: Path) -> str:
    return path.as_posix()


def clean_scalar(value: str) -> str:
    value = value.strip()
    if len(value) >= 2 and value[0] == value[-1] and value[0] in {'"', "'"}:
        return value[1:-1]
    return value


def parse_inline_list(value: str) -> list[str] | None:
    value = value.strip()
    if not (value.startswith("[") and value.endswith("]")):
        return None
    inner = value[1:-1].strip()
    if not inner:
        return []
    return [clean_scalar(part.strip()) for part in inner.split(",") if part.strip()]


def parse_frontmatter(text: str) -> tuple[dict[str, Any], bool]:
    match = FRONTMATTER_RE.match(text)
    if not match:
        return {}, False
    data: dict[str, Any] = {}
    current_key: str | None = None
    for raw_line in match.group(1).splitlines():
        line = raw_line.rstrip()
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        stripped = line.lstrip()
        if (line.startswith((" ", "\t")) or stripped.startswith("- ")) and current_key:
            if stripped.startswith("- "):
                if not isinstance(data.get(current_key), list):
                    data[current_key] = [] if data.get(current_key) in (None, "") else [data[current_key]]
                data[current_key].append(clean_scalar(stripped[2:]))
            continue
        match_key = re.match(r"^([A-Za-z0-9_-]+):\s*(.*)$", line)
        if not match_key:
            current_key = None
            continue
        key, raw_value = match_key.groups()
        current_key = key
        inline = parse_inline_list(raw_value)
        if inline is not None:
            data[key] = inline
        elif raw_value == "":
            data[key] = []
        else:
            data[key] = clean_scalar(raw_value)
    return data, True


def read_text(path: Path) -> str | None:
    try:
        return path.read_text(encoding="utf-8")
    except (FileNotFoundError, UnicodeDecodeError):
        return None


def should_skip_path(path: Path) -> bool:
    return any(part in SKIP_DIR_PARTS for part in path.parts)


def is_contract_pack_artifact_markdown(path: Path, has_frontmatter: bool) -> bool:
    parts = path.parts
    if "04-contracts" not in parts:
        return False
    index = parts.index("04-contracts")
    rel = parts[index + 1 :]
    if len(rel) < 2:
        return False
    name = path.name
    if name in {"spec.md", "requirements.md"}:
        return False
    if has_frontmatter:
        return False
    if name in CONTRACT_ARTIFACT_MD:
        return True
    if len(rel) >= 3:
        return True
    return False


def iter_markdown_notes(root: Path) -> list[Note]:
    notes: list[Note] = []
    for path in sorted(root.rglob("*.md")):
        if should_skip_path(path):
            continue
        text = read_text(path)
        if text is None:
            continue
        metadata, has_frontmatter = parse_frontmatter(text)
        if is_contract_pack_artifact_markdown(path, has_frontmatter):
            continue
        notes.append(Note(path=display_path(path), metadata=metadata, text=text, has_frontmatter=has_frontmatter))
    return notes


def as_list(value: Any) -> list[str]:
    if value is None:
        return []
    if isinstance(value, list):
        return [str(item).strip() for item in value if str(item).strip()]
    if isinstance(value, str):
        if not value.strip():
            return []
        return [part.strip() for part in value.split(",") if part.strip()]
    return [str(value)]


def strip_wikilink(value: str) -> str:
    value = value.strip()
    if value.startswith("[[") and value.endswith("]]"):
        value = value[2:-2]
    value = value.split("|", 1)[0].split("#", 1)[0].strip()
    return value


def strip_markdown_cell(value: str) -> str:
    value = value.strip()
    if len(value) >= 2 and value[0] == value[-1] == "`":
        value = value[1:-1]
    return re.sub(r"\s+", " ", value).strip()


def normalize_packet_state(value: Any) -> str:
    text = counter_key(value).casefold()
    text = strip_markdown_cell(text)
    if text.startswith("packetstate:"):
        text = text.split(":", 1)[1].strip()
    for state in PACKET_STATES:
        if re.search(rf"\b{re.escape(state)}\b", text):
            return state
    return "other"


def count_states(states: Iterable[str]) -> dict[str, int]:
    counter = Counter(states)
    result = {state: counter.get(state, 0) for state in PACKET_STATES}
    other = sum(count for state, count in counter.items() if state not in PACKET_STATES)
    if other:
        result["other"] = other
    return result


def parse_readme_packet_rows(text: str) -> list[PacketReadmeRow]:
    rows: list[PacketReadmeRow] = []
    for line in text.splitlines():
        stripped = line.strip()
        if not stripped.startswith("|"):
            continue
        cells = [cell.strip() for cell in stripped.strip("|").split("|")]
        if len(cells) < 4:
            continue
        if cells[0].strip("-: ") in {"Seq", ""} or set(cells[0].strip()) <= {"-", ":"}:
            continue
        packet_id = strip_markdown_cell(cells[1])
        if not packet_id.startswith("appshell-ep-"):
            continue
        blocker_summary = strip_markdown_cell(cells[5]) if len(cells) > 5 else ""
        rows.append(
            PacketReadmeRow(
                packet_id=packet_id,
                state=normalize_packet_state(cells[2]),
                slice=strip_markdown_cell(cells[3]),
                blocker_summary=blocker_summary,
            )
        )
    return rows


def collect_packet_metadata(root: Path) -> list[PacketMetadataReport]:
    packet_root = root / "execution-packets"
    if not packet_root.is_dir():
        return []
    reports: list[PacketMetadataReport] = []
    for path in sorted(packet_root.rglob("packet.md")):
        text = read_text(path) or ""
        metadata, has_frontmatter = parse_frontmatter(text)
        if not has_frontmatter:
            continue
        packet_id = str(metadata.get("id") or path.parent.name)
        state_source = "packetState" if metadata.get("packetState") else "readiness"
        readiness = counter_key(metadata.get("readiness"))
        state = normalize_packet_state(metadata.get("packetState") or metadata.get("readiness") or metadata.get("status"))
        reports.append(PacketMetadataReport(path=display_path(path), packet_id=packet_id, state=state, readiness=readiness, source_field=state_source))
    return reports


def packet_readiness_issues(readme_rows: list[PacketReadmeRow], metadata_rows: list[PacketMetadataReport]) -> list[str]:
    issues: list[str] = []
    blocker_words = ("pending", "reconciliation", "mismatch", "blocked")
    for row in readme_rows:
        text = f"{row.state} {row.slice} {row.blocker_summary}".casefold()
        if row.state == "ready" and any(word in text for word in blocker_words):
            issues.append(f"{row.packet_id}: README marks ready but blocker summary still says {row.blocker_summary!r}")
    for row in metadata_rows:
        if row.state == "ready" and row.readiness != "packet-ready":
            issues.append(f"{row.path}: packetState ready requires readiness packet-ready, found {row.readiness}")
    return issues


def packet_002_drift_issues(root: Path) -> list[str]:
    """Return narrow packet-002 drift blockers that previously slipped through."""
    issues: list[str] = []
    files = [
        ("packet", root / PACKET_002_PACKET_PATH),
        ("handoff", root / PACKET_002_HANDOFF_PATH),
        ("backend", root / PACKET_002_BACKEND_SPEC_PATH),
        ("requirements", root / PACKET_002_USERS_REQUIREMENTS_PATH),
    ]
    texts = {name: read_text(path) or "" for name, path in files}
    existing_files = {name: path for name, path in files if path.is_file()}

    for _name, path in existing_files.items():
        text = read_text(path) or ""
        if re.search(r"\bleumit_user\b", text):
            issues.append(f"{display_path(path)}: stale `leumit_user` reference; use `leumitdb_users`")

    for name in ("packet", "backend"):
        if name not in existing_files:
            continue
        path = dict(files)[name]
        text = texts[name]
        if re.search(r"\bpassword_hash\s+varchar\b", text, re.IGNORECASE):
            issues.append(f"{display_path(path)}: `password_hash varchar` drift; use `password_hash text not null`")
        if re.search(r"\b(?:enabled|admin)\s+boolean\b[^\n;`]*\bdefault\s+(?:true|false)\b", text, re.IGNORECASE):
            issues.append(f"{display_path(path)}: boolean default claim drift; contract has no enabled/admin defaults")

    packet_text = texts["packet"].casefold()
    handoff_text = texts["handoff"]
    basic_deferred = "http basic" in packet_text and (
        "later avatica" in packet_text or "reserved for avatica" in packet_text or "defer" in packet_text
    )
    handoff_basic_claims = [
        line
        for line in handoff_text.splitlines()
        if re.search(r"\bHTTP\s+Basic\b", line, re.IGNORECASE)
        and not re.search(r"\b(no|not|without|defer(?:red|s)?|later|reserved|away|out of scope|exclude(?:d|s)?)\b", line, re.IGNORECASE)
    ]
    if basic_deferred and handoff_basic_claims:
        issues.append(f"{display_path(root / PACKET_002_HANDOFF_PATH)}: handoff claims HTTP Basic while packet defers Basic to later Avatica")

    packet_text_raw = texts["packet"]
    if "packet" in existing_files and ("XSRF-TOKEN" not in packet_text_raw or "X-XSRF-TOKEN" not in packet_text_raw):
        issues.append(f"{display_path(root / PACKET_002_PACKET_PATH)}: packet 002 must name concrete CSRF cookie/header `XSRF-TOKEN` / `X-XSRF-TOKEN`")

    return issues


def packet_metrics(root: Path) -> dict[str, Any]:
    readme_path = root / PACKET_README_PATH
    readme_rows = parse_readme_packet_rows(read_text(readme_path) or "") if readme_path.is_file() else []
    metadata_rows = collect_packet_metadata(root)
    return {
        "readme_path": display_path(readme_path),
        "readme_total": len(readme_rows),
        "readme_counts": count_states(row.state for row in readme_rows),
        "readme_rows": [asdict(row) for row in readme_rows],
        "metadata_total": len(metadata_rows),
        "metadata_counts": count_states(row.state for row in metadata_rows),
        "metadata_rows": [asdict(row) for row in metadata_rows],
        "readiness_issues": packet_readiness_issues(readme_rows, metadata_rows),
    }


def iter_cold_exec_artifacts(root: Path) -> list[Path]:
    paths: set[Path] = set()
    packet_root = root / "execution-packets"
    if packet_root.is_dir():
        paths.update(path for path in packet_root.rglob("*.md") if path.is_file())
    plans_root = root / "plans"
    if plans_root.is_dir():
        paths.update(path for path in plans_root.glob("*cold-exec*.md") if path.is_file())
    verification_root = root / "plans" / "verification"
    if verification_root.is_dir():
        paths.update(path for path in verification_root.glob("current-cold-exec-readiness*.md") if path.is_file())
    for rel_path in PACKET_002_COLD_EXEC_ARTIFACTS:
        path = root / rel_path
        if path.is_file():
            paths.add(path)
    return sorted(paths)


def cold_exec_draft_issues(root: Path) -> list[str]:
    issues: list[str] = []
    for path in iter_cold_exec_artifacts(root):
        text = read_text(path) or ""
        metadata, has_frontmatter = parse_frontmatter(text)
        if has_frontmatter and counter_key(metadata.get("status")).casefold() == "draft":
            issues.append(f"{display_path(path)}: status: draft is not allowed for cold-exec artifacts")
    return issues


def build_note_index(notes: Iterable[Note]) -> tuple[set[str], dict[str, list[str]]]:
    exact = {note.path for note in notes}
    by_stem: dict[str, list[str]] = defaultdict(list)
    for note in notes:
        path = Path(note.path)
        by_stem[path.stem].append(note.path)
        by_stem[path.name].append(note.path)
    return exact, by_stem


def resolve_vault_ref(ref: str, root: Path, note_exact: set[str], note_by_stem: dict[str, list[str]]) -> str | None:
    target = strip_wikilink(ref)
    if not target:
        return None
    target = target.replace("\\", "/")
    candidates: list[Path] = []
    target_path = Path(target)
    if target.startswith("ApplicationShell/"):
        candidates.append(target_path)
        if target_path.suffix == "":
            candidates.append(Path(target + ".md"))
    elif "/" in target or target_path.suffix:
        candidates.append(root / target)
        candidates.append(target_path)
        if target_path.suffix == "":
            candidates.append(root / (target + ".md"))
            candidates.append(Path(target + ".md"))
    else:
        matches = note_by_stem.get(target) or note_by_stem.get(target + ".md")
        if matches:
            return sorted(matches)[0]
        candidates.append(root / (target + ".md"))
    for candidate in candidates:
        if candidate.exists():
            return display_path(candidate)
    normalized = display_path(target_path)
    if normalized in note_exact:
        return normalized
    if target_path.suffix == "" and normalized + ".md" in note_exact:
        return normalized + ".md"
    return None


def looks_like_path(value: str) -> bool:
    stripped = strip_wikilink(value)
    if " " in stripped or stripped.startswith("http"):
        return False
    if stripped.startswith(("ApplicationShell/", "./", "../", "frontend/", "backend/")):
        return True
    if stripped.endswith(tuple(TEXT_SUFFIXES)):
        return True
    return "/" in stripped


def dependency_report(notes: list[Note], root: Path) -> tuple[dict[str, dict[str, int]], list[DependencyIssue], list[DependencyIssue], list[dict[str, str]], list[dict[str, str]], list[tuple[str, str, str]]]:
    note_exact, note_by_stem = build_note_index(notes)
    empty_deps: dict[str, dict[str, int]] = {key: defaultdict(int) for key in DEPENDENCY_KEYS}
    broken: list[DependencyIssue] = []
    free_text_testing: list[DependencyIssue] = []
    missing_metadata: list[dict[str, str]] = []
    broken_wikilinks: list[dict[str, str]] = []
    graph_edges: list[tuple[str, str, str]] = []

    for note in notes:
        kind = str(note.metadata.get("kind") or "(missing)")
        missing = []
        if not note.has_frontmatter:
            missing.append("frontmatter")
        for key in REQUIRED_METADATA:
            if key not in note.metadata:
                missing.append(key)
        if missing:
            missing_metadata.append({"path": note.path, "missing": ", ".join(missing)})

        for key in DEPENDENCY_KEYS:
            values = as_list(note.metadata.get(key))
            if not values:
                empty_deps[key][kind] += 1
                continue
            for value in values:
                resolved = resolve_vault_ref(value, root, note_exact, note_by_stem)
                if resolved:
                    graph_edges.append((note.path, resolved, key))
                    continue
                if key == "testingDeps" and not looks_like_path(value):
                    free_text_testing.append(DependencyIssue(note.path, key, value, "free-text testing dependency"))
                    continue
                if looks_like_path(value):
                    broken.append(DependencyIssue(note.path, key, value, "unresolved dependency path"))

        for match in WIKILINK_RE.finditer(note.text):
            raw = match.group(1)
            if "<" in raw or ">" in raw:
                continue
            if not resolve_vault_ref(raw, root, note_exact, note_by_stem):
                broken_wikilinks.append({"path": note.path, "wikilink": raw})

    return (
        {key: dict(value) for key, value in empty_deps.items()},
        broken,
        free_text_testing,
        missing_metadata,
        broken_wikilinks,
        graph_edges,
    )


def file_has_content(path: Path) -> bool:
    return path.is_file() and bool((read_text(path) or "").strip())


def dir_has_files(path: Path) -> bool:
    return path.is_dir() and any(child.is_file() for child in path.rglob("*"))


def iter_contract_roots(roots: Iterable[Path]) -> list[Path]:
    contract_roots: list[Path] = []
    for root in roots:
        if not root.exists():
            continue
        if root.is_dir() and root.name == "04-contracts":
            contract_roots.append(root)
        elif root.is_dir():
            contract_roots.extend(path for path in root.rglob("04-contracts") if path.is_dir())
    return sorted(set(contract_roots))


def iter_pack_dirs(roots: Iterable[Path]) -> list[Path]:
    packs: list[Path] = []
    for contract_root in iter_contract_roots(roots):
        for child in sorted(contract_root.iterdir()):
            if child.is_dir() and child.name != "resources" and not child.name.startswith("_"):
                packs.append(child)
    return packs


def first_text(paths: Iterable[Path]) -> str:
    chunks = []
    for path in paths:
        if path.is_file():
            text = read_text(path)
            if text:
                chunks.append(text)
    return "\n".join(chunks)


def count_open_gaps(pack_dir: Path) -> int:
    paths: list[Path] = []
    file_path = pack_dir / "open-gaps.md"
    if file_path.exists():
        paths.append(file_path)
    dir_path = pack_dir / "open-gaps"
    if dir_path.is_dir():
        paths.extend(sorted(dir_path.rglob("*.md")))
    count = 0
    for path in paths:
        text = read_text(path) or ""
        for line in text.splitlines():
            stripped = line.strip()
            if not stripped.startswith("- "):
                continue
            lower = stripped.casefold()
            if any(marker in lower for marker in ("resolved", "closed", "accepted non-blocking")):
                continue
            count += 1
    return count


def has_executable_checks(tests_dir: Path) -> bool:
    if not tests_dir.is_dir():
        return False
    for path in tests_dir.rglob("*"):
        if not path.is_file():
            continue
        if path.suffix in EXECUTABLE_SUFFIXES:
            return True
        text = read_text(path) or ""
        if re.search(r"\b(python3|pytest|vitest|pnpm|npm test|playwright|validate-[A-Za-z0-9_-]+\.py)\b", text):
            return True
    return False


def extract_codegen_targets_from_yaml(path: Path) -> tuple[list[str], list[str]]:
    text = read_text(path) or ""
    source_schemas: list[str] = []
    targets: list[str] = []
    section_stack: list[tuple[int, str]] = []
    source_sections = {"sourceSchemas", "sourceOpenApi", "sources", "inputs"}
    target_sections = {"targets", "files", "requestFiles", "responseFiles", "modules"}
    for raw_line in text.splitlines():
        if not raw_line.strip() or raw_line.lstrip().startswith("#"):
            continue
        indent = len(raw_line) - len(raw_line.lstrip(" "))
        stripped = raw_line.strip()
        key_match = re.match(r"^([A-Za-z0-9_-]+):\s*(.*)$", stripped)
        if key_match:
            key = key_match.group(1)
            while section_stack and section_stack[-1][0] >= indent:
                section_stack.pop()
            section_stack.append((indent, key))
            value = clean_scalar(key_match.group(2).strip())
            if value and key in {"dtoFile", "apiClientFile", "file", "path"}:
                targets.append(value)
            continue
        if not stripped.startswith("- "):
            continue
        value = clean_scalar(stripped[2:].strip())
        active_sections = {name for _, name in section_stack}
        if active_sections & source_sections:
            source_schemas.append(value)
        elif active_sections & target_sections:
            if value.endswith((".ts", ".tsx", ".java", ".json", ".yaml", ".yml")) or value.startswith(("frontend/", "backend/", "ApplicationShell/", "generated/")):
                targets.append(value)
    return source_schemas, targets


def normalize_target_path(value: str, codegen_dir: Path) -> Path | None:
    value = value.strip().rstrip(".,")
    if not value or value.startswith("http"):
        return None
    if value.startswith("ApplicationShell/"):
        return Path(value)
    if value.startswith(("frontend/", "backend/")):
        return Path("ApplicationShell") / value
    if value.startswith("generated/"):
        return Path("ApplicationShell/frontend/src") / value
    if value.startswith("../") or value.startswith("./"):
        return (codegen_dir / value).resolve()
    return None


def target_root(path: Path) -> Path:
    text = display_path(path)
    if text.startswith("ApplicationShell/frontend/"):
        return Path("ApplicationShell/frontend")
    if text.startswith("ApplicationShell/backend/"):
        return Path("ApplicationShell/backend")
    if text.startswith("ApplicationShell/codegen/"):
        return Path("ApplicationShell/codegen")
    parts = path.parts
    if len(parts) >= 2 and parts[0] == "ApplicationShell":
        return Path(parts[0]) / parts[1]
    return path.parent


def codegen_findings(pack_dir: Path) -> tuple[int, list[str]]:
    codegen_dir = pack_dir / "codegen"
    if not codegen_dir.is_dir():
        return 0, []
    targets: list[str] = []
    source_schemas: list[str] = []
    findings: list[str] = []
    for path in sorted(codegen_dir.rglob("*")):
        if not path.is_file():
            continue
        if path.suffix in {".yaml", ".yml"}:
            schemas, yaml_targets = extract_codegen_targets_from_yaml(path)
            source_schemas.extend(schemas)
            targets.extend(yaml_targets)
        elif path.name == "target-files.md" or path.suffix == ".md":
            text = read_text(path) or ""
            for match in BACKTICK_PATH_RE.finditer(text):
                value = match.group(1).strip()
                if value.startswith(("ApplicationShell/", "frontend/", "backend/", "generated/")) and "/04-contracts/" not in value:
                    targets.append(value)
            for match in PATH_TOKEN_RE.finditer(text):
                value = match.group("path").strip()
                if "/04-contracts/" not in value:
                    targets.append(value)
    for source in sorted(set(source_schemas)):
        source_path = (codegen_dir / source).resolve() if source.startswith(".") else codegen_dir / source
        if not source_path.exists():
            findings.append(f"{display_path(pack_dir)}: source schema target missing: {source}")
    normalized_targets: list[Path] = []
    for target in sorted(set(targets)):
        normalized = normalize_target_path(target, codegen_dir)
        if normalized is None:
            continue
        normalized_targets.append(normalized)
        if normalized.is_absolute():
            try:
                rel = normalized.relative_to(Path.cwd())
            except ValueError:
                findings.append(f"{display_path(pack_dir)}: target escapes vault: {target}")
                continue
            normalized = rel
        root = target_root(normalized)
        if not root.exists():
            findings.append(f"{display_path(pack_dir)}: target root missing: {target} -> {display_path(root)}")
        if display_path(normalized).startswith(display_path(pack_dir) + "/") and "/codegen/" not in display_path(normalized):
            findings.append(f"{display_path(pack_dir)}: target points back into contract pack: {target}")
    return len(set(display_path(path) for path in normalized_targets)), sorted(set(findings))


def contract_pack_reports(roots: Iterable[Path]) -> list[ContractPackReport]:
    reports: list[ContractPackReport] = []
    for pack_dir in iter_pack_dirs(roots):
        spec_meta: dict[str, Any] = {}
        spec_text = read_text(pack_dir / "spec.md") if (pack_dir / "spec.md").exists() else ""
        if spec_text:
            spec_meta, _ = parse_frontmatter(spec_text)
        requirements_text = read_text(pack_dir / "requirements.md") or ""
        tests_text = first_text((pack_dir / "tests").rglob("*")) if (pack_dir / "tests").is_dir() else ""
        open_gap_count = count_open_gaps(pack_dir)
        target_count, stale_findings = codegen_findings(pack_dir)
        reports.append(
            ContractPackReport(
                path=display_path(pack_dir),
                owner=str(spec_meta.get("owner") or "(missing)"),
                contract_kind=str(spec_meta.get("contractKind") or spec_meta.get("contractKinds") or "(missing)"),
                readiness=str(spec_meta.get("readiness") or "(missing)"),
                has_schemas=dir_has_files(pack_dir / "schemas"),
                has_examples=dir_has_files(pack_dir / "examples"),
                has_tests=dir_has_files(pack_dir / "tests"),
                has_requirements=file_has_content(pack_dir / "requirements.md"),
                has_req=bool(REQ_RE.search(requirements_text)),
                has_ac=bool(AC_RE.search(requirements_text)),
                has_test_ids=bool(TEST_RE.search(tests_text)),
                has_executable_checks=has_executable_checks(pack_dir / "tests"),
                has_open_gaps=open_gap_count > 0,
                open_gap_count=open_gap_count,
                has_codegen_targets=target_count > 0,
                codegen_target_count=target_count,
                stale_target_findings=stale_findings,
            )
        )
    return reports


def load_artifact_validator() -> Any | None:
    validator_path = Path(__file__).with_name("validate-contract-artifacts.py")
    if not validator_path.exists():
        return None
    spec = importlib.util.spec_from_file_location("validate_contract_artifacts", validator_path)
    if spec is None or spec.loader is None:
        return None
    module = importlib.util.module_from_spec(spec)
    sys.modules[spec.name] = module
    spec.loader.exec_module(module)
    return module


def collect_non_strict_artifact_findings(contract_roots: Iterable[Path]) -> tuple[list[str], list[str]]:
    module = load_artifact_validator()
    if module is None:
        return [], ["artifact validator could not be loaded"]
    packs = module.iter_pack_dirs(contract_roots)
    schemas_by_path, schemas_by_pack, errors = module.load_all_schemas(packs)
    non_strict: list[str] = []
    errors.extend(module.validate_schema_refs_and_keywords(schemas_by_pack, schemas_by_path))
    for pack_dir in packs:
        pack_errors, pack_non_strict = module.validate_pack(pack_dir, schemas_by_pack.get(pack_dir, []), schemas_by_path)
        errors.extend(pack_errors)
        non_strict.extend(pack_non_strict)
    return sorted(non_strict), sorted(errors)


def write_non_strict_report(path: Path, findings: list[str], strict_errors: list[str]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    lines = [
        "---",
        "id: readiness-non-strict-artifact-findings",
        "status: draft",
        "kind: verification",
        "owner: ApplicationShell",
        "implementationDeps:",
        "  - ApplicationShell/tools/readiness-report.py",
        "  - ApplicationShell/tools/validate-contract-artifacts.py",
        "testingDeps: []",
        "---",
        "",
        "# Readiness Non-Strict Artifact Findings",
        "",
        f"Generated: {datetime.now(timezone.utc).isoformat(timespec='seconds')}",
        "",
        "This file is generated by `python3 ApplicationShell/tools/readiness-report.py --write-non-strict-findings`.",
        "It records non-strict findings from `validate-contract-artifacts.py` for readiness triage.",
        "",
        f"Strict artifact errors: {len(strict_errors)}",
        f"Non-strict findings: {len(findings)}",
        "",
    ]
    if strict_errors:
        lines.extend(["## Strict artifact errors", ""])
        lines.extend(f"- {item}" for item in strict_errors)
        lines.append("")
    lines.extend(["## Non-strict findings", ""])
    if findings:
        lines.extend(f"- {item}" for item in findings)
    else:
        lines.append("- None")
    lines.append("")
    path.write_text("\n".join(lines), encoding="utf-8")


def counter_key(value: Any) -> str:
    if value is None or value == "":
        return "(missing)"
    if isinstance(value, list):
        return ",".join(str(item) for item in value) if value else "(empty)"
    return str(value)


def collect_zero_trust_packet_issues(packet_root: Path = Path("ApplicationShell/LeumitDB/implementation-packets"), phase: str = "preflight", strict_all: bool = False) -> list[dict[str, Any]]:
    script_path = Path(__file__).with_name("validate-zero-trust-packets.py")
    spec = importlib.util.spec_from_file_location("validate_zero_trust_packets", script_path)
    if spec is None or spec.loader is None:
        return [{"path": display_path(script_path), "code": "ZERO_TRUST_VALIDATOR_LOAD_FAILED", "severity": "critical", "evidence": "could not load validator module", "required_fix": "Repair validate-zero-trust-packets.py importability."}]
    module = importlib.util.module_from_spec(spec)
    sys.modules[spec.name] = module
    spec.loader.exec_module(module)
    issues = module.collect_issues(packet_root, phase, strict_all)
    return [asdict(issue) for issue in issues]


def build_report(root: Path, contract_roots: Iterable[Path], implementation_root: Path = DEFAULT_IMPLEMENTATION_ROOT) -> dict[str, Any]:
    notes = iter_markdown_notes(root)
    counts = {
        "owner": Counter(counter_key(note.metadata.get("owner")) for note in notes),
        "kind": Counter(counter_key(note.metadata.get("kind")) for note in notes),
        "status": Counter(counter_key(note.metadata.get("status")) for note in notes),
        "readiness": Counter(counter_key(note.metadata.get("readiness")) for note in notes),
    }
    empty_deps, broken_deps, free_text_testing, missing_metadata, broken_wikilinks, graph_edges = dependency_report(notes, root)
    packs = contract_pack_reports(contract_roots)
    non_strict, strict_artifact_errors = collect_non_strict_artifact_findings(contract_roots)
    return {
        "root": display_path(root),
        "note_count": len(notes),
        "counts": {key: dict(value) for key, value in counts.items()},
        "missing_metadata": missing_metadata,
        "empty_deps_by_kind": empty_deps,
        "broken_dependency_paths": [asdict(issue) for issue in broken_deps],
        "free_text_testing_deps": [asdict(issue) for issue in free_text_testing],
        "broken_wikilinks": broken_wikilinks,
        "contract_packs": [asdict(report) for report in packs],
        "contract_pack_summary": summarize_packs(packs),
        "execution_packets": packet_metrics(root),
        "packet_002_drift_issues": packet_002_drift_issues(root),
        "cold_exec_draft_issues": cold_exec_draft_issues(root),
        "non_strict_artifact_findings": non_strict,
        "strict_artifact_errors": strict_artifact_errors,
        "implementation_root": display_path(implementation_root),
        "product_readiness_issues": collect_product_readiness_issues(implementation_root),
        "zero_trust_packet_issues": collect_zero_trust_packet_issues(),
        "zero_trust_packet_issues_strict_all": collect_zero_trust_packet_issues(strict_all=True),
        "dependency_edges": [{"from": src, "to": dst, "kind": kind} for src, dst, kind in graph_edges],
    }


def summarize_packs(packs: list[ContractPackReport]) -> dict[str, int]:
    return {
        "total": len(packs),
        "with_schemas_examples_tests": sum(1 for p in packs if p.has_schemas and p.has_examples and p.has_tests),
        "with_requirements_ac_test": sum(1 for p in packs if p.has_req and p.has_ac and p.has_test_ids),
        "with_executable_checks": sum(1 for p in packs if p.has_executable_checks),
        "with_open_gaps": sum(1 for p in packs if p.has_open_gaps),
        "open_gap_items": sum(p.open_gap_count for p in packs),
        "with_codegen_targets": sum(1 for p in packs if p.has_codegen_targets),
        "stale_codegen_findings": sum(len(p.stale_target_findings) for p in packs),
    }


def print_counter(title: str, counter: dict[str, int]) -> None:
    print(f"\n## {title}")
    for key, value in sorted(counter.items(), key=lambda item: (-item[1], item[0])):
        print(f"- {key}: {value}")


def print_limited(title: str, items: list[Any], formatter, limit: int) -> None:
    print(f"\n## {title}: {len(items)}")
    for item in items[:limit]:
        print(formatter(item))
    if len(items) > limit:
        print(f"- ... {len(items) - limit} more")


def render_text(report: dict[str, Any], limit: int) -> None:
    print("# ApplicationShell Readiness Report")
    print(f"Root: {report['root']}")
    print(f"Notes scanned: {report['note_count']}")
    summary = report["contract_pack_summary"]
    print(
        "Contract packs: "
        f"{summary['total']} total; "
        f"{summary['with_schemas_examples_tests']} with schemas/examples/tests; "
        f"{summary['with_requirements_ac_test']} with REQ/AC/TEST; "
        f"{summary['with_executable_checks']} with executable checks; "
        f"{summary['with_open_gaps']} with open gaps ({summary['open_gap_items']} item(s)); "
        f"{summary['with_codegen_targets']} with codegen targets; "
        f"{summary['stale_codegen_findings']} stale target finding(s)."
    )
    print(f"Non-strict artifact findings: {len(report['non_strict_artifact_findings'])}")
    print(f"Strict artifact errors: {len(report['strict_artifact_errors'])}")
    print(f"Packet 002 drift issues: {len(report['packet_002_drift_issues'])}")
    print(f"Cold-exec draft artifacts: {len(report['cold_exec_draft_issues'])}")
    print(f"Product readiness issues: {len(report['product_readiness_issues'])} at {report['implementation_root']}")
    print(f"Zero-trust packet issues: {len(report['zero_trust_packet_issues'])} active; {len(report['zero_trust_packet_issues_strict_all'])} strict-all.")
    packets = report["execution_packets"]
    readme_counts = packets["readme_counts"]
    metadata_counts = packets["metadata_counts"]
    print(
        "Execution packets from README: "
        f"{packets['readme_total']} total; "
        f"{readme_counts.get('planned', 0)} planned; "
        f"{readme_counts.get('ready', 0)} ready; "
        f"{readme_counts.get('implemented', 0)} implemented; "
        f"{readme_counts.get('verified', 0)} verified"
        + (f"; {readme_counts.get('other', 0)} other" if readme_counts.get("other") else "")
        + "."
    )
    print(
        "Execution packets from metadata: "
        f"{packets['metadata_total']} total; "
        f"{metadata_counts.get('planned', 0)} planned; "
        f"{metadata_counts.get('ready', 0)} ready; "
        f"{metadata_counts.get('implemented', 0)} implemented; "
        f"{metadata_counts.get('verified', 0)} verified"
        + (f"; {metadata_counts.get('other', 0)} other" if metadata_counts.get("other") else "")
        + "."
    )
    print(f"Execution packet readiness issues: {len(packets['readiness_issues'])}")
    for issue in packets["readiness_issues"][:limit]:
        print(f"- {issue}")
    if len(packets["readiness_issues"]) > limit:
        print(f"- ... {len(packets['readiness_issues']) - limit} more")

    for key in ("owner", "kind", "status", "readiness"):
        print_counter(f"Counts by {key}", report["counts"][key])

    print("\n## Empty dependency arrays by kind")
    for dep_key, values in report["empty_deps_by_kind"].items():
        print(f"### {dep_key}")
        for kind, count in sorted(values.items(), key=lambda item: (-item[1], item[0])):
            print(f"- {kind}: {count}")

    print_limited(
        "Missing required metadata",
        report["missing_metadata"],
        lambda item: f"- {item['path']}: {item['missing']}",
        limit,
    )
    print_limited(
        "Broken dependency paths",
        report["broken_dependency_paths"],
        lambda item: f"- {item['path']} {item['key']}: {item['value']} ({item['issue']})",
        limit,
    )
    print_limited(
        "Free-text testingDeps",
        report["free_text_testing_deps"],
        lambda item: f"- {item['path']}: {item['value']}",
        limit,
    )
    print_limited(
        "Broken wikilinks",
        report["broken_wikilinks"],
        lambda item: f"- {item['path']}: [[{item['wikilink']}]]",
        limit,
    )

    stale = [finding for pack in report["contract_packs"] for finding in pack["stale_target_findings"]]
    open_gap_packs = [pack for pack in report["contract_packs"] if pack["has_open_gaps"]]
    no_exec = [pack for pack in report["contract_packs"] if not pack["has_executable_checks"]]
    print_limited(
        "Contract packs with open gaps",
        open_gap_packs,
        lambda item: f"- {item['path']}: {item['open_gap_count']} open item(s)",
        limit,
    )
    print_limited(
        "Contract packs without executable checks",
        no_exec,
        lambda item: f"- {item['path']}",
        limit,
    )
    print_limited("Stale codegen target findings", stale, lambda item: f"- {item}", limit)
    print_limited("Packet 002 drift issues", report["packet_002_drift_issues"], lambda item: f"- {item}", limit)
    print_limited("Cold-exec draft artifacts", report["cold_exec_draft_issues"], lambda item: f"- {item}", limit)
    print_limited(
        "Product readiness issues",
        report["product_readiness_issues"],
        lambda item: f"- [{item['severity']}] {item['code']} at {item['path']}: {item['evidence']} | fix: {item['required_fix']}",
        limit,
    )
    print_limited(
        "Zero-trust packet issues",
        report["zero_trust_packet_issues"],
        lambda item: f"- [{item['severity']}] {item['code']} at {item['path']}: {item['evidence']} | fix: {item['required_fix']}",
        limit,
    )
    print_limited(
        "Non-strict artifact findings",
        report["non_strict_artifact_findings"],
        lambda item: f"- {item}",
        limit,
    )


def safe_node_id(path: str) -> str:
    return "N" + re.sub(r"[^A-Za-z0-9_]", "_", path)


def render_mermaid(report: dict[str, Any], limit: int) -> None:
    print("flowchart TD")
    edges = report["dependency_edges"][:limit]
    labels: dict[str, str] = {}
    for edge in edges:
        labels[edge["from"]] = edge["from"]
        labels[edge["to"]] = edge["to"]
    for path, label in sorted(labels.items()):
        print(f"  {safe_node_id(path)}[\"{label}\"]")
    for edge in edges:
        print(f"  {safe_node_id(edge['from'])} -- {edge['kind']} --> {safe_node_id(edge['to'])}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Report ApplicationShell readiness metadata and contract-pack status.")
    parser.add_argument("--root", default=display_path(DEFAULT_ROOT), help="ApplicationShell root to scan")
    parser.add_argument("--contract-root", action="append", default=[], help="Contract root to scan; repeatable")
    parser.add_argument("--format", choices=("text", "json", "mermaid"), default="text", help="Output format")
    parser.add_argument("--implementation-root", default=display_path(DEFAULT_IMPLEMENTATION_ROOT), help="LeumitDB implementation root for product-readiness checks")
    parser.add_argument("--limit", type=int, default=25, help="Maximum items per text section or Mermaid edges")
    parser.add_argument(
        "--write-non-strict-findings",
        action="store_true",
        help=f"Write {display_path(NON_STRICT_REPORT_PATH)} after collecting artifact findings",
    )
    parser.add_argument(
        "--strict-packets",
        action="store_true",
        help="Exit non-zero when a ready packet has unresolved readiness issues",
    )
    parser.add_argument(
        "--strict-packet-002-drift",
        action="store_true",
        help="Exit non-zero when packet 002 has known packet/spec drift blockers",
    )
    parser.add_argument(
        "--strict-cold-exec-drafts",
        action="store_true",
        help="Exit non-zero when narrow cold-exec artifacts still have status: draft",
    )
    parser.add_argument(
        "--strict-product-readiness",
        action="store_true",
        help="Exit non-zero when the implementation repo fails product-readiness checks",
    )
    parser.add_argument(
        "--strict-zero-trust",
        action="store_true",
        help="Exit non-zero when active zero-trust/recovery packets fail packet discipline checks",
    )
    parser.add_argument(
        "--strict-zero-trust-all",
        action="store_true",
        help="Exit non-zero when any historical implementation packet fails zero-trust packet discipline checks",
    )
    args = parser.parse_args()

    root = Path(args.root)
    contract_roots = [Path(value) for value in args.contract_root] if args.contract_root else DEFAULT_CONTRACT_ROOTS
    report = build_report(root, contract_roots, Path(args.implementation_root))

    if args.write_non_strict_findings:
        write_non_strict_report(
            NON_STRICT_REPORT_PATH,
            report["non_strict_artifact_findings"],
            report["strict_artifact_errors"],
        )

    if args.format == "json":
        print(json.dumps(report, indent=2, sort_keys=True))
    elif args.format == "mermaid":
        render_mermaid(report, args.limit)
    else:
        render_text(report, args.limit)
        if args.write_non_strict_findings:
            print(f"\nWrote non-strict findings: {display_path(NON_STRICT_REPORT_PATH)}")
    if args.strict_packets and report["execution_packets"]["readiness_issues"]:
        return 1
    if args.strict_packet_002_drift and report["packet_002_drift_issues"]:
        return 1
    if args.strict_cold_exec_drafts and report["cold_exec_draft_issues"]:
        return 1
    if args.strict_product_readiness and report["product_readiness_issues"]:
        return 1
    if args.strict_zero_trust and report["zero_trust_packet_issues"]:
        return 1
    if args.strict_zero_trust_all and report["zero_trust_packet_issues_strict_all"]:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
