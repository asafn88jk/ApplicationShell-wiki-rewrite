# Identity, Permissions, and Visibility

## User roles

| Role | Capabilities |
|---|---|
| User | Owns connections, creates L0 Catalogs, creates VDBs, uses visible VDBs. |
| Owner | Modifies owned L0 Catalogs and owned VDBs. |
| Admin | Modifies default L0, authors function packs, drops L0 models, overrides VDB administration. |

## VDB rules

| Action | Owner | Other user when public | Admin |
|---|---:|---:|---:|
| List VDB | yes | yes | yes |
| Execute VDB | yes | yes | yes |
| Clone VDB | yes | yes | yes |
| Edit VDB DDL | yes | no | yes |
| Change L0 version pin | yes | no | yes |
| Change function-pack pin | yes | no | yes |
| Apply draft | yes | no | yes |
| Delete VDB | yes | no | yes |
| Change public/private use visibility | yes | no | yes |

## L0 Catalog rules

| Action | Owner | Other user | Admin |
|---|---:|---:|---:|
| List public L0 | yes | yes | yes |
| Use public L0 | yes | yes | yes |
| Clone public L0 | yes | yes | yes |
| Edit own L0 draft | yes | no | yes |
| Publish own L0 version | yes | no | yes |
| Edit default L0 | no | no | yes |
| Drop L0 model | no | no | yes |

## Function-pack rules

| Action | User | Admin |
|---|---:|---:|
| Use published function | yes | yes |
| View public function signature | yes | yes |
| Edit function source | no | yes |
| Compile function pack | no | yes |
| Publish function-pack version | no | yes |
| Retire function-pack version | no | yes |

## API guard rules

- Every mutation endpoint requires owner/admin.
- Every VDB execution endpoint requires use permission.
- Every connection read/mutation endpoint requires owner/admin.
- Connection display names are unique per owner only.
- APIs resolve connection display names to UUIDs before any runtime action.
- APIs never resolve a connection by display name alone.
