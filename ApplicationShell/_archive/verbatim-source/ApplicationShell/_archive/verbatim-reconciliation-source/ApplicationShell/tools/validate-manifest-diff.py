#!/usr/bin/env python3
"""Compare an implementation packet required file manifest against an implementation git diff."""
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
from dataclasses import asdict, dataclass
from pathlib import Path

REQUIRED_SECTION = "Required file manifest"
LEUMITDB_PREFIX_DEFAULT = "/Users/anahum/git/leumitdb/"
FRONTMATTER_RE = re.compile(r"^---\n(.*?)\n---\n", re.DOTALL)


@dataclass(frozen=True)
class ManifestEntry:
    manifest_id: str
    path: str
    rel_path: str
    action: str
    reason: str


@dataclass(frozen=True)
class Issue:
    code: str
    severity: str
    evidence: str
    required_fix: str


def section_text(text: str, section: str) -> str:
    pattern = re.compile(rf"^##\s+{re.escape(section)}\s*$", re.MULTILINE)
    match = pattern.search(text)
    if not match:
        return ""
    next_match = re.search(r"^##\s+.+?$", text[match.end():], re.MULTILINE)
    end = match.end() + next_match.start() if next_match else len(text)
    return text[match.end():end]


def markdown_table_rows(section: str) -> list[list[str]]:
    rows: list[list[str]] = []
    for line in section.splitlines():
        stripped = line.strip()
        if not stripped.startswith("|") or not stripped.endswith("|"):
            continue
        cells = [cell.strip() for cell in stripped.strip("|").split("|")]
        if not cells or all(set(cell) <= {"-", ":", " "} for cell in cells):
            continue
        rows.append(cells)
    if rows and any(cell.lower() in {"id", "absolute path", "path", "action"} for cell in rows[0]):
        rows = rows[1:]
    return rows


def clean_cell(value: str) -> str:
    return value.strip().strip("`").strip()


def parse_manifest(packet_path: Path, implementation_root: Path) -> list[ManifestEntry]:
    text = packet_path.read_text(encoding="utf-8")
    section = section_text(text, REQUIRED_SECTION)
    entries: list[ManifestEntry] = []
    prefix = implementation_root.resolve().as_posix().rstrip("/") + "/"
    for row in markdown_table_rows(section):
        if len(row) < 4:
            continue
        manifest_id = clean_cell(row[0])
        path_cell = next((clean_cell(cell) for cell in row if clean_cell(cell).startswith(prefix)), "")
        if not path_cell:
            continue
        rel_path = path_cell[len(prefix):]
        action = clean_cell(row[2]).lower() if len(row) > 2 else ""
        reason = clean_cell(row[4]) if len(row) > 4 else ""
        entries.append(ManifestEntry(manifest_id=manifest_id, path=path_cell, rel_path=rel_path, action=action, reason=reason))
    return entries


def run_git(implementation_root: Path, args: list[str]) -> list[str]:
    result = subprocess.run(["git", "-C", implementation_root.as_posix(), *args], check=False, text=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE)
    if result.returncode != 0:
        raise RuntimeError(result.stderr.strip() or result.stdout.strip() or f"git {' '.join(args)} failed")
    return [line.strip() for line in result.stdout.splitlines() if line.strip()]


def diff_paths(implementation_root: Path, base: str | None, head: str | None, include_working_tree: bool) -> set[str]:
    paths: set[str] = set()
    if base:
        range_arg = f"{base}..{head or 'HEAD'}"
        paths.update(run_git(implementation_root, ["diff", "--name-only", range_arg]))
    if include_working_tree or not base:
        for line in run_git(implementation_root, ["status", "--porcelain"]):
            # porcelain v1: XY PATH or XY OLD -> NEW
            path = line[3:]
            if " -> " in path:
                path = path.split(" -> ", 1)[1]
            paths.add(path)
    return paths


def collect_issues(entries: list[ManifestEntry], changed: set[str], implementation_root: Path, require_all_manifest_touched: bool) -> list[Issue]:
    issues: list[Issue] = []
    manifest_paths = {entry.rel_path for entry in entries}
    for path in sorted(changed - manifest_paths):
        issues.append(Issue("DIFF_OUTSIDE_MANIFEST", "critical", f"changed file not listed in packet manifest: {path}", "Add a pre-approved manifest amendment before accepting this diff, or revert the out-of-scope change."))
    if require_all_manifest_touched:
        optional_actions = {"verify-only"}
        for entry in entries:
            if entry.action in optional_actions:
                continue
            if entry.rel_path not in changed:
                issues.append(Issue("MANIFEST_FILE_NOT_TOUCHED", "warning", f"manifest file not changed in diff: {entry.rel_path} ({entry.manifest_id})", "Confirm this was intentionally verified unchanged and record evidence in code-review.md."))
    for entry in entries:
        path = implementation_root / entry.rel_path
        exists = path.exists()
        if entry.action == "create" and exists and entry.rel_path not in changed:
            issues.append(Issue("CREATE_ENTRY_ALREADY_EXISTS_WITHOUT_DIFF", "warning", f"manifest create target already exists and is not changed: {entry.rel_path}", "Record whether the file was created by an earlier dependent packet or amend the action to modify/verify-only."))
        if entry.action == "delete" and exists and entry.rel_path in changed:
            # It may be modified before delete; keep as warning unless absent from diff status cannot prove deletion.
            issues.append(Issue("DELETE_ENTRY_STILL_EXISTS", "warning", f"manifest delete target still exists: {entry.rel_path}", "Delete the file or amend the action before accepting the packet."))
    return issues


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate a packet required file manifest against a LeumitDB git diff.")
    parser.add_argument("--packet", required=True, help="Path to packet.md")
    parser.add_argument("--implementation-root", default=LEUMITDB_PREFIX_DEFAULT.rstrip("/"))
    parser.add_argument("--base", help="Base commit/ref for git diff --name-only base..head")
    parser.add_argument("--head", help="Head commit/ref; defaults to HEAD when --base is provided")
    parser.add_argument("--include-working-tree", action="store_true", help="Also include uncommitted git status paths")
    parser.add_argument("--require-all-manifest-touched", action="store_true")
    parser.add_argument("--format", choices=("text", "json"), default="text")
    args = parser.parse_args()

    implementation_root = Path(args.implementation_root)
    packet_path = Path(args.packet)
    entries = parse_manifest(packet_path, implementation_root)
    changed = diff_paths(implementation_root, args.base, args.head, args.include_working_tree)
    issues = collect_issues(entries, changed, implementation_root, args.require_all_manifest_touched)

    payload = {
        "packet": packet_path.as_posix(),
        "implementation_root": implementation_root.as_posix(),
        "manifest_entries": [asdict(entry) for entry in entries],
        "changed_paths": sorted(changed),
        "issues": [asdict(issue) for issue in issues],
    }
    if args.format == "json":
        print(json.dumps(payload, indent=2, sort_keys=True))
    else:
        print(f"Manifest entries: {len(entries)}")
        print(f"Changed paths: {len(changed)}")
        print(f"Manifest diff issues: {len(issues)}")
        for issue in issues:
            print(f"- [{issue.severity}] {issue.code}: {issue.evidence}")
            print(f"  fix: {issue.required_fix}")
    return 1 if any(issue.severity == "critical" for issue in issues) else 0


if __name__ == "__main__":
    sys.exit(main())
