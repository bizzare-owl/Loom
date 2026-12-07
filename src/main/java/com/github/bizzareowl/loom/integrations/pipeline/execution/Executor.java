package com.github.bizzareowl.loom.integrations.pipeline.execution;

import com.github.bizzareowl.loom.integrations.config.DataFieldType;
import com.github.bizzareowl.loom.integrations.config.IntegrationBody;
import com.github.bizzareowl.loom.integrations.config.IntegrationBodyField;
import com.github.bizzareowl.loom.integrations.config.IntegrationRequest;
import com.github.bizzareowl.loom.integrations.pipeline.accessor.CanonicalDataAccessor;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class Executor {

    private final IntegrationRequest integrationRequest;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void execute(CanonicalDataAccessor canonicalDataAccessor) {
        try (HttpClient httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(20))
                .build()) {

            String params = integrationRequest.params().entrySet().stream()
                    .map(e -> e.getKey() + "=" + (e.getValue().startsWith("$") ? canonicalDataAccessor.getByJsonPath(e.getValue()) : e.getValue()))
                    .collect(Collectors.joining("&"));

            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(new URI(integrationRequest.url().toString() + params));

            integrationRequest.headers().forEach(requestBuilder::header);
            HttpRequest.BodyPublisher body = HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(buildBody(integrationRequest.body(), canonicalDataAccessor)));

            switch (integrationRequest.httpMethod()) {
                case "POST" -> requestBuilder.POST(body);
                case "PUT" -> requestBuilder.PUT(body);
                case "GET" -> requestBuilder.GET();
                case "DELETE" -> requestBuilder.DELETE();
            }

            HttpRequest request = requestBuilder.build();

            httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body).thenAccept(System.out::println);

        } catch (URISyntaxException e) {
            throw new InvalidIntegrationRequestURLException("Invalid integration request URL has been configured", e);
        }
    }

    private Object buildBody(IntegrationBody body, CanonicalDataAccessor canonicalDataAccessor) {
        Map<String, Object> bodyFields = new HashMap<>();
        body.fields().forEach((k, v) -> bodyFields.put(k, buildBodyFields(v, canonicalDataAccessor)));
        return bodyFields;
    }

    private Object buildBodyFields(IntegrationBodyField field, CanonicalDataAccessor canonicalDataAccessor) {
        if (field.type() == DataFieldType.OBJECT) {
            Map<String, Object> bodyFields = new HashMap<>();
            field.fields().forEach((k, v) -> bodyFields.put(k, buildBodyFields(v, canonicalDataAccessor)));
            return bodyFields;
        }

        return field.value().startsWith("$") ? canonicalDataAccessor.getByJsonPath(field.value()) : field.value();
    }

}
