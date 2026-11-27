package com.github.bizzareowl.loom.integrations.config.parser;

import com.github.bizzareowl.loom.integrations.config.*;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("unchecked")
public class YamlIntegrationConfigParser implements IntegrationConfigParser {

    @Override
    public LoomIntegration parse(InputStream inputStream) {

        Yaml parser = new Yaml();
        Map<Object, Object> doc = parser.load(inputStream);

        if (doc == null) {
            throw new NullPointerException("Cannot load Loom configuration or configuration is invalid");
        }

        String apiVersion = (String) doc.get("apiVersion");
        if (apiVersion == null) {
            throw new InvalidConfigurationException("apiVersion must be specified for configuration");
        }

        String id = (String) doc.get("id");
        if (id == null) {
            throw new InvalidConfigurationException("id must be specified for configuration");
        }

        String name = (String) doc.get("name");
        if (name == null) {
            throw new InvalidConfigurationException("name must be specified for configuration");
        }

        String description = (String) doc.get("description");
        CanonicalData canonicalData = parseCanonicalData((Map<Object, Object>) doc.get("data"));
        Map<String, Integration> integrations = parseIntegrations((Map<Object, Object>) doc.get("integrations"));

        return new LoomIntegration(apiVersion, id, name, description, canonicalData, integrations);
    }

    private CanonicalData parseCanonicalData(Map<Object, Object> doc) {
        if (doc == null) {
            throw new InvalidConfigurationException("Configuration must have canonical data block");
        }

        String description = (String) doc.get("description");
        Map<Object, Object> fields = (Map<Object, Object>) doc.get("fields");
        Map<String, CanonicalDataField> canonicalDataFieldMap = new HashMap<>();
        fields.forEach((k, v) -> canonicalDataFieldMap.put((String) k, parseCanonicalDataField((String) k, (Map<Object, Object>) v)));

        return new CanonicalData(description, canonicalDataFieldMap);
    }

    private CanonicalDataField parseCanonicalDataField(String name, Map<Object, Object> canonicalField) {
        if (canonicalField == null) {
            throw new InvalidConfigurationException("Field definition cannot be null");
        }

        if (!canonicalField.containsKey("type")) {
            throw new InvalidConfigurationException("Type of canonical data field must be specified");
        }

        DataFieldType type;
        try {
            type = DataFieldType.valueOf(((String) canonicalField.get("type")).toUpperCase());
        } catch (IllegalArgumentException _) {
            throw new InvalidConfigurationException("Unknown type of canonical data field. Must be one of: NUMBER, STRING, BOOLEAN, OBJECT");
        }

        Map<String, CanonicalDataField> fields = new HashMap<>();
        if (type == DataFieldType.OBJECT && canonicalField.containsKey("fields")) {
            ((Map<Object, Object>) canonicalField.get("fields")).forEach((k, v) -> fields.put((String) k, parseCanonicalDataField((String) k, (Map<Object, Object>) v)));
        }

        return new CanonicalDataField(name, type, fields);
    }

    private Map<String, Integration> parseIntegrations(Map<Object, Object> integrations) {
        if (integrations == null) {
            throw new InvalidConfigurationException("Integrations configuration cannot be null");
        }

        Map<String, Integration> integrationsMap = new HashMap<>();
        integrations.forEach((k, v) -> integrationsMap.put((String) k, parseIntegration((String) k, (Map<Object, Object>) v)));

        return integrationsMap;
    }

    private Integration parseIntegration(String id, Map<Object, Object> integration) {
        if (integration == null) {
            throw new InvalidConfigurationException("Integration configuration cannot be null or empty");
        }

        String description = (String) integration.get("description");
        @SuppressWarnings("unchecked")
        IntegrationRequest request = parseRequest((Map<Object, Object>) integration.get("request"));

        return new Integration(id, description, request);
    }

    @SuppressWarnings("unchecked")
    private IntegrationRequest parseRequest(Map<Object, Object> request) {
        if (request == null) {
            throw new InvalidConfigurationException("Request configuration cannot be null or empty");
        }

        if (!request.containsKey("url")) {
            throw new InvalidConfigurationException("URL must be specified for integration configuration");
        }

        URL url;
        try {
            url = URI.create(request.get("url").toString()).toURL();
        } catch (MalformedURLException e) {
            throw new InvalidConfigurationException("Invalid URL specified in request configuration");
        }

        String httpMethod = ((String) request.get("method")).toUpperCase();

        Map<String, String> headers = new HashMap<>();
        if (request.containsKey("headers")) {
            ((Map<String, Object>) request.get("headers")).forEach((k, v) -> headers.put(k, v.toString()));
        }

        Map<String, String> params = new HashMap<>();
        if (request.containsKey("params")) {
            ((Map<String, Object>) request.get("params")).forEach((k, v) -> params.put(k, v.toString()));
        }

        IntegrationBody integrationBody = null;
        if (request.containsKey("body")) {
            integrationBody = parseIntegrationBody((Map<Object, Object>) request.get("body"));
        }

        return new IntegrationRequest(url, httpMethod, headers, params, integrationBody);
    }

    private IntegrationBody parseIntegrationBody(Map<Object, Object> body) {
        Map<Object, Object> fields = (Map<Object, Object>) body.get("fields");

        if (fields == null) {
            throw new InvalidConfigurationException("Body fields configuration cannot be null or empty");
        }

        Map<String, IntegrationBodyField> integrationBodyFieldMap = new HashMap<>();
        fields.forEach((k, v) -> integrationBodyFieldMap.put((String) k, parseIntegrationBodyField((String) k, (Map<Object, Object>) v)));
        return new IntegrationBody(integrationBodyFieldMap);
    }

    private IntegrationBodyField parseIntegrationBodyField(String name, Map<Object, Object> bodyField) {
        if (bodyField == null) {
            throw new InvalidConfigurationException("Body field definition cannot be null");
        }

        if (!bodyField.containsKey("type")) {
            throw new InvalidConfigurationException("Type of body field must be specified");
        }

        DataFieldType type;
        try {
            type = DataFieldType.valueOf(((String) bodyField.get("type")).toUpperCase());
        } catch (IllegalArgumentException _) {
            throw new InvalidConfigurationException("Unknown type of canonical data field. Must be one of: NUMBER, STRING, BOOLEAN, OBJECT");
        }

        Map<String, IntegrationBodyField> fields = new HashMap<>();
        if (type == DataFieldType.OBJECT && bodyField.containsKey("fields")) {
            ((Map<Object, Object>) bodyField.get("fields")).forEach((k, v) -> fields.put((String) k, parseIntegrationBodyField((String) k, (Map<Object, Object>) v)));
        }

        String value = (String) bodyField.get("value");

        return new IntegrationBodyField(name, type, fields, value);

    }

}
