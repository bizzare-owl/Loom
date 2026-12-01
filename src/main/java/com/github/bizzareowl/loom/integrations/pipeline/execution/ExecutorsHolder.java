package com.github.bizzareowl.loom.integrations.pipeline.execution;

import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class ExecutorsHolder {

    private final List<Executor> executors;

    public void execute(CanonicalDataAccessor canonicalDataAccessor) {
        executors.forEach(executor -> executor.execute(canonicalDataAccessor));
    }

}
