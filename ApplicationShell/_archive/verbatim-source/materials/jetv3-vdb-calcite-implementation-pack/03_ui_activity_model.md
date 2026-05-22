# UI Activity Model

## Activity 1: Connections

### Explorer

```text
Connections
└─ My IBM i Connections
   ├─ PUB400
   ├─ TS
   └─ HD
```

### Editor panes

- Connection summary.
- Credentials status.
- Library list and naming mode.
- Diagnostics.
- Catalog browser.
- Field/record-format inspector.

### Mandatory commands

- New connection.
- Edit connection.
- Test diagnostics.
- Browse libraries.
- Open in Catalogs.

## Activity 2: Catalogs

### Explorer

```text
Catalogs
├─ Default
│  └─ default-ibmi-l0
├─ Users
│  ├─ Asaf Nahum
│  │  ├─ pub400-orders-l0
│  │  └─ customer-master-l0
│  └─ Dana
│     └─ claims-l0
└─ Admin
   ├─ Pending versions
   └─ Retired versions
```

### Editor panes

- L0 version timeline.
- L0 SQL DDL view.
- Imported object tree.
- Fields/access paths/relationships.
- Validation report.
- VDB impact report.
- Clone panel.

### Mandatory commands

- Create L0 from connection.
- Clone public L0.
- Validate version.
- Publish version.
- Compare versions.
- Admin drop model.

## Activity 3: Calcite

### Explorer

```text
Calcite
├─ My VDBs
│  ├─ private
│  └─ public
├─ Other Visible VDBs
├─ Function Packs
│  ├─ Published
│  └─ Admin drafts
└─ Running VDBs
```

### Editor panes

- VDB settings.
- Source binding slots.
- L0 version pins.
- Function-pack version pins.
- SQL DDL editors for L1/L2/L3.
- Draft validation.
- Draft test execution.
- Runtime/Avatica status.
- JDBC string panel.

### Mandatory commands

- New VDB.
- Validate draft.
- Test draft query.
- Apply draft.
- Start runtime.
- Stop runtime.
- Copy Avatica JDBC URL.
- Upgrade L0 version.
- Upgrade function-pack version.
