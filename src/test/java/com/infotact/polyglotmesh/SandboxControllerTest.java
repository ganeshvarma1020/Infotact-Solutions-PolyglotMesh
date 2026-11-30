package com.infotact.polyglotmesh;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
class SandboxControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/v1/sandbox/languages returns supported languages")
    void testGetLanguages() throws Exception {
        mockMvc.perform(get("/api/v1/sandbox/languages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is("js")))
                .andExpect(jsonPath("$[1].id", is("python")));
    }

    @Test
    @DisplayName("POST /api/v1/sandbox/execute evaluates valid JavaScript payload")
    void testExecuteJavaScript() throws Exception {
        String body = """
                {"language":"js","code":"const a = 7; const b = 6; a * b;","timeoutMs":10000}
                """;
        mockMvc.perform(post("/api/v1/sandbox/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.language", is("js")))
                .andExpect(jsonPath("$.status", is("SUCCESS")))
                .andExpect(jsonPath("$.returnValue", is("42")));
    }

    @Test
    @DisplayName("POST /api/v1/sandbox/execute rejects empty code with HTTP 422")
    void testValidationRejectionOnEmptyCode() throws Exception {
        String body = """
                {"language":"js","code":""}
                """;
        mockMvc.perform(post("/api/v1/sandbox/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error", is("VALIDATION_FAILED")));
    }

    @Test
    @DisplayName("POST /api/v1/sandbox/execute rejects unsupported language with HTTP 400")
    void testBadRequestOnUnsupportedLanguage() throws Exception {
        String body = """
                {"language":"ruby","code":"puts 'hi'"}
                """;
        mockMvc.perform(post("/api/v1/sandbox/execute")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("BAD_REQUEST")));
    }

    @Test
    @DisplayName("GET /api/v1/sandbox/stats and /history return telemetry metrics")
    void testStatsAndHistoryEndpoints() throws Exception {
        mockMvc.perform(get("/api/v1/sandbox/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalExecutions", greaterThanOrEqualTo(0)));

        mockMvc.perform(get("/api/v1/sandbox/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", isA(java.util.List.class)));

        mockMvc.perform(get("/api/v1/sandbox/history/999999"))
                .andExpect(status().isNotFound());
    }
}
