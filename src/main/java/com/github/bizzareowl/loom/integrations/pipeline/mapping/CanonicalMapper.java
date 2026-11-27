package com.github.bizzareowl.loom.integrations.pipeline.mapping;

import com.github.bizzareowl.loom.integrations.config.CanonicalData;
import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;

import java.util.Map;

public class CanonicalMapper {

    private final CanonicalData canonicalDataConfiguration;

    public CanonicalMapper(CanonicalData canonicalDataConfiguration) {
        this.canonicalDataConfiguration = canonicalDataConfiguration;
    }

    public CanonicalDataAccessor mapRawDataToAccessor(Map<String, Object> rawData) {
        return null;
    }

}
