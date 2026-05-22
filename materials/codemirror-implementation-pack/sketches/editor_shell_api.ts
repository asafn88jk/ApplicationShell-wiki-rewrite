import type { Extension } from "@codemirror/state";
import type { EditorView } from "@codemirror/view";
import type { CompletionSource } from "@codemirror/autocomplete";

export type EditorProfileId =
  | "text-generic"
  | "sql-calcite"
  | "html-normalized"
  | "gauge-spec"
  | "jet-dsl"
  | "repo-source";

export interface EditorContextDescriptor {
  projectId?: string;
  contextId?: string;
  documentId?: string;
  revision?: string;
  mode?: string;
}

export interface ProfileContext {
  descriptor: EditorContextDescriptor;
  services: EditorServices;
  readOnly: boolean;
}

export interface EditorServices {
  diagnostics: DiagnosticsBridge;
  completion: CompletionBridge;
  theme: EditorThemeBridge;
  bidi: BidiPolicyService;
}

export interface EditorAction {
  id: string;
  label: string;
  keybinding?: string;
  enabled(ctx: ProfileContext, view: EditorView): boolean;
  run(ctx: ProfileContext, view: EditorView): Promise<void> | void;
}

export interface EditorProfile {
  id: EditorProfileId;
  displayName: string;
  language(ctx: ProfileContext): Extension;
  baseExtensions(ctx: ProfileContext): Extension[];
  completionSources?(ctx: ProfileContext): CompletionSource[];
  toolbarActions?(ctx: ProfileContext): EditorAction[];
  bidiExtensions?(ctx: ProfileContext): Extension[];
  serialize?(view: EditorView): unknown;
}

export interface JetCodeMirrorHostProps {
  profileId: EditorProfileId;
  value: string;
  context: EditorContextDescriptor;
  readOnly?: boolean;
  onChange?: (value: string) => void;
  onSave?: (payload: unknown) => Promise<void>;
}
