# Source Index

This source index is intentionally link-oriented. It avoids vendoring complete external documents.


## Primary source set

### Apache Calcite
- Calcite overview/docs: https://calcite.apache.org/docs/
- Calcite model docs: https://calcite.apache.org/docs/model.html
- Calcite adapter docs: https://calcite.apache.org/docs/adapter.html
- `Schema`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Schema.html
- `SchemaPlus`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/SchemaPlus.html
- `SchemaFactory`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/SchemaFactory.html
- `Table`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Table.html
- `ScannableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/ScannableTable.html
- `FilterableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/FilterableTable.html
- `ProjectableFilterableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/ProjectableFilterableTable.html
- `TranslatableTable`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/TranslatableTable.html
- `Statistic`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Statistic.html
- `Statistics`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Statistics.html
- `RelCollation`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/RelCollation.html
- `RelReferentialConstraint`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/RelReferentialConstraint.html
- `SqlValidator`: https://calcite.apache.org/javadocAggregate/org/apache/calcite/sql/validate/SqlValidator.html

### Apache Calcite Avatica
- Avatica overview: https://calcite.apache.org/avatica/
- Avatica client reference: https://calcite.apache.org/avatica/docs/client_reference.html
- Avatica server reference: https://calcite.apache.org/avatica/docs/server_reference.html
- Avatica `Meta`: https://calcite.apache.org/avatica/javadocAggregate/org/apache/calcite/avatica/Meta.html
- Avatica `JdbcMeta`: https://calcite.apache.org/avatica/javadocAggregate/org/apache/calcite/avatica/jdbc/JdbcMeta.html
- Avatica remote JDBC driver: https://calcite.apache.org/avatica/docs/client_reference.html

### Apache Arrow / Arrow Flight SQL
- Flight SQL specification: https://arrow.apache.org/docs/format/FlightSql.html
- Arrow Java Flight SQL docs: https://arrow.apache.org/java/main/flight_sql.html
- Arrow Java Flight SQL JDBC driver: https://arrow.apache.org/java/main/flight_sql_jdbc_driver.html
- Arrow ADBC overview: https://arrow.apache.org/adbc/

### IBM i
- IBM i SQL catalog services index: https://www.ibm.com/docs/en/i/7.5.0?topic=database-catalog-views
- `QSYS2.SYSFILES`: https://www.ibm.com/docs/en/i/7.5.0?topic=services-sysfiles-view
- `QSYS2.SYSTABLES`: https://www.ibm.com/docs/en/i/7.5.0?topic=services-systables-view
- `QSYS2.SYSCOLUMNS2`: https://www.ibm.com/docs/en/i/7.5.0?topic=services-syscolumns2-view
- `QSYS2.SYSINDEXES`: https://www.ibm.com/docs/en/i/7.5.0?topic=views-sysindexes
- `QSYS2.SYSKEYS`: https://www.ibm.com/docs/en/i/7.5.0?topic=views-syskeys
- `QSYS2.SYSKEYCST`: https://www.ibm.com/docs/en/i/7.5.0?topic=views-syskeycst
- DDS database files overview: https://www.ibm.com/docs/en/i/7.5.0?topic=files-database
- DDS physical files: https://www.ibm.com/docs/en/i/7.5.0?topic=files-physical
- DDS logical files: https://www.ibm.com/docs/en/i/7.5.0?topic=files-logical
- Display File Field Description / QDBRTVFD API entry point: https://www.ibm.com/docs/en/i/7.5.0?topic=ssw_ibm_i_75/apis/qdbrtvfd.htm


## Source use by pack topic

| Topic | Sources |
|---|---|
| Calcite model/runtime | Calcite docs, model docs, adapter docs, `Schema`, `SchemaFactory`, `Table`, table variants |
| Calcite planner metadata | `Statistic`, `Statistics`, `RelCollation`, `RelReferentialConstraint` |
| Avatica metadata | Avatica docs, `Meta`, `JdbcMeta`, client/server references |
| AFSQL future | Flight SQL spec, Arrow Java Flight SQL docs, JDBC driver docs, ADBC overview |
| IBM i DDS | DDS database/physical/logical files docs, QDBRTVFD API |
| IBM i catalog views | `SYSFILES`, `SYSTABLES`, `SYSCOLUMNS2`, `SYSINDEXES`, `SYSKEYS`, `SYSKEYCST` |

## Verification note

Before implementation, fetch the exact versioned Javadocs that match the selected Calcite/Avatica dependencies. This pack uses stable API names, but constructor/method signatures must be checked against the pinned artifact versions.
