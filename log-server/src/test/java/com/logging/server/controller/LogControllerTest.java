package com.logging.server.controller;

import com.logging.server.model.LogEntry;
import com.logging.server.model.LogQueryParams;
import com.logging.server.service.LogService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(LogController.class)
class LogControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private LogService logService;

    @Test
    void testIngestLog() {
        LogEntry log = LogEntry.builder()
            .timestamp("2025-07-29T12:35:24Z")
            .eventCategory("login.audit")
            .username("root")
            .build();

        when(logService.ingestLog(any(LogEntry.class)))
            .thenReturn(Mono.empty());

        webTestClient.post()
            .uri("/ingest")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(log)
            .exchange()
            .expectStatus().isCreated();
    }

    @Test
    void testQueryLogs() {
        LogEntry log = LogEntry.builder()
            .timestamp("2025-07-29T12:35:24Z")
            .eventCategory("login.audit")
            .eventSourceType("linux")
            .username("root")
            .severity("INFO")
            .build();

        when(logService.queryLogs(any(LogQueryParams.class)))
            .thenReturn(Flux.just(log));

        webTestClient.get()
            .uri("/logs?username=root")
            .exchange()
            .expectStatus().isOk()
            .expectBodyList(LogEntry.class)
            .hasSize(1);
    }

    @Test
    void testGetMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalLogsReceived", 100L);

        when(logService.getMetrics())
            .thenReturn(Mono.just(metrics));

        webTestClient.get()
            .uri("/metrics")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.totalLogsReceived").isEqualTo(100);
    }
}
