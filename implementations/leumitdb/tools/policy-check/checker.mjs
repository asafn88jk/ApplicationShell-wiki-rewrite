import { readdir, readFile, stat } from 'node:fs/promises'
import path from 'node:path'

const DEFAULT_SEVERITY = {
  'CONTROL-001': 'high',
  'COMMAND-001': 'critical',
  'DATA-001': 'critical',
  'DIALOG-001': 'critical',
  'LAYOUT-004': 'critical',
  'LAYOUT-005': 'critical',
  'ICON-001': 'medium',
  'LAYOUT-001': 'medium',
  'LAYOUT-002': 'critical',
  'LAYOUT-003': 'critical',
  'PANEL-001': 'major',
  'PRIM-001': 'high',
  'SELECTOR-001': 'high',
  'SELECTOR-002': 'high',
  'SETTINGS-001': 'high',
  'SETTINGS-002': 'high',
  'THEME-001': 'critical',
  'THEME-002': 'high',
  'THEME-003': 'high',
  'USERMGMT-001': 'high',
  'TABLE-001': 'critical',
  'USERMGMT-002': 'high',
  'USERMGMT-003': 'high',
  'UX-001': 'high',
}

const TEXT_EXTENSIONS = new Set(['.css', '.js', '.jsx', '.mjs', '.ts', '.tsx'])
const SOURCE_EXTENSIONS = new Set(['.js', '.jsx', '.ts', '.tsx'])
const EXCLUDED_SEGMENTS = new Set([
  '.git',
  '.vite',
  'coverage',
  'dist',
  'node_modules',
  'target',
])

const RAW_COLOR_RE = /#[0-9a-fA-F]{3,8}\b|\b(?:rgb|rgba|hsl|hsla)\s*\(|\b(?:color|background(?:-color)?|border(?:-color)?|border-(?:left|right|top|bottom)-color)\s*:\s*(?:red|green|blue|white|black|gray|grey)\b|var\([^,]+,\s*(?:#[0-9a-fA-F]{3,8}\b|(?:rgb|rgba|hsl|hsla)\s*\()/
const STATIC_DYNAMIC_TEST_ID_RE = /data-testid\s*=\s*["'](?:tree-node-|graph-node-|graph-edge-|table-row-|field-|tab-)/
const IMPORT_RE = /import[\s\S]*?from\s*["']([^"']+)["']/g
const JSX_COMMAND_TAG_RE = /<([A-Za-z][\w.:]*)\b[^>]*(?:data-command-id|\bcommandId)\s*=\s*[^>]*>/g
const NATIVE_CONTROL_RE = /<(button|input|select|textarea|table|dialog|form|fieldset|label|a|ul|ol|li)\b/g
const CONNECTION_EDITOR_LAYOUT_CLASS_RE =
  /\b(?:activityFormGrid--connection|activityFormGrid--profileEdit|connectionProfileForm(?:__[\w-]+)?|connectionProfileRuntimeFacts(?:__[\w-]+)?|productEditorSurface--connectionProfile|productEditorSurface__header--connectionProfile)\b/
const CONNECTION_EDITOR_HAND_LAYOUT_TAG_RE = /<(?:form|fieldset|legend|Input|Checkbox|Toolbar|Button)\b/
const CONNECTION_EDITOR_FUNCTION_RE = /function\s+(ConnectionsRootEditor|ConnectionProfileEditor)\b/
const NATIVE_MODAL_RE = /\b(?:window\.)?(?:confirm|alert|prompt)\s*\(/g
const DIRECT_FETCH_RE = /\bfetch\s*\(/g
const SHELL_REGION_SELECTOR_RE = /\.shell-(?:topBar|activityBar|explorerPane|editorArea|secondary|panel|overlayHost|contextMenu|workbench|root)\b/g

export async function checkPolicy({ rootDir = process.cwd() } = {}) {
  const root = path.resolve(rootDir)
  const files = await collectFiles(root)
  const findings = []

  const addFinding = (finding) => {
    const fullFinding = {
      severity: DEFAULT_SEVERITY[finding.ruleId] ?? 'high',
      ...finding,
    }
    if (!isSuppressed(fullFinding, files.get(fullFinding.filePath)?.lines ?? [])) {
      findings.push(fullFinding)
    }
  }

  for (const [filePath, file] of files) {
    if (!filePath.startsWith('frontend/src/')) {
      continue
    }
    if (isTestOrGenerated(filePath)) {
      continue
    }

    checkSelectors(filePath, file, addFinding)
    checkImports(filePath, file, addFinding)
    checkRawColors(filePath, file, addFinding)
    checkNativeControls(filePath, file, addFinding)
    checkConnectionEditorLayoutOwnership(filePath, file, addFinding)
    checkNativeBrowserModals(filePath, file, addFinding)
    checkDirectFetchBoundary(filePath, file, addFinding)
    checkShellRegionSelectorOwnership(filePath, file, addFinding)
    checkUserManagementContract(filePath, file, addFinding)
    checkUserManagementPlacement(filePath, file, addFinding)
  }

  checkThemeProvider(files, addFinding)
  checkSettingsModal(files, addFinding)
  checkWorkbenchLayout(files, addFinding)
  checkOperationDialogContract(files, addFinding)
  checkPanelContract(files, addFinding)
  checkSecondarySelectionContract(files, addFinding)
  checkVariantSurfaceContract(files, addFinding)
  checkTableSurfaceContract(files, addFinding)
  checkCommandRegistryContract(files, addFinding)
  checkAdminNavigationContract(files, addFinding)

  findings.sort((a, b) =>
    a.filePath.localeCompare(b.filePath) || a.lineNumber - b.lineNumber || a.ruleId.localeCompare(b.ruleId),
  )

  return {
    findings,
    passed: findings.length === 0,
    scannedFileCount: files.size,
  }
}

async function collectFiles(rootDir) {
  const result = new Map()

  async function visit(directory) {
    let entries
    try {
      entries = await readdir(directory, { withFileTypes: true })
    } catch {
      return
    }

    for (const entry of entries) {
      const absolute = path.join(directory, entry.name)
      const relative = toPosix(path.relative(rootDir, absolute))
      if (!relative || relative.split('/').some((segment) => EXCLUDED_SEGMENTS.has(segment))) {
        continue
      }

      if (entry.isDirectory()) {
        await visit(absolute)
        continue
      }

      if (!entry.isFile() || !TEXT_EXTENSIONS.has(path.extname(entry.name))) {
        continue
      }

      const content = await readFile(absolute, 'utf8')
      result.set(relative, {
        absolute,
        content,
        lines: content.split(/\r?\n/),
      })
    }
  }

  const rootStat = await stat(rootDir).catch(() => null)
  if (rootStat?.isDirectory()) {
    await visit(rootDir)
  }
  return result
}

function checkSelectors(filePath, file, addFinding) {
  file.lines.forEach((line, index) => {
    const lineNumber = index + 1
    if (/data-testid\s*=\s*\{/.test(line)) {
      addFinding({
        filePath,
        lineNumber,
        message:
          'Dynamic data-testid expression is forbidden; use a stable contract-slot data-testid plus data-* identity attributes.',
        ruleId: 'SELECTOR-001',
      })
    }
    if (STATIC_DYNAMIC_TEST_ID_RE.test(line)) {
      addFinding({
        filePath,
        lineNumber,
        message:
          'Record identity is encoded in data-testid; use a stable shell selector and data-node-id/data-row-id/data-column-id/data-panel-id.',
        ruleId: 'SELECTOR-001',
      })
    }
  })

  for (const match of file.content.matchAll(JSX_COMMAND_TAG_RE)) {
    const tag = match[0]
    if (!/data-testid\s*=\s*["']shell\.command\.button["']/.test(tag)) {
      addFinding({
        filePath,
        lineNumber: lineForIndex(file.content, match.index ?? 0),
        message:
          'Commandable control has command identity but lacks data-testid="shell.command.button".',
        ruleId: 'SELECTOR-002',
      })
    }
  }
}

function checkImports(filePath, file, addFinding) {
  if (!SOURCE_EXTENSIONS.has(path.extname(filePath))) {
    return
  }

  for (const match of file.content.matchAll(IMPORT_RE)) {
    const specifier = match[1]
    const lineNumber = lineForIndex(file.content, match.index ?? 0)

    if (specifier.startsWith('@radix-ui/') || specifier.startsWith('@headlessui/')) {
      if (filePath !== 'frontend/src/shell/ui/primitives.tsx') {
        addFinding({
          filePath,
          lineNumber,
          message: `Raw primitive import "${specifier}" is only allowed inside the shell primitive wrapper.`,
          ruleId: 'PRIM-001',
        })
      }
      continue
    }

    if (specifier === 'lucide-react') {
      if (!filePath.startsWith('frontend/src/shell/icons/')) {
        addFinding({
          filePath,
          lineNumber,
          message: 'Direct lucide-react imports are forbidden outside the shell icon catalog.',
          ruleId: 'PRIM-001',
        })
      }
      continue
    }

    if (specifier === '@xyflow/react') {
      const allowed =
        filePath === 'frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx' ||
        filePath.startsWith('frontend/src/shell/editor-surfaces/graph-runtime/')
      if (!allowed) {
        addFinding({
          filePath,
          lineNumber,
          message: 'React Flow imports must stay behind shell graph surface adapters.',
          ruleId: 'PRIM-001',
        })
      }
      continue
    }

    if (specifier === '@uiw/react-codemirror' || specifier.startsWith('@codemirror/')) {
      if (!filePath.startsWith('frontend/src/shell/editor-')) {
        addFinding({
          filePath,
          lineNumber,
          message: `CodeMirror import "${specifier}" must stay behind shell editor platform/surface adapters.`,
          ruleId: 'PRIM-001',
        })
      }
    }
  }
}

function checkRawColors(filePath, file, addFinding) {
  if (!['.css', '.ts', '.tsx'].includes(path.extname(filePath))) {
    return
  }

  file.lines.forEach((line, index) => {
    if (RAW_COLOR_RE.test(stripQuotedDataUrls(line))) {
      addFinding({
        filePath,
        lineNumber: index + 1,
        message:
          'Raw color literal or raw fallback is forbidden outside explicit shell-token exceptions; use SemanticShell tokens/variants.',
        ruleId: 'THEME-003',
      })
    }
  })
}


function checkNativeBrowserModals(filePath, file, addFinding) {
  if (!SOURCE_EXTENSIONS.has(path.extname(filePath))) {
    return
  }
  for (const match of file.content.matchAll(NATIVE_MODAL_RE)) {
    addFinding({
      filePath,
      lineNumber: lineForIndex(file.content, match.index ?? 0),
      message: 'Native browser modal is forbidden; use shell OverlayHost/Dialog flows.',
      ruleId: 'DIALOG-001',
    })
  }
}

function checkDirectFetchBoundary(filePath, file, addFinding) {
  if (!SOURCE_EXTENSIONS.has(path.extname(filePath))) {
    return
  }
  const allowedApiBoundary = filePath.startsWith('frontend/src/clients/leumitdb/api/')
  if (allowedApiBoundary) {
    return
  }

  for (const match of file.content.matchAll(DIRECT_FETCH_RE)) {
    addFinding({
      filePath,
      lineNumber: lineForIndex(file.content, match.index ?? 0),
      message: 'Direct fetch is forbidden outside the client API boundary; use typed API adapters through command handlers.',
      ruleId: 'DATA-001',
    })
  }
}

function checkShellRegionSelectorOwnership(filePath, file, addFinding) {
  if (path.extname(filePath) !== '.css') {
    return
  }

  const isProductCss = filePath.startsWith('frontend/src/clients/')
  const selectorCounts = new Map()
  for (const match of file.content.matchAll(SHELL_REGION_SELECTOR_RE)) {
    const selector = match[0]
    selectorCounts.set(selector, (selectorCounts.get(selector) ?? 0) + 1)
    if (isProductCss) {
      addFinding({
        filePath,
        lineNumber: lineForIndex(file.content, match.index ?? 0),
        message: `Product CSS must not target shell frame selector ${selector}.`,
        ruleId: 'LAYOUT-004',
      })
    }
  }

  for (const [selector, count] of selectorCounts) {
    if (count > 1) {
      addFinding({
        filePath,
        lineNumber: 1,
        message: `Duplicate shell frame selector ${selector} appears ${count} times; shell region styling must be deterministic.`,
        ruleId: 'LAYOUT-004',
      })
    }
  }
}

function checkNativeControls(filePath, file, addFinding) {
  if (!SOURCE_EXTENSIONS.has(path.extname(filePath))) {
    return
  }
  const isProductSurface = filePath.startsWith('frontend/src/clients/leumitdb/contributions/') || filePath.startsWith('frontend/src/clients/leumitdb/app/')
  const isAllowedPrimitive = filePath === 'frontend/src/shell/ui/primitives.tsx'
  if (!isProductSurface || isAllowedPrimitive) {
    return
  }

  for (const match of file.content.matchAll(NATIVE_CONTROL_RE)) {
    addFinding({
      filePath,
      lineNumber: lineForIndex(file.content, match.index ?? 0),
      message: `Native <${match[1]}> is forbidden in product surfaces; use shell primitives or approved shell surface hosts.`,
      ruleId: 'CONTROL-001',
    })
  }
}

function checkConnectionEditorLayoutOwnership(filePath, file, addFinding) {
  const canContainConnectionLayout =
    filePath === 'frontend/src/styles.css' ||
    filePath.startsWith('frontend/src/clients/leumitdb/app/') ||
    filePath.startsWith('frontend/src/clients/leumitdb/contributions/')
  if (!canContainConnectionLayout) {
    return
  }

  file.lines.forEach((line, index) => {
    if (CONNECTION_EDITOR_LAYOUT_CLASS_RE.test(line)) {
      addFinding({
        filePath,
        lineNumber: index + 1,
        message:
          'Product-owned connection editor layout class is forbidden; declare a shell form-details surface and let SemanticShell render the layout.',
        ruleId: 'LAYOUT-002',
      })
    }
  })

  if (filePath !== 'frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx') {
    return
  }

  let currentFunction = null
  let braceDepth = 0
  const reported = new Set()

  file.lines.forEach((line, index) => {
    const functionMatch = CONNECTION_EDITOR_FUNCTION_RE.exec(line)
    if (functionMatch) {
      currentFunction = functionMatch[1]
      braceDepth = 0
    }

    if (currentFunction && CONNECTION_EDITOR_HAND_LAYOUT_TAG_RE.test(line) && !reported.has(currentFunction)) {
      addFinding({
        filePath,
        lineNumber: index + 1,
        message:
          `${currentFunction} hand-composes connection profile editor controls; product code must declare a shell surface model and render it through a shell surface host.`,
        ruleId: 'LAYOUT-003',
      })
      reported.add(currentFunction)
    }

    if (currentFunction) {
      braceDepth += countChar(line, '{') - countChar(line, '}')
      if (braceDepth <= 0 && line.includes('}')) {
        currentFunction = null
      }
    }
  })
}

function checkUserManagementPlacement(filePath, file, addFinding) {
  if (!filePath.startsWith('frontend/src/clients/leumitdb/app/') && !filePath.startsWith('frontend/src/clients/leumitdb/contributions/user-admin/')) {
    return
  }

  file.lines.forEach((line, index) => {
    if (/user-admin\.(activity|root)|User Admin|management\.(activity|users)/.test(line)) {
      addFinding({
        filePath,
        lineNumber: index + 1,
        message:
          'Product-owned user-management activity/root is forbidden; user management must be shell-owned, admin-only, and opened from the TopBar overlay.',
        ruleId: 'USERMGMT-001',
      })
    }
  })
}

function checkUserManagementContract(filePath, file, addFinding) {
  const inUserManagement =
    filePath.startsWith('frontend/src/clients/leumitdb/contributions/user-admin/') ||
    filePath === 'frontend/src/clients/leumitdb/api/auth.ts' ||
    filePath === 'frontend/src/clients/leumitdb/api/users.ts'
  if (!inUserManagement) {
    return
  }

  file.lines.forEach((line, index) => {
    const lineNumber = index + 1
    const stripped = line.replace(/\/\/.*$/, '')
    const forbidden = []
    if (/\bdisplayName\b/.test(stripped)) forbidden.push('displayName')
    if (/\broles\b/.test(stripped)) forbidden.push('roles')
    if (/\bUserAdminUserStatus\b|\bstatus\s*:\s*UserAdminUserStatus\b|\bstatus\s*:\s*["']active["']|\bstatus\s*===\s*["'](?:active|disabled)["']/.test(stripped)) {
      forbidden.push('status')
    }

    for (const field of forbidden) {
      addFinding({
        filePath,
        lineNumber,
        message: `Forbidden LeumitDB user-management v1 field "${field}"; use id, username, enabled, admin unless contracts change in the same packet.`,
        ruleId: 'USERMGMT-002',
      })
    }
  })
}

function checkThemeProvider(files, addFinding) {
  const filePath = 'frontend/src/shell/theme/ThemeProvider.tsx'
  const file = files.get(filePath)
  if (!file) return

  const requiredContractTerms = [
    'colorMode',
    'density',
    'accent',
    'uiFontSize',
    'editorFontSize',
    'reducedMotion',
    'highContrastBorders',
    'red',
    'neutral',
    'semantic-shell.appearance.v1',
  ]
  const missingTerms = requiredContractTerms.filter((term) => !file.content.includes(term))
  if (missingTerms.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `ThemeProvider is missing required appearance contract terms: ${missingTerms.join(', ')}.`,
      ruleId: 'THEME-001',
    })
  }

  const requiredAttributeTerms = [
    ['data-theme', 'dataset.theme'],
    ['data-color-mode', 'dataset.colorMode'],
    ['data-density', 'dataset.density'],
    ['data-accent', 'dataset.accent'],
    ['data-reduced-motion', 'dataset.reducedMotion'],
    ['data-high-contrast-borders', 'dataset.highContrastBorders'],
  ]
  const missingAttributes = requiredAttributeTerms
    .filter(([attr, dataset]) => !file.content.includes(attr) && !file.content.includes(dataset))
    .map(([attr]) => attr)
  if (missingAttributes.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `ThemeProvider does not write required runtime attributes: ${missingAttributes.join(', ')}.`,
      ruleId: 'THEME-002',
    })
  }
}

function checkSettingsModal(files, addFinding) {
  const filePath = 'frontend/src/shell/settings/SettingsModal.tsx'
  const file = files.get(filePath)
  if (!file) return

  const requiredControls = [
    'Color mode',
    'Density',
    'Accent',
    'UI font size',
    'Editor font size',
    'Reduced motion',
    'High contrast borders',
  ]
  const missingControls = requiredControls.filter((control) => !file.content.includes(control))
  if (missingControls.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `SettingsModal is missing required Appearance controls: ${missingControls.join(', ')}.`,
      ruleId: 'SETTINGS-001',
    })
  }

  file.lines.forEach((line, index) => {
    if (/role\s*=\s*["']dialog["']/.test(line) && !file.content.includes('<Dialog')) {
      addFinding({
        filePath,
        lineNumber: index + 1,
        message: 'Settings dialog is hand-rolled; use the shell Dialog primitive.',
        ruleId: 'SETTINGS-001',
      })
    }

    if (/settings\.appearance\./.test(line) && !/shell\.settings\.appearance\./.test(line)) {
      addFinding({
        filePath,
        lineNumber: index + 1,
        message: 'Settings selectors must use shell.settings.appearance.*.',
        ruleId: 'SETTINGS-002',
      })
    }
  })

  if (!file.content.includes('shell.settings.appearance.')) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: 'SettingsModal must expose shell.settings.appearance.* selectors for Appearance controls.',
      ruleId: 'SETTINGS-002',
    })
  }
}

function checkWorkbenchLayout(files, addFinding) {
  const filePath = 'frontend/src/styles.css'
  const file = files.get(filePath)
  if (!file) return

  const normalized = file.content.replace(/\s+/g, ' ')
  const missing = []
  if (!normalized.includes('100vw')) missing.push('100vw shell width')
  if (!normalized.includes('100vh')) missing.push('100vh shell height')
  if (!normalized.includes('clamp(240px, 20%, 340px)')) missing.push('ExplorerPane clamp(240px, 20%, 340px)')
  if (!normalized.includes('clamp(300px, 25%, 420px)')) missing.push('SecondarySideBar clamp(300px, 25%, 420px)')
  if (!/min(?:-width)?\s*:\s*480px/.test(normalized) && !normalized.includes('minmax(480px')) {
    missing.push('EditorArea minimum 480px')
  }
  if (!normalized.includes('clamp(220px, 30vh, 360px)')) missing.push('Panel clamp(220px, 30vh, 360px)')

  if (missing.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `Workbench layout CSS does not encode required IDE visual contract: ${missing.join('; ')}.`,
      ruleId: 'LAYOUT-001',
    })
  }
}


function checkOperationDialogContract(files, addFinding) {
  const filePath = 'frontend/src/shell/components/OperationDialog.tsx'
  const file = files.get(filePath)
  if (!file) return

  const requiredTerms = ['closePolicy', 'blocked-while-running', 'isOperationActive', 'onOpenChange']
  const missing = requiredTerms.filter((term) => !file.content.includes(term))
  if (missing.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `OperationDialog contract is incomplete; missing ${missing.join(', ')}.`,
      ruleId: 'DIALOG-001',
    })
  }

  if (/onOpenChange=\{\(open\) => \{[\s\S]*?if \(!open\) \{[\s\S]*?onClose\(\)/.test(file.content) && !/closePolicy/.test(file.content)) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: 'OperationDialog closes unconditionally on open=false; blocked running operations must deny close.',
      ruleId: 'DIALOG-001',
    })
  }
}

function checkPanelContract(files, addFinding) {
  const filePath = 'frontend/src/shell/components/Panel.tsx'
  const file = files.get(filePath)
  if (!file) return

  if (!/return\s+null/.test(file.content) || !/tabs\.length\s*===\s*0|!tabs\.length/.test(file.content)) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: 'Panel must render null/collapsed when no contributed tabs/content exist.',
      ruleId: 'PANEL-001',
    })
  }
}

function checkSecondarySelectionContract(files, addFinding) {
  const filePath = 'frontend/src/shell/workbench/SemanticWorkbench.tsx'
  const file = files.get(filePath)
  if (!file) return

  const requiredTerms = ['secondarySelection', 'onSecondarySelect', 'SecondaryEditor']
  const missing = requiredTerms.filter((term) => !file.content.includes(term))
  if (missing.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `Shell workbench must wire secondary selection into SecondarySideBar/inspector; missing ${missing.join(', ')}.`,
      ruleId: 'LAYOUT-005',
    })
  }
}

function checkVariantSurfaceContract(files, addFinding) {
  const typesPath = 'frontend/src/shell/workbench/types.ts'
  const editorAreaPath = 'frontend/src/shell/components/EditorArea.tsx'
  const typesFile = files.get(typesPath)
  const editorFile = files.get(editorAreaPath)
  const combined = `${typesFile?.content ?? ''}\n${editorFile?.content ?? ''}`

  const requiredTerms = ['surfaceSet', 'activeSurfaceId', 'variant']
  const missing = requiredTerms.filter((term) => !combined.includes(term))
  if (missing.length > 0) {
    addFinding({
      filePath: editorFile ? editorAreaPath : typesPath,
      lineNumber: 1,
      message: `Shell editor area must expose variant/surface-set model; missing ${missing.join(', ')}.`,
      ruleId: 'LAYOUT-005',
    })
  }
}

function checkTableSurfaceContract(files, addFinding) {
  const filePath = 'frontend/src/shell/editor-surfaces/types.ts'
  const file = files.get(filePath)
  if (!file) return

  const requiredTerms = ['valuePath', 'selectionMode', 'sort', 'filter', 'contextMenu']
  const missing = requiredTerms.filter((term) => !file.content.includes(term))
  if (missing.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `TableSurfaceModel is missing dense workbench contract fields: ${missing.join(', ')}.`,
      ruleId: 'TABLE-001',
    })
  }
}

function checkCommandRegistryContract(files, addFinding) {
  const filePath = 'frontend/src/clients/leumitdb/app/commandRuntime.ts'
  const file = files.get(filePath)
  if (!file) return

  const requiredTerms = ['COMMAND_REGISTRY', 'isRegisteredCommandId', 'assertRegisteredCommandId']
  const missing = requiredTerms.filter((term) => !file.content.includes(term))
  if (missing.length > 0) {
    addFinding({
      filePath,
      lineNumber: 1,
      message: `Command runtime must expose a registry and validate command IDs before rendering/dispatch: missing ${missing.join(', ')}.`,
      ruleId: 'COMMAND-001',
    })
  }
}

function checkAdminNavigationContract(files, addFinding) {
  const productModelPath = 'frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx'
  const productModel = files.get(productModelPath)
  if (productModel) {
    for (const forbiddenTerm of ['management.activity', 'management.users']) {
      const index = productModel.content.indexOf(forbiddenTerm)
      if (index !== -1) {
        addFinding({
          filePath: productModelPath,
          lineNumber: lineForIndex(productModel.content, index),
          message: 'User management must not be exposed as a product Management activity or explorer node; use shell TopBar overlay ownership.',
          ruleId: 'USERMGMT-003',
        })
      }
    }
  }

  const workbenchPath = 'frontend/src/shell/workbench/SemanticWorkbench.tsx'
  const workbench = files.get(workbenchPath)
  if (workbench && !workbench.content.includes('shell.userManagement.button')) {
    addFinding({
      filePath: workbenchPath,
      lineNumber: 1,
      message: 'SemanticWorkbench must expose the admin-only shell.userManagement.button TopBar entrypoint.',
      ruleId: 'USERMGMT-003',
    })
  }

  const overlayPath = 'frontend/src/shell/components/OverlayHost.tsx'
  const overlay = files.get(overlayPath)
  if (overlay && !overlay.content.includes('shell.userManagement.overlay')) {
    addFinding({
      filePath: overlayPath,
      lineNumber: 1,
      message: 'OverlayHost must render user management through the shell user-management overlay.',
      ruleId: 'USERMGMT-003',
    })
  }
}

function isSuppressed(finding, lines) {
  const lineIndex = Math.max(0, finding.lineNumber - 1)
  return [lines[lineIndex], lines[lineIndex - 1]].some((line) => hasValidSuppression(line, finding.ruleId))
}

function hasValidSuppression(line, ruleId) {
  if (!line || !line.includes('shell-policy-allow')) {
    return false
  }
  if (!line.includes(ruleId)) {
    return false
  }
  if (!/owner=[\w.-]+/.test(line) || !/reason=\S+/.test(line)) {
    return false
  }
  const expiry = /expires=(\d{4}-\d{2}-\d{2})/.exec(line)?.[1]
  if (!expiry) {
    return false
  }
  return expiry >= new Date().toISOString().slice(0, 10)
}

function lineForIndex(content, index) {
  return content.slice(0, index).split(/\r?\n/).length
}

function isTestOrGenerated(filePath) {
  return (
    /\.test\.[cm]?[jt]sx?$/.test(filePath) ||
    filePath.includes('/__tests__/') ||
    filePath.startsWith('frontend/src/generated/')
  )
}

function stripQuotedDataUrls(line) {
  return line.replace(/url\([^)]*\)/g, 'url(...)')
}

function toPosix(value) {
  return value.split(path.sep).join('/')
}

function countChar(value, char) {
  return [...value].filter((candidate) => candidate === char).length
}
