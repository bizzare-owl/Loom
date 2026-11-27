package com.github.bizzareowl.loom.integrations.pipeline.mapping;

import com.github.bizzareowl.loom.integrations.config.CanonicalData;
import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@RequiredArgsConstructor
public class CanonicalMapper {

    private final ObjectMapper objectMapper;
    private final CanonicalData canonicalDataConfiguration;

    public CanonicalDataAccessor mapRawDataToAccessor(Map<String, Object> rawData) {
        // 1. check the data structure to satisfy configuration
        // 2. map rawdata to JSON
        // 3. instantiate canonical data accessor
        return null;
    }

    /* Difference between canonical data config and actual JSON
     *
     *  fields:
     *       field1:
     *         type: string
     *       field2:
     *         type: number
     *       field3:
     *          type: object
     *          fields:
     *            field1:
     *              type: string
     *            bong:
     *              type: string
     *
     *     CanonicalDataField (name, fields)
     *
     *  {
     *      "field1": "value",
     *      "field2": "value",
     *      "field3": {
     *          "field1": "value",
     *          "bong": "value"
     *      }
     *  }
     *
     */

}
