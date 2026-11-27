package com.github.bizzareowl.loom.integrations.pipeline;

import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import com.github.bizzareowl.loom.integrations.pipeline.execution.ExecutorsHolder;
import com.github.bizzareowl.loom.integrations.pipeline.mapping.CanonicalMapper;

import java.util.Map;

public class IntegrationPipeline {

    private String id;
    private String name;

    CanonicalMapper canonicalMapper;
    ExecutorsHolder executorsHolder;

    public <T> void execute(T data, RawDataMapper<T> mapper) {
        execute(mapper.map(data));
    }

    public void execute(Map<String, Object> rawData) {
        CanonicalDataAccessor accessor = canonicalMapper.mapRawDataToAccessor(rawData);
        executorsHolder.execute(accessor);
    }

}
