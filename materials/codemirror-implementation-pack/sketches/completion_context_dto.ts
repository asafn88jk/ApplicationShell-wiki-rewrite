export type SqlNamingMode = "sql" | "system";

export interface SqlAuthoringContext {
  contextId: string;
  namingMode: SqlNamingMode;
  defaultSchema?: string;
  libraryList: string[];
  schemas: SqlSchema[];
  relations: SqlRelation[];
  columns: SqlColumn[];
  functions: SqlFunction[];
  relationships: SqlRelationshipHint[];
  warnings: SqlContextWarning[];
  semanticLabels?: EntitySemanticLabel[];
  version: string;
}

export interface SqlSchema {
  name: string;
  label?: string;
  kind: "schema" | "library";
}

export interface SqlRelation {
  schema: string;
  name: string;
  sqlName?: string;
  systemName?: string;
  kind:
    | "physical-file"
    | "logical-file"
    | "table"
    | "view"
    | "index"
    | "l1-projection"
    | "l2-projection"
    | "metadata-view";
  sourceRef?: string;
  warnings?: string[];
}

export interface SqlColumn {
  schema: string;
  relation: string;
  name: string;
  systemName?: string;
  type: string;
  nullable?: boolean;
  key?: boolean;
  ccsid?: number;
  sourceRef?: string;
}

export interface SqlFunction {
  name: string;
  signature: string;
  kind: "builtin" | "calcite" | "jet-transform" | "adapter";
  sourceRef?: string;
}

export interface SqlRelationshipHint {
  from: string;
  to: string;
  kind: "declared" | "likely-join" | "logical-file" | "overlay";
  sourceRef?: string;
}

export interface SqlContextWarning {
  code: string;
  message: string;
  sourceRef?: string;
}

export interface EntitySemanticLabel {
  label: string;
  entityRef: string;
  appliesTo?: string;
  boost?: number;
}

export interface SqlCompletionRequest {
  contextId: string;
  sql: string;
  cursorOffset: number;
  documentVersion: number;
  mode: "CALCITE_VALIDATE" | "IBMI_LIVE_SELECT" | "METADATA_SQL";
}

export interface SqlCompletionResponse {
  documentVersion: number;
  items: SqlCompletionItem[];
  diagnostics?: SqlBackendDiagnostic[];
  resolvedObjects?: string[];
}

export interface SqlCompletionItem {
  label: string;
  kind: "schema" | "relation" | "column" | "function" | "entity" | "alias" | "snippet" | "keyword";
  apply: string;
  detail?: string;
  info?: string;
  boost?: number;
  section?: string;
  sourceRef?: string;
}

export interface SqlBackendDiagnostic {
  severity: "error" | "warning" | "info";
  from: number;
  to: number;
  message: string;
  source: "calcite" | "jet" | "jena" | "security" | "bidi";
  code?: string;
  sourceRef?: string;
}
