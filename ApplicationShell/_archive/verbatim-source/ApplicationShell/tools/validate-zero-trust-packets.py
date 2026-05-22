#!/usr/bin/env python3
"""Validate zero-trust implementation packet structure.

This validator intentionally separates preflight from verified-state checks.
Preflight answers: "is this packet sufficiently explicit before coding starts?"
Verified answers: "does the packet have completed review/verification evidence?"
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import asdict, dataclass
from pathlib import Path

DEFAULT_PACKET_ROOT = Path("ApplicationShell/LeumitDB/implementation-packets")
LEUMITDB_PREFIX = "/Users/anahum/git/leumitdb/"
REQUIRED_PACKET_FILES = ("packet.md", "verification.md", "handoff.md", "progress.md", "telemetry.md", "code-review.md", "manifest.lock")
REQUIRED_PACKET_SECTIONS = (
    "Purpose",
    "Non-goals",
    "Preset acceptance criteria",
    "Required file manifest",
    "Dependency order",
    "Dependency impact matrix",
    "Concrete UI specification",
    "State management and API contracts",
    "Technical background and offline examples",
    "Code review gate",
    "Required verification commands",
    "Acceptance criteria",
    "Required execution logging",
)
REQUIRED_CODE_REVIEW_SECTIONS = (
    "Review status",
    "Pre-set review scope",
    "Manifest conformance review",
    "Acceptance criteria review",
    "Security and product completeness review",
    "Verification evidence review",
    "Incident and rewrite telemetry review",
    "Final reviewer decision",
)
ALLOWED_ACTIONS = {"create", "modify", "delete", "verify-only"}
AMBIGUOUS_TERMS = ("modify/create", "create/modify", "TBD", "TODO", "later", "as needed", "etc.", "...")
FRONTMATTER_RE = re.compile(r"^---\n(.*?)\n---\n", re.DOTALL)
HEADING_RE = re.compile(r"^##\s+(.+?)\s*$", re.MULTILINE)
AC_RE = re.compile(r"^- \[ \] (AC-[A-Za-z0-9_.-]+)\b", re.MULTILINE)
MANIFEST_ID_RE = re.compile(r"\b(FM-[A-Za-z0-9_.-]+)\b")


@dataclass(frozen=True)
class Issue:
    path: str
    code: str
    severity: str
    evidence: str
    required_fix: str


def read_text(path: Path) -> str:
    return path.read_text(encoding="utf-8")


def parse_frontmatter(text: str) -> dict[str, str]:
    match = FRONTMATTER_RE.match(text)
    if not match:
        return {}
    data: dict[str, str] = {}
    for raw in match.group(1).splitlines():
        if not raw.strip() or raw.lstrip().startswith("#") or raw.startswith((" ", "\t", "- ")):
            continue
        if ":" not in raw:
            continue
        key, value = raw.split(":", 1)
        data[key.strip()] = value.strip().strip("'\"")
    return data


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
    if rows and any(cell.lower() in {"id", "file", "absolute path", "action"} for cell in rows[0]):
        rows = rows[1:]
    return rows


def is_active_packet(path: Path, text: str, frontmatter: dict[str, str]) -> bool:
    if "templates" in path.parts:
        return False
    if path.name != "packet.md":
        return False
    if frontmatter.get("zeroTrust") == "enforced":
        return True
    # The recovery wave is the active execution set created after the failure.
    return "wave-04-product-recovery" in path.parts


def collect_packet_issues(packet_path: Path, phase: str) -> list[Issue]:
    issues: list[Issue] = []
    text = read_text(packet_path)
    frontmatter = parse_frontmatter(text)
    rel = packet_path.as_posix()
    packet_dir = packet_path.parent

    if frontmatter.get("zeroTrust") != "enforced":
        issues.append(Issue(rel, "ZERO_TRUST_FRONTMATTER_MISSING", "critical", "frontmatter does not contain zeroTrust: enforced", "Add zeroTrust: enforced before treating the packet as executable."))

    for filename in REQUIRED_PACKET_FILES:
        required = packet_dir / filename
        if not required.exists():
            issues.append(Issue(rel, "REQUIRED_PACKET_FILE_MISSING", "critical", f"missing {filename}", f"Create {required.as_posix()} with the zero-trust required sections."))

    headings = {heading.strip() for heading in HEADING_RE.findall(text)}
    for section in REQUIRED_PACKET_SECTIONS:
        if section not in headings:
            issues.append(Issue(rel, "REQUIRED_PACKET_SECTION_MISSING", "critical", f"missing ## {section}", f"Add a concrete ## {section} section."))

    ac_ids = AC_RE.findall(section_text(text, "Preset acceptance criteria"))
    if not ac_ids:
        issues.append(Issue(rel, "PRESET_AC_MISSING", "critical", "no AC-* checkbox items under Preset acceptance criteria", "Define pre-set AC-* checkboxes before implementation starts."))

    manifest_section = section_text(text, "Required file manifest")
    manifest_rows = markdown_table_rows(manifest_section)
    manifest_ids: list[str] = []
    if not manifest_rows:
        issues.append(Issue(rel, "FILE_MANIFEST_TABLE_MISSING", "critical", "no markdown table rows under Required file manifest", "Add a row per exact file with ID, absolute path, action, owner, coupled files/tests, verification, and review requirement."))
    for row_index, row in enumerate(manifest_rows, start=1):
        joined = " | ".join(row)
        for term in AMBIGUOUS_TERMS:
            if term.lower() in joined.lower():
                issues.append(Issue(rel, "FILE_MANIFEST_AMBIGUOUS", "critical", f"row {row_index} contains ambiguous term {term!r}: {joined}", "Replace ambiguous wording with exact action/path/owner/review facts."))
        if not row:
            continue
        manifest_id = row[0].strip("` ")
        if not MANIFEST_ID_RE.fullmatch(manifest_id):
            issues.append(Issue(rel, "FILE_MANIFEST_ID_INVALID", "critical", f"row {row_index} first cell is {row[0]!r}", "Use stable FM-* IDs for each manifest row."))
        else:
            manifest_ids.append(manifest_id)
        path_cell = next((cell.strip("` ") for cell in row if cell.strip("` ").startswith("/Users/anahum/git/leumitdb/")), "")
        if not path_cell:
            issues.append(Issue(rel, "FILE_MANIFEST_PATH_NOT_ABSOLUTE_IMPL", "critical", f"row {row_index} has no /Users/anahum/git/leumitdb/... file path: {joined}", "Use exact implementation-repo absolute file paths in every manifest row."))
        if any(token in path_cell for token in ("*", "...")):
            issues.append(Issue(rel, "FILE_MANIFEST_PATH_GLOB", "critical", f"row {row_index} path contains wildcard/ellipsis: {path_cell}", "Replace globs with one row per file."))
        if len(row) >= 3:
            action = row[2].strip("` ").lower()
            if action not in ALLOWED_ACTIONS:
                issues.append(Issue(rel, "FILE_MANIFEST_ACTION_INVALID", "critical", f"row {row_index} action is {row[2]!r}", f"Use one of {sorted(ALLOWED_ACTIONS)}."))
        else:
            issues.append(Issue(rel, "FILE_MANIFEST_ROW_TOO_SHORT", "critical", f"row {row_index} has {len(row)} cells", "Use the full required manifest table shape."))

    review_path = packet_dir / "code-review.md"
    if review_path.exists():
        review_text = read_text(review_path)
        review_headings = {heading.strip() for heading in HEADING_RE.findall(review_text)}
        for section in REQUIRED_CODE_REVIEW_SECTIONS:
            if section not in review_headings:
                issues.append(Issue(review_path.as_posix(), "REVIEW_SECTION_MISSING", "critical", f"missing ## {section}", f"Add ## {section} to the persisted code review report."))
        for ac_id in ac_ids:
            if ac_id not in review_text:
                issues.append(Issue(review_path.as_posix(), "REVIEW_AC_TRACE_MISSING", "critical", f"{ac_id} absent from code-review.md", "Map every pre-set AC to explicit review evidence."))
        for manifest_id in manifest_ids:
            if manifest_id not in review_text:
                issues.append(Issue(review_path.as_posix(), "REVIEW_MANIFEST_TRACE_MISSING", "critical", f"{manifest_id} absent from code-review.md", "Map every manifest row to explicit review evidence."))
        if phase == "verified":
            if re.search(r"Review status\s*\n\s*-\s*Status:\s*pending", review_text, re.IGNORECASE):
                issues.append(Issue(review_path.as_posix(), "REVIEW_STILL_PENDING", "critical", "code review status is pending", "Complete review and set status to passed or rejected with evidence."))
            if "- [ ]" in review_text:
                issues.append(Issue(review_path.as_posix(), "REVIEW_HAS_UNCHECKED_ITEMS", "critical", "unchecked review boxes remain", "Resolve or explicitly reject unchecked review items before verified state."))

    if phase == "verified":
        if "- [ ]" in section_text(text, "Acceptance criteria") or "- [ ]" in section_text(text, "Preset acceptance criteria"):
            issues.append(Issue(rel, "PACKET_AC_UNCHECKED_IN_VERIFIED_PHASE", "critical", "unchecked acceptance criteria remain", "Verified packets must have all acceptance criteria checked with evidence in verification.md and code-review.md."))

    return issues


def collect_issues(root: Path, phase: str, strict_all: bool) -> list[Issue]:
    issues: list[Issue] = []
    for packet_path in sorted(root.rglob("packet.md")):
        text = read_text(packet_path)
        frontmatter = parse_frontmatter(text)
        if strict_all:
            if "templates" in packet_path.parts:
                continue
            if packet_path.name != "packet.md":
                continue
            if frontmatter.get("kind") == "implementation-packet-template":
                continue
            if frontmatter.get("packetState") == "quarantined-historical" or frontmatter.get("readiness") == "quarantined-historical":
                continue
        elif not is_active_packet(packet_path, text, frontmatter):
            continue
        issues.extend(collect_packet_issues(packet_path, phase))
    return issues


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate zero-trust implementation packet requirements.")
    parser.add_argument("--packet-root", default=str(DEFAULT_PACKET_ROOT))
    parser.add_argument("--phase", choices=("preflight", "verified"), default="preflight")
    parser.add_argument("--strict-all", action="store_true", help="Validate every implementation packet, including historical packets.")
    parser.add_argument("--format", choices=("text", "json"), default="text")
    args = parser.parse_args()

    issues = collect_issues(Path(args.packet_root), args.phase, args.strict_all)
    if args.format == "json":
        print(json.dumps({"packet_root": args.packet_root, "phase": args.phase, "strict_all": args.strict_all, "issues": [asdict(issue) for issue in issues]}, indent=2, sort_keys=True))
    else:
        scope = "all packets" if args.strict_all else "active zero-trust/recovery packets"
        print(f"Zero-trust packet issues ({scope}, phase={args.phase}): {len(issues)}")
        for issue in issues:
            print(f"- [{issue.severity}] {issue.code} at {issue.path}: {issue.evidence}")
            print(f"  fix: {issue.required_fix}")
    return 1 if issues else 0


if __name__ == "__main__":
    sys.exit(main())
