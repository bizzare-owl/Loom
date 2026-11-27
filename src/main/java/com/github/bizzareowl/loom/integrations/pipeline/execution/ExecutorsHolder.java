package com.github.bizzareowl.loom.integrations.pipeline.execution;

import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;

import java.util.List;

public class ExecutorsHolder {

    List<Executor> executors;

    public void execute(CanonicalDataAccessor canonicalDataAccessor) {
        executors.forEach(executor -> executor.execute(canonicalDataAccessor));
    }

}
