#!/usr/bin/env python3
from __future__ import annotations
from pathlib import Path
import re
import sys
ROOT = Path(__file__).resolve().parents[1]
PATTERN = re.compile(r'ApplicationShell/(?:backend|frontend|codegen)(?:/|\b)|ApplicationShell/tools/codegen(?:/|\b)|pnpm --dir ApplicationShell/frontend|mvn -f ApplicationShell/backend')
ALLOW = ['removed','deleted','stale','historical','must not','not current','not executable','old implementation','source material','verbatim','archive']
failures=[]
for path in ROOT.rglob('*.md'):
    rel = path.relative_to(ROOT)
    if '_archive' in rel.parts or 'reports' in rel.parts:
        continue
    for lineno,line in enumerate(path.read_text(encoding='utf-8', errors='ignore').splitlines(),1):
        if PATTERN.search(line) and not any(word in line.lower() for word in ALLOW):
            failures.append(f'{rel}:{lineno}: {line.strip()}')
if failures:
    print('Stale implementation proof validation failed:')
    for f in failures:
        print('- '+f)
    sys.exit(1)
print('PASS: no active stale ApplicationShell implementation proof references')
