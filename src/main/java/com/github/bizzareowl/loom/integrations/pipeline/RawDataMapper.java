package com.github.bizzareowl.loom.integrations.pipeline;

import java.util.Map;

@FunctionalInterface
public interface RawDataMapper<T> {
    Map<String, Object> map(T data);
}
