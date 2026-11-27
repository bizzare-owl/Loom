package com.github.bizzareowl.loom.integrations.config;

import java.util.Map;

public record IntegrationBodyField(
        String name,
        DataFieldType type,
        Map<String, IntegrationBodyField> fields,
        String value
) {
}
