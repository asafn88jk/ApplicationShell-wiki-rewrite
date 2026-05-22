import type { CommandDispatcher, Diagnostics, SurfaceSelection } from "../generated/types";

export type GeneratedSurfaceProps<TData> = {
  data: TData;
  selection: SurfaceSelection | null;
  diagnostics: Diagnostics;
  dispatchCommand: CommandDispatcher;
};

export function GeneratedSurface<TData>({
  data,
  selection,
  diagnostics,
  dispatchCommand,
}: GeneratedSurfaceProps<TData>) {
  void data;
  void selection;
  void diagnostics;
  void dispatchCommand;

  return null;
}
