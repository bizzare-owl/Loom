package com.github.bizzareowl.loom.integrations.pipeline.execution;

import com.github.bizzareowl.loom.integrations.config.LoomIntegration;
import com.github.bizzareowl.loom.integrations.config.parser.YamlIntegrationConfigParser;
import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import com.github.bizzareowl.loom.integrations.pipeline.mapping.CanonicalMapper;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExecutorTest {

    @Test
    void test() {

        String config = """
                id: example
                name: example
                apiVersion: v0.0.1
                data:
                  fields:
                    field:
                      type: number
                integrations:
                  example:
                    request:
                      url: https://ru.pinterest.com/
                      method: GET
                """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration loomIntegration = parser.parse(new ByteArrayInputStream(config.getBytes(StandardCharsets.UTF_8)));

        Executor executor = new Executor(loomIntegration.integrations().get("example").request());
        executor.execute(new CanonicalMapper(loomIntegration.data()).mapRawDataToAccessor(Map.of("field", 11)));

    }


}