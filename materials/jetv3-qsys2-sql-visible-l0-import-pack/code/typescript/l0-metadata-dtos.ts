export interface L0QualifiedName {
  schema: string;
  name: string;
}

export interface L0ImportRequest {
  targetSqlName: L0QualifiedName;
  includeRelatedAccessPaths: boolean;
  includeRelatedDerivedRelations: boolean;
}

export interface L0ImportResult {
  request: L0ImportRequest;
  relations: L0Relation[];
  accessPaths: L0AccessPath[];
  constraints: L0Constraint[];
  diagnostics: L0Diagnostic[];
}

export type L0RelationKind = "BASE" | "DERIVED";

export interface L0Relation {
  id: string;
  sqlName: L0QualifiedName;
  kind: L0RelationKind;
  columns: L0Column[];
  dependencies: L0RelationDependency[];
}

export interface L0Column {
  name: string;
  ordinal: number;
  nullable: boolean;
  sourceSqlTypeName: string;
  jdbcType: number;
  calciteTypeName: string;
  length?: number;
  precision?: number;
  scale?: number;
  largeObject?: boolean;
}

export interface L0AccessPath {
  id: string;
  baseRelationId: string;
  providerName: L0QualifiedName;
  providerKind: "SQL_INDEX" | "KEYED_BASE_RELATION" | "KEYED_DERIVED_PROVIDER" | "UNKNOWN_PROVIDER";
  keyTuple: L0AccessPathKey[];
  usablePrefixes: L0AccessPathPrefix[];
  unique?: boolean;
  coverage: "FULL" | "PARTIAL" | "UNKNOWN";
  selectSubstitutionAllowed: false;
  diagnostics: string[];
}

export interface L0AccessPathKey {
  position: number;
  column: string;
  order: "ASC" | "DESC" | "UNKNOWN";
  expression?: string;
}

export type L0AccessPathPrefix = string[];

export interface L0RelationDependency {
  kind: "BASED_ON";
  targetRelationId: string;
}

export type L0ConstraintKind = "PRIMARY_KEY" | "UNIQUE" | "FOREIGN_KEY" | "CHECK";

export interface L0Constraint {
  id: string;
  kind: L0ConstraintKind;
  relationId: string;
  columns: string[];
  referencedRelationId?: string;
  referencedColumns?: string[];
  enforced?: boolean;
}

export interface L0Diagnostic {
  severity: "INFO" | "WARN" | "ERROR";
  code: string;
  message: string;
  sqlName?: L0QualifiedName;
}

export function deriveUsablePrefixes(keyTuple: L0AccessPathKey[]): L0AccessPathPrefix[] {
  const ordered = [...keyTuple].sort((a, b) => a.position - b.position);
  return ordered.map((_, index) => ordered.slice(0, index + 1).map(k => k.column));
}

export function isPrefixMatch(accessPath: L0AccessPath, predicateColumns: string[]): boolean {
  const normalizedPredicates = new Set(predicateColumns.map(c => c.toUpperCase()));
  return accessPath.usablePrefixes.some(prefix =>
    prefix.every(column => normalizedPredicates.has(column.toUpperCase()))
  );
}
