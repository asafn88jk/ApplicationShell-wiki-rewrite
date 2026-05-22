# LeumitDB SemanticShell OperationDialog Repair Plan

Date: 2026-05-21
Status: implemented in this slice

## Problem

The previous connection modal satisfied the visible selector/output behavior but was incorrectly implemented as LeumitDB product-local UI in `app/leumitWorkbenchModel.tsx` with product-local CSS. That violated the specs requiring blocking progress to render through SemanticShell `OverlayHost` / `OperationDialog` infrastructure and requiring LeumitDB to act as a client/contributor.

## Scope checklist

- [x] Re-check specs requiring `OverlayHost` / `OperationDialog` for blocking Test/Connect operations.
- [x] Add reusable SemanticShell operation dialog component under `frontend/src/shell/components`.
- [x] Add approved shadcn/Radix-backed UI dialog primitive under `frontend/src/ui` instead of importing raw external primitives in shell/product code.
- [x] Bind dialog styling to shell theme variables and density/focus conventions.
- [x] Provide dialog role, `aria-modal`, labelled title, Escape close, focus entry/return, and basic Tab containment.
- [x] Keep LeumitDB-specific IBM i/JT400 details in a product-side mapper, not in shell infrastructure.
- [x] Remove product-local `ConnectionOperationDialog` implementation and `connectionOperationDialog__*` styles.
- [x] Preserve required selector `data-testid="dialog.ibmi.connect.progress"` as product-provided operation metadata.
- [x] Preserve JT400 output, effective JDBC properties, diagnostics target, phase list, and redaction display.
- [x] Add regression tests proving the reusable SemanticShell `OperationDialog` renders operation output.
- [x] Add architecture-boundary test preventing product-local modal reintroduction.
- [x] Re-run focused frontend typecheck/tests.

## Remaining explicit non-goals in this slice

- [x] Radix Dialog is used only inside the approved `frontend/src/ui` primitive boundary; shell/product code consumes the wrapper and still passes the raw external primitive import boundary.
- [ ] Full e2e browser validation remains separate.
- [ ] Full JETv3 diagnostics probe parity remains separate.

## Verification evidence

- [x] `pnpm --dir implementations/leumitdb run check`
- [x] `pnpm --dir implementations/leumitdb --filter @leumitdb/frontend typecheck`
- [x] `pnpm --dir implementations/leumitdb --filter @leumitdb/frontend test -- OperationDialog.test.tsx operation-dialog-boundary.test.ts ProductShell.test.tsx --runInBand`
