package com.graphqlguy.moviedb.diymcp;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

class DiyMcpControllerTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final DiyMcpController controller = new DiyMcpController(mapper, new ToolRegistry());

    @ParameterizedTest
    @ValueSource(strings = {"http://localhost:6274", "http://127.0.0.1:6274"})
    void handle_fromAllowedOrigin_shouldAnswer(String origin) {
        assertThat(controller.handle(origin, toolsListRequest()).getStatusCode())
            .isEqualTo(HttpStatus.OK);
    }

    @Test
    void handle_withoutOrigin_shouldAnswer() {
        assertThat(controller.handle(null, toolsListRequest()).getStatusCode())
            .isEqualTo(HttpStatus.OK);
    }

    @Test
    void handle_fromAnotherOrigin_shouldBeForbidden() {
        assertThat(controller.handle("http://attacker.example", toolsListRequest()).getStatusCode())
            .isEqualTo(HttpStatus.FORBIDDEN);
    }

    private JsonNode toolsListRequest() {
        return mapper.readTree("""
            {"jsonrpc": "2.0", "id": 1, "method": "tools/list"}
            """);
    }
}
