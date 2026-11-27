package com.github.bizzareowl.loom.integrations.config;

public record Integration(
        String id,
        String description,
        IntegrationRequest request
) {
}
