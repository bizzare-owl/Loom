package com.github.bizzareowl.loom.integrations.config.parser;

import com.github.bizzareowl.loom.ai.AIGenerated;
import com.github.bizzareowl.loom.integrations.config.*;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@AIGenerated(
        reviewed = true,
        reviewer = "bizzare-owl"
)
class YamlIntegrationConfigParserTest {

    @Test
    void parse_minimalConfig_returnsParsedValues() {
        String yaml = """
            apiVersion: v1
            id: min-id
            name: Min Integration
            data:
              fields:
                field1:
                  type: string
            integrations:
              int-1:
                request:
                  url: http://example.com/api
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));

        assertEquals("v1", result.apiVersion());
        assertEquals("min-id", result.id());
        assertEquals("Min Integration", result.name());
        assertNull(result.description());
        assertEquals(1, result.data().fields().size());
        CanonicalDataField field = result.data().fields().get("field1");
        assertEquals("field1", field.name());
        assertEquals(DataFieldType.STRING, field.type());
        assertTrue(field.fields().isEmpty());

        Integration integration = result.integrations().get("int-1");
        assertNull(integration.description());
        assertEquals("GET", integration.request().httpMethod());
        assertNull(integration.request().body());
    }

    @Test
    void parse_configWithoutOptionalFields_parsesSuccessfully() {
        String yaml = """
            apiVersion: v2
            id: no-optional
            name: No Optional
            data:
              fields:
                x:
                  type: boolean
            integrations:
              svc:
                request:
                  url: http://api.service.com/endpoint
                  method: PUT
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));

        assertNull(result.description());
        assertNull(result.data().description());
        assertEquals(DataFieldType.BOOLEAN, result.data().fields().get("x").type());

        IntegrationRequest req = result.integrations().get("svc").request();
        assertEquals(0, req.headers().size());
        assertEquals(0, req.params().size());
        assertNull(req.body());
    }

    @Test
    void parse_nestedObjectsInCanonicalData_parsesRecursively() {
        String yaml = """
            apiVersion: v1
            id: nested
            name: Nested
            data:
              fields:
                outer:
                  type: object
                  fields:
                    middle:
                      type: object
                      fields:
                        inner:
                          type: number
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));

        CanonicalDataField outer = result.data().fields().get("outer");
        assertEquals(DataFieldType.OBJECT, outer.type());
        assertEquals(1, outer.fields().size());

        CanonicalDataField middle = outer.fields().get("middle");
        assertEquals(DataFieldType.OBJECT, middle.type());
        assertEquals(1, middle.fields().size());

        CanonicalDataField inner = middle.fields().get("inner");
        assertEquals("inner", inner.name());
        assertEquals(DataFieldType.NUMBER, inner.type());
    }

    @Test
    void parse_nestedObjectsInRequestBody_parsesRecursively() {
        String yaml = """
            apiVersion: v1
            id: nested-body
            name: NestedBody
            data:
              fields:
                src:
                  type: string
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: POST
                  body:
                    fields:
                      level1:
                        type: object
                        fields:
                          level2:
                            type: string
                            value: ${src}
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));

        IntegrationBodyField level1 = result.integrations().get("i1").request().body().fields().get("level1");
        assertEquals(DataFieldType.OBJECT, level1.type());
        assertEquals(1, level1.fields().size());

        IntegrationBodyField level2 = level1.fields().get("level2");
        assertEquals("level2", level2.name());
        assertEquals(DataFieldType.STRING, level2.type());
        assertEquals("${src}", level2.value());
    }

    @Test
    void parse_allDataFieldTypes_parsesCorrectly() {
        String yaml = """
            apiVersion: v1
            id: types
            name: Types
            data:
              fields:
                fBool:
                  type: boolean
                fNum:
                  type: number
                fStr:
                  type: string
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));
        Map<String, CanonicalDataField> fields = result.data().fields();

        assertEquals(DataFieldType.BOOLEAN, fields.get("fBool").type());
        assertEquals(DataFieldType.NUMBER, fields.get("fNum").type());
        assertEquals(DataFieldType.STRING, fields.get("fStr").type());
    }

    @Test
    void parse_caseInsensitiveFieldType_parsesCorrectly() {
        String yaml = """
            apiVersion: v1
            id: case-test
            name: CaseTest
            data:
              fields:
                lower:
                  type: string
                upper:
                  type: STRING
                mixed:
                  type: Number
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));
        Map<String, CanonicalDataField> fields = result.data().fields();

        assertEquals(DataFieldType.STRING, fields.get("lower").type());
        assertEquals(DataFieldType.STRING, fields.get("upper").type());
        assertEquals(DataFieldType.NUMBER, fields.get("mixed").type());
    }

    @Test
    void parse_requestWithHeadersAndParams_parsesCorrectly() {
        String yaml = """
            apiVersion: v1
            id: req-details
            name: ReqDetails
            data:
              fields:
                a:
                  type: string
            integrations:
              i1:
                description: Test integration
                request:
                  url: http://api.example.com/v1
                  method: POST
                  headers:
                    Content-Type: application/json
                    X-Custom: value123
                  params:
                    page: "1"
                    limit: "10"
                  body:
                    fields:
                      payload:
                        type: string
                        value: test
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));
        IntegrationRequest req = result.integrations().get("i1").request();

        assertEquals(2, req.headers().size());
        assertEquals("application/json", req.headers().get("Content-Type"));
        assertEquals("value123", req.headers().get("X-Custom"));

        assertEquals(2, req.params().size());
        assertEquals("1", req.params().get("page"));
        assertEquals("10", req.params().get("limit"));

        assertNotNull(req.body());
        assertEquals(1, req.body().fields().size());
    }

    @Test
    void parse_multipleIntegrations_parsesAll() {
        String yaml = """
            apiVersion: v1
            id: multi
            name: Multi
            data:
              fields:
                x:
                  type: string
            integrations:
              first:
                request:
                  url: http://first.com
                  method: GET
              second:
                description: Second service
                request:
                  url: http://second.com
                  method: POST
              third:
                request:
                  url: http://third.com
                  method: DELETE
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        LoomIntegration result = parser.parse(toStream(yaml));

        assertEquals(3, result.integrations().size());
        assertTrue(result.integrations().containsKey("first"));
        assertTrue(result.integrations().containsKey("second"));
        assertTrue(result.integrations().containsKey("third"));
        assertNull(result.integrations().get("first").description());
        assertEquals("Second service", result.integrations().get("second").description());
    }

    // ==================== Error Path Tests ====================

    @Test
    void parse_emptyYaml_throwsNPE() {
        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        InputStream input = toStream("");

        RuntimeException ex = assertThrows(NullPointerException.class, () -> parser.parse(input));
        assertNotNull(ex.getMessage());
    }

    @Test
    void parse_nullYamlDocument_throwsRuntimeException() {
        // YAML with only comments or whitespace results in null document
        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        InputStream input = toStream("   \n  \n  # just a comment");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.parse(input));
        assertNotNull(ex.getMessage());
    }

    @Test
    void parse_missingApiVersion_throwsRuntimeException() {
        String yaml = """
            id: test
            name: Test
            data:
              fields:
                a:
                  type: string
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.parse(toStream(yaml)));
        assertTrue(ex.getMessage().toLowerCase().contains("apiversion"));
    }

    @Test
    void parse_missingId_throwsRuntimeException() {
        String yaml = """
            apiVersion: v1
            name: Test
            data:
              fields:
                a:
                  type: string
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.parse(toStream(yaml)));
        assertTrue(ex.getMessage().toLowerCase().contains("id"));
    }

    @Test
    void parse_missingName_throwsRuntimeException() {
        String yaml = """
            apiVersion: v1
            id: test
            data:
              fields:
                a:
                  type: string
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.parse(toStream(yaml)));
        assertTrue(ex.getMessage().toLowerCase().contains("name"));
    }

    @Test
    void parse_missingData_throwsInvalidConfigurationException() {
        String yaml = """
            apiVersion: v1
            id: test
            name: Test
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        assertThrows(InvalidConfigurationException.class, () -> parser.parse(toStream(yaml)));
    }

    @Test
    void parse_missingTypeInCanonicalDataField_throwsRuntimeException() {
        String yaml = """
            apiVersion: v1
            id: test
            name: Test
            data:
              fields:
                badField:
                  description: missing type
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        assertThrows(RuntimeException.class, () -> parser.parse(toStream(yaml)));
    }

    @Test
    void parse_invalidTypeInCanonicalDataField_throwsRuntimeException() {
        String yaml = """
            apiVersion: v1
            id: test
            name: Test
            data:
              fields:
                badField:
                  type: nonexistent_type
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.parse(toStream(yaml)));
        assertNotNull(ex.getMessage());
    }

    @Test
    void parse_missingTypeInIntegrationBodyField_throwsRuntimeException() {
        String yaml = """
            apiVersion: v1
            id: test
            name: Test
            data:
              fields:
                a:
                  type: string
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: POST
                  body:
                    fields:
                      badField:
                        value: test
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        assertThrows(RuntimeException.class, () -> parser.parse(toStream(yaml)));
    }

    @Test
    void parse_invalidTypeInIntegrationBodyField_throwsRuntimeException() {
        String yaml = """
            apiVersion: v1
            id: test
            name: Test
            data:
              fields:
                a:
                  type: string
            integrations:
              i1:
                request:
                  url: http://example.com
                  method: POST
                  body:
                    fields:
                      badField:
                        type: unknown
                        value: test
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> parser.parse(toStream(yaml)));
        assertNotNull(ex.getMessage());
    }

    @Test
    void parse_missingIntegrations_throwsInvalidConfigurationException() {
        String yaml = """
            apiVersion: v1
            id: test
            name: Test
            data:
              fields:
                a:
                  type: string
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        assertThrows(InvalidConfigurationException.class, () -> parser.parse(toStream(yaml)));
    }

    @Test
    void parse_missingUrlInRequest_throwsInvalidConfigurationException() {
        String yaml = """
            apiVersion: v1
            id: test
            name: Test
            data:
              fields:
                a:
                  type: string
            integrations:
              i1:
                request:
                  method: GET
            """;

        YamlIntegrationConfigParser parser = new YamlIntegrationConfigParser();
        assertThrows(InvalidConfigurationException.class, () -> parser.parse(toStream(yaml)));
    }

    // ==================== Helper Methods ====================

    private InputStream toStream(String yaml) {
        return new ByteArrayInputStream(yaml.getBytes(StandardCharsets.UTF_8));
    }
}
