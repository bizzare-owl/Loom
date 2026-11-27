package com.github.bizzareowl.loom.integrations.config;

import java.util.Map;

public record IntegrationBody(Map<String, IntegrationBodyField> fields) {
}
