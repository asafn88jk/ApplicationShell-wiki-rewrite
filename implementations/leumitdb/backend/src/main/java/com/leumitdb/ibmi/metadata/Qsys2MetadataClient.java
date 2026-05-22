package com.leumitdb.ibmi.metadata;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface Qsys2MetadataClient {

    Optional<ResolvedSqlObject> resolveTarget(Connection connection, SqlName sqlName) throws SQLException;

    List<ColumnMetadata> loadColumns(Connection connection, SqlName relationName) throws SQLException;

    List<IndexMetadata> loadSqlIndexesForBase(Connection connection, SqlName baseRelationName) throws SQLException;

    Optional<IndexMetadata> loadSqlIndexByName(Connection connection, SqlName indexName) throws SQLException;

    List<KeyMetadata> loadIndexKeys(Connection connection, SqlName indexName) throws SQLException;

    List<DependencyMetadata> loadViewDependencies(Connection connection, SqlName relationName) throws SQLException;
}
