package com.github.bizzareowl.loom.integrations.pipeline.mapping;

import com.github.bizzareowl.loom.integrations.config.CanonicalData;
import com.github.bizzareowl.loom.integrations.config.CanonicalDataField;
import com.github.bizzareowl.loom.integrations.config.DataFieldType;
import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

/// ### Purpose
/// Mapping request body to {@link CanonicalDataAccessor canonical accessor} instance that can get values from body via JSON Path
@Slf4j
@RequiredArgsConstructor
public class CanonicalMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CanonicalData canonicalDataConfiguration;

    public CanonicalDataAccessor mapRawDataToAccessor(Map<String, Object> rawData) {
        checkIfRequestBodySatisfiesCanonicalDataConfiguration(rawData, canonicalDataConfiguration.fields());
        String requestBodyJson = objectMapper.writeValueAsString(rawData);
        return new CanonicalDataAccessor(requestBodyJson);
    }

    @SuppressWarnings("unchecked")
    private void checkIfRequestBodySatisfiesCanonicalDataConfiguration(Map<String, Object> rawData, Map<String, CanonicalDataField> canonicalDataFields) {
        canonicalDataFields.forEach((fieldName, fieldData) -> {
            if (!rawData.containsKey(fieldName)) {
                throw new InvalidRequestBodyException("Request body must contain field '" + fieldName + "' to satisfy canonical data mapping");
            }

            Object rawDataField = rawData.get(fieldName);
            if (rawDataField instanceof Map && fieldData.type() == DataFieldType.OBJECT) {
                checkIfRequestBodySatisfiesCanonicalDataConfiguration((Map<String, Object>) rawData.get(fieldName), fieldData.fields());
                return;
            }

            if (!(rawDataField instanceof Number && fieldData.type() == DataFieldType.NUMBER ||
                    rawDataField instanceof Boolean && fieldData.type() == DataFieldType.BOOLEAN ||
                    rawDataField instanceof String && fieldData.type() == DataFieldType.STRING)) {
                throw new InvalidRequestBodyException("Field '" + fieldName + "' must have type " + fieldData.type());
            }

        });
    }

}
