// Target DTO shape for frontend/src/api/leumitdb/connectionProfiles.dto.ts
// Generated from schemas in this contract pack.

export type Uuid = string;

export type CreateConnectionProfileRequest = {
  name: string;
  host: string;
  defaultSchema: string;
  tlsEnabled: boolean;
  ibmiUsername: string;
  ibmiPassword: string;
};

export type UpdateConnectionProfileRequest = Partial<Pick<CreateConnectionProfileRequest,
  'host' | 'defaultSchema' | 'tlsEnabled' | 'ibmiUsername' | 'ibmiPassword'
>>;

export type ConnectionProfileView = {
  id: Uuid;
  ownerUserId: Uuid;
  ownerUsername: string;
  name: string;
  host: string;
  defaultSchema: string;
  tlsEnabled: boolean;
  ibmiUsername: string;
  passwordSet: boolean;
  activeRuntimeConnection: boolean;
};

export type ConnectProfileRequest = Record<string, never>;

export type ActiveRuntimeConnectionView = {
  userId: Uuid;
  username?: string;
  connectionProfileId: Uuid;
  connectionProfileName?: string;
};
