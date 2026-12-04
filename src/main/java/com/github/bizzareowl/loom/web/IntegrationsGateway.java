package com.github.bizzareowl.loom.web;

import com.github.bizzareowl.loom.integrations.pipeline.PipelineDispatcher;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/integrations")
@RequiredArgsConstructor
public class IntegrationsGateway {

    private final PipelineDispatcher pipelineDispatcher;

    @PostMapping("/{integrationName}")
    public void executeIntegrationActions(@PathVariable String integrationName, @RequestBody(required = false) Map<String, Object> body, HttpServletResponse response) {
        try {
            pipelineDispatcher.dispatchByName(integrationName).execute(body);
            response.setStatus(200);
        } catch (Exception ex) {
            response.setStatus(400);
        }
    }

}
