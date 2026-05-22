#!/usr/bin/env python3
from __future__ import annotations
from pathlib import Path
import re
import sys
ROOT = Path(__file__).resolve().parents[1]
LINK_RE = re.compile(r'\[\[([^\]|]+)(?:\|[^\]]+)?\]\]')
failures=[]
for path in ROOT.rglob('*.md'):
    rel = path.relative_to(ROOT)
    if '_archive' in rel.parts:
        continue
    text = path.read_text(encoding='utf-8', errors='ignore')
    if 'sourceMaterial:' not in text:
        continue
    # only scan sourceMaterial block roughly until next non-list after field
    for match in LINK_RE.finditer(text):
        target = match.group(1)
        if not target.startswith('_archive/verbatim-reconciliation-source/'):
            continue
        candidates=[ROOT/target, ROOT/(target + '.md')]
        if not any(c.exists() for c in candidates):
            failures.append(f'{rel}: sourceMaterial link does not resolve: [[{target}]]')
if failures:
    print('Source material link validation failed:')
    for f in failures:
        print('- '+f)
    sys.exit(1)
print('PASS: sourceMaterial links resolve')
