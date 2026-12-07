package com.github.bizzareowl.loom.integrations.pipeline.execution;

import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/// Class for holding executors for integration. It provides special utilities and functions for execute
/// requests of specific integrations
@Slf4j
@RequiredArgsConstructor
public class ExecutorsHolder {

    private final List<Executor> executors;

    public void execute(CanonicalDataAccessor canonicalDataAccessor) {
        log.info("Executing actions via executor holder");
        executors.forEach(executor -> executor.execute(canonicalDataAccessor));
    }

}
