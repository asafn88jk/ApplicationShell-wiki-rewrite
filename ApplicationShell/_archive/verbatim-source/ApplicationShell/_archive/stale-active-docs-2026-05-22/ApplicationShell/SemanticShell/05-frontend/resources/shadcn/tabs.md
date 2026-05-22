---
id: resource-semantic-shadcn-tabs
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: web-doc
sourcePath: https://ui.shadcn.com/docs/components/tabs
sourceVersion: ""
accessedDate: 2026-05-21
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/settings-modal.md
  - ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/ui/*
  - implementations/leumitdb/frontend/src/shell/ui/*
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/ui/*.test.tsx
  - implementations/leumitdb/frontend/src/shell/ui/*.test.tsx
implementationDeps: []
testingDeps: []
---

# Shadcn Tabs Resource

## Purpose

Curated offline notes for using shadcn-style Tabs inside SemanticShell. This resource is intentionally small and complete enough for implementation without live links.

## Source scope

The shadcn Tabs documentation describes this composition:

```text
Tabs
  TabsList
    TabsTrigger
    TabsTrigger
  TabsContent
  TabsContent
```

The documented usage imports wrappers named `Tabs`, `TabsList`, `TabsTrigger`, and `TabsContent` from the local UI component path. The documented examples include line-style tabs, vertical tabs through `orientation="vertical"`, disabled tab triggers, icons inside triggers, and RTL guidance.

SemanticShell must not import shadcn components directly from product code. It wraps the pattern in shell primitives so design variable mapping, density, selectors, accessibility, and policy checks are centralized.

## What to keep

- Composition model: root, list, triggers, and content panels.
- Horizontal line-style tabs for compact settings screens.
- Vertical orientation as an available responsive/side-tab pattern when the consuming spec declares it.
- Disabled triggers and icon support, provided accessibility labels and disabled reasons are declared.
- Keyboard behavior inherited from the Radix/shadcn pattern.

## What to drop

- Direct product/client imports from raw shadcn or Radix packages.
- Generator/install commands as runtime behavior.
- Example marketing content, cards, invoice examples, or unrelated sample styling.
- Any class names that bypass SemanticShell design variables.

## SemanticShell wrapper contract

```ts
type ShellTabsProps = {
  value: string
  onValueChange(value: string): void
  orientation?: 'horizontal' | 'vertical'
  variant?: 'line' | 'contained'
  density?: 'regular' | 'compact'
  items: ShellTabItem[]
}

type ShellTabItem = {
  id: string
  label: string
  icon?: string
  disabled?: boolean
  disabledReason?: string
  content: ShellTabContentModel
}
```

## Required behaviors

- Exactly one `TabsContent` is active at a time.
- Disabled tabs cannot be activated by pointer or keyboard.
- Active trigger exposes selected state through ARIA and `data-state="active"` or shell-equivalent selector.
- Keyboard navigation follows the Radix/shadcn Tabs behavior: arrow keys move focus between triggers; Enter/Space activates; Home/End jump to first/last trigger.
- Horizontal tabs are default for Settings at desktop width.
- Vertical tabs may be used only when the consuming spec declares a side-tab layout or narrow responsive rule.
- Tab content must preserve scroll ownership inside the content region, not on the entire overlay body.

## Design variable mapping

| Slot | Design variable usage |
|---|---|
| Tabs root | shell surface/background design variables only. |
| Tabs list | muted surface, one-pixel border, compact spacing. |
| Active trigger | shell text, accent border/underline, selected state design variable. |
| Inactive trigger | muted text, transparent background. |
| Disabled trigger | disabled opacity design variable and accessible disabled reason. |
| Content | shell surface, internal section spacing, no nested cards unless the consuming spec explicitly requires them. |

## Prohibited use

- No product/client import from `@/components/ui/tabs`, `@radix-ui/react-tabs`, or shadcn-generated raw files.
- No tab content rendered as a giant ad hoc form without the Settings section/row control model.
- No table/list CRUD workbench inside Settings unless the consuming product spec declares a settings-specific exception and review gate.


## Open gaps

- Exact implementation file names depend on the shell primitive wrapper packet.
- RTL behavior is acknowledged from the source documentation but requires a separate shell i18n/RTL packet before claiming full RTL support.
