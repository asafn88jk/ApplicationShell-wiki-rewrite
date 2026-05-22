package com.leumitdb.catalog;

import com.leumitdb.ibmi.runtime.ActiveRuntimeConnectionState;

public interface MetadataImportSource {

    DiscoveredRelation discoverRelation(ActiveRuntimeConnectionState activeRuntime, MetadataSetInputRow input);
}
