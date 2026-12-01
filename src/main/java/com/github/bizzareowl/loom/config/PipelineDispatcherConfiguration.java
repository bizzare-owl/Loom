package com.github.bizzareowl.loom.config;

import com.github.bizzareowl.loom.integrations.config.LoomIntegration;
import com.github.bizzareowl.loom.integrations.config.parser.YamlIntegrationConfigParser;
import com.github.bizzareowl.loom.integrations.pipeline.IntegrationPipeline;
import com.github.bizzareowl.loom.integrations.pipeline.PipelineDispatcher;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class PipelineDispatcherConfiguration {

    private final ResourceLoader resourceLoader;

    @Bean
    public PipelineDispatcher pipelineDispatcher(@Value("application.integration-configs-paths") List<String> paths) {
        Map<String, IntegrationPipeline> pipelinesMap = getConfiguredIntegrationPipeline(paths);
        return new PipelineDispatcher(pipelinesMap);
    }

    private Map<String, IntegrationPipeline> getConfiguredIntegrationPipeline(List<String> paths) {
        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        List<LoomIntegration> configs = paths.stream().map(p -> {
            try {
                return resourceLoader.getResource(p).getInputStream();
            } catch (IOException e) {
                throw new IntegrationConfigFileReadingException("");
            }
        }).map(parser::parse).toList();

        return configs.stream().collect(Collectors.toMap(LoomIntegration::id, IntegrationPipeline::of));
    }

}
