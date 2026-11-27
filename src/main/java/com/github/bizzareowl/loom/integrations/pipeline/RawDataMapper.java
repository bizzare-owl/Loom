package com.github.bizzareowl.loom.integrations.pipeline;

import java.util.Map;

/// ### Purpose
/// Special mapper that use for map input data for pipelines
/// in specific format that {@link com.github.bizzareowl.loom.integrations.pipeline.mapping.CanonicalMapper CanonicalMapper} can use for
/// validation and create {@link com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor CanonicalDataAccessor} for further use
///
/// ### Usage
/// Mapper can be implemented as class or lambda. So basically mapper must satisfy several rules to working properly:
/// - each entry of resulting map must be defined as follows, key of entry is name of the field, value of entry is value of the field
/// - if entry value is basic type like number, string, boolean then value must be mapped to specified types such {@link Number},
/// {@link String}, {@link Boolean} respectively
/// - if entry value is object then it should be mapped to {@link Map Map<String, Object>} and then object fields and values must be mapped with this specified
/// rules
///
/// @param <T> type of data that need to be mapped
@FunctionalInterface
public interface RawDataMapper<T> {
    Map<String, Object> map(T data);
}
