const recommended = require('./node_modules/dependency-cruiser/configs/recommended-strict.cjs')

module.exports = {
  ...recommended,
  forbidden: [
    ...recommended.forbidden.filter((rule) => rule.name !== 'no-orphans'),
    {
      name: 'shell-must-not-import-leumit-client',
      severity: 'error',
      comment: 'Generic shell code must remain reusable and cannot depend on LeumitDB client/product code.',
      from: { path: '^frontend/src/shell/' },
      to: { path: '^frontend/src/clients/leumitdb/' },
    },
    {
      name: 'leumit-client-must-use-shell-public-api',
      severity: 'error',
      comment: 'LeumitDB client/product modules must consume shell through the explicit public API barrel, not shell internals.',
      from: {
        path: '^frontend/src/clients/leumitdb/',
        pathNot: '\\.(test|spec)\\.[jt]sx?$',
      },
      to: {
        path: '^frontend/src/shell/',
        pathNot: '^frontend/src/shell/public-api\\.ts$',
      },
    },
    {
      name: 'leumit-client-no-raw-platform-libs',
      severity: 'error',
      comment: 'Product/client code may not bypass shell wrappers for editor/render/control libraries.',
      from: {
        path: '^frontend/src/clients/leumitdb/',
        pathNot: '\\.(test|spec)\\.[jt]sx?$',
      },
      to: {
        path: '^(@radix-ui/|lucide-react$|@xyflow/react$|@uiw/react-codemirror$|@codemirror/)',
        dependencyTypes: ['npm', 'npm-dev', 'npm-peer', 'npm-optional', 'npm-no-pkg', 'npm-unknown'],
      },
    },
    {
      name: 'generated-contracts-only-from-leumit-api-adapters',
      severity: 'error',
      comment: 'Generated frontend contracts must be consumed by handwritten LeumitDB API adapters only.',
      from: {
        path: '^frontend/src/clients/leumitdb/',
        pathNot: '^frontend/src/clients/leumitdb/api/|\\.(test|spec)\\.[jt]sx?$',
      },
      to: { path: '^frontend/src/generated/contracts/' },
    },
  ],
  options: {
    ...recommended.options,
    tsConfig: { fileName: 'tsconfig.depcruise.json' },
    doNotFollow: {
      path: 'node_modules',
      dependencyTypes: ['npm', 'npm-dev', 'npm-optional', 'npm-peer', 'npm-bundled', 'npm-no-pkg'],
    },
    exclude: {
      path: '(^|/)(dist|coverage|node_modules|target|\.vite)/',
    },
    enhancedResolveOptions: {
      exportsFields: ['exports'],
      conditionNames: ['import', 'types', 'default'],
    },
    reporterOptions: {
      dot: { collapsePattern: 'node_modules/[^/]+' },
    },
  },
}
