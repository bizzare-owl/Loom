package com.github.bizzareowl.loom.integrations.config;

import java.net.URL;
import java.util.Map;

public record IntegrationRequest(
        URL url,
        String httpMethod,
        Map<String, String> headers,
        Map<String, String> params,
        IntegrationBody body
) {
}
