package com.github.bizzareowl.loom.integrations.pipeline;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class PipelineDispatcher {

    private final Map<String, IntegrationPipeline> pipelinesMap;
    
    public IntegrationPipeline dispatchByName(String name) {
        if (name == null) {
            log.error("Null name of integrations has been passed to dispatching");
            throw new NullPointerException("Should specify not null name of integration");
        }

        return pipelinesMap.get(name);
    }

}
