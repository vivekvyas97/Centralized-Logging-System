package com.logging.client.controller;

import com.logging.client.service.LogGeneratorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@Slf4j
public class MetricsController {
    private final LogGeneratorService generatorService;

    public MetricsController(LogGeneratorService generatorService) {
        this.generatorService = generatorService;
    }

    @GetMapping("/metrics")
    public Mono<Map<String, Object>> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalLogsReceived", generatorService.getTotalLogsGenerated());
        metrics.put("totalLogsSent", generatorService.getTotalLogsSent());
        metrics.put("logsByCategory", generatorService.getLogsByCategory());
        metrics.put("status", "running");
        
        return Mono.just(metrics);
    }
}
