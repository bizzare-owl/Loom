package com.github.bizzareowl.loom.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@ConfigurationProperties(prefix = "application")
public record PipelineDispatcherProperties(List<String> integrationConfigsPaths) { }
