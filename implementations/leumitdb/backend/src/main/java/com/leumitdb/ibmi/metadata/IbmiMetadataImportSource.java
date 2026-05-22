package com.leumitdb.ibmi.metadata;

import com.leumitdb.catalog.DiscoveredRelation;
import com.leumitdb.catalog.MetadataCatalogException;
import com.leumitdb.catalog.MetadataImportSource;
import com.leumitdb.catalog.MetadataSetInputRow;
import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionState;
import java.sql.Connection;
import java.sql.SQLException;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Primary
@Component
class IbmiMetadataImportSource implements MetadataImportSource {

    private final Jt400MetadataConnectionFactory connectionFactory;
    private final L0MetadataImportService importService;

    IbmiMetadataImportSource(
            Jt400MetadataConnectionFactory connectionFactory,
            L0MetadataImportService importService) {
        this.connectionFactory = connectionFactory;
        this.importService = importService;
    }

    @Override
    public DiscoveredRelation discoverRelation(ActiveRuntimeConnectionState activeRuntime, MetadataSetInputRow input) {
        try (Connection connection = connectionFactory.open(activeRuntime)) {
            L0ImportResult result = importService.importInput(connection, toInput(input), toOptions(input));
            if (result.status() != L0ImportStatus.IMPORTED || result.discoveredMetadata() == null) {
                throw MetadataCatalogException.ibmiImportRejected(result.diagnosticCode(), result.message());
            }
            DiscoveredMetadata discovered = result.discoveredMetadata();
            return new DiscoveredRelation(
                    discovered.relationName().schema(),
                    discovered.relationName().name(),
                    discovered.relationKind(),
                    discovered.sourceKind(),
                    discovered.nativeType(),
                    discovered.sqlObjectType(),
                    discovered.tableType(),
                    discovered.fingerprint());
        } catch (SQLException exception) {
            throw MetadataCatalogException.ibmiDiscoveryFailed(input.sqlSchema(), input.sqlName(), exception);
        } catch (IllegalStateException exception) {
            throw MetadataCatalogException.ibmiDiscoveryFailed(input.sqlSchema(), input.sqlName(), exception);
        }
    }

    private static MetadataInput toInput(MetadataSetInputRow input) {
        return new MetadataInput(input.id(), input.setId(), input.sqlSchema(), input.sqlName());
    }

    private static ImportOptions toOptions(MetadataSetInputRow input) {
        return new ImportOptions(input.includeRelatedAccessPaths(), input.includeRelatedDerivedRelations());
    }
}
