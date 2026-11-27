package com.github.bizzareowl.loom.integrations.config.parser;

import com.github.bizzareowl.loom.integrations.config.LoomIntegration;

import java.io.InputStream;

public interface IntegrationConfigParser {

    LoomIntegration parse(InputStream inputStream);

}
