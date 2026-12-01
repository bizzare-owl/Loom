package com.github.bizzareowl.loom.integrations.pipeline.execution;

import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import lombok.RequiredArgsConstructor;

import java.util.List;

/// Class for holding executors for integration. It provides special utilities and functions for execute
/// requests of specific integrations
@RequiredArgsConstructor
public class ExecutorsHolder {

    private final List<Executor> executors;

    public void execute(CanonicalDataAccessor canonicalDataAccessor) {
        executors.forEach(executor -> executor.execute(canonicalDataAccessor));
    }

}
