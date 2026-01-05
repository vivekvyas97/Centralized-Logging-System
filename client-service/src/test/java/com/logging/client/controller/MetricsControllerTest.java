package com.logging.client.controller;

import com.logging.client.service.LogGeneratorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@WebFluxTest(MetricsController.class)
class MetricsControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private LogGeneratorService generatorService;

    @Test
    void testGetMetrics() {
        Map<String, Long> categoryMetrics = new HashMap<>();
        categoryMetrics.put("login.audit", 50L);
        categoryMetrics.put("logout.audit", 30L);

        when(generatorService.getTotalLogsGenerated()).thenReturn(100L);
        when(generatorService.getTotalLogsSent()).thenReturn(95L);
        when(generatorService.getLogsByCategory()).thenReturn(categoryMetrics);

        webTestClient.get()
            .uri("/metrics")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.totalLogsReceived").isEqualTo(100)
            .jsonPath("$.totalLogsSent").isEqualTo(95)
            .jsonPath("$.logsByCategory.['login.audit']").isEqualTo(50)
            .jsonPath("$.status").isEqualTo("running");
    }
}
