package com.github.bizzareowl.loom.integrations.pipeline.mapping;

import com.github.bizzareowl.loom.integrations.config.CanonicalData;
import com.github.bizzareowl.loom.integrations.config.CanonicalDataField;
import com.github.bizzareowl.loom.integrations.config.DataFieldType;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

class CanonicalMapperTest {

    @Test
    void test_for_canonicalMapper() {
        CanonicalMapper canonicalMapper = new CanonicalMapper(new ObjectMapper(), new CanonicalData(
                null, Map.of("fieldObject", new CanonicalDataField(
                        "fieldObject", DataFieldType.OBJECT, Map.of("f1", new CanonicalDataField("f1", DataFieldType.NUMBER, Map.of()))
                ), "fieldNonObject", new CanonicalDataField("fieldNonObject", DataFieldType.BOOLEAN, Map.of())))
        );

        Map<String, Object> rawData = Map.of("fieldObject", Map.of("f1", 12.2), "fieldNonObject", true);

        canonicalMapper.mapRawDataToAccessor(rawData);
    }

}