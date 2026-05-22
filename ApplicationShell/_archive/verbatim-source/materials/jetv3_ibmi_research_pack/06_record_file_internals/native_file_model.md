# IBM i Native File Model for JETv3

## Physical file

Stores records. May have one or more members. Has externally described record formats when created from DDS/SQL DDL; may be program-described.

## Logical file

A native access path over one or more physical files. Can select, omit, join, project, reorder, or key records. Do not model it as merely a table alias.

## Member

A named data partition inside a file. Legacy systems may use members heavily. Any browse/query UI must make member selection explicit where relevant.

## Record format

Runtime layout for a record. Native programs depend on the record format and format level ID.

## Format level ID

Compatibility identifier. Use it for drift detection and for explaining why a legacy program may break after a file change.

## Access path/key

Keyed native access is core to record-level processing. Show key field order, ascending/descending direction where known, select/omit, and based-on files.
