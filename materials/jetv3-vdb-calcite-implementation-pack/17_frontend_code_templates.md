# Frontend Code Templates

## Activity registration template

```tsx
export const activities: JetActivity[] = [
  {
    id: "connections",
    title: "Connections",
    icon: "plug",
    explorer: ConnectionsExplorer,
    editor: ConnectionsEditor,
  },
  {
    id: "catalogs",
    title: "Catalogs",
    icon: "database",
    explorer: CatalogsExplorer,
    editor: CatalogsEditor,
  },
  {
    id: "calcite",
    title: "Calcite",
    icon: "terminal",
    explorer: CalciteExplorer,
    editor: CalciteEditor,
  },
];
```

## Calcite explorer template

```tsx
export function CalciteExplorer() {
  const { myVdbs, visibleVdbs, runningVdbs } = useCalciteExplorer();

  return (
    <ExplorerTree>
      <ExplorerFolder label="My VDBs">
        <ExplorerFolder label="Private">
          {myVdbs.private.map(vdb => <VdbNode key={vdb.id} vdb={vdb} />)}
        </ExplorerFolder>
        <ExplorerFolder label="Public">
          {myVdbs.public.map(vdb => <VdbNode key={vdb.id} vdb={vdb} />)}
        </ExplorerFolder>
      </ExplorerFolder>
      <ExplorerFolder label="Other Visible VDBs">
        {visibleVdbs.map(vdb => <VdbNode key={vdb.id} vdb={vdb} readonly />)}
      </ExplorerFolder>
      <ExplorerFolder label="Running VDBs">
        {runningVdbs.map(runtime => <RuntimeNode key={runtime.vdbId} runtime={runtime} />)}
      </ExplorerFolder>
    </ExplorerTree>
  );
}
```

## CodeMirror SQL editor template

```tsx
import { EditorView } from "@codemirror/view";
import { sql } from "@codemirror/lang-sql";
import { autocompletion } from "@codemirror/autocomplete";
import { linter } from "@codemirror/lint";

export function VdbSqlEditor({ documentId, value, readonly }: Props) {
  const completionSource = useVdbSqlCompletionSource(documentId);
  const diagnostics = useVdbDiagnostics(documentId);

  const extensions = [
    sql(),
    autocompletion({ override: [completionSource] }),
    linter(() => diagnostics),
    EditorView.editable.of(!readonly),
    EditorView.lineWrapping,
  ];

  return <CodeMirrorDocument value={value} extensions={extensions} />;
}
```

## SQL completion source template

```ts
export function createVdbSqlCompletionSource(client: VdbClient, documentId: string) {
  return async (context: CompletionContext) => {
    const word = context.matchBefore(/[A-Za-z0-9_.$]*/);
    if (!word || (word.from === word.to && !context.explicit)) return null;

    const response = await client.completeSql({
      documentId,
      cursor: context.pos,
      prefix: word.text,
    });

    return {
      from: word.from,
      options: response.options.map(item => ({
        label: item.label,
        type: item.type,
        detail: item.detail,
        info: item.info,
      })),
    };
  };
}
```

## Java function editor template

```tsx
import { java } from "@codemirror/lang-java";
import { autocompletion } from "@codemirror/autocomplete";
import { linter } from "@codemirror/lint";

export function FunctionJavaEditor({ functionPackId, filePath, value }: Props) {
  const completionSource = useJavaCompletionSource(functionPackId, filePath);
  const diagnostics = useJavaDiagnostics(functionPackId, filePath);

  return (
    <CodeMirrorDocument
      value={value}
      extensions={[
        java(),
        autocompletion({ override: [completionSource] }),
        linter(() => diagnostics),
      ]}
    />
  );
}
```

## Draft test execution panel template

```tsx
export function DraftQueryPanel({ vdbId }: { vdbId: string }) {
  const [sqlText, setSqlText] = useState("SELECT * FROM L1_SALES.ORDER_HEADER FETCH FIRST 10 ROWS ONLY");
  const bindings = useSelectedSourceBindings(vdbId);
  const execute = useDraftExecution();

  return (
    <Panel>
      <VdbSqlEditor documentId={`${vdbId}:test-query`} value={sqlText} readonly={false} />
      <Button onClick={() => execute.run({ vdbId, sqlText, bindings })}>
        Test draft
      </Button>
      <DraftResultGrid vdbId={vdbId} />
      <DraftDiagnostics vdbId={vdbId} />
    </Panel>
  );
}
```
