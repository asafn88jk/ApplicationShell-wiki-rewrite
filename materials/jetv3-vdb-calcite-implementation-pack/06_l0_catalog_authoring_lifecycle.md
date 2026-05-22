# L0 Catalog Authoring Lifecycle

## L0 model

```text
L0Catalog
  id
  ownerUserId
  displayName
  namespacePath
  visibility: public
  editableByOwner: true
  droppableByAdminOnly: true
  activeVersion
  createdAt
```

```text
L0CatalogVersion
  id
  l0CatalogId
  versionNumber
  status: draft|validated|published|retired
  sourceConnectionSnapshot
  ddlText
  sourceTraceJson
  validationReport
  createdAt
  publishedAt
```

## Default L0

- Namespace path: `Default`.
- Visible to all.
- Editable by admins only.
- Usable by all VDB authors.
- Versioned.

## User-defined L0

- Namespace path: `Users / <display user name>`.
- Always public for use.
- Privately modifiable by owner/admin.
- Clonable by all users.
- Droppable by admin only.
- Versioned.

## Version creation

1. Create draft version from connection import or clone.
2. Generate L0 SQL DDL view.
3. Store source trace JSON.
4. Store access-path and relationship metadata.
5. Validate.
6. Publish.

## L0 DDL view

```sql
CREATE FOREIGN SCHEMA L0_APP
LIBRARY 'com.jetv3.ibmi.calcite.IbmiSchemaFactory'
OPTIONS (
  'l0CatalogId' 'l0-app-orders',
  'l0Version' '4',
  'sourceBinding' 'SALES_SOURCE',
  'library' 'APP'
);
```

## Access paths

Access paths are stored in L0 version metadata and exposed to Calcite table metadata.

DDL view:

```sql
CREATE INDEX L0_APP.ORDPF_AP_CUSTOMER_DATE
ON L0_APP.ORDPF (CUSTNO, ODYY, ODMM, ODDD);
```

Runtime effect:

```text
unique access path -> unique-key metadata and collation metadata
non-unique access path -> collation metadata only
```

## Version compatibility

Publishing a new L0 version never mutates existing VDBs. VDBs pin exact L0 versions. Upgrade is a VDB authoring action.
