package com.github.bizzareowl.loom.integrations.pipeline;

import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class PipelineDispatcher {

    private final Map<String, IntegrationPipeline> pipelinesMap;
    
    public IntegrationPipeline dispatchByName(String name) {
        if (name == null) {
            throw new NullPointerException("Should specify not null name of integration");
        }

        return pipelinesMap.get(name);
    }

}
