import { Button, Dialog, Input, Select, Switch } from '../ui'
import { useTheme, type ThemeAccent, type ThemeColorMode, type ThemeDensity } from '../theme'

type SettingsModalProps = {
  onClose: () => void
}

const colorModeOptions = [
  { label: 'System', value: 'system' },
  { label: 'Light', value: 'light' },
  { label: 'Dark', value: 'dark' },
]

const densityOptions = [
  { label: 'Regular', value: 'regular' },
  { label: 'Compact', value: 'compact' },
]

const accentOptions = [
  { label: 'Blue', value: 'blue' },
  { label: 'Green', value: 'green' },
  { label: 'Amber', value: 'amber' },
  { label: 'Red', value: 'red' },
  { label: 'Neutral', value: 'neutral' },
]

export function SettingsModal({ onClose }: SettingsModalProps) {
  const {
    setAccent,
    setColorMode,
    setDensity,
    setEditorFontSize,
    setHighContrastBorders,
    setReducedMotion,
    setUiFontSize,
    theme,
  } = useTheme()

  return (
    <Dialog
      closeLabel="Close settings"
      contentClassName="shell-settingsDialog"
      data-testid="shell.settingsDialog"
      description="Configure SemanticShell appearance for the workbench."
      onOpenChange={(open) => {
        if (!open) {
          onClose()
        }
      }}
      open
      title="Settings"
    >
      <section className="shell-settingsSection" aria-labelledby="shell-theme-settings-heading">
        <h3 className="shell-settingsSection__title" id="shell-theme-settings-heading">
          Appearance
        </h3>
        <Select
          data-testid="shell.settings.appearance.colorMode"
          density={theme.density}
          label="Color mode"
          onChange={(event) => setColorMode(event.currentTarget.value as ThemeColorMode)}
          options={colorModeOptions}
          value={theme.colorMode}
        />
        <Select
          data-testid="shell.settings.appearance.density"
          density={theme.density}
          label="Density"
          onChange={(event) => setDensity(event.currentTarget.value as ThemeDensity)}
          options={densityOptions}
          value={theme.density}
        />
        <Select
          data-testid="shell.settings.appearance.accent"
          density={theme.density}
          label="Accent"
          onChange={(event) => setAccent(event.currentTarget.value as ThemeAccent)}
          options={accentOptions}
          value={theme.accent}
        />
        <Input
          data-testid="shell.settings.appearance.uiFontSize"
          density={theme.density}
          label="UI font size"
          max={20}
          min={11}
          onChange={(event) => setUiFontSize(Number(event.currentTarget.value))}
          type="number"
          value={theme.uiFontSize}
        />
        <Input
          data-testid="shell.settings.appearance.editorFontSize"
          density={theme.density}
          label="Editor font size"
          max={20}
          min={11}
          onChange={(event) => setEditorFontSize(Number(event.currentTarget.value))}
          type="number"
          value={theme.editorFontSize}
        />
        <Switch
          checked={theme.reducedMotion}
          data-testid="shell.settings.appearance.reducedMotion"
          label="Reduced motion"
          onCheckedChange={setReducedMotion}
        />
        <Switch
          checked={theme.highContrastBorders}
          data-testid="shell.settings.appearance.highContrastBorders"
          label="High contrast borders"
          onCheckedChange={setHighContrastBorders}
        />
      </section>
      <div className="shell-settingsDialog__footerActions">
        <Button onClick={onClose} size="sm" variant="secondary">
          Done
        </Button>
      </div>
    </Dialog>
  )
}
