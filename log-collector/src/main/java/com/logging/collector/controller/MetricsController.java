package com.logging.collector.controller;

import com.logging.collector.service.LogProcessingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@Slf4j
public class MetricsController {
    private final LogProcessingService processingService;

    public MetricsController(LogProcessingService processingService) {
        this.processingService = processingService;
    }

    @GetMapping("/metrics")
    public Mono<Map<String, Object>> getMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalLogsReceived", processingService.getTotalLogsReceived());
        metrics.put("totalLogsProcessed", processingService.getTotalLogsProcessed());
        metrics.put("totalLogsForwarded", processingService.getTotalLogsForwarded());
        metrics.put("logsByCategory", processingService.getLogsByCategory());
        metrics.put("logsBySeverity", processingService.getLogsBySeverity());
        metrics.put("status", "running");
        
        return Mono.just(metrics);
    }
}
