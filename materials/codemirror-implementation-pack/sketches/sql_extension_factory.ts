import { sql } from "@codemirror/lang-sql";
import { autocompletion, type CompletionSource } from "@codemirror/autocomplete";
import { linter } from "@codemirror/lint";
import type { Extension } from "@codemirror/state";

export function createSqlCalciteExtensions(ctx: SqlCalciteProfileContext): Extension[] {
  const schema = toCodeMirrorSqlSchema(ctx.authoringContext);
  const localCompletion = createLocalSqlCompletionSource(ctx.authoringContext);
  const backendCompletion = createBackendSqlCompletionSource(ctx.completionService, ctx);

  return [
    sql({
      schema,
      defaultSchema: ctx.authoringContext.defaultSchema,
      upperCaseKeywords: true
    }),

    autocompletion({
      override: [
        localCompletion,
        backendCompletion
      ],
      activateOnTyping: true
    }),

    linter(async (view) => {
      const result = await ctx.validationService.validate({
        contextId: ctx.authoringContext.contextId,
        documentVersion: ctx.documentVersion(),
        sql: view.state.doc.toString(),
        cursorOffset: view.state.selection.main.head,
        mode: "CALCITE_VALIDATE"
      });

      if (result.documentVersion !== ctx.documentVersion()) {
        return [];
      }

      return result.diagnostics.map(mapBackendDiagnosticToCodeMirror);
    })
  ];
}

function toCodeMirrorSqlSchema(context: SqlAuthoringContext): Record<string, unknown> {
  // Pseudocode. Preserve backend DTO as source of truth.
  // Convert only the shape needed by @codemirror/lang-sql schema completion.
  return {};
}

function createLocalSqlCompletionSource(context: SqlAuthoringContext): CompletionSource {
  return (completionContext) => {
    // Pseudocode:
    // 1. extract aliases from current document
    // 2. return alias/current schema/keyword/snippet items
    // 3. keep latency local and deterministic
    return null;
  };
}

function createBackendSqlCompletionSource(service: SqlCompletionService, ctx: SqlCalciteProfileContext): CompletionSource {
  return async (completionContext) => {
    // Pseudocode:
    // 1. debounce at caller/service layer
    // 2. send sql + cursor offset + context id
    // 3. ignore stale version
    // 4. map backend items into CompletionResult
    return null;
  };
}
