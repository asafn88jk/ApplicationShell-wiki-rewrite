package com.leumitdb.api.catalog;

import java.util.List;

public record ReplaceMetadataSetInputsRequest(List<MetadataSetInputRequest> inputs) {}
