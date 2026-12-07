package com.github.bizzareowl.loom.config;

import com.github.bizzareowl.loom.config.properties.PipelineDispatcherProperties;
import com.github.bizzareowl.loom.integrations.config.LoomIntegration;
import com.github.bizzareowl.loom.integrations.config.parser.YamlIntegrationConfigParser;
import com.github.bizzareowl.loom.integrations.pipeline.IntegrationPipeline;
import com.github.bizzareowl.loom.integrations.pipeline.PipelineDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Configuration
@EnableConfigurationProperties(PipelineDispatcherProperties.class)
@RequiredArgsConstructor
public class PipelineDispatcherConfiguration {

    private final ResourceLoader resourceLoader;

    @Bean
    public PipelineDispatcher pipelineDispatcher(PipelineDispatcherProperties pipelineDispatcherProperties) {
        Map<String, IntegrationPipeline> pipelinesMap = getConfiguredIntegrationPipeline(pipelineDispatcherProperties.integrationConfigsPaths());
        return new PipelineDispatcher(pipelinesMap);
    }

    private Map<String, IntegrationPipeline> getConfiguredIntegrationPipeline(List<String> paths) {
        log.info("Configuring integrations pipelines for configs: {}", String.join(", ", paths));

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        List<LoomIntegration> configs = paths.stream().map(p -> {
            try {
                return resourceLoader.getResource(p).getInputStream();
            } catch (IOException e) {
                throw new IntegrationConfigFileReadingException("Cannot instantiate integration pipeline from configuration" + p, e);
            }
        }).map(parser::parse).toList();

        return configs.stream().collect(Collectors.toMap(LoomIntegration::id, IntegrationPipeline::of));
    }

}
