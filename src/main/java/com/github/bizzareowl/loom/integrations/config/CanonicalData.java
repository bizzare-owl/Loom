package com.github.bizzareowl.loom.integrations.config;

import java.util.Map;

public record CanonicalData(String description, Map<String, CanonicalDataField> fields) {
}
