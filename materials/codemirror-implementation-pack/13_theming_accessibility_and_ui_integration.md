# Theming, Accessibility, and UI Integration

## Visual target

Compact, VS Code-like, light-first, shell-integrated.

Do not create dashboard/cards around the editor. The editor belongs in a workbench pane.

## Theme strategy

Use CodeMirror theme APIs over centralized JETv3 CSS variables.

Example token mapping:

```text
--jet-editor-bg
--jet-editor-fg
--jet-editor-gutter-bg
--jet-editor-gutter-fg
--jet-editor-selection-bg
--jet-editor-active-line-bg
--jet-editor-diagnostic-error
--jet-editor-diagnostic-warning
--jet-editor-diagnostic-info
--jet-editor-tooltip-bg
--jet-editor-panel-bg
```

## Components

Use shadcn-compatible controls outside CodeMirror:

- toolbar buttons;
- dropdowns;
- split-pane controls;
- diagnostics panel shell;
- direction selector;
- profile selector.

Inside CodeMirror, use CodeMirror DOM/theme APIs.

## Density

Suggested defaults:

```text
font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace
font-size: 12px or 13px
line-height: 18px
gutter width: compact
toolbar height: compact
```

## Accessibility

Required:

- keyboard operation for all toolbar actions;
- visible focus;
- diagnostic panel keyboard navigation;
- screen-reader announce on validation complete;
- ARIA labels for direction/profile/read-only state;
- sufficient contrast in light and dark theme;
- no hover-only critical actions.

## CSP

Support `EditorView.cspNonce` if the app enforces CSP.

## Tests

- theme snapshot for light/dark.
- computed contrast checks.
- keyboard-only validate/run/save.
- search panel focus.
- diagnostics panel focus.
- direction selector accessible label.
- no hard-coded local colors in feature profile CSS.
