package com.github.bizzareowl.loom.web;

import com.github.bizzareowl.loom.integrations.pipeline.PipelineDispatcher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/integrations")
@RequiredArgsConstructor
public class IntegrationsGateway {

    private final PipelineDispatcher pipelineDispatcher;

    @PostMapping("/{integrationName}")
    public void executeIntegrationActions(@PathVariable String integrationName, @RequestBody(required = false) Map<String, Object> body) {
        log.info("Getting request for executing integration {}", integrationName);
        try {
            pipelineDispatcher.dispatchByName(integrationName).execute(body);
        } catch (Exception e) {
            log.error("Trying to execute integration {} with body {} but getting error", integrationName, body, e);
            throw new ExecutingPipelineException("Execution of integration " + integrationName + " cannot be performed due to the error", e);
        }
    }

}
