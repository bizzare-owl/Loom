package com.github.bizzareowl.loom.integrations.pipeline.accessor;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;

public class CanonicalDataAccessor {

    private final Object jsonDocument;

    public CanonicalDataAccessor(String json) {
        jsonDocument = Configuration.defaultConfiguration().jsonProvider().parse(json);
    }

    public String getByJsonPath(String jsonPath) {
        if (!JsonPath.isPathDefinite(jsonPath)) {
            throw new IndefiniteJsonPathException("Specified Json path '" + jsonPath + "'must be definite to get single value");
        }

        return JsonPath.read(jsonDocument, jsonPath);
    }

}
