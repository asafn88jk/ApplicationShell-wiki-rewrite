package com.leumitdb.commands;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class CommandContractRegistry {

    private static final Set<String> CANONICAL_COMMAND_IDS = new LinkedHashSet<>(List.of(
            "commands.ibmi.column.open",
            "commands.ibmi.column.suggestFunction",
            "commands.ibmi.column.suggestMapping",
            "commands.ibmi.column.updateMapping",
            "commands.ibmi.column.validate",
            "commands.ibmi.connection.test",
            "commands.ibmi.graph.autoArrange",
            "commands.ibmi.graph.autoArrangeSchema",
            "commands.ibmi.graph.focusObject",
            "commands.ibmi.graph.open",
            "commands.ibmi.graph.resetLayout",
            "commands.ibmi.graph.saveLayout",
            "commands.ibmi.graph.validate",
            "commands.ibmi.metadata.import",
            "commands.ibmi.metadata.openSnapshot",
            "commands.ibmi.metadata.validateSnapshot",
            "commands.ibmi.relationship.create",
            "commands.ibmi.relationship.delete",
            "commands.ibmi.relationship.open",
            "commands.ibmi.relationship.update",
            "commands.ibmi.relationship.validate",
            "commands.ibmi.schema.create",
            "commands.ibmi.schema.delete",
            "commands.ibmi.schema.open",
            "commands.ibmi.schema.rename",
            "commands.ibmi.schema.setColor",
            "commands.ibmi.schema.validate",
            "commands.ibmi.sourceField.open",
            "commands.ibmi.sqlObject.open",
            "commands.ibmi.sqlView.create",
            "commands.ibmi.sqlView.delete",
            "commands.ibmi.sqlView.explain",
            "commands.ibmi.sqlView.moveToSchema",
            "commands.ibmi.sqlView.openDefinition",
            "commands.ibmi.sqlView.previewQuery",
            "commands.ibmi.sqlView.rename",
            "commands.ibmi.sqlView.save",
            "commands.ibmi.sqlView.validate",
            "commands.ibmi.vdb.activateSnapshot",
            "commands.ibmi.vdb.compileSnapshot",
            "commands.ibmi.vdb.create",
            "commands.ibmi.vdb.delete",
            "commands.ibmi.vdb.open",
            "commands.ibmi.vdb.rename",
            "commands.ibmi.vdb.saveState",
            "commands.ibmi.vdb.validateWorkingState"
    ));

    private static final Set<String> LOCAL_COMMAND_IDS = new LinkedHashSet<>(List.of(
            "login",
            "logout",
            "createUser",
            "updateUser",
            "deleteUser",
            "createConnectionProfile",
            "updateConnectionProfile",
            "deleteConnectionProfile",
            "connectConnectionProfile",
            "disconnectConnectionProfile",
            "createMetadataSet",
            "updateMetadataSet",
            "deleteMetadataSet",
            "cloneMetadataSet",
            "addInputSqlName",
            "removeInputSqlName",
            "refreshMetadata",
            "createSchemaNamespace",
            "updateSchemaNamespace",
            "deleteSchemaNamespace",
            "assignToSchemaNamespace",
            "createL0Relationship",
            "updateL0Relationship",
            "deleteL0Relationship",
            "validateMetadataSet",
            "cloneVirtualDatabase",
            "addFromGlobalMetadataSet",
            "saveFieldMappings",
            "createL1Mapping",
            "saveL1Mapping",
            "deleteL1Mapping",
            "discoverL1FieldRanges",
            "previewVirtualDatabaseObject200",
            "createL2Object",
            "saveL2Object",
            "deleteL2Object",
            "createL3SavedQuery",
            "saveL3SavedQuery",
            "deleteL3SavedQuery",
            "previewProposal",
            "applyProposal",
            "discardProposal",
            "startHandoff",
            "cancelHandoff",
            "restoreState",
            "createFunctionPack",
            "saveFunctionSource",
            "compileFunctionPack",
            "publishFunctionPack",
            "retireFunctionPack",
            "startAvaticaServer",
            "stopAvaticaServer",
            "activateCompiledSchema",
            "deleteSavedState"
    ));

    private static final Set<String> COMMAND_IDS = new LinkedHashSet<>();

    static {
        COMMAND_IDS.addAll(CANONICAL_COMMAND_IDS);
        COMMAND_IDS.addAll(LOCAL_COMMAND_IDS);
    }

    public boolean contains(String commandId) {
        return COMMAND_IDS.contains(commandId);
    }

    public boolean isCanonical(String commandId) {
        return CANONICAL_COMMAND_IDS.contains(commandId);
    }

    public Set<String> commandIds() {
        return Set.copyOf(COMMAND_IDS);
    }

    public Set<String> canonicalCommandIds() {
        return Set.copyOf(CANONICAL_COMMAND_IDS);
    }
}
