import {
  useCallback,
  useEffect,
  useMemo,
  useState,
  type Dispatch,
  type ReactNode,
  type SetStateAction,
} from "react";
import {
  ShellBoxesIcon as Boxes,
  ShellDatabaseIcon as Database,
  ShellLibraryIcon as Library,
  ShellUsersIcon as Users,
} from "../../../shell/public-api";
import type { AuthenticatedUser } from "../api/auth";
import { dispatchLeumitCommand } from "../api/commands";
import {
  connectConnectionProfile,
  type ConnectionCheckResult,
  createConnectionProfile,
  deleteConnectionProfile,
  disconnectConnectionProfile,
  listConnectionProfiles,
  testConnectionProfile,
  updateConnectionProfile,
} from "../api/connectionProfiles";
import {
  createMetadataSet,
  importMetadataSet,
  listMetadataSets,
  replaceMetadataSetInputs,
  toMetadataCatalogState,
} from "../api/metadataCatalog";
import { userAdminApi } from "../api/users";
import {
  createVirtualDatabase,
  listVirtualDatabases,
  toVirtualDatabaseState,
} from "../api/virtualDatabases";
import {
  buildConnectionProfileCreateEditor,
  buildConnectionProfileEditor,
  buildConnectionsTree,
  type ConnectionProfileView,
} from "../contributions/connections";
import {
  buildMetadataCatalogTree,
  createMetadataCatalogSurfaceDefinitions,
  type MetadataCatalogState,
} from "../contributions/metadata-catalog";
import {
  SHELL_USER_MANAGEMENT_COMMANDS,
  SHELL_USER_MANAGEMENT_NON_ADMIN_REASON,
  createShellUserManagementListModel,
  isShellUserManagementAdmin,
  toShellUserManagementErrorModel,
} from "../../../shell/public-api";
import {
  buildVirtualDatabasePanelModel,
  buildVirtualDatabaseTree,
  createVirtualDatabaseSurfaceDefinitions,
  getDefaultVirtualDatabaseVariant,
  type VirtualDatabasePanelTab as ProductVirtualDatabasePanelTab,
  type VirtualDatabaseSelection,
  type VirtualDatabaseState,
} from "../contributions/virtual-databases";
import {
  EditorSurfaceHost,
  createEditorSurfaceRegistry,
  registerBuiltInEditorSurfaceHosts,
  type EditorSurfaceAction,
  type EditorSurfaceChange,
  type EditorSurfaceCommand,
  type EditorSurfaceDefinition,
} from "../../../shell/public-api";
import {
  OperationDialog,
  UserManagementSurfaceHost,
  type ShellOperationDialogModel,
} from "../../../shell/public-api";
import type {
  WorkbenchActivity,
  WorkbenchCommand,
  WorkbenchEditorContext,
  WorkbenchPanelTab,
  WorkbenchSelection,
  WorkbenchTreeNode,
} from "../../../shell/public-api";
import type { TreeNode } from "../../../shell/public-api";
import {
  buildConnectionProfileCommands,
  createLeumitCommandDescriptor,
  createLeumitCommandDispatcher,
  type LeumitCommandDescriptor,
  type LeumitCommandDescriptorInput,
  type LeumitCommandFeedback,
} from "./commandRuntime";

export const LEUMIT_ACTIVITY_IDS = [
  "connections.activity",
  "metadataCatalog.activity",
  "virtualDatabases.activity",
] as const;

export type LeumitActivityId = (typeof LEUMIT_ACTIVITY_IDS)[number];

type UseLeumitWorkbenchModelOptions = {
  currentUser: AuthenticatedUser;
};

type LeumitWorkbenchModel = {
  activities: WorkbenchActivity[];
  onCommand: (
    command: WorkbenchCommand,
    selection: WorkbenchSelection,
  ) => Promise<void> | void;
  overlay: ReactNode;
  panelTabs: WorkbenchPanelTab[];
  userManagement: import("../../../shell/public-api").WorkbenchUserManagementConfig;
};

type LoadState<T> =
  | { status: "loading" }
  | { status: "error"; message: string }
  | { data: T; status: "ready" };

type ConnectionProfileDraftState = {
  defaultSchema: string;
  host: string;
  ibmiPassword: string;
  ibmiUsername: string;
  name: string;
  tlsEnabled: boolean;
};

type MetadataSetDraftState = {
  description: string;
  displayName: string;
  includeRelatedAccessPaths: boolean;
  includeRelatedDerivedRelations: boolean;
  name: string;
  sqlName: string;
  sqlSchema: string;
};

type VirtualDatabaseDraftState = {
  description: string;
  displayName: string;
  name: string;
};

type ToWorkbenchCommand = (
  descriptor: LeumitCommandDescriptor,
) => WorkbenchCommand;

function toRegisteredWorkbenchCommand(
  toWorkbenchCommand: ToWorkbenchCommand,
  descriptor: LeumitCommandDescriptorInput,
): WorkbenchCommand {
  return toWorkbenchCommand(createLeumitCommandDescriptor(descriptor));
}

type ProductActivityBuildContext = {
  connectionOperationLog: ConnectionCheckResult[];
  currentUser: AuthenticatedUser;
  feedback: LeumitCommandFeedback | null;
  metadataSetsState: LoadState<Awaited<ReturnType<typeof listMetadataSets>>>;
  onConnectionOperation: (operation: ConnectionCheckResult) => void;
  profilesState: LoadState<ConnectionProfileView[]>;
  reloadMetadataSets: () => void;
  reloadProfiles: () => void;
  reloadVirtualDatabases: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
  virtualDatabasesState: LoadState<
    Awaited<ReturnType<typeof listVirtualDatabases>>
  >;
};

const emptyConnectionDraft: ConnectionProfileDraftState = {
  defaultSchema: "",
  host: "",
  ibmiPassword: "",
  ibmiUsername: "",
  name: "",
  tlsEnabled: true,
};

const emptyMetadataSetDraft: MetadataSetDraftState = {
  description: "",
  displayName: "",
  includeRelatedAccessPaths: true,
  includeRelatedDerivedRelations: false,
  name: "",
  sqlName: "",
  sqlSchema: "",
};

const emptyVirtualDatabaseDraft: VirtualDatabaseDraftState = {
  description: "",
  displayName: "",
  name: "",
};

export function useLeumitWorkbenchModel({
  currentUser,
}: UseLeumitWorkbenchModelOptions): LeumitWorkbenchModel {
  const profilesResource = useAsyncResource(listConnectionProfiles);
  const metadataSetsResource = useAsyncResource(listMetadataSets);
  const virtualDatabasesResource = useAsyncResource(listVirtualDatabases);
  const [feedback, setFeedback] = useState<LeumitCommandFeedback | null>(null);
  const [connectionOperation, setConnectionOperation] =
    useState<ConnectionCheckResult | null>(null);
  const [connectionOperationLog, setConnectionOperationLog] = useState<
    ConnectionCheckResult[]
  >([]);

  const commandDispatcher = useMemo(
    () => createLeumitCommandDispatcher({ onFeedback: setFeedback }),
    [],
  );

  const toWorkbenchCommand = useCallback<ToWorkbenchCommand>(
    (descriptor) => ({
      disabled: Boolean(descriptor.disabledReason),
      disabledReason: descriptor.disabledReason,
      id: descriptor.id,
      label: descriptor.label,
      onExecute: () => {
        void commandDispatcher(descriptor);
      },
      tone: descriptor.tone,
    }),
    [commandDispatcher],
  );

  const activities = useMemo(
    () =>
      createLeumitWorkbenchActivities({
        connectionOperationLog,
        currentUser,
        feedback,
        metadataSetsState: metadataSetsResource.state,
        profilesState: profilesResource.state,
        reloadMetadataSets: metadataSetsResource.reload,
        onConnectionOperation: (operation) => {
          setConnectionOperation(operation);
          setConnectionOperationLog((current) =>
            [
              operation,
              ...current.filter(
                (item) => item.operationId !== operation.operationId,
              ),
            ].slice(0, 25),
          );
        },
        reloadProfiles: profilesResource.reload,
        reloadVirtualDatabases: virtualDatabasesResource.reload,
        toWorkbenchCommand,
        virtualDatabasesState: virtualDatabasesResource.state,
      }),
    [
      connectionOperationLog,
      currentUser,
      feedback,
      metadataSetsResource.reload,
      metadataSetsResource.state,
      profilesResource.reload,
      profilesResource.state,
      setConnectionOperation,
      setConnectionOperationLog,
      toWorkbenchCommand,
      virtualDatabasesResource.reload,
      virtualDatabasesResource.state,
    ],
  );

  const onCommand = useCallback(
    (command: WorkbenchCommand, selection: WorkbenchSelection) => {
      if (command.disabled || command.disabledReason) {
        return undefined;
      }

      const executor = command.onExecute ?? command.run;
      if (executor) {
        return executor({ command, selection });
      }

      void commandDispatcher({
        disabledReason: command.disabledReason,
        id: command.id,
        label: command.label,
        sourceRegion: "editor.commandBar",
      });
      return undefined;
    },
    [commandDispatcher],
  );

  return {
    activities,
    onCommand,
    overlay: (
      <>
        <CommandFeedbackOverlay feedback={feedback} />
        <OperationDialog
          closeCommandId="leumitdb.connect.cancel"
          operation={toConnectionOperationDialogModel(connectionOperation)}
          onClose={() => setConnectionOperation(null)}
        />
      </>
    ),
    panelTabs: [],
    userManagement: {
      canManageUsers: currentUser.admin,
      content: (
        <UserManagementSurfaceHost
          api={userAdminApi}
          commandIds={SHELL_USER_MANAGEMENT_COMMANDS}
          createListModel={createShellUserManagementListModel}
          currentUser={currentUser}
          description="Manage LeumitDB user access without exposing password values after entry."
          isCurrentUserAdmin={isShellUserManagementAdmin}
          nonAdminReason={SHELL_USER_MANAGEMENT_NON_ADMIN_REASON}
          title="User management"
          toErrorModel={toShellUserManagementErrorModel}
        />
      ),
      description: "Manage shell user accounts, reset passwords, and control administrator access.",
      icon: <Users size={16} />,
      label: "Manage users",
      title: "User management",
    },
  };
}

export function createLeumitWorkbenchActivities({
  connectionOperationLog,
  currentUser,
  feedback,
  metadataSetsState,
  onConnectionOperation,
  profilesState,
  reloadMetadataSets,
  reloadProfiles,
  reloadVirtualDatabases,
  toWorkbenchCommand,
  virtualDatabasesState,
}: ProductActivityBuildContext): WorkbenchActivity[] {
  const profiles = profilesState.status === "ready" ? profilesState.data : [];
  const metadataState =
    metadataSetsState.status === "ready"
      ? toMetadataCatalogState(metadataSetsState.data, currentUser)
      : emptyMetadataState(currentUser);
  const virtualDatabaseState = toVirtualDatabasePanelState(
    virtualDatabasesState,
    currentUser,
  );

  return [
    buildConnectionsActivity({
      connectionOperationLog,
      feedback,
      onConnectionOperation,
      profiles,
      profilesState,
      reloadProfiles,
      toWorkbenchCommand,
    }),
    buildMetadataCatalogActivity({
      metadataSetsState,
      metadataState,
      reloadMetadataSets,
      toWorkbenchCommand,
    }),
    buildVirtualDatabasesActivity({
      reloadVirtualDatabases,
      toWorkbenchCommand,
      virtualDatabaseState,
      virtualDatabasesState,
    }),
  ];
}


function buildConnectionsActivity({
  connectionOperationLog,
  feedback,
  onConnectionOperation,
  profiles,
  profilesState,
  reloadProfiles,
  toWorkbenchCommand,
}: {
  connectionOperationLog: ConnectionCheckResult[];
  feedback: LeumitCommandFeedback | null;
  onConnectionOperation: (operation: ConnectionCheckResult) => void;
  profiles: ConnectionProfileView[];
  profilesState: LoadState<ConnectionProfileView[]>;
  reloadProfiles: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}): WorkbenchActivity {
  const rootNodeId = "connectionProfiles.root";
  const tree = buildConnectionsTree(profiles);

  return {
    defaultNodeId: tree.selectedNodeId ?? rootNodeId,
    icon: <Database size={18} />,
    id: "connections.activity",
    label: "Connections",
    panelTabs: buildConnectionPanelTabs(feedback, connectionOperationLog),
    renderEditor: (context) => (
      <ConnectionsEditor
        context={context}
        onConnectionOperation={onConnectionOperation}
        profiles={profiles}
        profilesState={profilesState}
        reloadProfiles={reloadProfiles}
        toWorkbenchCommand={toWorkbenchCommand}
      />
    ),
    treeLabel: "Connections",
    treeNodes: [
      {
        children: tree.nodes.map((node) => {
          const profile = profiles.find(
            (candidate) => candidate.id === node.profileId,
          );

          return {
            commands: profile
              ? buildConnectionProfileCommands({
                  handlers: buildConnectionProfileHandlers(
                    profile,
                    reloadProfiles,
                    onConnectionOperation,
                  ),
                  profile,
                  sourceRegion: "explorer.contextMenu",
                }).map(toWorkbenchCommand)
              : [],
            id: node.id,
            label: node.labelText,
            subtitle: profile?.activeRuntimeConnection
              ? "active runtime"
              : undefined,
          };
        }),
        commands: [
          toRegisteredWorkbenchCommand(toWorkbenchCommand, {
            id: "refreshConnectionProfiles",
            label: "Refresh",
            run: () => {
              reloadProfiles();
              return "Refreshing connection profiles.";
            },
            sourceRegion: "explorer.contextMenu",
          }),
          toRegisteredWorkbenchCommand(toWorkbenchCommand, {
            disabledReason:
              "Use the Connections root editor form to create a profile.",
            id: "createConnectionProfile",
            label: "Create profile",
            sourceRegion: "explorer.contextMenu",
          }),
        ],
        defaultExpanded: true,
        id: rootNodeId,
        label: "Connection profiles",
      },
    ],
  };
}

function buildMetadataCatalogActivity({
  metadataSetsState,
  metadataState,
  reloadMetadataSets,
  toWorkbenchCommand,
}: {
  metadataSetsState: LoadState<Awaited<ReturnType<typeof listMetadataSets>>>;
  metadataState: MetadataCatalogState;
  reloadMetadataSets: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}): WorkbenchActivity {
  const rootNodeId = "metadataCatalog.root";
  const rootCommands = [
    toRegisteredWorkbenchCommand(toWorkbenchCommand, {
      id: "refreshMetadataSets",
      label: "Refresh",
      run: () => {
        reloadMetadataSets();
        return "Refreshing metadata catalog sets.";
      },
      sourceRegion: "explorer.contextMenu",
    }),
    toRegisteredWorkbenchCommand(toWorkbenchCommand, {
      disabledReason:
        "Use the Metadata Catalog root editor form to create a set.",
      id: "createMetadataSet",
      label: "Create set",
      sourceRegion: "explorer.contextMenu",
    }),
  ];

  return {
    defaultNodeId: rootNodeId,
    icon: <Library size={18} />,
    id: "metadataCatalog.activity",
    label: "Metadata Catalog",
    renderEditor: (context) => (
      <MetadataCatalogEditor
        context={context}
        metadataSetsState={metadataSetsState}
        metadataState={metadataState}
        reloadMetadataSets={reloadMetadataSets}
        toWorkbenchCommand={toWorkbenchCommand}
      />
    ),
    treeLabel: "Metadata Catalog",
    treeNodes: [
      {
        children: toWorkbenchTreeNodes(
          buildMetadataCatalogTree(metadataState),
          (nodeId) =>
            buildMetadataContextCommands(
              nodeId,
              reloadMetadataSets,
              toWorkbenchCommand,
            ),
        ),
        commands: rootCommands,
        defaultExpanded: true,
        id: rootNodeId,
        label: "Metadata Catalog",
      },
    ],
  };
}

function buildVirtualDatabasesActivity({
  reloadVirtualDatabases,
  toWorkbenchCommand,
  virtualDatabaseState,
  virtualDatabasesState,
}: {
  reloadVirtualDatabases: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
  virtualDatabaseState: VirtualDatabaseState;
  virtualDatabasesState: LoadState<
    Awaited<ReturnType<typeof listVirtualDatabases>>
  >;
}): WorkbenchActivity {
  const rootNodeId = "virtualDatabases.root";
  const tree = buildVirtualDatabaseTree(virtualDatabaseState);

  return {
    defaultNodeId: rootNodeId,
    icon: <Boxes size={18} />,
    id: "virtualDatabases.activity",
    label: "Virtual Databases",
    panelTabs: buildVirtualDatabasePanelModel(virtualDatabaseState).tabs.map(
      toWorkbenchPanelTab,
    ),
    renderEditor: (context) => (
      <VirtualDatabasesEditor
        context={context}
        reloadVirtualDatabases={reloadVirtualDatabases}
        toWorkbenchCommand={toWorkbenchCommand}
        virtualDatabaseState={virtualDatabaseState}
        virtualDatabasesState={virtualDatabasesState}
      />
    ),
    treeLabel: "Virtual Databases",
    treeNodes: [
      {
        children: toWorkbenchTreeNodes(tree.nodes, () =>
          buildVirtualDatabaseContextCommands(),
        ),
        commands: [
          toRegisteredWorkbenchCommand(toWorkbenchCommand, {
            id: "refreshVirtualDatabases",
            label: "Refresh",
            run: () => {
              reloadVirtualDatabases();
              return "Refreshing virtual databases.";
            },
            sourceRegion: "explorer.contextMenu",
          }),
          toRegisteredWorkbenchCommand(toWorkbenchCommand, {
            disabledReason:
              "Use the Virtual Databases root editor form to create a VDB.",
            id: "commands.ibmi.vdb.create",
            label: "Create VDB",
            sourceRegion: "explorer.contextMenu",
          }),
        ],
        defaultExpanded: true,
        id: rootNodeId,
        label: "Virtual Databases",
      },
    ],
  };
}


function ConnectionsEditor({
  context,
  onConnectionOperation,
  profiles,
  profilesState,
  reloadProfiles,
  toWorkbenchCommand,
}: {
  context: WorkbenchEditorContext;
  onConnectionOperation: (operation: ConnectionCheckResult) => void;
  profiles: ConnectionProfileView[];
  profilesState: LoadState<ConnectionProfileView[]>;
  reloadProfiles: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}) {
  if (profilesState.status !== "ready") {
    return <ActivityStatus label="connection profiles" state={profilesState} />;
  }

  const profileId = parseConnectionProfileId(context.selection.nodeId);
  const profile = profileId
    ? profiles.find((candidate) => candidate.id === profileId)
    : undefined;

  if (!profile) {
    return (
      <ConnectionsRootEditor
        dispatchCommand={context.dispatchCommand}
        reloadProfiles={reloadProfiles}
        toWorkbenchCommand={toWorkbenchCommand}
      />
    );
  }

  return (
    <ConnectionProfileEditor
      dispatchCommand={context.dispatchCommand}
      onConnectionOperation={onConnectionOperation}
      profile={profile}
      reloadProfiles={reloadProfiles}
      toWorkbenchCommand={toWorkbenchCommand}
    />
  );
}

function ConnectionsRootEditor({
  dispatchCommand,
  reloadProfiles,
  toWorkbenchCommand,
}: {
  dispatchCommand: WorkbenchEditorContext["dispatchCommand"];
  reloadProfiles: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}) {
  const [draft, setDraft] =
    useState<ConnectionProfileDraftState>(emptyConnectionDraft);
  const canCreate = Boolean(
    draft.name.trim() &&
    draft.host.trim() &&
    draft.ibmiUsername.trim() &&
    draft.ibmiPassword,
  );
  const definition = buildConnectionProfileCreateEditor({ canCreate, draft });
  const registry = useSingleSurfaceRegistry(definition);
  const command = toRegisteredWorkbenchCommand(toWorkbenchCommand, {
    disabledReason: canCreate
      ? undefined
      : "Complete required connection profile fields before creating.",
    id: "createConnectionProfile",
    label: "Create profile",
    run: async () => {
      await createConnectionProfile({
        defaultSchema: draft.defaultSchema.trim(),
        host: draft.host.trim(),
        ibmiPassword: draft.ibmiPassword,
        ibmiUsername: draft.ibmiUsername.trim(),
        name: draft.name.trim(),
        tlsEnabled: draft.tlsEnabled,
      });
      setDraft(emptyConnectionDraft);
      reloadProfiles();
      return "Connection profile created.";
    },
    sourceRegion: "editor.form",
    tone: "primary",
  });

  return (
    <EditorSurfaceHost
      onChange={(change) => applyConnectionDraftChange(change, setDraft)}
      onCommand={(surfaceCommand) => {
        if (surfaceCommand.commandId === "createConnectionProfile") {
          dispatchCommand(command, "editorArea");
        }
      }}
      registry={registry}
      surfaceId={definition.id}
    />
  );
}

function ConnectionProfileEditor({
  dispatchCommand,
  onConnectionOperation,
  profile,
  reloadProfiles,
  toWorkbenchCommand,
}: {
  dispatchCommand: WorkbenchEditorContext["dispatchCommand"];
  onConnectionOperation: (operation: ConnectionCheckResult) => void;
  profile: ConnectionProfileView;
  reloadProfiles: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}) {
  const [draft, setDraft] = useState(() =>
    editableConnectionDraftFromProfile(profile),
  );

  useEffect(() => {
    setDraft(editableConnectionDraftFromProfile(profile));
  }, [
    profile.defaultSchema,
    profile.host,
    profile.ibmiUsername,
    profile.id,
    profile.name,
    profile.tlsEnabled,
  ]);

  const normalizedName = draft.name.trim();
  const normalizedHost = draft.host.trim();
  const normalizedSchema = draft.defaultSchema.trim();
  const normalizedUsername = draft.ibmiUsername.trim();
  const passwordChanged = draft.ibmiPassword.length > 0;
  const changedFields = {
    name: normalizedName !== profile.name ? normalizedName : undefined,
    defaultSchema:
      normalizedSchema !== profile.defaultSchema ? normalizedSchema : undefined,
    host: normalizedHost !== profile.host ? normalizedHost : undefined,
    ibmiPassword: passwordChanged ? draft.ibmiPassword : undefined,
    ibmiUsername:
      normalizedUsername !== profile.ibmiUsername
        ? normalizedUsername
        : undefined,
    tlsEnabled:
      draft.tlsEnabled !== profile.tlsEnabled ? draft.tlsEnabled : undefined,
  };
  const isDirty = Object.values(changedFields).some(
    (value) => value !== undefined,
  );
  const canSave = Boolean(
    normalizedName && normalizedHost && normalizedUsername && isDirty,
  );

  const saveCommand = toRegisteredWorkbenchCommand(toWorkbenchCommand, {
    disabledReason: canSave
      ? undefined
      : isDirty
        ? "Name, host, and IBM i username are required."
        : "Change at least one connection setting before saving.",
    id: "updateConnectionProfile",
    label: "Save",
    run: async () => {
      await updateConnectionProfile(
        profile.id,
        compactConnectionUpdate(changedFields),
      );
      setDraft((current) => ({ ...current, ibmiPassword: "" }));
      reloadProfiles();
      return `Connection profile ${profile.name} saved.`;
    },
    sourceRegion: "editor.form",
    tone: "primary",
  });

  const commands = buildConnectionProfileCommands({
    handlers: buildConnectionProfileHandlers(
      profile,
      reloadProfiles,
      onConnectionOperation,
    ),
    profile,
    sourceRegion: "editor.commandBar",
  }).map(toWorkbenchCommand);

  const surfaceDraft = {
    ...profile,
    defaultSchema: draft.defaultSchema,
    host: draft.host,
    ibmiPassword: draft.ibmiPassword,
    ibmiUsername: draft.ibmiUsername,
    name: draft.name,
    tlsEnabled: draft.tlsEnabled,
  };
  const definition = buildConnectionProfileEditor({
    draft: surfaceDraft,
    isDirty,
    profile,
  });
  const registry = useSingleSurfaceRegistry(definition);

  return (
    <EditorSurfaceHost
      onChange={(change) => applyConnectionDraftChange(change, setDraft)}
      onCommand={(surfaceCommand) => {
        if (surfaceCommand.commandId === "connectionProfile.clearEnteredPassword") {
          setDraft((current) => ({ ...current, ibmiPassword: "" }));
          return;
        }

        if (surfaceCommand.commandId === "updateConnectionProfile") {
          dispatchCommand(saveCommand, "editorArea");
          return;
        }

        const command = commands.find(
          (candidate) => candidate.id === surfaceCommand.commandId,
        );
        if (command) {
          dispatchCommand(command, "editorArea");
        }
      }}
      registry={registry}
      surfaceId={definition.id}
    />
  );
}

function useSingleSurfaceRegistry(definition: EditorSurfaceDefinition) {
  return useMemo(() => createSurfaceRegistry([definition]), [definition]);
}

function createSurfaceRegistry(definitions: EditorSurfaceDefinition[]) {
  const registry = createEditorSurfaceRegistry();
  registerBuiltInEditorSurfaceHosts(registry);

  definitions.forEach((definition) => registry.registerSurface(definition));
  return registry;
}

function applyConnectionDraftChange(
  change: EditorSurfaceChange,
  setDraft: Dispatch<SetStateAction<ConnectionProfileDraftState>>,
) {
  if (change.kind !== "form.fieldChanged" || !isRecord(change.value)) {
    return;
  }

  setDraft((current) => ({
    ...current,
    ...compactConnectionUpdate(change.value as Partial<ConnectionProfileDraftState>),
  }));
}

function applyMetadataDraftChange(
  change: EditorSurfaceChange,
  setDraft: Dispatch<SetStateAction<MetadataSetDraftState>>,
) {
  if (change.kind !== "form.fieldChanged" || !isRecord(change.value)) {
    return;
  }

  setDraft((current) => ({
    ...current,
    ...(change.value as Partial<MetadataSetDraftState>),
  }));
}

function applyVirtualDatabaseDraftChange(
  change: EditorSurfaceChange,
  setDraft: Dispatch<SetStateAction<VirtualDatabaseDraftState>>,
) {
  if (change.kind !== "form.fieldChanged" || !isRecord(change.value)) {
    return;
  }

  setDraft((current) => ({
    ...current,
    ...(change.value as Partial<VirtualDatabaseDraftState>),
  }));
}

function toEditorSurfaceAction(command: WorkbenchCommand): EditorSurfaceAction {
  return {
    disabled: command.disabled,
    disabledReason: command.disabledReason,
    id: command.id,
    label: command.label,
    variant: command.tone === "danger" ? "destructive" : command.tone,
  };
}

function editableConnectionDraftFromProfile(
  profile: ConnectionProfileView,
): ConnectionProfileDraftState {
  return {
    defaultSchema: profile.defaultSchema,
    host: profile.host,
    ibmiPassword: "",
    ibmiUsername: profile.ibmiUsername,
    name: profile.name,
    tlsEnabled: profile.tlsEnabled,
  };
}

function compactConnectionUpdate(update: Partial<ConnectionProfileDraftState>) {
  return Object.fromEntries(
    Object.entries(update).filter(([, value]) => value !== undefined),
  ) as Partial<ConnectionProfileDraftState>;
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function MetadataCatalogEditor({
  context,
  metadataSetsState,
  metadataState,
  reloadMetadataSets,
  toWorkbenchCommand,
}: {
  context: WorkbenchEditorContext;
  metadataSetsState: LoadState<Awaited<ReturnType<typeof listMetadataSets>>>;
  metadataState: MetadataCatalogState;
  reloadMetadataSets: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}) {
  if (metadataSetsState.status !== "ready") {
    return <ActivityStatus label="metadata sets" state={metadataSetsState} />;
  }

  const setId = parseMetadataSetId(context.selection.nodeId);
  if (!setId) {
    return (
      <MetadataRootEditor
        dispatchCommand={context.dispatchCommand}
        reloadMetadataSets={reloadMetadataSets}
        toWorkbenchCommand={toWorkbenchCommand}
      />
    );
  }

  const registry = createSurfaceRegistry(
    createMetadataCatalogSurfaceDefinitions(metadataState, setId),
  );
  const surfaceId = context.selection.nodeId?.startsWith("metadataSet:")
    ? "metadataSet.graph"
    : "metadataSet.objectsTable";

  return (
    <EditorSurfaceHost
      onCommand={(command) =>
        dispatchMetadataSurfaceCommand(
          command,
          context,
          reloadMetadataSets,
          setId,
          toWorkbenchCommand,
        )
      }
      registry={registry}
      surfaceId={surfaceId}
    />
  );
}

function MetadataRootEditor({
  dispatchCommand,
  reloadMetadataSets,
  toWorkbenchCommand,
}: {
  dispatchCommand: WorkbenchEditorContext["dispatchCommand"];
  reloadMetadataSets: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}) {
  const [draft, setDraft] = useState<MetadataSetDraftState>(
    emptyMetadataSetDraft,
  );
  const canCreate = Boolean(draft.name.trim());
  const hasInitialInput = Boolean(
    draft.sqlSchema.trim() && draft.sqlName.trim(),
  );
  const command = toRegisteredWorkbenchCommand(toWorkbenchCommand, {
    disabledReason: canCreate ? undefined : "Metadata set name is required.",
    id: "createMetadataSet",
    label: "Create set",
    run: async () => {
      const created = await createMetadataSet({
        description: draft.description.trim() || undefined,
        displayName: draft.displayName.trim() || undefined,
        name: draft.name.trim(),
      });
      if (hasInitialInput) {
        await replaceMetadataSetInputs(created.id, [
          {
            includeRelatedAccessPaths: draft.includeRelatedAccessPaths,
            includeRelatedDerivedRelations:
              draft.includeRelatedDerivedRelations,
            sqlName: draft.sqlName.trim(),
            sqlSchema: draft.sqlSchema.trim(),
          },
        ]);
      }
      setDraft(emptyMetadataSetDraft);
      reloadMetadataSets();
      return hasInitialInput
        ? "Metadata set created with one import input."
        : "Metadata set created.";
    },
    sourceRegion: "editor.form",
    tone: "primary",
  });
  const definition = useMemo<EditorSurfaceDefinition>(
    () => ({
      actions: [toEditorSurfaceAction(command)],
      description:
        "Create catalog sets and seed IBM i relation inputs before importing metadata.",
      id: "metadataCatalog.root.form",
      kind: "form-details",
      model: {
        data: draft as unknown as Record<string, unknown>,
        fields: [
          { id: "name", label: "Set name", required: true },
          { id: "displayName", label: "Display name" },
          { id: "sqlSchema", label: "Input schema" },
          { id: "sqlName", label: "Input table/view" },
          { id: "description", label: "Description" },
          {
            booleanLabel: "Access paths",
            id: "includeRelatedAccessPaths",
            label: "Access paths",
            type: "boolean",
          },
          {
            booleanLabel: "Derived relations",
            id: "includeRelatedDerivedRelations",
            label: "Derived relations",
            type: "boolean",
          },
        ],
        sections: [
          {
            fieldIds: [
              "name",
              "displayName",
              "sqlSchema",
              "sqlName",
              "description",
              "includeRelatedAccessPaths",
              "includeRelatedDerivedRelations",
            ],
            id: "metadataCatalog.root.section",
            title: "Metadata set",
          },
        ],
      },
      title: "Metadata Catalog",
    }),
    [command, draft],
  );
  const registry = useSingleSurfaceRegistry(definition);

  return (
    <EditorSurfaceHost
      onChange={(change) => applyMetadataDraftChange(change, setDraft)}
      onCommand={(surfaceCommand) => {
        if (surfaceCommand.commandId === command.id) {
          dispatchCommand(command, "editorArea");
        }
      }}
      registry={registry}
      surfaceId={definition.id}
    />
  );
}


function VirtualDatabasesEditor({
  context,
  reloadVirtualDatabases,
  toWorkbenchCommand,
  virtualDatabaseState,
  virtualDatabasesState,
}: {
  context: WorkbenchEditorContext;
  reloadVirtualDatabases: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
  virtualDatabaseState: VirtualDatabaseState;
  virtualDatabasesState: LoadState<
    Awaited<ReturnType<typeof listVirtualDatabases>>
  >;
}) {
  const [draftVirtualDatabaseState, setDraftVirtualDatabaseState] =
    useState<VirtualDatabaseState>(virtualDatabaseState);

  useEffect(() => {
    setDraftVirtualDatabaseState(virtualDatabaseState);
  }, [virtualDatabasesState]);

  if (virtualDatabasesState.status !== "ready") {
    return (
      <ActivityStatus label="virtual databases" state={virtualDatabasesState} />
    );
  }

  const selection = parseVirtualDatabaseSelection(context.selection.nodeId);
  if (!selection) {
    return (
      <VirtualDatabaseRootEditor
        dispatchCommand={context.dispatchCommand}
        reloadVirtualDatabases={reloadVirtualDatabases}
        toWorkbenchCommand={toWorkbenchCommand}
      />
    );
  }

  const registry = createSurfaceRegistry(
    createVirtualDatabaseSurfaceDefinitions(draftVirtualDatabaseState, selection),
  );

  return (
    <EditorSurfaceHost
      onChange={(change) =>
        applyVirtualDatabaseSurfaceChange(change, selection, setDraftVirtualDatabaseState)
      }
      onCommand={(command) =>
        dispatchVirtualDatabaseSurfaceCommand(command, context, toWorkbenchCommand, reloadVirtualDatabases)
      }
      onSecondarySelect={context.onSecondarySelect}
      registry={registry}
      surfaceId={getDefaultVirtualDatabaseVariant(selection)}
    />
  );
}

function applyVirtualDatabaseSurfaceChange(
  change: EditorSurfaceChange,
  selection: VirtualDatabaseSelection,
  setDraftVirtualDatabaseState: Dispatch<SetStateAction<VirtualDatabaseState>>,
) {
  if (change.kind !== "code.documentChanged") {
    return;
  }

  const document = typeof change.value === "string" ? change.value : "";

  setDraftVirtualDatabaseState((state) => {
    if (selection.kind === "l2Object" && change.surfaceId === "l2Object.sql") {
      return {
        ...state,
        l2Objects: state.l2Objects.map((object) =>
          object.id === selection.l2ObjectId ? { ...object, sql: document } : object,
        ),
      };
    }

    if (selection.kind === "l3SavedQuery" && change.surfaceId === "l3SavedQuery.sql") {
      return {
        ...state,
        l3SavedQueries: state.l3SavedQueries.map((query) =>
          query.id === selection.l3SavedQueryId ? { ...query, sql: document } : query,
        ),
      };
    }

    return state;
  });
}

function VirtualDatabaseRootEditor({
  dispatchCommand,
  reloadVirtualDatabases,
  toWorkbenchCommand,
}: {
  dispatchCommand: WorkbenchEditorContext["dispatchCommand"];
  reloadVirtualDatabases: () => void;
  toWorkbenchCommand: ToWorkbenchCommand;
}) {
  const [draft, setDraft] = useState<VirtualDatabaseDraftState>(
    emptyVirtualDatabaseDraft,
  );
  const canCreate = Boolean(draft.name.trim());
  const command = toRegisteredWorkbenchCommand(toWorkbenchCommand, {
    disabledReason: canCreate
      ? undefined
      : "Virtual database name is required.",
    id: "commands.ibmi.vdb.create",
    label: "Create VDB",
    run: async () => {
      await createVirtualDatabase({
        description: draft.description.trim() || undefined,
        displayName: draft.displayName.trim() || undefined,
        name: draft.name.trim(),
      });
      setDraft(emptyVirtualDatabaseDraft);
      reloadVirtualDatabases();
      return "Virtual database created.";
    },
    sourceRegion: "editor.form",
    tone: "primary",
  });
  const definition = useMemo<EditorSurfaceDefinition>(
    () => ({
      actions: [toEditorSurfaceAction(command)],
      description:
        "Create VDB workspaces for L1/L2/L3 authoring, validation, compilation, and publication.",
      id: "virtualDatabases.root.form",
      kind: "form-details",
      model: {
        data: draft as unknown as Record<string, unknown>,
        fields: [
          { id: "name", label: "Database name", required: true },
          { id: "displayName", label: "Display name" },
          { id: "description", label: "Description" },
        ],
        sections: [
          {
            fieldIds: ["name", "displayName", "description"],
            id: "virtualDatabases.root.section",
            title: "Virtual database",
          },
        ],
      },
      title: "Virtual Databases",
    }),
    [command, draft],
  );
  const registry = useSingleSurfaceRegistry(definition);

  return (
    <EditorSurfaceHost
      onChange={(change) => applyVirtualDatabaseDraftChange(change, setDraft)}
      onCommand={(surfaceCommand) => {
        if (surfaceCommand.commandId === command.id) {
          dispatchCommand(command, "editorArea");
        }
      }}
      registry={registry}
      surfaceId={definition.id}
    />
  );
}


function buildConnectionProfileHandlers(
  profile: ConnectionProfileView,
  reloadProfiles: () => void,
  onConnectionOperation: (operation: ConnectionCheckResult) => void,
) {
  return {
    connectConnectionProfile: async () => {
      const result = await connectConnectionProfile(profile.id);
      onConnectionOperation(result.operation);
      reloadProfiles();
      return result.operation.message;
    },
    deleteConnectionProfile: async () => {
      await deleteConnectionProfile(profile.id);
      reloadProfiles();
      return "Connection profile deleted.";
    },
    disconnectConnectionProfile: async () => {
      await disconnectConnectionProfile();
      reloadProfiles();
      return "Runtime connection disconnected.";
    },
    'commands.ibmi.connection.test': async () => {
      const result = await testConnectionProfile(profile.id);
      onConnectionOperation(result);
      return result.message;
    },
  };
}

function buildMetadataContextCommands(
  nodeId: string,
  reloadMetadataSets: () => void,
  toWorkbenchCommand: ToWorkbenchCommand,
): WorkbenchCommand[] {
  const setId = parseMetadataSetId(nodeId);

  return [
    toRegisteredWorkbenchCommand(toWorkbenchCommand, {
      disabledReason: setId
        ? undefined
        : "Select a metadata set before importing metadata.",
      id: "commands.ibmi.metadata.import",
      label: "Import metadata",
      run: setId
        ? async () => {
            await importMetadataSet(setId);
            reloadMetadataSets();
            return "Metadata import requested.";
          }
        : undefined,
      sourceRegion: "explorer.contextMenu",
      tone: "primary",
    }),
  ];
}


function buildVirtualDatabaseContextCommands(): WorkbenchCommand[] {
  return [];
}


function toWorkbenchTreeNodes(
  nodes: TreeNode[],
  getCommands: (nodeId: string) => WorkbenchCommand[],
): WorkbenchTreeNode[] {
  return nodes.map((node) => ({
    children: node.children
      ? toWorkbenchTreeNodes(node.children, getCommands)
      : undefined,
    commands: getCommands(node.id),
    disabled: node.disabled,
    id: node.id,
    label: typeof node.label === "string" ? node.label : node.id,
  }));
}

function dispatchMetadataSurfaceCommand(
  command: EditorSurfaceCommand,
  context: WorkbenchEditorContext,
  reloadMetadataSets: () => void,
  setId: string,
  toWorkbenchCommand: ToWorkbenchCommand,
) {
  const descriptor = toMetadataSurfaceCommandDescriptor(command, setId, reloadMetadataSets);
  if (!descriptor) {
    return;
  }

  context.dispatchCommand(
    toRegisteredWorkbenchCommand(toWorkbenchCommand, descriptor),
    "editorArea",
  );
}

function dispatchVirtualDatabaseSurfaceCommand(
  command: EditorSurfaceCommand,
  context: WorkbenchEditorContext,
  toWorkbenchCommand: ToWorkbenchCommand,
  reloadVirtualDatabases: () => void,
) {
  const descriptor = toVirtualDatabaseSurfaceCommandDescriptor(command, reloadVirtualDatabases);
  if (!descriptor) {
    return;
  }

  context.dispatchCommand(
    toRegisteredWorkbenchCommand(toWorkbenchCommand, descriptor),
    "editorArea",
  );
}

function toMetadataSurfaceCommandDescriptor(
  command: EditorSurfaceCommand,
  setId: string,
  reloadMetadataSets: () => void,
): LeumitCommandDescriptorInput | null {
  switch (command.commandId) {
    case "commands.ibmi.metadata.import":
      return {
        id: "commands.ibmi.metadata.import",
        label: "Import metadata",
        run: async () => {
          await importMetadataSet(setId);
          reloadMetadataSets();
          return "Metadata import requested.";
        },
        sourceRegion: "editor.commandBar",
        tone: "primary",
      };
    case "addInputSqlName":
      return disabledSurfaceCommand("addInputSqlName", "Add input SQL name");
    case "createSchemaNamespace":
      return disabledSurfaceCommand("createSchemaNamespace", "New namespace");
    case "createMetadataObject":
      return disabledSurfaceCommand("createMetadataObject", "New object");
    case "refreshMetadata":
      return {
        id: "refreshMetadata",
        label: "Refresh metadata",
        run: () => {
          reloadMetadataSets();
          return "Refreshing metadata catalog sets.";
        },
        sourceRegion: "editor.commandBar",
      };
    default:
      return null;
  }
}

function toVirtualDatabaseSurfaceCommandDescriptor(
  command: EditorSurfaceCommand,
  reloadVirtualDatabases: () => void,
): LeumitCommandDescriptorInput | null {
  switch (command.commandId) {
    case "cloneVirtualDatabase":
      return disabledSurfaceCommand("cloneVirtualDatabase", "Clone");
    case "copyAvaticaUrl":
      return disabledSurfaceCommand("copyAvaticaUrl", "Copy Avatica URL");
    case "commands.ibmi.vdb.compileSnapshot":
      return disabledSurfaceCommand("commands.ibmi.vdb.compileSnapshot", "Compile", "primary");
    case "publishVirtualDatabase":
      return disabledSurfaceCommand("publishVirtualDatabase", "Publish");
    case "commands.ibmi.vdb.saveState":
      return backendSurfaceCommand(command, "Save state", "apply");
    case "restoreState":
      return disabledSurfaceCommand("restoreState", "Restore state");
    case "commands.ibmi.vdb.delete":
      return disabledSurfaceCommand("commands.ibmi.vdb.delete", "Delete", "danger");
    case "saveL1Mapping":
      return disabledSurfaceCommand("saveL1Mapping", "Save mapping", "primary");
    case "previewVirtualDatabaseObject200":
      return disabledSurfaceCommand("previewVirtualDatabaseObject200", "Preview 200", "primary");
    case "commands.ibmi.sqlView.previewQuery":
      return backendSurfaceCommand(command, "Preview 200", "preview", "primary");
    case "discoverL1FieldRanges":
      return disabledSurfaceCommand("discoverL1FieldRanges", "Discover ranges");
    case "deleteL1Mapping":
      return disabledSurfaceCommand("deleteL1Mapping", "Delete mapping", "danger");
    case "createL2Object":
      return disabledSurfaceCommand("createL2Object", "Create L2 object");
    case "createL3SavedQuery":
      return disabledSurfaceCommand("createL3SavedQuery", "Create L3 saved query");
    case "addL2Field":
      return disabledSurfaceCommand("addL2Field", "Add field");
    case "deleteL2Field":
      return disabledSurfaceCommand("deleteL2Field", "Delete selected", "danger");
    case "commands.ibmi.graph.open":
      return backendSurfaceCommand(command, "Open graph", "preview");
    case "commands.ibmi.graph.saveLayout":
      return backendSurfaceCommand(command, "Save layout", "apply");
    case "commands.ibmi.graph.resetLayout":
      return backendSurfaceCommand(command, "Reset layout", "apply");
    case "commands.ibmi.graph.validate":
      return backendSurfaceCommand(command, "Validate graph", "preview");
    case "commands.ibmi.graph.autoArrange":
      return backendSurfaceCommand(command, "Auto arrange", "preview");
    case "commands.ibmi.graph.autoArrangeSchema":
      return backendSurfaceCommand(command, "Auto arrange schema", "preview");
    case "commands.ibmi.sqlView.openDefinition":
      return backendSurfaceCommand(command, "Open SQL", "preview");
    case "addL2Input":
      return disabledSurfaceCommand("addL2Input", "Add input");
    case "commands.ibmi.relationship.create":
      return backendSurfaceCommand(command, "Create join edge", "apply");
    case "commands.ibmi.sqlView.save":
      return backendSurfaceCommand(command, "Save", "apply", "primary", reloadVirtualDatabases);
    case "formatL2Sql":
      return disabledSurfaceCommand("formatL2Sql", "Format SQL");
    case "formatL3Sql":
      return disabledSurfaceCommand("formatL3Sql", "Format SQL");
    default:
      return null;
  }
}

function backendSurfaceCommand(
  command: EditorSurfaceCommand,
  label: string,
  kind: "apply" | "preview",
  tone: LeumitCommandDescriptorInput["tone"] = "default",
  afterRun?: () => void,
): LeumitCommandDescriptorInput {
  return {
    id: command.commandId,
    label,
    run: async () => {
      const result = await dispatchLeumitCommand({
        commandId: command.commandId,
        kind,
        payload: command.payload ?? {},
        source: "frontend.virtualDatabases.surface",
      });
      afterRun?.();
      return result.message;
    },
    sourceRegion: "editor.commandBar",
    tone,
  };
}

function disabledSurfaceCommand(
  id: LeumitCommandDescriptorInput["id"],
  label: string,
  tone: LeumitCommandDescriptorInput["tone"] = "default",
): LeumitCommandDescriptorInput {
  return {
    disabledReason: "Command is inactive for the selected surface.",
    id,
    label,
    sourceRegion: "editor.commandBar",
    tone,
  };
}


function buildConnectionPanelTabs(
  feedback: LeumitCommandFeedback | null,
  connectionOperationLog: ConnectionCheckResult[],
): WorkbenchPanelTab[] {
  const feedbackTab: WorkbenchPanelTab = {
    content: feedback ? (
      <p data-command-ref={feedback.commandId}>{feedback.message}</p>
    ) : (
      <p>No command feedback yet.</p>
    ),
    id: "panel.commandFeedback",
    label: "Command Feedback",
  };

  const connectionLogTab: WorkbenchPanelTab = {
    content: <ConnectionLogPanel operations={connectionOperationLog} />,
    id: "panel.connectionLog",
    label: "Connection Log",
  };

  return [feedbackTab, connectionLogTab];
}

function toWorkbenchPanelTab(
  tab: ProductVirtualDatabasePanelTab,
): WorkbenchPanelTab {
  return {
    content: (
      <section aria-label={tab.label}>
        <p>{tab.errorMessage ?? tab.statusLine}</p>
      </section>
    ),
    id: tab.id,
    label: tab.label,
  };
}

function CommandFeedbackOverlay({
  feedback,
}: {
  feedback: LeumitCommandFeedback | null;
}) {
  if (!feedback) {
    return null;
  }

  return (
    <div
      className={`productCommandFeedback productCommandFeedback--${feedback.tone}`}
      data-command-ref={feedback.commandId}
      data-testid="product.commandFeedback"
      role={feedback.tone === "error" ? "alert" : "status"}
    >
      {feedback.message}
    </div>
  );
}

function toConnectionOperationDialogModel(
  operation: ConnectionCheckResult | null,
): ShellOperationDialogModel | null {
  if (!operation) {
    return null;
  }

  return {
    actionLabel: `IBM i ${operation.action.toLowerCase()} operation`,
    closePolicy: "blocked-while-running",
    description: operation.errorCode ?? undefined,
    diagnosticsTarget: operation.diagnosticsTarget ?? undefined,
    facts: [
      { label: "Host", value: operation.host },
      { label: "Default schema", value: operation.defaultSchema },
      { label: "IBM i user", value: operation.ibmiUsername },
      { label: "TLS", value: operation.tlsEnabled ? "enabled" : "disabled" },
      { label: "Effective JDBC URL", value: operation.effectiveJdbcUrl },
      { label: "Elapsed", value: `${operation.elapsedMs}ms` },
    ],
    id: operation.operationId,
    logs: operation.logs.map((log, index) => ({
      id: `${operation.operationId}-log-${index}`,
      level: log.level,
      message: log.message,
      source: log.source,
    })),
    message: operation.message,
    progressLabel: `${operation.action} ${operation.profileName}`,
    properties: [
      {
        entries: operation.effectiveJdbcProperties,
        id: "effectiveJdbcProperties",
        title: "Effective JDBC properties",
      },
    ],
    status: operation.status,
    steps: operation.steps.map((step) => ({
      elapsedMs: step.elapsedMs,
      id: `${step.phase}-${step.startedAt}`,
      message: step.message,
      phase: step.phase,
      status: step.status,
    })),
    testId: "dialog.ibmi.connect.progress",
    title: `${operation.action} · ${operation.profileName}`,
    tone: operation.success ? "success" : "error",
  };
}

function ConnectionLogPanel({
  operations,
}: {
  operations: ConnectionCheckResult[];
}) {
  return (
    <section aria-label="Connection Log" className="connectionLogPanel">
      {operations.length === 0 ? (
        <p>No connection operations recorded yet.</p>
      ) : (
        <div className="connectionLogPanel__list" role="list">
          {operations.map((operation) => (
            <div key={operation.operationId} role="listitem">
              <strong>
                {operation.action} {operation.profileName}
              </strong>
              <span>
                {" "}
                — {operation.status} — {operation.message}
              </span>
              <code>{operation.effectiveJdbcUrl}</code>
              {operation.logs.length ? (
                <pre>
                  {operation.logs
                    .map((log) => `[${log.level}] ${log.message}`)
                    .join("\n")}
                </pre>
              ) : null}
            </div>
          ))}
        </div>
      )}
    </section>
  );
}

function ActivityStatus<T>({
  label,
  state,
}: {
  label: string;
  state: Exclude<LoadState<T>, { status: "ready" }>;
}) {
  if (state.status === "error") {
    return (
      <section className="activityState" role="alert">
        <h2>Could not load {label}</h2>
        <p>{state.message}</p>
      </section>
    );
  }

  return (
    <section className="activityState" aria-live="polite">
      <h2>Loading {label}</h2>
    </section>
  );
}

function useAsyncResource<T>(loader: () => Promise<T>): {
  reload: () => void;
  state: LoadState<T>;
} {
  const [state, setState] = useState<LoadState<T>>({ status: "loading" });
  const [version, setVersion] = useState(0);
  const reload = useCallback(() => setVersion((current) => current + 1), []);

  useEffect(() => {
    let isMounted = true;

    async function load() {
      setState({ status: "loading" });
      try {
        const data = await loader();
        if (isMounted) {
          setState({ data, status: "ready" });
        }
      } catch (error) {
        if (isMounted) {
          setState({
            message: error instanceof Error ? error.message : "Request failed",
            status: "error",
          });
        }
      }
    }

    void load();

    return () => {
      isMounted = false;
    };
  }, [loader, version]);

  return { reload, state };
}

function emptyMetadataState(
  currentUser: AuthenticatedUser,
): MetadataCatalogState {
  return {
    activeConnectionId: null,
    currentUserId: currentUser.id,
    isCurrentUserAdmin: currentUser.admin,
    metadataSets: [],
    objects: [],
    relationships: [],
    schemaNamespaces: [],
  };
}

function toVirtualDatabasePanelState(
  state: LoadState<Awaited<ReturnType<typeof listVirtualDatabases>>>,
  currentUser: AuthenticatedUser,
): VirtualDatabaseState {
  return state.status === "ready"
    ? toVirtualDatabaseState(state.data, currentUser)
    : {
        activeRuntimeConnectionId: null,
        currentUserId: currentUser.id,
        isCurrentUserAdmin: currentUser.admin,
        l1Objects: [],
        l2Objects: [],
        l3SavedQueries: [],
        schemaNamespaces: [],
        virtualDatabases: [],
      };
}

function parseConnectionProfileId(
  nodeId: string | null | undefined,
): string | null {
  return nodeId?.startsWith("connectionProfile:") ? nodeId.split(":")[1] : null;
}

function parseMetadataSetId(nodeId: string | null | undefined): string | null {
  if (!nodeId) {
    return null;
  }

  if (
    nodeId.startsWith("metadataSet:") ||
    nodeId.startsWith("schemaNamespace:") ||
    nodeId.startsWith("importedObject:")
  ) {
    return nodeId.split(":")[1] ?? null;
  }

  return null;
}


function parseVirtualDatabaseSelection(
  nodeId: string | null | undefined,
): VirtualDatabaseSelection | null {
  if (!nodeId) {
    return null;
  }

  const [kind, virtualDatabaseId, namespaceId, objectId] = nodeId.split(":");

  switch (kind) {
    case "virtualDatabase":
      return { kind, virtualDatabaseId };
    case "l1Object":
      return { kind, l1ObjectId: namespaceId, virtualDatabaseId };
    case "vdbSchemaNamespace":
      return { kind, namespaceId, virtualDatabaseId };
    case "l2Object":
      return { kind, l2ObjectId: objectId, namespaceId, virtualDatabaseId };
    case "l3SavedQuery":
      return { kind, l3SavedQueryId: objectId, namespaceId, virtualDatabaseId };
    default:
      return null;
  }
}
