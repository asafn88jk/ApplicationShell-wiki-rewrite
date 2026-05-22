# IBM i Connection Profiles

## Data model

```text
UserConnectionProfile
  id: UUID
  ownerUserId: UUID
  displayName: string
  host: string
  port: int
  secureTls: boolean
  ibmiUserName: string
  encryptedSecretRef: string
  jdbcNamingMode: sql|system
  libraryList: string[]
  currentLibrary: string
  ccsidProfile: string
  createdAt
  updatedAt
```

## Identity rule

Connection names are unique per user.

```text
asaf / PUB400 -> uuid-a
dana / PUB400 -> uuid-b
```

The same display name across users is legal. Runtime code always uses UUID.

## Runtime binding

VDB source binding slots resolve to a user-owned connection UUID.

```json
{
  "vdbId": "sales-vdb",
  "bindings": {
    "SALES_SOURCE": "ab3e9c16-0c1d-4d9f-ae63-5cc9f2de1001"
  }
}
```

## JDBC string behavior

Use the Avatica JDBC URL for VDB selection. Pass source connection selection as authenticated JETv3 connection properties.

```text
jdbc:avatica:remote:
url=https://jetv3.example/avatica/vdb/sales-vdb;
serialization=protobuf
```

Client properties:

```properties
jetv3.user=asaf
jetv3.source.SALES_SOURCE=ab3e9c16-0c1d-4d9f-ae63-5cc9f2de1001
```

The server rejects:

```properties
jetv3.source.SALES_SOURCE=PUB400
```

because display names are not globally unique.

## Compatibility validation

Before opening a runtime session:

1. Confirm connection UUID belongs to authenticated user.
2. Confirm VDB source slot exists.
3. Confirm required L0 Catalog version exists.
4. Confirm required libraries are visible to the IBM i user.
5. Confirm required objects exist.
6. Confirm required fields and types match the pinned L0 version.
7. Confirm access paths marked required are visible.
8. Cache result by user, connection UUID, VDB version, and L0 version.
