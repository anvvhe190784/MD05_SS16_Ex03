package com.example.ss16ex03;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class JsonLoggingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldEmitSingleLineJsonLogsWithStackTraceOnException(CapturedOutput output) throws Exception {
        mockMvc.perform(get("/api/test-error"))
                .andExpect(status().isInternalServerError());

        String[] lines = output.getOut().split("\\R");
        List<JsonNode> jsonLogs = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                JsonNode node = objectMapper.readTree(trimmed);
                assertThat(node.isObject()).isTrue();
                jsonLogs.add(node);
            }
        }

        assertThat(jsonLogs).isNotEmpty();

        boolean hasErrorWithStackTrace = jsonLogs.stream().anyMatch(node ->
                "ERROR".equals(node.path("level").asText())
                        && node.path("message").asText().contains("Unhandled exception occurred")
                        && node.path("stack_trace").asText().contains("IllegalStateException")
                        && node.path("stack_trace").asText().contains("Simulated payment gateway timeout")
        );

        assertThat(hasErrorWithStackTrace).isTrue();
    }
}
