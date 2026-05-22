# JETv3 IBM i / JT400 Research Pack

Purpose: turn the IBM i workbench from a generic metadata browser into a professional native-file workbench.

## Directory map

| Directory | Use |
|---|---|
| `01_condensed_reference` | Curated IBM i/JTOpen notes for implementers |
| `02_terminology` | UI/backend vocabulary replacements and domain dictionary |
| `03_jt400_examples` | Java examples for JTOpen/JT400 connection, metadata, record-level access, bidi text |
| `04_qsys2_sql` | SQL recipes for QSYS2 catalog extraction |
| `05_hebrew_ccsid_bidi` | CCSID 424/62211/65535 and RTL/bidi handling guidance |
| `06_record_file_internals` | Native PF/LF/member/record-format internals |
| `07_backend_implementation_plans` | Imperative backend repair plans for Codex agents |
| `08_frontend_implementation_plans` | Imperative frontend/UI repair plans |
| `09_agent_execution_plans` | Branch/lane orchestration plan and proofs |
| `10_test_fixtures` | Test fixture specs and expected outcomes |
| `11_source_map` | Source URLs and research trace |

## Core thesis

Use JTOpen/JT400 for host-server communication and native operations; use JDBC + QSYS2 for high-signal metadata; build a first-class CCSID/bidi conversion layer; expose IBM i-native terminology throughout the UI.
