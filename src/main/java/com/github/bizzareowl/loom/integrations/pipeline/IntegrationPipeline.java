package com.github.bizzareowl.loom.integrations.pipeline;

import com.github.bizzareowl.loom.integrations.config.Integration;
import com.github.bizzareowl.loom.integrations.config.LoomIntegration;
import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import com.github.bizzareowl.loom.integrations.pipeline.execution.Executor;
import com.github.bizzareowl.loom.integrations.pipeline.execution.ExecutorsHolder;
import com.github.bizzareowl.loom.integrations.pipeline.mapping.CanonicalMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public class IntegrationPipeline {

    private final String id;
    private final String name;
    private final CanonicalMapper canonicalMapper;
    private final ExecutorsHolder executorsHolder;

    public static IntegrationPipeline of(LoomIntegration loomIntegration) {
        final CanonicalMapper canonicalMapper = new CanonicalMapper(loomIntegration.data());
        final ExecutorsHolder executorsHolder = new ExecutorsHolder(
                loomIntegration.integrations().values().stream().map(Integration::request).map(Executor::new).toList()
        );

        return new IntegrationPipeline(loomIntegration.id(), loomIntegration.name(), canonicalMapper, executorsHolder);
    }

    public <T> void execute(T data, RawDataMapper<T> mapper) {
        execute(mapper.map(data));
    }

    public void execute(Map<String, Object> rawData) {
        log.info("Executing integration {} with id {}", name, id);
        CanonicalDataAccessor accessor = canonicalMapper.mapRawDataToAccessor(rawData);
        executorsHolder.execute(accessor);
    }

}
