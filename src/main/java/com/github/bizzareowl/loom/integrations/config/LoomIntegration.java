package com.github.bizzareowl.loom.integrations.config;

import java.util.Map;

public record LoomIntegration(
        String apiVersion,
        String id,
        String name,
        String description,
        CanonicalData data,
        Map<String, Integration> integrations
) {
}
