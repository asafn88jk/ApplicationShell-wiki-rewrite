#!/usr/bin/env python3
from __future__ import annotations
from pathlib import Path
import sys
ROOT = Path(__file__).resolve().parents[1]
required_reports = [
    'reports/semantic-reconciliation-report.md',
    'reports/source-material-map.md',
    'reports/recovered-content-used.md',
    'reports/recovered-content-not-used.md',
    'reports/unresolved-semantic-conflicts.md',
    'reports/stale-implementation-paths.md',
    'reports/ui-intent-recovery.md',
    'reports/boundary-invariant-recovery.md',
    'reports/command-api-recovery.md',
]
missing=[p for p in required_reports if not (ROOT/p).exists()]
if missing:
    print('Reconciliation report validation failed; missing reports:')
    for p in missing:
        print('- '+p)
    sys.exit(1)
if not (ROOT/'_archive'/'verbatim-reconciliation-source').is_dir():
    print('Missing _archive/verbatim-reconciliation-source')
    sys.exit(1)
print('PASS: reconciliation reports and verbatim source archive are present')
