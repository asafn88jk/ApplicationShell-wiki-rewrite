# Settings Modal

## Purpose

Define single settings modal hosted by OverlayHost.

## Model

Settings are opened from global shell command or top bar action.

```text
TopBar settings action
→ OverlayHost
→ SettingsModal
→ settings sections
```

## Initial Sections

- Theme settings.

## Rules

- One settings modal in shell v1.
- Settings modal uses OverlayHost.
- Settings modal is not an explorer node.
- Settings modal is not an activity.
- Product-specific settings are deferred until contribution settings model exists.
