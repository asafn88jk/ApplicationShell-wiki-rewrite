# Theme Contract Tests

- Validate `theme-state.valid.json` against `theme-state.schema.json`; expect pass.
- Validate `theme-state.invalid.json` against `theme-state.schema.json`; expect enum rejection for `colorMode`.
- Validate `SurfaceThemeContext` rejects CSS variable names that do not start with `--`.
- Component test ThemeProvider updates shell regions, primitives, editor hosts, Panel, and OverlayHost after a color-mode change.
- Lint test rejects contribution code that creates a separate theme provider.
