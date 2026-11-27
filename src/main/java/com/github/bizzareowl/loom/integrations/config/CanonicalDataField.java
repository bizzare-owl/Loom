package com.github.bizzareowl.loom.integrations.config;

import java.util.Map;

public record CanonicalDataField(String name, DataFieldType type, Map<String, CanonicalDataField> fields) {
}
